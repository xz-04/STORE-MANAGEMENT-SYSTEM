package com.sms.controller;

import com.sms.dao.ProductDAO;
import com.sms.model.Product;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/ProductController")
public class ProductController extends HttpServlet {

    private ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        try {
            switch (action) {
                case "list":
                    listProducts(request, response);
                    break;
                case "viewDetails":
                    showDetails(request, response);
                    break;
                case "showReplenish":
                    showReplenishForm(request, response);
                    break;
                case "edit":
                    prepareSupplierList(request);
                    showEditForm(request, response);
                    break;
                case "delete":
                    deleteProduct(request, response);
                    break;
                case "add":
                default:
                    prepareSupplierList(request);
                    // FIXED: Generate next auto-increment ID and pass it as an attribute to the page
                    String nextId = productDAO.generateNextProductId();
                    request.setAttribute("nextProductId", nextId);
                    request.getRequestDispatcher("Product.jsp").forward(request, response);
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
            if ("update".equals(action)) {
                updateProduct(request, response);
            } else if ("replenish".equals(action)) {
                handleReplenish(request, response);
            } else {
                insertProduct(request, response);
            }
        } catch (SQLException ex) {
            throw new ServletException(ex);
        }
    }

    private void listProducts(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        String searchQuery = request.getParameter("searchQuery");
        List<Product> products;

        // Check if the user is searching for something
        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            products = productDAO.searchProducts(searchQuery.trim());
            // Keep the search term in the box after the page reloads
            request.setAttribute("currentSearch", searchQuery);
        } else {
            products = productDAO.selectAllProducts();
        }

        // Pass the filtered or full list to the JSP
        request.setAttribute("productList", products);
        request.getRequestDispatcher("Product.jsp?view=true").forward(request, response);
    }

    private void showDetails(HttpServletRequest request, HttpServletResponse response) throws SQLException, ServletException, IOException {
        request.setAttribute("product", productDAO.selectProduct(request.getParameter("product_id")));
        request.getRequestDispatcher("Product.jsp?step=2").forward(request, response);
    }

    private void showReplenishForm(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("product_id", request.getParameter("product_id"));
        request.getRequestDispatcher("Product.jsp?step=3").forward(request, response);
    }

    private void handleReplenish(HttpServletRequest request, HttpServletResponse response) throws SQLException, IOException {
        String id = request.getParameter("product_id");
        productDAO.updateStockQuantity(id, Integer.parseInt(request.getParameter("updatedQty")));
        response.sendRedirect("ProductController?action=viewDetails&product_id=" + id);
    }

    private void insertProduct(HttpServletRequest request, HttpServletResponse response) throws SQLException, ServletException, IOException {
        Product p = mapProduct(request);

        // FIXED: Double-check ID generation right at the point of insertion 
        // to prevent collisions if multiple tabs are open.
        String freshId = productDAO.generateNextProductId();
        p.setProduct_id(freshId);

        productDAO.insertProduct(p);
        response.sendRedirect("ProductController?action=list");
    }

    private void updateProduct(HttpServletRequest request, HttpServletResponse response) throws SQLException, IOException {
        productDAO.updateProduct(mapProduct(request));
        response.sendRedirect("ProductController?action=list");
    }

    private void deleteProduct(HttpServletRequest request, HttpServletResponse response) throws SQLException, IOException {
        productDAO.deleteProduct(request.getParameter("id"));
        response.sendRedirect("ProductController?action=list");
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        prepareSupplierList(request);
        request.setAttribute("product", productDAO.selectProduct(request.getParameter("id")));
        request.getRequestDispatcher("Product.jsp?edit=true").forward(request, response);
    }

    private Product mapProduct(HttpServletRequest request) {
        String priceStr = request.getParameter("standard_price");
        String minStr = request.getParameter("min_stock");

        double price = (priceStr != null && !priceStr.isEmpty()) ? Double.parseDouble(priceStr) : 0.0;
        int min = (minStr != null && !minStr.isEmpty()) ? Integer.parseInt(minStr) : 0;

        int currentStock = 0;
        String existingStock = request.getParameter("stock_quantity");
        if (existingStock != null && !existingStock.isEmpty()) {
            currentStock = Integer.parseInt(existingStock);
        }

        // FIXED: Handle dynamic dropdown inputs for Category
        String category = request.getParameter("category");
        if ("NEW".equals(category)) {
            category = request.getParameter("custom_category");
        }

        // FIXED: Handle dynamic dropdown inputs for Brand
        String brand = request.getParameter("brand");
        if ("NEW".equals(brand)) {
            brand = request.getParameter("custom_brand");
        }

        return new Product(
                request.getParameter("product_id"),
                request.getParameter("product_name"),
                request.getParameter("product_desc"),
                category,
                brand,
                price,
                request.getParameter("supplier_id"),
                request.getParameter("price_start_date"),
                request.getParameter("price_end_date"),
                min // Maps directly into this.min_stock
        );
    }

    private void prepareSupplierList(HttpServletRequest request) throws SQLException {
        List<String> sIds = productDAO.getAllSupplierIds();
        request.setAttribute("supplierList", sIds);
    }
}
