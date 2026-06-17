<%-- 
    Document   : Supplier
    Created on : 3 May 2026, 9:19:57 pm
    Author     : User
--%>

<%@page import="java.util.List"%>
<%@page import="com.sms.model.Supplier"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <title>Supplier Information</title>
        <link rel="stylesheet" type="text/css" href="style.css">
    </head>
    <body>
        <div class="app-wrapper">
            <%-- Include Sidebar --%>
            <%@ include file="sidebar.jsp" %>

            <div class="main-area">
                <%
                    String viewMode = request.getParameter("view");
                    boolean isView = "true".equals(viewMode);
                    boolean isEdit = "true".equals(request.getParameter("edit"));
                    Supplier s = (Supplier) request.getAttribute("supplier");

                    String formTitle = isEdit ? "EDIT SUPPLIER DETAILS" : "SUPPLIER MANAGEMENT";
                    // Points directly to the central controller with action query parameters
                    String formAction = isEdit ? "SupplierController?action=update" : "SupplierController?action=add";
                %>

                <div class="page-title">
                    <%= isView ? "SUPPLIER LIST" : formTitle%>
                </div>

                <div class="content-area">

                    <%-- Display Error Message if any exists --%>
                    <% if (request.getAttribute("errorMessage") != null) {%>
                    <div class="msg-error" style="color: #ff4d4d; margin-bottom: 20px; font-weight: bold; text-align: center;">
                        <%= request.getAttribute("errorMessage")%>
                    </div>
                    <% } %>

                    <% if (isView) { %>
                    <%-- BAHAGIAN TABLE (LIST VIEW) --%>
                    <div class="panel">


                        <%-- ADDED: Malaysian State Filter Dropdown Layout --%>
                        <%
                            String currentState = (request.getAttribute("currentState") != null) ? (String) request.getAttribute("currentState") : "";
                            String[] states = {
                                "Johor", "Kedah", "Kelantan", "Melaka", "Negeri Sembilan",
                                "Pahang", "Perak", "Perlis", "Pulau Pinang", "Sabah",
                                "Sarawak", "Selangor", "Terengganu", "Kuala Lumpur", "Labuan", "Putrajaya"
                            };
                        %>
                        <div style="margin-bottom: 20px;">
                            <form action="SupplierController" method="GET" style="display: flex; gap: 10px; max-width: 450px;">
                                <input type="hidden" name="action" value="view">

                                <select name="stateFilter" onchange="this.form.submit()" 
                                        style="flex: 1; padding: 10px 15px; border-radius: 20px; border: 1px solid #444; background-color: #1e1e24; color: white; font-size: 14px; cursor: pointer;">
                                    <option value="">-- Filter by State (All Malaysia) --</option>
                                    <% for (String state : states) {%>
                                    <option value="<%= state%>" <%= state.equals(currentState) ? "selected" : ""%>><%= state%></option>
                                    <% } %>
                                </select>

                                <% if (!currentState.isEmpty()) { %>
                                <a href="SupplierController?action=view" class="btn" 
                                   style="text-decoration: none; line-height: 38px; text-align: center; border-radius: 20px; background: rgba(255,255,255,0.2); color: white; padding: 0 15px; font-weight: bold; font-size: 12px;">
                                    CLEAR FILTER
                                </a>
                                <% } %>
                            </form>
                        </div>
                        <div style="overflow-x: auto;">
                            <table class="modern-table">
                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>NAME</th>
                                        <th>CONTACT NUMBER</th>
                                        <th>E-MAIL</th>
                                        <th>ADDRESS</th>
                                        <th>ACTIONS</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <%
                                        List<Supplier> suppliers = (List<Supplier>) request.getAttribute("supplierList");
                                        if (suppliers != null) {
                                            for (Supplier sup : suppliers) {
                                    %>
                                    <tr>
                                        <td style="color: var(--blue-bright); font-weight: bold;"><%= sup.getSupplier_id()%></td>
                                        <td style="font-weight: bold;"><%= sup.getSupplier_name()%></td>
                                        <td style="font-weight: bold;"><%= sup.getSupplier_phNumber()%></td>
                                        <td style="font-weight: bold;"><%= sup.getSupplier_email()%></td>
                                        <td style="font-weight: bold;"><%= sup.getSupplier_address()%></td>
                                        <td>
                                            <div style="display: flex; gap: 8px;">
                                                <a href="SupplierController?action=editForm&id=<%= sup.getSupplier_id()%>" class="btn-action btn-update">UPDATE</a>
                                                <a href="SupplierController?action=delete&id=<%= sup.getSupplier_id()%>" class="btn-action btn-delete" 
                                                   onclick="return confirm('Delete this supplier?')">DELETE</a>
                                            </div>
                                        </td>
                                    </tr>
                                    <% }
                                        } %>
                                </tbody>
                            </table>
                        </div>
                        <div style="text-align: right; margin-top: 20px;">
                            <a href="SupplierController?action=addForm" style="text-decoration: none;">
                                <button type="button" class="btn btn-primary" style="border-radius: 20px; font-weight: bold;">+ ADD NEW SUPPLIER</button>
                            </a>
                        </div>
                    </div>

                    <% } else {%>
                    <%-- BAHAGIAN FORM (ADD / EDIT) --%>
                    <div class="panel">
                        <form action="<%= formAction%>" method="POST">
                            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 40px;">
                                <%-- KIRI --%>
                                <div>
                                    <% if (isEdit) { %>
                                    <%-- Displays ONLY when updating an existing supplier --%>
                                    <div class="field-group">
                                        <label class="field-label">Supplier ID:</label>
                                        <%
                                            String displayId = (s != null) ? s.getSupplier_id() : "";
                                        %>
                                        <%-- FIXED: Added explicit white text color and clear background formatting --%>
                                        <input type="text" name="supplier_id" value="<%= displayId%>" readonly 
                                               style="opacity: 1; cursor: not-allowed; background-color: #1e1e24; color: #ffffff !important; border: 1px solid #444; font-weight: bold;">
                                    </div>
                                    <% } else {%>
                                    <%-- Safely embedded out of sight when generating a brand new record --%>
                                    <input type="hidden" name="supplier_id" value="<%= (request.getAttribute("nextSupplierId") != null) ? request.getAttribute("nextSupplierId") : ""%>">
                                    <% }%>

                                    <div class="field-group">
                                        <label class="field-label">Supplier Name:</label>
                                        <input type="text" name="supplier_name" value="<%= (s != null) ? s.getSupplier_name() : ""%>" required>
                                    </div>
                                    <div class="field-group">
                                        <label class="field-label">Contact Number:</label>
                                        <input type="text" name="supplier_phNumber" value="<%= (s != null) ? s.getSupplier_phNumber() : ""%>" required>
                                    </div>
                                </div>

                                <%-- KANAN --%>
                                <div>
                                    <div class="field-group">
                                        <label class="field-label">E-mail:</label>
                                        <input type="email" name="supplier_email" value="<%= (s != null) ? s.getSupplier_email() : ""%>">
                                    </div>
                                    <div class="field-group">
                                        <label class="field-label">Supplier Address:</label>
                                        <textarea name="supplier_address" rows="5"><%= (s != null) ? s.getSupplier_address() : ""%></textarea>
                                    </div>

                                    <div style="text-align: right; margin-top: 30px;">
                                        <a href="SupplierController?action=view" style="text-decoration: none;">
                                            <button type="button" class="btn" style="background: rgba(255,255,255,0.7); color: black; border-radius: 20px; padding: 5px 20px; font-weight: bold;">
                                                View Supplier List
                                            </button>
                                        </a>
                                    </div>
                                </div>
                            </div> 

                            <%-- BARISAN BUTANG BAWAH --%>
                            <div class="btn-row" style="margin-top: 30px;">
                                <hr style="border: 0; border-top: 1px solid rgba(255,255,255,0.1); margin: 20px 0; width: 100%;">
                                <div style="display: flex; justify-content: flex-end; gap: 15px; width: 100%;">
                                    <% if (isEdit) { %>
                                    <button type="submit" class="btn btn-primary" style="width: 150px; border-radius: 20px; font-weight: bold;">CONFIRM UPDATE</button>
                                    <a href="SupplierController?action=view" class="btn" style="text-decoration:none; line-height:35px; text-align:center; width: 100px; border-radius: 20px; font-weight: bold;">CANCEL</a>
                                    <% } else { %>
                                    <button type="submit" class="btn btn-primary" style="width: 120px; border-radius: 20px; font-weight: bold;">ADD</button> 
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