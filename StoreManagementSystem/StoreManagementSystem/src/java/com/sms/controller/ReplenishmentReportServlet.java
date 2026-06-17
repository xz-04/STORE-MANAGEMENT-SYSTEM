/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.sms.controller;

import com.sms.dao.ReplenishmentReportDAO;
import com.sms.dto.ReplenishmentReportDTO;
import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;

/**
 *
 * @author fuyan_iqg
 */
@WebServlet("/ReplenishmentReportServlet")
public class ReplenishmentReportServlet extends HttpServlet {
    
    private ReplenishmentReportDAO reportDAO = new ReplenishmentReportDAO();

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet ReplenishmentReportServlet</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet ReplenishmentReportServlet at " + request.getContextPath() + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        String startDateStr = request.getParameter("startDate");
        String endDateStr = request.getParameter("endDate");
        
        if (startDateStr != null && endDateStr != null) {
            LocalDate start = LocalDate.parse(startDateStr);
            LocalDate end = LocalDate.parse(endDateStr).plusDays(1); 

            Date sqlStartDate = Date.valueOf(start);
            Date sqlEndDate = Date.valueOf(end);

            List<ReplenishmentReportDTO> reportData = reportDAO.getReplenishmentReport(sqlStartDate, sqlEndDate);

            if ("download".equals(action)) {
                
                String pdfTitle = "Replenishment Report (" + startDateStr + " to " + endDateStr + ")";
                
                String[] pdfHeaders = {"Purchase ID", "Supplier Name", "Product Name", "Date", "Quantity", "Amount"};

                List<String[]> pdfDataRows = new ArrayList<>();

                java.math.BigDecimal totalPurchaseAmount = java.math.BigDecimal.ZERO;
                
                for (ReplenishmentReportDTO dto : reportData) {
                    pdfDataRows.add(new String[] {
                        dto.getPurchaseId(),
                        dto.getSupplierName(),
                        dto.getProductName(),
                        dto.getOrderDate(),
                        String.valueOf(dto.getQuantity()),
                        "RM " + dto.getAmount().toString()
                    });
                    
                    if (dto.getAmount() != null) {
                        totalPurchaseAmount = totalPurchaseAmount.add(dto.getAmount());
                    }
                }
                
                pdfDataRows.add(new String[] {
                    "", "", "", "", "TOTAL AMOUNT", "RM " + totalPurchaseAmount.toString()
                });

                com.sms.util.PDFExportUtil.generateGridReport(response, pdfTitle, pdfHeaders, pdfDataRows);
            } else {
                request.setAttribute("reportData", reportData);
                request.setAttribute("param", request.getParameterMap()); 
                request.getRequestDispatcher("replenishmentReport.jsp").forward(request, response);
            }
        } else {
            response.sendRedirect("report.jsp");
        }
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
