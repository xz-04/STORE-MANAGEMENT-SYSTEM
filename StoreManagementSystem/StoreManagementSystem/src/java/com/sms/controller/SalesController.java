package com.sms.controller;

import com.sms.dao.SalesDAO;
import com.sms.model.Sales;
import com.sms.model.SalesDetail;
import com.sms.model.User;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/SalesController")
public class SalesController extends HttpServlet {

    private SalesDAO salesDAO = new SalesDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("confirm".equals(action)) {
            HttpSession session = request.getSession();

            List<Map<String, Object>> cart = castCartSessionAttribute(session.getAttribute("cart"));

            // Automatically capture the User context profile directly from the session
            User currentUser = (User) session.getAttribute("currentUser");
            String userId = (currentUser != null) ? currentUser.getId() : "A001"; // Fallback default if null

            if (cart != null && !cart.isEmpty()) {
                // 1. Calculate overall price summation
                BigDecimal total = BigDecimal.ZERO;
                for (Map<String, Object> item : cart) {
                    BigDecimal price = (BigDecimal) item.get("price");
                    int qty = (int) item.get("quantity");
                    total = total.add(price.multiply(BigDecimal.valueOf(qty)));
                }

                // 2. Uses your exact model constructor signature Sales(String, BigDecimal)
                Sales sale = new Sales(userId, total);
                sale.setSalesDate(new Timestamp(System.currentTimeMillis()));

                // 3. Bind properties from map records to item classes
                for (Map<String, Object> item : cart) {
                    SalesDetail detail = new SalesDetail();
                    detail.setProductId((String) item.get("product_id"));
                    detail.setQuantity((int) item.get("quantity"));
                    detail.setLocationId((String) item.get("location_id"));

                    BigDecimal price = (BigDecimal) item.get("price");
                    detail.setSubtotal(price.multiply(BigDecimal.valueOf(detail.getQuantity())));

                    sale.addDetail(detail);
                }

                // 4. Submit to Database
                try {
                    // FIXED: Evaluates the crisp boolean true/false flag coming back from the DAO layer
                    boolean isSuccess = salesDAO.insertSale(sale);

                    if (isSuccess) {
                        session.removeAttribute("cart"); // Reset Cart context cleanly
                        response.sendRedirect("Sales.jsp?success=true");
                    } else {
                        response.sendRedirect("Sales.jsp?step=3&error=Transaction+could+not+be+saved.");
                    }
                } catch (java.sql.SQLException e) {
                    e.printStackTrace();
                    // Encodes the real database exception message to show directly in the application interface
                    String descriptiveError = java.net.URLEncoder.encode(e.getMessage(), "UTF-8");
                    response.sendRedirect("Sales.jsp?step=3&error=" + descriptiveError);
                }

            } else {
                response.sendRedirect("Sales.jsp?error=empty_cart");
            }
        }
    }

    private List<Map<String, Object>> castCartSessionAttribute(Object obj) {
        if (!(obj instanceof List<?>)) {
            return null;
        }
        List<?> rawList = (List<?>) obj;
        List<Map<String, Object>> validatedCart = new ArrayList<>();
        for (Object item : rawList) {
            if (item instanceof Map<?, ?>) {
                @SuppressWarnings("unchecked")
                Map<String, Object> verifiedMap = (Map<String, Object>) item;
                validatedCart.add(verifiedMap);
            }
        }
        return validatedCart;
    }
}
