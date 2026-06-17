<%-- 
    Document   : salesReport.jsp
    Description: Specific page for Sales Report with Date Range Filter
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Store Management System - Sales Report</title>
        <link rel="stylesheet" type="text/css" href="style.css">
    </head>
    <body>

        <div class="app-wrapper">

            <%@include file="sidebar.jsp" %>

            <div class="main-area">

                <h2 class="page-title">📈 SALES REPORT</h2>

                <div class="content-area">

                    <div class="panel" style="margin-bottom: 25px;">
                        <form action="SalesReportServlet" method="GET">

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
                                    <a href="SalesReportServlet?action=download&startDate=${param.startDate}&endDate=${param.endDate}" 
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
                                        <th>Trans ID</th>
                                        <th>Date</th>
                                        <th>Product ID</th>
                                        <th>Product Name</th>
                                        <th>Quantity</th>
                                        <th>Amount (Unit)</th>
                                        <th>Total Sales Amount</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:set var="grandTotal" value="0" />

                                    <c:choose>
                                        <c:when test="${empty reportData}">
                                            <tr>
                                                <td colspan="7" class="text-danger" style="text-align: center; padding: 30px;">
                                                    ⚠️ No sales details recorded for the selected date range.
                                                </td>
                                            </tr>
                                        </c:when>
                                        <c:otherwise>
                                            <c:forEach var="row" items="${reportData}">
                                                <tr>
                                                    <td class="text-muted" style="font-weight: bold;">#${row.transactionId}</td>
                                                    <td class="text-muted" style="font-size: 14px;">${row.salesDate}</td>

                                                    <td class="text-highlight">${row.productId}</td>

                                                    <td style="text-align: left;">${row.productName}</td>
                                                    <td>${row.quantity}</td>
                                                    <td><fmt:formatNumber value="${row.unitPrice}" type="currency" currencySymbol="RM " /></td>

                                                    <td class="text-success" style="font-weight: bold;">
                                                        <fmt:formatNumber value="${row.subtotal}" type="currency" currencySymbol="RM " />
                                                    </td>
                                                </tr>
                                                <c:set var="grandTotal" value="${grandTotal + row.subtotal}" />
                                            </c:forEach>

                                            <tr class="row-total">
                                                <td colspan="6" class="text-highlight" style="text-align: right; padding-right: 20px; font-weight: bold; font-size: 18px;">
                                                    GRAND TOTAL REVENUE
                                                </td>
                                                <td class="text-success" style="font-weight: bold; font-size: 18px;">
                                                    <fmt:formatNumber value="${grandTotal}" type="currency" currencySymbol="RM " />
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