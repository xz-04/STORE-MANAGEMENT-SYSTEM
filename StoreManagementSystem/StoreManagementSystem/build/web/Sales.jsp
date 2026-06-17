<%@page import="com.sms.dao.SalesDAO, com.sms.dao.InventoryDAO, java.math.BigDecimal, java.util.*, java.text.*"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // 1. SESSION CART SETUP
    List<Map<String, Object>> cart = (List<Map<String, Object>>) session.getAttribute("cart");
    if (cart == null) {
        cart = new ArrayList<>();
        session.setAttribute("cart", cart);
    }

    // 2. RETRIEVE UTILITIES
    SalesDAO salesDAO = new SalesDAO();
    InventoryDAO inventoryDAO = new InventoryDAO();
    String action = request.getParameter("action");
    String errorMsg = "";

    // 3. CART HANDLERS
    if ("add".equals(action)) {
        String pid = request.getParameter("product_id");
        if (pid != null && !pid.trim().isEmpty()) {
            pid = pid.trim().toUpperCase();
            BigDecimal price = salesDAO.getProductPrice(pid);
            if (price == null) {
                errorMsg = "Product ID '" + pid + "' not found.";
            } else {
                boolean found = false;
                for (Map<String, Object> item : cart) {
                    if (item.get("product_id").equals(pid)) {
                        item.put("quantity", (int) item.get("quantity") + 1);
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("product_id", pid);
                    item.put("price", price);
                    item.put("quantity", 1);
                    item.put("location_id", ""); // Blank default state
                    cart.add(item);
                }
                response.sendRedirect("Sales.jsp?step=2");
                return;
            }
        }
    }

    if ("updateQty".equals(action)) {
        try {
            int idx = Integer.parseInt(request.getParameter("idx"));
            int delta = Integer.parseInt(request.getParameter("delta"));
            if (idx >= 0 && idx < cart.size()) {
                int newQty = (int) cart.get(idx).get("quantity") + delta;
                if (newQty >= 1) {
                    cart.get(idx).put("quantity", newQty);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect("Sales.jsp?step=2");
        return;
    }

    if ("setLoc".equals(action)) {
        try {
            int idx = Integer.parseInt(request.getParameter("idx"));
            String locId = request.getParameter("locId");
            if (idx >= 0 && idx < cart.size()) {
                cart.get(idx).put("location_id", locId);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect("Sales.jsp?step=2");
        return;
    }

    if ("remove".equals(action)) {
        try {
            int idx = Integer.parseInt(request.getParameter("idx"));
            if (idx >= 0 && idx < cart.size()) {
                cart.remove(idx);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect("Sales.jsp?step=2");
        return;
    }

    // 4. MATH CALCULATIONS & BACKEND FALLBACK VALIDATIONS
    BigDecimal cartTotal = BigDecimal.ZERO;
    for (Map<String, Object> item : cart) {
        BigDecimal pValue = (BigDecimal) item.get("price");
        int qValue = (int) item.get("quantity");
        cartTotal = cartTotal.add(pValue.multiply(BigDecimal.valueOf(qValue)));
    }

    int step = 1;
    String stepParam = request.getParameter("step");
    if (stepParam != null) {
        try {
            step = Integer.parseInt(stepParam);

            // Back-end fallback validation guard verification layer
            if (step == 3) {
                if (cart.isEmpty()) {
                    errorMsg = "Your shopping cart matrix is empty.";
                    step = 2;
                } else {
                    for (Map<String, Object> item : cart) {
                        String pid = (String) item.get("product_id");
                        String locId = (String) item.get("location_id");
                        int requestedQty = (int) item.get("quantity");

                        if (locId == null || locId.trim().isEmpty()) {
                            errorMsg = "Validation Failed: Please select a Dispatch Location for Product ID: " + pid;
                            step = 2;
                            break;
                        }

                        com.sms.model.Inventory currentInv = inventoryDAO.getInventoryByProductAndLocation(pid, locId);
                        int availableQty = (currentInv != null) ? currentInv.getQuantity() : 0;

                        if (currentInv == null || availableQty < requestedQty) {
                            String locName = inventoryDAO.getLocationNameById(locId);
                            errorMsg = "Stock Deficit: Cannot checkout " + requestedQty + " unit(s) of '" + pid + "'. Only "
                                    + availableQty + " available at " + locName.toUpperCase() + " (" + locId + ").";
                            step = 2;
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // AJAX ASYNCHRONOUS BACKGROUND LIVE STOCK CHECKER ENDPOINT
    if ("checkLiveStock".equals(action)) {
        String pid = request.getParameter("pid");
        String locId = request.getParameter("locId");
        int count = 0;

        if (pid != null && locId != null && !locId.trim().isEmpty()) {
            com.sms.model.Inventory currentInv = inventoryDAO.getInventoryByProductAndLocation(pid.trim(), locId.trim());
            if (currentInv != null) {
                count = currentInv.getQuantity();
            }
        }
        response.setContentType("text/plain");
        response.getWriter().write(String.valueOf(count));
        return;
    }

    // Capture explicit database engine string error redirects
    String urlErrorParam = request.getParameter("error");
    if (urlErrorParam != null && !urlErrorParam.isEmpty()) {
        errorMsg = "Database Refused: " + java.net.URLDecoder.decode(urlErrorParam, "UTF-8");
    }

    NumberFormat pf = new DecimalFormat("#,##0.00");
%>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Sales Transaction</title>
        <link rel="stylesheet" href="style.css">

        <script type="text/javascript">
            function verifyLocationStock(selectElement, productId, itemQuantity) {
                var selectedLocId = selectElement.value;
                if (!selectedLocId)
                    return;

                var url = "Sales.jsp?action=checkLiveStock&pid=" + encodeURIComponent(productId) + "&locId=" + encodeURIComponent(selectedLocId);

                fetch(url)
                        .then(response => response.text())
                        .then(availableStockText => {
                            var availableQty = parseInt(availableStockText.trim(), 10);

                            if (availableQty <= 0) {
                                alert("❌ STOCK ALERT: This product is completely OUT OF STOCK at the selected location!");
                                selectElement.value = "";
                            } else if (availableQty < itemQuantity) {
                                alert("⚠️ INSUFFICIENT STOCK: Only " + availableQty + " unit(s) available here, but " + itemQuantity + " are inside the cart matrix.");
                                selectElement.value = "";
                            } else {
                                selectElement.form.submit();
                            }
                        })
                        .catch(error => {
                            console.error("Asynchronous live lookup tracking failure details: ", error);
                        });
            }
        </script>
    </head>
    <body>
        <div class="app-wrapper">
            <%@ include file="sidebar.jsp" %>
            <div class="main-area">
                <div class="page-title">SALES TRANSACTION</div>
                <div class="content-area">

                    <% if (!errorMsg.isEmpty()) {%>
                    <div class="error-box" style="margin-bottom: 20px; font-weight: 600; font-size: 16px; text-align: left; padding: 15px;">
                        <%= errorMsg%>
                    </div>
                    <% } %>

                    <% if (request.getParameter("success") != null) { %>
                    <div class="tag-in" style="display: block; text-align: center; margin-bottom: 20px; padding: 15px; font-size: 16px; font-weight: bold; border-radius: 8px;">
                        TRANSACTION COMPLETED SUCCESSFULLY!
                    </div>
                    <% } %>

                    <% if (step == 1) {%>
                    <div class="panel">
                        <form method="post" action="Sales.jsp?step=1&action=add">
                            <div class="field-group">
                                <label class="field-label">PRODUCT ID</label>
                                <input type="text" name="product_id" class="field-input" required autofocus autocomplete="off" placeholder="Enter Product ID found at product">
                            </div>
                            <div class="btn-row" style="display: grid; grid-template-columns: 1fr 1fr; gap: 15px; margin-top: 20px;">
                                <button type="submit" class="btn btn-primary">ADD TO CART</button>
                                <a href="Sales.jsp?step=2" class="btn" style="text-decoration: none; text-align: center; border: 1px solid var(--blue-bright); border-radius: 20px; display: flex; align-items: center; justify-content: center;">
                                    VIEW CART (<%= cart.size()%>)
                                </a>
                            </div>
                        </form>
                    </div>

                    <% } else if (step == 2) { %>
                    <div class="panel">
                        <% if (cart.isEmpty()) { %>
                        <div style="text-align: center; padding: 40px; color: #7a90c0; font-weight: 600; font-size: 18px;">
                            Your sales cart is empty.
                            <div style="margin-top: 20px;">
                                <a href="Sales.jsp?step=1" class="btn btn-primary" style="text-decoration: none;">Enter First Item</a>
                            </div>
                        </div>
                        <% } else { %>
                        <table class="modern-table">
                            <thead>
                                <tr>
                                    <th>PRODUCT ID</th>
                                    <th>QTY</th>
                                    <th>DISPATCH LOCATION</th>
                                    <th>PRICE (RM)</th>
                                    <th>SUBTOTAL</th>
                                    <th>ACTION</th>
                                </tr>
                            </thead>
                            <tbody>
                                <%
                                    List<String[]> availableLocs = inventoryDAO.getAllLocations();
                                    for (int i = 0; i < cart.size(); i++) {
                                        Map<String, Object> item = cart.get(i);
                                        BigDecimal p = (BigDecimal) item.get("price");
                                        int q = (int) item.get("quantity");
                                        BigDecimal sub = p.multiply(BigDecimal.valueOf(q));
                                        String selectedLoc = (String) item.get("location_id");
                                %>
                                <tr>
                                    <td style="color:var(--blue-bright); font-weight:bold;"><%= item.get("product_id")%></td>
                                    <td>
                                        <div class="qty-control" style="justify-content: center;">
                                            <a href="Sales.jsp?action=updateQty&idx=<%=i%>&delta=-1" class="qty-btn" style="text-decoration: none;">-</a>
                                            <span class="qty-val"><%= q%></span>
                                            <a href="Sales.jsp?action=updateQty&idx=<%=i%>&delta=1" class="qty-btn" style="text-decoration: none;">+</a>
                                        </div>
                                    </td>
                                    <td>
                                        <form action="Sales.jsp" method="GET" style="margin:0;">
                                            <input type="hidden" name="action" value="setLoc">
                                            <input type="hidden" name="idx" value="<%= i%>">

                                            <select name="locId" onchange="verifyLocationStock(this, '<%= item.get("product_id")%>', <%= q%>)" style="background:#1a1a1a; color:white; border:1px solid #444; padding:8px; border-radius:5px; width: 100%; font-family:'Rajdhani'; font-weight: bold;">
                                                <option value="">-- Select Dispatch Spot --</option>
                                                <% for (String[] loc : availableLocs) {%>
                                                <option value="<%= loc[0]%>" <%= (loc[0].equals(selectedLoc)) ? "selected" : ""%>>
                                                    <%= loc[1].toUpperCase()%>
                                                </option>
                                                <% }%>
                                            </select>
                                        </form>
                                    </td>
                                    <td><%= pf.format(p)%></td>
                                    <td style="color: white;"><%= pf.format(sub)%></td>
                                    <td><a href="Sales.jsp?action=remove&idx=<%=i%>" style="color:#ff4d4d; text-decoration:none; font-weight: bold;">Remove</a></td>
                                </tr>
                                <% } %>
                            </tbody>
                        </table>
                        <div class="btn-row" style="display: flex; justify-content: space-between; margin-top: 20px; gap:10px;">
                            <a href="Sales.jsp?step=1" class="btn" style="text-decoration: none; text-align: center; border: 1px solid var(--blue-bright); border-radius: 20px; flex:1; display:flex; align-items:center; justify-content:center; height:45px;">ADD MORE</a>
                            <a href="Sales.jsp?step=3" class="btn btn-primary" style="text-decoration:none; border-radius: 20px; flex:1; display:flex; align-items:center; justify-content:center; height:45px;">PROCEED TO CHECKOUT</a>
                        </div>
                        <% } %>
                    </div>

                    <% } else if (step == 3) {%>
                    <div class="panel" style="max-width: 500px; margin: 0 auto;">
                        <form method="post" action="SalesController?action=confirm">
                            <div class="total-row" style="text-align: center; margin-bottom: 25px;">
                                <span class="total-label" style="font-size: 1.1rem; color: #aaa;">TOTAL PAYABLE:</span>
                                <div class="total-value" style="font-size: 2.5rem; font-weight: bold; color: var(--blue-bright);">RM <%= pf.format(cartTotal)%></div>
                            </div>

                            <button type="submit" class="btn btn-primary" style="width:100%; margin-top: 25px; height: 50px; border-radius: 25px; font-size: 16px; font-family:'Orbitron'; letter-spacing: 0.5px;">CONFIRM & SAVE TRANSACTION</button>
                            <a href="Sales.jsp?step=2" style="display:block; text-align:center; margin-top:15px; color:#888; text-decoration:none; font-weight: 600;">Back to Cart Matrix</a>
                        </form>
                    </div>
                    <% }%>
                </div>
            </div>
        </div>
    </body>
</html>