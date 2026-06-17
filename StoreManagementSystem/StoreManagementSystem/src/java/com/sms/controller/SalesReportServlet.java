/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.sms.controller;

import com.sms.dao.SalesReportDAO;
import com.sms.dto.SalesReportDTO;
import com.sms.util.PDFExportUtil;
import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;


/**
 *
 * @author fuyan_iqg
 */
@WebServlet("/SalesReportServlet")
public class SalesReportServlet extends HttpServlet {

    private SalesReportDAO reportDAO = new SalesReportDAO();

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
            out.println("<title>Servlet ReportServlet</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet ReportServlet at " + request.getContextPath() + "</h1>");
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

            // call DAO
            List<SalesReportDTO> reportData = reportDAO.
                    getDetailedSalesReport(sqlStartDate, sqlEndDate);

            if ("download".equals(action)) {
                
                String pdfTitle = "Sales Detailed Report (" + startDateStr + "to " + endDateStr + ")";
                String[] pdfHeaders = {"Trans ID", "Date", "Product ID", "Product Name", "Quantity", "Unit Price", "Subtotal"};
                
                List<String[]> pdfDataRows = new ArrayList<>();
                BigDecimal grandTotal = BigDecimal.ZERO;
                for (SalesReportDTO dto : reportData) {
                    pdfDataRows.add(new String[] {
                        "#" + dto.getTransactionId(),
                        dto.getSalesDate(),
                        dto.getProductId(),
                        dto.getProductName(),
                        String.valueOf(dto.getQuantity()),
                        "RM " + dto.getUnitPrice().toString(),
                        "RM " + dto.getSubtotal().toString()
                    });
                    grandTotal = grandTotal.add(dto.getSubtotal());
                }
                
                pdfDataRows.add(new String[] {
                    "", "", "", "", "", "GRAND TOTAL", "RM " + grandTotal.toString()
                });
                
                PDFExportUtil.generateGridReport(response, pdfTitle, pdfHeaders, pdfDataRows);

            } else {
                request.setAttribute("reportData", reportData);
                request.getRequestDispatcher("salesReport.jsp").
                        forward(request, response);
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
