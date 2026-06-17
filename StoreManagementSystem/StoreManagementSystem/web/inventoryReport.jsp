<%-- 
    Document   : inventoryReport.jsp
    Description: Current Stock Status Report with Location Filter
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Store Management System - Inventory Status</title>
        <link rel="stylesheet" type="text/css" href="style.css">
    </head>
    <body>

        <div class="app-wrapper">

            <%@include file="sidebar.jsp" %>

            <div class="main-area">

                <h2 class="page-title">📦 CURRENT STOCK STATUS</h2>

                <div class="content-area">

                    <div class="panel" style="margin-bottom: 25px; display: flex; justify-content: space-between; align-items: flex-end;">

                        <form action="InventoryReportServlet" method="GET" style="margin: 0;">
                            <div class="field-group" style="margin-bottom: 0;">
                                <label class="field-label" for="locationId" style="color: #7a90c0; font-weight: bold;">Filter by Location:</label>
                                <select name="locationId" id="locationId" onchange="this.form.submit()" style="padding: 8px 15px; border-radius: 6px; background-color: var(--bg-input); color: var(--text-primary); border: 1px solid var(--border-panel); font-size: 16px; margin-top: 5px;">
                                    <option value="ALL" ${selectedLocation == 'ALL' ? 'selected' : ''}>🌍 All Locations (Shop & Store)</option>
                                    <c:forEach var="loc" items="${locationList}">
                                        <option value="${loc.locationId}" ${selectedLocation == loc.locationId ? 'selected' : ''}>
                                            📍 ${loc.locationName}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                        </form>

                        <c:if test="${not empty reportData}">
                            <a href="InventoryReportServlet?action=download&locationId=${selectedLocation}" 
                               class="btn btn-action btn-delete" style="line-height: normal; display: flex; align-items: center; height: 42px;">
                                🛑 DOWNLOAD PDF
                            </a>
                        </c:if>
                    </div>

                    <div class="panel">
                        <table class="modern-table">
                            <thead>
                                <tr>
                                    <th>Location</th>
                                    <th>Product ID</th>
                                    <th>Product Name</th>
                                    <th>Current Stock</th>
                                    <th>Minimum Stock</th>
                                    <th>Stock Status</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${empty reportData}">
                                        <tr>
                                            <td colspan="6" class="text-danger" style="text-align: center; padding: 30px;">
                                                ⚠️ No stock records found for the selected location.
                                            </td>
                                        </tr>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach var="row" items="${reportData}">
                                            <tr>
                                                <td style="color: #7a90c0; font-weight: bold;">📍 ${row.locationName}</td>
                                                <td class="text-highlight" style="font-weight: bold;">${row.productId}</td>
                                                <td style="text-align: left;">${row.productName}</td>
                                                <td style="font-weight: bold; font-size: 16px;">${row.currentStock}</td>
                                                <td class="text-muted">${row.minimumStock}</td>

                                                <td>
                                                    <c:choose>
                                                        <c:when test="${empty row.stockStatus}">
                                                            <span style="color: #7a90c0; font-weight: bold;">-</span>
                                                        </c:when>
                                                        <c:when test="${row.stockStatus == 'OUT OF STOCK'}">
                                                            <span style="background: rgba(239, 68, 68, 0.2); color: #ef4444; padding: 6px 12px; border-radius: 4px; font-weight: bold; font-size: 12px;">OUT OF STOCK</span>
                                                        </c:when>
                                                        <c:when test="${row.stockStatus == 'LOW STOCK'}">
                                                            <span style="background: rgba(245, 158, 11, 0.2); color: #f59e0b; padding: 6px 12px; border-radius: 4px; font-weight: bold; font-size: 12px;">LOW STOCK</span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span style="background: rgba(34, 197, 94, 0.2); color: #22c55e; padding: 6px 12px; border-radius: 4px; font-weight: bold; font-size: 12px;">NORMAL</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>

                </div>
            </div>
        </div>

    </body>
</html>