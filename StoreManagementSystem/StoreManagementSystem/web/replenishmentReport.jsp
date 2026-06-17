<%-- 
    Document   : replenishmentReport.jsp
    Description: Product Replenishment / Purchase Report
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Store Management System - Replenishment Report</title>
        <link rel="stylesheet" type="text/css" href="style.css">
    </head>
    <body>

        <div class="app-wrapper">

            <%@include file="sidebar.jsp" %>

            <div class="main-area">

                <h2 class="page-title">🚚 REPLENISHMENT REPORT</h2>

                <div class="content-area">

                    <div class="panel" style="margin-bottom: 25px;">
                        <form action="ReplenishmentReportServlet" method="GET">

                            <input type="hidden" name="action" value="view">

                            <div class="field-grid">
                                <div class="field-group">
                                    <label class="field-label" for="startDate">Start Date</label>
                                    <input type="date" name="startDate" id="startDate" value="${param.startDate}" required>
                                </div>

                                <div class="field-group">
                                    <label class="field-label" for="endDate">End Date</label>
                                    <input type="date" name="endDate" id="endDate" value="${param.endDate}" required>
                                </div>
                            </div>

                            <div style="display: flex; gap: 15px; justify-content: flex-end; margin-top: 10px;">
                                <button type="submit" class="btn btn-primary">🔍 GENERATE REPORT</button>

                                <c:if test="${not empty reportData}">
                                    <a href="ReplenishmentReportServlet?action=download&startDate=${param.startDate}&endDate=${param.endDate}" 
                                       class="btn btn-action btn-delete" style="line-height: normal; display: flex; align-items: center;">
                                        🛑 DOWNLOAD PDF
                                    </a>
                                </c:if>
                            </div>
                        </form>
                    </div>

                    <c:if test="${not empty param.startDate}">
                        <div class="panel">
                            <table class="modern-table">
                                <thead>
                                    <tr>
                                        <th>No</th>
                                        <th>Purchase_ID</th>
                                        <th>Supplier_Name</th>
                                        <th>Product_Name</th>
                                        <th>Date</th>
                                        <th>Quantity</th>
                                        <th>Amount</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:set var="totalPurchaseAmount" value="0" />

                                    <c:choose>
                                        <c:when test="${empty reportData}">
                                            <tr>
                                                <td colspan="7" class="text-danger" style="text-align: center; padding: 30px;">
                                                    ⚠️ No replenishment records found for the selected date range.
                                                </td>
                                            </tr>
                                        </c:when>
                                        <c:otherwise>
                                            <c:forEach var="row" items="${reportData}" varStatus="status">
                                                <tr>
                                                    <td class="text-muted" style="font-weight: bold;">${status.count}</td>
                                                    <td class="text-highlight">P<fmt:formatNumber value="${row.purchaseId}" pattern="000"/></td>
                                                    <td>${row.supplierName}</td>
                                                    <td style="text-align: left;">${row.productName}</td>
                                                    <td class="text-muted" style="font-size: 14px;">${row.orderDate}</td>
                                                    <td style="font-weight: bold;">${row.quantity}</td>
                                                    <td style="font-weight: bold;">
                                                        <fmt:formatNumber value="${row.amount}" type="currency" currencySymbol="RM " />
                                                    </td>
                                                </tr>
                                                <c:set var="totalPurchaseAmount" value="${totalPurchaseAmount + row.amount}" />
                                            </c:forEach>

                                            <tr class="row-total">
                                                <td colspan="6" class="text-highlight" style="text-align: right; padding-right: 20px; font-weight: bold; font-size: 18px;">
                                                    Total Purchase Amount
                                                </td>
                                                <td class="text-highlight" style="font-weight: bold; font-size: 18px;">
                                                    <fmt:formatNumber value="${totalPurchaseAmount}" type="currency" currencySymbol="RM " />
                                                </td>
                                            </tr>
                                        </c:otherwise>
                                    </c:choose>
                                </tbody>
                            </table>
                        </div>
                    </c:if>

                </div>
            </div>
        </div>

    </body>
</html>