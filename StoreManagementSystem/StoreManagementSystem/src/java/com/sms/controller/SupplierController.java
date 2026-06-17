package com.sms.controller;

import com.sms.dao.SupplierDAO;
import com.sms.model.Supplier;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/SupplierController")
public class SupplierController extends HttpServlet {

    private SupplierDAO supplierDAO = new SupplierDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null || action.isEmpty()) {
            action = "view"; // Default action if none specified
        }

        try {
            switch (action) {
                case "view":
                    listSuppliers(request, response);
                    break;

                case "delete":
                    deleteSupplier(request, response);
                    break;

                case "editForm":
                    showEditForm(request, response);
                    break;

                case "addForm":
                default:
                    // FIXED: Generate the next ID format string dynamically and bind to the form context
                    String nextId = supplierDAO.generateNextSupplierId();
                    request.setAttribute("nextSupplierId", nextId);
                    request.getRequestDispatcher("Supplier.jsp").forward(request, response);
                    break;
            }
        } catch (SQLException ex) {
            throw new ServletException(ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        try {
            if ("add".equals(action)) {
                insertSupplier(request, response);
            } else if ("update".equals(action)) {
                updateSupplier(request, response);
            } else {
                response.sendRedirect("SupplierController?action=view");
            }
        } catch (SQLException ex) {
            throw new ServletException(ex);
        }
    }

    // ══════════════════════════════════════════
    // GET ACTIONS HANDLERS
    // ══════════════════════════════════════════
    private void listSuppliers(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        String stateFilter = request.getParameter("stateFilter");
        List<Supplier> suppliers;

        // Check if a state is actively filtered
        if (stateFilter != null && !stateFilter.trim().isEmpty()) {
            suppliers = supplierDAO.selectSuppliersByState(stateFilter.trim());
            request.setAttribute("currentState", stateFilter); // Remembers selection on reload
        } else {
            suppliers = supplierDAO.selectAllSuppliers();
        }

        request.setAttribute("supplierList", suppliers);
        request.getRequestDispatcher("Supplier.jsp?view=true").forward(request, response);
    }

    private void deleteSupplier(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        String id = request.getParameter("id");
        supplierDAO.deleteSupplier(id);
        response.sendRedirect("SupplierController?action=view");
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        // FIX/CHECK: This must be "id", NOT "supplier_id"!
        String id = request.getParameter("id");

        Supplier s = supplierDAO.selectSupplier(id);

        request.setAttribute("supplier", s);
        request.getRequestDispatcher("Supplier.jsp?edit=true").forward(request, response);
    }

    // ══════════════════════════════════════════
    // POST ACTIONS HANDLERS
    // ══════════════════════════════════════════
    private void insertSupplier(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        // FIXED: Dynamically calculate fresh sequential ID block right at point of entry
        String freshId = supplierDAO.generateNextSupplierId();

        String name = request.getParameter("supplier_name");
        String phone = request.getParameter("supplier_phNumber");
        String email = request.getParameter("supplier_email");
        String address = request.getParameter("supplier_address");

        // Construct business entity with the calculated ID pattern
        Supplier newSupplier = new Supplier(freshId, name, phone, email, address);
        try {
            supplierDAO.insertSupplier(newSupplier);
            response.sendRedirect("SupplierController?action=view");
        } catch (SQLException ex) {
            request.setAttribute("errorMessage", "Database Error: " + ex.getMessage());
            request.getRequestDispatcher("Supplier.jsp").forward(request, response);
        }
    }

    private void updateSupplier(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Supplier s = new Supplier(
                request.getParameter("supplier_id"), // Keeps old ID for matching primary key targets
                request.getParameter("supplier_name"),
                request.getParameter("supplier_phNumber"),
                request.getParameter("supplier_email"),
                request.getParameter("supplier_address")
        );

        supplierDAO.updateSupplier(s);
        response.sendRedirect("SupplierController?action=view");
    }
}
