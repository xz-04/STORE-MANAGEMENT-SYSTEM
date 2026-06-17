package com.sms.controller;

import com.sms.dao.InventoryDAO;
import com.sms.dao.ProductDAO;
import com.sms.model.Product;
import com.sms.model.User;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/InventoryController")
public class InventoryController extends HttpServlet {

    private ProductDAO productDAO = new ProductDAO();
    private InventoryDAO inventoryDAO = new InventoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null || action.isEmpty()) {
            action = "chooseLocation";
        }

        try {
            switch (action) {
                case "chooseLocation":
                    List<String[]> freshLocations = inventoryDAO.getAllLocations();
                    request.setAttribute("locationList", freshLocations);
                    request.getRequestDispatcher("Inventory.jsp?step=0").forward(request, response);
                    break;

                case "list":
                    listAllProducts(request, response);
                    break;

                case "viewDetails":
                    showProductDetails(request, response);
                    break;

                case "showReplenish":
                    request.setAttribute("product_id", request.getParameter("product_id"));
                    request.setAttribute("location_id", request.getParameter("location_id"));
                    request.getRequestDispatcher("Inventory.jsp?step=3").forward(request, response);
                    break;
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void listAllProducts(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        String locId = request.getParameter("location_id");
        String locName = inventoryDAO.getLocationNameById(locId);
        String query = request.getParameter("searchQuery");

        List<Product> products;

        // Check if the user typed a search token into the filter search input box
        if (query != null && !query.trim().isEmpty()) {
            // FIXED: Passes locId to maintain showcase/storeroom stock quantities during search queries
            products = productDAO.searchProductsByLocation(query, locId);
        } else {
            // FIXED: Passes locId to fetch the baseline structural quantities when loading the page fresh
            products = productDAO.selectAllProductsByLocation(locId);
        }

        // Set transactional request attributes to render inside your JSP templates safely
        request.setAttribute("currentLocation", locId);
        request.setAttribute("currentLocationName", locName);
        request.setAttribute("inventoryList", products);

        // Dispatch the payload bundle directly over to step=1 on your UI dashboard layout view
        request.getRequestDispatcher("Inventory.jsp?step=1").forward(request, response);
    }

    private void showProductDetails(HttpServletRequest request, HttpServletResponse response) throws SQLException, ServletException, IOException {
        String pid = request.getParameter("product_id");
        String locId = request.getParameter("location_id");

        request.setAttribute("product", productDAO.selectProduct(pid));
        request.setAttribute("inventory", inventoryDAO.getInventoryByProductAndLocation(pid, locId));
        request.setAttribute("currentLocation", locId);
        request.setAttribute("currentLocationName", inventoryDAO.getLocationNameById(locId));
        request.getRequestDispatcher("Inventory.jsp?step=2").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("addLocation".equals(action)) {
            try {
                inventoryDAO.insertLocation(request.getParameter("new_location_id"), request.getParameter("new_location_name"));
                response.sendRedirect("InventoryController?action=chooseLocation");
            } catch (SQLException e) {
                e.printStackTrace();
                throw new ServletException(e);
            }
        } else if ("replenish".equals(action)) {
            String pid = request.getParameter("product_id");
            String locId = request.getParameter("location_id");
            String qtyStr = request.getParameter("updatedQty");
            int qty = (qtyStr != null && !qtyStr.isEmpty()) ? Integer.parseInt(qtyStr) : 0;

            // FIXED: Automatically extract the live logged-in user from the session attributes
            HttpSession session = request.getSession();
            User currentUser = (User) session.getAttribute("currentUser");

            // Fallback default value 'A001' applied only if session context drops out
            String user = (currentUser != null) ? currentUser.getId() : "A001";

            try {
                // Execute the database updates using the retrieved user ID string token
                boolean isSuccess = inventoryDAO.replenishStock(pid, qty, locId, user);

                if (isSuccess) {
                    response.sendRedirect("InventoryController?action=chooseLocation");
                } else {
                    request.setAttribute("errorMessage", "Stock adjustment failed. Ensure your Storeroom has sufficient quantity available.");
                    request.setAttribute("product_id", pid);
                    request.setAttribute("location_id", locId);
                    request.getRequestDispatcher("Inventory.jsp?step=3").forward(request, response);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                request.setAttribute("errorMessage", "Transaction Refused: " + e.getMessage());
                request.setAttribute("product_id", pid);
                request.setAttribute("location_id", locId);
                request.getRequestDispatcher("Inventory.jsp?step=3").forward(request, response);
            } catch (Exception e) {
                e.printStackTrace();
                request.setAttribute("errorMessage", "System Process Error: " + e.getMessage());
                request.setAttribute("product_id", pid);
                request.setAttribute("location_id", locId);
                request.getRequestDispatcher("Inventory.jsp?step=3").forward(request, response);
            }
        }
    }
}
