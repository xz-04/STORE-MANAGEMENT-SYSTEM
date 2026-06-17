/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.sms.controller;

import com.sms.dao.InventoryReportDAO;
import com.sms.dto.InventoryReportDTO;
import com.sms.dto.LocationDTO;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.sms.util.PDFExportUtil;
import java.util.ArrayList;
import java.io.PrintWriter;

/**
 *
 * @author fuyan_iqg
 */
@WebServlet("/InventoryReportServlet")
public class InventoryReportServlet extends HttpServlet {
    
    private InventoryReportDAO reportDAO = new InventoryReportDAO();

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
            out.println("<title>Servlet InventoryReportServlet</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet InventoryReportServlet at " + request.getContextPath() + "</h1>");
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
        String locationId = request.getParameter("locationId");
        
        if (locationId == null) {
            locationId = "ALL";
        }
        
        List<LocationDTO> locationList = reportDAO.getAllLocations();
        List<InventoryReportDTO> reportData = reportDAO.getCurrentStockStatus(locationId);
        
        
        if("download".equals(action)){
            
            String title = "Current Stock Status Report (" + (locationId.equals("ALL") ? "All Locations" : locationId) + ")";
            
            String[] headers = {"Location", "Product ID", "Product Name", "Current Stock", "Min Stock", "Status"};
            
            
            List<String[]> pdfDataRows = new ArrayList<>();
            for (InventoryReportDTO dto : reportData) {
                pdfDataRows.add(new String[] {
                    dto.getLocationName(),
                    dto.getProductId(),
                    dto.getProductName(),
                    String.valueOf(dto.getCurrentStock()),
                    String.valueOf(dto.getMinimumStock()),
                    dto.getStockStatus()
                });
            }
            
            
            com.sms.util.PDFExportUtil.generateGridReport(response, title, headers, pdfDataRows);
        } else {
            
            request.setAttribute("locationList", locationList);
            request.setAttribute("selectedLocation", locationId);
            request.setAttribute("reportData", reportData);
            request.getRequestDispatcher("inventoryReport.jsp").forward(request, response);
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
