<%-- 
    Document   : sidebar
    Created on : 4 May 2026, 1:10:00 am
    Author     : User
--%>
<%@page import="com.sms.model.User"%>
<%
    // Fetch the authenticated user from the HTTP Session
    User currentUserInSidebar = (User) session.getAttribute("currentUser");
    String userRole = (currentUserInSidebar != null) ? currentUserInSidebar.getRoles() : "";

    if (userRole == null) {
        userRole = "";
    }

    String currentPage = request.getRequestURI();
    String currentQuery = request.getQueryString();
    if (currentQuery == null) {
        currentQuery = "";
    }

    // Consolidated check: Keeps the User tab highlighted as active on both lists and profiles
    boolean isUserActive = currentPage.contains("user") || currentQuery.contains("action=view") || currentQuery.contains("action=edit");
%>

<style>
    .sidebar .nav-btn.disabled {
        color: #6c757d !important;
        cursor: not-allowed !important;
        opacity: 0.5 !important;
        pointer-events: none !important;
        display: block;
        padding: 10px 15px;
        text-decoration: none;
        background: transparent;
    }
</style>

<div class="sidebar">
    <div class="sidebar-logo">SMS</div>

    <%-- User Module: Always active for every logged-in role --%>
    <a href="UserController?action=view" class="nav-btn <%= isUserActive ? "active" : ""%>">User</a>

    <%-- Product Module: ONLY Supervisor can enter --%>
    <% if (userRole.equalsIgnoreCase("Supervisor")) {%>
    <a href="ProductController?action=list" class="nav-btn <%= currentPage.contains("Product") || currentQuery.contains("ProductController") ? "active" : ""%>">Product</a>
    <% } else { %>
    <span class="nav-btn disabled">Product</span>
    <% } %>

    <%-- Sales Module: ONLY Supervisor or Cashier can enter --%>
    <% if (userRole.equalsIgnoreCase("Supervisor") || userRole.equalsIgnoreCase("Cashier")) {%>
    <a href="Sales.jsp" class="nav-btn <%= currentPage.contains("Sales.jsp") ? "active" : ""%>">Sales</a>
    <% } else { %>
    <span class="nav-btn disabled">Sales</span>
    <% } %>

    <%-- Inventory Module: ONLY Store Keeper can enter --%>
    <% if (userRole.equalsIgnoreCase("Store Keeper")) {%>
    <a href="InventoryController?action=chooseLocation" class="nav-btn <%= currentPage.contains("Inventory") ? "active" : ""%>">Inventory</a>
    <% } else { %>
    <span class="nav-btn disabled">Inventory</span>
    <% } %>

    <%-- Supplier Module: ONLY Supervisor can enter --%>
    <% if (userRole.equalsIgnoreCase("Supervisor")) {%>
    <a href="SupplierController?action=view" class="nav-btn <%= currentPage.contains("Supplier") || currentQuery.contains("SupplierController") ? "active" : ""%>">Supplier</a>
    <% } else { %>
    <span class="nav-btn disabled">Supplier</span>
    <% } %>

    <%-- Report Module: BOTH Owner and Supervisor can enter now --%>
    <% if (userRole.equalsIgnoreCase("Owner") || userRole.equalsIgnoreCase("Supervisor")) {%>
    <a href="report.jsp" class="nav-btn <%= currentPage.toLowerCase().contains("report.jsp") ? "active" : ""%>">Report</a>
    <% } else { %>
    <span class="nav-btn disabled">Report</span>
    <% }%>

    <hr style="border: 1px solid rgba(255,255,255,0.1); margin: 15px 10px;">
    <a href="LogoutServlet" class="nav-btn" style="color: #ff6b6b;">Logout</a>
</div>