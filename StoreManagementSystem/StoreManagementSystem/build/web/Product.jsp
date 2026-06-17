<%@page import="java.util.List"%>
<%@page import="java.util.ArrayList"%>
<%@page import="com.sms.model.Product"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <title>Product Information</title>
        <link rel="stylesheet" type="text/css" href="style.css">

        <script type="text/javascript">
            function checkCategory(selectElement) {
                var customField = document.getElementById("custom_category_group");
                var inputField = document.getElementById("custom_category_input");

                if (selectElement.value === "NEW") {
                    customField.style.display = "block";
                    inputField.required = true;
                    inputField.focus();
                } else {
                    customField.style.display = "none";
                    inputField.required = false;
                    inputField.value = "";
                }
            }

            // Corrected duplicate Javascript handle context
            function checkBrand(selectElement) {
                var customField = document.getElementById("custom_brand_group");
                var inputField = document.getElementById("custom_brand_input");

                if (selectElement.value === "NEW") {
                    customField.style.display = "block";
                    inputField.required = true;
                    inputField.focus();
                } else {
                    customField.style.display = "none";
                    inputField.required = false;
                    inputField.value = "";
                }
            }
        </script>
    </head>
    <body>
        <div class="app-wrapper">
            <%@ include file="sidebar.jsp" %>

            <div class="main-area">
                <%
                    String viewMode = request.getParameter("view");
                    boolean isView = "true".equals(viewMode);
                    boolean isEdit = "true".equals(request.getParameter("edit"));
                    Product p = (Product) request.getAttribute("product");

                    String formTitle = isEdit ? "EDIT PRODUCT DETAILS" : "PRODUCT INFORMATION";
                    String formAction = "ProductController";
                %>

                <div class="page-title">
                    <%= isView ? "PRODUCT LIST" : formTitle%>
                </div>

                <div class="content-area">

                    <% if (isView) { %>
                    <%-- ══════════════════════════════════════════
                         PART 1: TABLE VIEW (PRODUCT LIST)
                         ══════════════════════════════════════════ --%>
                    <div class="panel">

                        <%-- Modern Search Bar Layout --%>
                        <%
                            String currentSearch = (request.getAttribute("currentSearch") != null) ? (String) request.getAttribute("currentSearch") : "";
                        %>
                        <div style="margin-bottom: 20px;">
                            <form action="ProductController" method="GET" style="display: flex; gap: 10px; max-width: 500px;">
                                <input type="hidden" name="action" value="list">
                                <input type="text" name="searchQuery" value="<%= currentSearch%>" 
                                       placeholder="Search by ID, Name, Brand, or Category..." 
                                       style="flex: 1; padding: 10px 15px; border-radius: 20px; border: 1px solid #444; background-color: #1e1e24; color: white; font-size: 14px;">
                                <button type="submit" class="btn btn-primary" style="border-radius: 20px; padding: 0 25px; font-weight: bold;">SEARCH</button>
                                <% if (!currentSearch.isEmpty()) { %>
                                <a href="ProductController?action=list" class="btn" style="text-decoration: none; line-height: 38px; text-align: center; border-radius: 20px; background: rgba(255,255,255,0.2); color: white; padding: 0 15px;">RESET</a>
                                <% } %>
                            </form>
                        </div>

                        <div style="overflow-x: auto;">
                            <table class="modern-table">
                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>NAME</th>
                                        <th>CATEGORY</th>
                                        <th>BRAND</th>
                                        <th>PRICE (RM)</th>
                                            <%-- FIXED: Added Min Stock column header context right next to price --%>
                                        <th>MIN STOCK</th>
                                        <th>ACTIONS</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <%
                                        List<Product> products = (List<Product>) request.getAttribute("productList");
                                        if (products != null && !products.isEmpty()) {
                                            for (Product prod : products) {
                                    %>
                                    <tr>
                                        <td style="color: var(--blue-bright); font-weight: bold;"><%= prod.getProduct_id()%></td>
                                        <td><%= prod.getProduct_name()%></td>
                                        <td><%= prod.getCategory()%></td>
                                        <td><%= prod.getBrand()%></td>
                                        <td><%= String.format("%.2f", prod.getStandard_price())%></td>
                                        <%-- FIXED: Render the product minimum threshold metric data --%>
                                        <td style="color: #ffaa00; font-weight: bold;"><%= prod.getMin_stock()%></td>
                                        <td>
                                            <div style="display: flex; gap: 8px; justify-content: center;">
                                                <a href="ProductController?action=edit&id=<%= prod.getProduct_id()%>" class="btn-action btn-update">UPDATE</a>
                                                <a href="ProductController?action=delete&id=<%= prod.getProduct_id()%>" class="btn-action btn-delete" 
                                                   onclick="return confirm('Delete this product?')">DELETE</a>
                                            </div>
                                        </td>
                                    </tr>
                                    <%          }
                                    } else { %>
                                    <tr><td colspan="7" style="text-align:center;">No products found. Click Add New to start.</td></tr>
                                    <%  } %>
                                </tbody>
                            </table>
                        </div>
                        <div style="text-align: right; margin-top: 20px;">
                            <a href="ProductController?action=add" style="text-decoration: none;">
                                <button type="button" class="btn btn-primary">+ ADD NEW PRODUCT</button>
                            </a>
                        </div>
                    </div>

                    <% } else { %>
                    <%-- ══════════════════════════════════════════
                         PART 2: DYNAMIC FORM (ADD / EDIT)
                         ══════════════════════════════════════════ --%>

                    <%
                        String error = (String) request.getAttribute("errorMessage");
                        if (error != null) {
                    %>
                    <div class="error-box" style="color: #ff4d4d; margin-bottom: 15px; font-weight: bold;"><%= error%></div>
                    <% }%>

                    <div class="panel">
                        <form action="<%= formAction%>" method="POST">
                            <input type="hidden" name="action" value="<%= isEdit ? "update" : "insert"%>">

                            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 40px;">

                                <%-- LEFT COLUMN --%>
                                <div>
                                    <% if (isEdit) { %>
                                    <div class="field-group">
                                        <label class="field-label">Product ID:</label>
                                        <% String displayProductId = (p != null) ? p.getProduct_id() : "";%>
                                        <input type="text" name="product_id" value="<%= displayProductId%>" readonly 
                                               style="opacity: 1; cursor: not-allowed; background-color: #1e1e24; color: #ffffff !important; border: 1px solid #444; font-weight: bold;">
                                    </div>
                                    <% } else {%>
                                    <input type="hidden" name="product_id" value="<%= (request.getAttribute("nextProductId") != null) ? request.getAttribute("nextProductId") : ""%>">
                                    <% }%>

                                    <div class="field-group">
                                        <label class="field-label">Product Name:</label>
                                        <input type="text" name="product_name" value="<%= (p != null) ? p.getProduct_name() : ""%>" required>
                                    </div>

                                    <div class="field-group">
                                        <label class="field-label">Product Description:</label>
                                        <textarea name="product_desc" rows="3" class="field-input"><%= (p != null) ? p.getProduct_desc() : ""%></textarea>
                                    </div>

                                    <div class="field-group">
                                        <label class="field-label">Category:</label>
                                        <select name="category" class="field-input" onchange="checkCategory(this)">
                                            <option value="Smartphone" <%= (p != null && "Smartphone".equals(p.getCategory())) ? "selected" : ""%>>Smartphone</option>
                                            <option value="Tablet" <%= (p != null && "Tablet".equals(p.getCategory())) ? "selected" : ""%>>Tablet</option>
                                            <option value="Accessories" <%= (p != null && "Accessories".equals(p.getCategory())) ? "selected" : ""%>>Accessories</option>
                                            <option value="Charger" <%= (p != null && "Charger".equals(p.getCategory())) ? "selected" : ""%>>Charger</option>
                                            <option value="NEW" style="color: var(--blue-bright); font-weight: bold;">✨ + Add New Category...</option>
                                        </select>
                                    </div>

                                    <div class="field-group" id="custom_category_group" style="display: none; margin-top: 10px;">
                                        <input type="text" name="custom_category" id="custom_category_input" placeholder="Type new category here...">
                                    </div>

                                    <div class="field-group">
                                        <label class="field-label">Brand:</label>
                                        <select name="brand" class="field-input" onchange="checkBrand(this)">
                                            <option value="Apple" <%= (p != null && "Apple".equals(p.getBrand())) ? "selected" : ""%>>Apple</option>
                                            <option value="Samsung" <%= (p != null && "Samsung".equals(p.getBrand())) ? "selected" : ""%>>Samsung</option>
                                            <option value="Xiaomi" <%= (p != null && "Xiaomi".equals(p.getBrand())) ? "selected" : ""%>>Xiaomi</option>
                                            <option value="Huawei" <%= (p != null && "Huawei".equals(p.getBrand())) ? "selected" : ""%>>Huawei</option>
                                            <option value="NEW" style="color: var(--blue-bright); font-weight: bold;">✨ + Add New Brand...</option>
                                        </select>
                                    </div>

                                    <div class="field-group" id="custom_brand_group" style="display: none; margin-top: 10px;">
                                        <input type="text" name="custom_brand" id="custom_brand_input" placeholder="Type new brand here...">
                                    </div>
                                </div>

                                <%-- RIGHT COLUMN --%>
                                <div>
                                    <div class="field-group">
                                        <label class="field-label">Supplier ID:</label>
                                        <select name="supplier_id" required class="field-input">
                                            <option value="">-- Select a Supplier --</option>
                                            <%
                                                List<String> sList = (List<String>) request.getAttribute("supplierList");
                                                if (sList != null && !sList.isEmpty()) {
                                                    for (String sId : sList) {
                                            %>
                                            <option value="<%= sId%>" <%= (p != null && sId.equals(p.getSupplier_id())) ? "selected" : ""%>>
                                                <%= sId%>
                                            </option>
                                            <%
                                                }
                                            } else {
                                            %>
                                            <option value="" disabled>No Suppliers Found in Database</option>
                                            <%
                                                }
                                            %>
                                        </select>
                                    </div>

                                    <div class="field-group">
                                        <label class="field-label">Price (RM):</label>
                                        <input type="number" step="0.01" name="standard_price" value="<%= (p != null) ? p.getStandard_price() : ""%>" required>
                                    </div>

                                    <div class="field-group">
                                        <label class="field-label">Minimum Stock Level:</label>
                                        <input type="number" name="min_stock" value="<%= (p != null) ? p.getMin_stock() : ""%>" required>
                                    </div>

                                    <div class="field-group">
                                        <label class="field-label">Start Date:</label>
                                        <input type="date" name="price_start_date" value="<%= (p != null) ? p.getStart_date() : ""%>">
                                    </div>

                                    <div class="field-group">
                                        <label class="field-label">End Date:</label>
                                        <input type="date" name="price_end_date" value="<%= (p != null) ? p.getEnd_date() : ""%>">
                                    </div>

                                    <div style="text-align: right; margin-top: 30px;">
                                        <a href="ProductController?action=list" style="text-decoration: none;">
                                            <button type="button" class="btn" style="background: rgba(255,255,255,0.7); color: black; border-radius: 20px; padding: 5px 20px;">
                                                View Product List
                                            </button>
                                        </a>
                                    </div>
                                </div>
                            </div> 

                            <div class="btn-row" style="margin-top: 30px;">
                                <hr style="border: 0; border-top: 1px solid rgba(255,255,255,0.1); margin: 20px 0; width: 100%;">
                                <div style="display: flex; justify-content: flex-end; gap: 15px; width: 100%;">
                                    <% if (isEdit) { %>
                                    <button type="submit" class="btn btn-primary" style="width: 150px; border-radius: 20px;">CONFIRM UPDATE</button>
                                    <a href="ProductController?action=list" class="btn" style="text-decoration:none; line-height:35px; text-align:center; width: 100px; border-radius: 20px;">CANCEL</a>
                                    <% } else { %>
                                    <button type="submit" class="btn btn-primary" style="width: 120px; border-radius: 20px;">ADD</button> 
                                    <% } %>
                                </div>
                            </div>
                        </form>
                    </div>
                    <% }%>
                </div>
            </div>
        </div>
    </body>
</html>