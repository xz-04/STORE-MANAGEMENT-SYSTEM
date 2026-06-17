<%@page import="java.util.List"%>
<%@page import="com.sms.model.Product"%>
<%@page import="com.sms.model.Inventory"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <title>Inventory Management</title>
        <link rel="stylesheet" type="text/css" href="style.css">
    </head>
    <body>
        <div class="app-wrapper">
            <%-- Sidebar navigation --%>
            <%@ include file="sidebar.jsp" %>

            <div class="main-area">
                <%
                    // Capture current flow step
                    int step = (request.getParameter("step") != null) ? Integer.parseInt(request.getParameter("step")) : 0;

                    // Capture context from Controller
                    String currentLoc = (String) request.getAttribute("currentLocation");
                    String locDisplay = (String) request.getAttribute("currentLocationName");
                    Product p = (Product) request.getAttribute("product");
                    Inventory inv = (Inventory) request.getAttribute("inventory");
                %>

                <div class="page-title">INVENTORY MANAGEMENT</div>

                <div class="content-area">

                    <%-- STEP 0: LOCATION SELECTION --%>
                    <% if (step == 0) { %>
                    <div class="panel" style="max-width: 800px; margin: 0 auto; text-align: center;">
                        <h2 style="color: white; margin-bottom: 30px;">PLEASE SELECT A LOCATION</h2>

                        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-bottom: 40px;">
                            <%
                                // 1. Retrieve the list from the Controller
                                List<String[]> locations = (List<String[]>) request.getAttribute("locationList");

                                // 2. Only show buttons if the list actually has data from the DB
                                if (locations != null && !locations.isEmpty()) {
                                    for (String[] loc : locations) {
                            %>
                            <a href="InventoryController?action=list&location_id=<%= loc[0]%>" 
                               class="btn btn-primary" style="text-decoration: none; padding: 25px; border-radius: 10px; font-weight: bold;">
                                <%= loc[1].toUpperCase()%> (<%= loc[0]%>)
                            </a>
                            <%      }
                            } else { %>
                            <%-- This shows ONLY if the DB table is truly empty --%>
                            <div style="grid-column: span 2; padding: 30px; color: #888; border: 1px dashed rgba(255,255,255,0.1); border-radius: 10px;">
                                No locations found in database. Register your first shop below.
                            </div>
                            <%  } %>
                        </div>

                        <hr style="border: 0; border-top: 1px solid rgba(255,255,255,0.1); margin: 40px 0;">

                        <%-- Form to add NEW location --%>
                        <div style="background: rgba(255,255,255,0.03); padding: 30px; border-radius: 15px; text-align: left; border: 1px solid rgba(255,255,255,0.05);">
                            <h3 style="color: var(--blue-bright); margin-bottom: 20px;">+ REGISTER NEW LOCATION</h3>
                            <form action="InventoryController" method="POST">
                                <input type="hidden" name="action" value="addLocation">
                                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 20px;">
                                    <div class="field-group">
                                        <label class="field-label">LOCATION ID</label>
                                        <input type="text" name="new_location_id" class="field-input" placeholder="e.g. S1L1" required>
                                    </div>
                                    <div class="field-group">
                                        <label class="field-label">LOCATION NAME</label>
                                        <input type="text" name="new_location_name" class="field-input" placeholder="e.g. Shop 1 - Storeroom" required>
                                    </div>
                                </div>
                                <button type="submit" class="btn btn-primary" style="margin-top: 25px; width: 100%; height: 50px; border-radius: 25px;">
                                    SAVE NEW LOCATION
                                </button>
                            </form>
                        </div>
                    </div>

                    <%-- ══════════════════════════════════════════
                         STEP 1: GLOBAL PRODUCT LIST (WITH STOREROOM ONLY ALERTS)
                         ══════════════════════════════════════════ --%>
                    <% } else if (step == 1) {%>
                    <div style="margin-bottom: 25px; border-left: 4px solid var(--blue-bright); padding-left: 15px;">
                        <h2 style="color: white; margin: 0;">SHOP : <span style="color: var(--blue-bright);"><%= (locDisplay != null) ? locDisplay.toUpperCase() : ""%></span></h2>
                        <a href="InventoryController?action=chooseLocation" class="btn" style="text-decoration:none; line-height:35px; text-align:center;">CHANGE LOCATION</a>
                    </div>

                    <div class="confirm-header" style="margin-bottom: 20px;">
                        <form action="InventoryController" method="GET" style="display: flex; gap: 10px; width: 100%; align-items: center;">
                            <%-- Maintain context --%>
                            <input type="hidden" name="action" value="list">
                            <input type="hidden" name="location_id" value="<%= currentLoc%>">

                            <span class="info-pair-label">SEARCH:</span>

                            <%-- Search Input --%>
                            <input type="text" name="searchQuery" class="info-pair-value" 
                                   placeholder="Search across all products..." 
                                   value="<%= (request.getParameter("searchQuery") != null) ? request.getParameter("searchQuery") : ""%>"
                                   style="flex-grow: 1;">

                            <%-- Submit Button --%>
                            <button type="submit" class="btn btn-primary">SEARCH</button>

                            <%-- RESET BUTTON --%>
                            <a href="InventoryController?action=list&location_id=<%= currentLoc%>" class="btn btn-primary" style="text-decoration: none">
                                RESET
                            </a>
                        </form>
                    </div>

                    <div class="panel">
                        <table class="modern-table">
                            <thead>
                                <tr>
                                    <th>PRODUCT_ID</th>
                                    <th>NAME</th>
                                    <th>CATEGORY</th>
                                    <th>BRAND</th>
                                    <th>ACTION</th>
                                </tr>
                            </thead>
                            <tbody>
                                <%
                                    List<Product> list = (List<Product>) request.getAttribute("inventoryList");
                                    if (list != null && !list.isEmpty()) {
                                        for (Product prod : list) {

                                            // 1. Identify if the currently selected view target is a Storeroom
                                            boolean isStoreroom = currentLoc.toUpperCase().endsWith("1")
                                                    || currentLoc.toUpperCase().endsWith("L1")
                                                    || (locDisplay != null && locDisplay.toLowerCase().contains("storeroom"));

                                            // 2. Alert criteria boundary condition logic: MUST be a storeroom and stock must hit/drop below minimum thresholds
                                            boolean showLowStockAlert = isStoreroom && (prod.getCurrentLocationQuantity() <= prod.getMin_stock());
                                %>
                                <tr>
                                    <td style="color: var(--blue-bright); font-weight: bold;"><%= prod.getProduct_id()%></td>
                                    <td style="text-align: center; padding: 16px 15px;">
                                        <div style="display: flex; align-items: center; justify-content: center; gap: 10px;">
                                            <span><%= prod.getProduct_name()%></span>
                                            <% if (showLowStockAlert) {%>
                                            <span class="tag-out" style="font-size: 11px; padding: 3px 8px; font-weight: 800; letter-spacing: 0.5px;">
                                                ⚠️ LOW STOCK (<%= prod.getCurrentLocationQuantity()%> / <%= prod.getMin_stock()%>)
                                            </span>
                                            <% }%>
                                        </div>
                                    </td>
                                    <td><%= prod.getCategory()%></td>
                                    <td><%= prod.getBrand()%></td>
                                    <td>
                                        <a href="InventoryController?action=viewDetails&product_id=<%= prod.getProduct_id()%>&location_id=<%= currentLoc%>" 
                                           class="btn btn-primary" style="text-decoration: none; padding: 5px 20px;">VIEW</a>
                                    </td>
                                </tr>
                                <%      }
                                } else { %>
                                <tr><td colspan="5" style="text-align:center; padding: 20px;">No products found in the database.</td></tr>
                                <%  } %>
                            </tbody>
                        </table>
                    </div>

                    <%-- ══════════════════════════════════════════
                         STEP 2: PRODUCT DETAILS & LOCAL STOCK
                         ══════════════════════════════════════════ --%>
                    <% } else if (step == 2 && p != null) {%>
                    <div class="panel" style="max-width: 600px; margin: 0 auto;">
                        <h2 style="color: white; margin-bottom: 25px; border-bottom: 1px solid rgba(255,255,255,0.1); padding-bottom: 10px;">Product Details</h2>
                        <div class="field-grid">
                            <div class="field-group"><label class="field-label">Product Name:</label><div class="info-pair-value"><%= p.getProduct_name()%></div></div>
                            <div class="field-group"><label class="field-label">Brand:</label><div class="info-pair-value"><%= p.getBrand()%></div></div>
                            <div class="field-group"><label class="field-label">Category:</label><div class="info-pair-value"><%= p.getCategory()%></div></div>
                            <div class="field-group">
                                <label class="field-label">Stock at <%= locDisplay%>:</label>
                                <div class="info-pair-value" style="color: var(--blue-bright); font-size: 1.5rem; font-weight: bold;">
                                    <%= (inv != null) ? inv.getQuantity() : "0"%>
                                </div>
                            </div>
                        </div>
                        <div class="btn-row" style="margin-top: 30px; text-align: right; display: flex; gap: 10px; justify-content: flex-end;">
                            <a href="InventoryController?action=showReplenish&product_id=<%= p.getProduct_id()%>&location_id=<%= currentLoc%>" 
                               class="btn btn-primary" style="text-decoration: none;">UPDATE STOCK</a>
                            <a href="InventoryController?action=list&location_id=<%= currentLoc%>" class="btn" style="text-decoration: none;">BACK</a>
                        </div>
                    </div>

                    <%-- ══════════════════════════════════════════
                         STEP 3: REPLENISHMENT FORM
                         ══════════════════════════════════════════ --%>
                    <% } else if (step == 3) {
                        com.sms.model.User activeStaff = (com.sms.model.User) session.getAttribute("currentUser");
                        String displayStaffId = (activeStaff != null) ? activeStaff.getId() : "Unknown";
                    %>
                    <div class="panel" style="max-width: 500px; margin: 0 auto;">
                        <h2 style="color: white; margin-bottom: 25px;">Update Stock Level</h2>

                        <%-- Display top-level warning banner if an operation fails --%>
                        <% if (request.getAttribute("errorMessage") != null) {%>
                        <div style="background: rgba(255, 107, 107, 0.1); border: 1px solid #ff6b6b; color: #ff6b6b; padding: 15px; border-radius: 8px; margin-bottom: 20px; font-weight: bold;">
                            <%= request.getAttribute("errorMessage")%>
                        </div>
                        <% }%>

                        <form action="InventoryController" method="POST">
                            <input type="hidden" name="action" value="replenish">
                            <input type="hidden" name="product_id" value="<%= request.getAttribute("product_id")%>">
                            <input type="hidden" name="location_id" value="<%= request.getAttribute("location_id")%>">

                            <div class="field-group">
                                <label class="field-label">Updating Product ID:</label>
                                <div class="info-pair-value" style="color: var(--blue-bright); font-weight: bold;"><%= request.getAttribute("product_id")%></div>
                            </div>

                            <div class="field-group" style="margin-top: 20px;">
                                <label class="field-label">Quantity to Add:</label>
                                <input type="number" name="updatedQty" class="field-input" required min="1" placeholder="Enter amount" style="width: 100%; box-sizing: border-box;">
                            </div>

                            <div style="margin-top: 30px; display: flex; gap: 10px;">
                                <button type="submit" class="btn btn-primary" style="flex-grow: 1; height: 50px; border-radius: 25px; font-weight: bold;">CONFIRM STOCK ENTRY</button>
                                <a href="InventoryController?action=list&location_id=<%= request.getAttribute("location_id")%>" class="btn" style="text-decoration: none; line-height: 50px; padding: 0 25px; height: 50px; border-radius: 25px; text-align: center;">CANCEL</a>
                            </div>
                        </form>
                    </div>
                    <% }%>
                </div>
            </div>
        </div>
    </body>
</html>