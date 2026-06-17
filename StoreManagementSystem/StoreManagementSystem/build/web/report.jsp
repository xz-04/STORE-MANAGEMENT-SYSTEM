<%-- 
    Document   : report.jsp
    Description: Report Dashboard (Menu Only)
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>System Reports Dashboard</title>
        <link rel="stylesheet" type="text/css" href="style.css">
        
        <style>
            .report-card-container {
                display: grid;
                grid-template-columns: repeat(3, 1fr);
                gap: 25px;
                margin-top: 20px;
                margin-bottom: 30px;
            }
            .report-card {
                background: var(--bg-panel);
                border: 2px solid var(--border-panel);
                border-radius: 12px;
                padding: 40px 20px;
                text-align: center;
                text-decoration: none;
                transition: all 0.3s ease;
                display: flex;
                flex-direction: column;
                cursor: pointer;
            }
            .report-card:hover {
                background: rgba(0, 153, 255, 0.1);
                border-color: var(--blue-bright);
                box-shadow: 0 0 20px rgba(0, 153, 255, 0.4);
                transform: translateY(-5px);
            }
            .card-icon {
                font-size: 45px;
                margin-bottom: 15px;
            }
            .card-title {
                color: var(--text-primary);
                font-size: 20px;
                font-weight: 700;
                font-family: 'Orbitron', sans-serif;
                margin-bottom: 10px;
            }
            .card-desc {
                color: #7a90c0;
                font-size: 14px;
                font-weight: 600;
            }
        </style>
    </head>
    <body>
        <div class="app-wrapper">
            
            <%@include file="sidebar.jsp" %>
            
            <div class="main-area">
                <h1 class="page-title">📊 SYSTEM REPORTS DASHBOARD</h1>
                
                <div class="content-area">
                    <p style="color: #7a90c0; font-size: 18px; margin-bottom: 20px;">
                        Please select a report module to view details:
                    </p>
                    
                    <div class="report-card-container">
                        
                        <a href="salesReport.jsp" class="report-card">
                            <div class="card-icon">📈</div>
                            <div class="card-title">SALES REPORT</div>
                            <div class="card-desc">Filter and view total revenue and sold item quantities.</div>
                        </a>

                        <a href="InventoryReportServlet" class="report-card">
                            <div class="card-icon">📦</div>
                            <div class="card-title">INVENTORY REPORT</div>
                            <div class="card-desc">Check current stock levels and movements.</div>
                        </a>

                        <a href="replenishmentReport.jsp" class="report-card">
                            <div class="card-icon">🚚</div>
                            <div class="card-title">REPLENISHMENT</div>
                            <div class="card-desc">Review purchase orders and supplier restocks.</div>
                        </a>
                        
                    </div>
                </div>
            </div>
        </div>
    </body>
</html>