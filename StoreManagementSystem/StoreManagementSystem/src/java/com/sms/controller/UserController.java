package com.sms.controller;

import DBConnection.DBConnection;
import com.sms.dao.UserDAO;
import com.sms.model.User;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/UserController")
public class UserController extends HttpServlet {

    private UserDAO userDAO;

    @Override
    public void init() {
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) {
            action = "view";
        }

        switch (action) {
            case "delete":
                deleteUser(request, response);
                break;
            case "edit":
                showEditForm(request, response);
                break;
            case "register":
                response.sendRedirect("manageUser.jsp");
                break;
            case "view":
            default:
                viewUser(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) {
            action = "insert";
        }

        // Extract raw inputs directly from your manageUser.jsp form elements
        String username = request.getParameter("Username");
        String email = request.getParameter("Email");
        String phoneNumber = request.getParameter("PhoneNumber");
        String roles = request.getParameter("Roles");
        String password = request.getParameter("Password");

        String userId = "";

        if ("update".equals(action)) {
            userId = request.getParameter("UserId");
            // Matches your model signature: User(UserId, Username, Email, phoneNumber, roles, password)
            User user = new User(userId, username, email, phoneNumber, roles, password);
            try {
                userDAO.updateUser(user);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            // AUTOMATED SYSTEM SERIAL SUFFIX ID CONSTRUCTOR
            String prefix = "";
            if ("Supervisor".equalsIgnoreCase(roles)) {
                prefix = "S";
            } else if ("Cashier".equalsIgnoreCase(roles)) {
                prefix = "C";
            } else if ("Store Keeper".equalsIgnoreCase(roles)) {
                prefix = "SK";
            } else {
                prefix = "U";
            }

            String findMaxIdSql = "SELECT user_id FROM Users WHERE user_id LIKE ? ORDER BY user_id DESC LIMIT 1";

            try (Connection conn = DBConnection.getConnection(); PreparedStatement psMax = conn.prepareStatement(findMaxIdSql)) {

                psMax.setString(1, prefix + "%");
                try (ResultSet rsMax = psMax.executeQuery()) {
                    if (rsMax.next()) {
                        String lastId = rsMax.getString("user_id");
                        String numericPart = lastId.replaceAll("[^0-9]", ""); // Strips text to find integers
                        int nextNum = Integer.parseInt(numericPart) + 1;
                        userId = prefix + String.format("%03d", nextNum);
                    } else {
                        userId = prefix + "001"; // Default start configuration seed
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
                userId = prefix + System.currentTimeMillis();
            }

            User user = new User(userId, username, email, phoneNumber, roles, password);
            try {
                userDAO.insertUser(user);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        response.sendRedirect("UserController?action=view");
    }

    private void viewUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String role = currentUser.getRoles();

        try {
            if ("Owner".equalsIgnoreCase(role)) {
                List<User> listUser = userDAO.selectAllUsers();
                request.setAttribute("listUser", listUser);
                request.getRequestDispatcher("userList.jsp").forward(request, response);
            } else {
                // FIXED: Uses currentUser.getId() to match your explicit User model bean property
                User userProfile = userDAO.selectUser(currentUser.getId());
                request.setAttribute("user", userProfile);
                request.getRequestDispatcher("userProfile.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String userId = request.getParameter("userId");

        if (userId != null) {
            try {
                User existingUser = userDAO.selectUser(userId);
                request.setAttribute("user", existingUser);
                request.getRequestDispatcher("manageUser.jsp").forward(request, response);
            } catch (SQLException e) {
                throw new ServletException(e);
            }
        } else {
            response.sendRedirect("manageUser.jsp");
        }
    }

    private void deleteUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String userId = request.getParameter("userId");
        if (userId != null) {
            try {
                userDAO.deleteUser(userId);
            } catch (SQLException e) {
                throw new ServletException(e);
            }
        }
        response.sendRedirect("UserController?action=view");
    }
}
