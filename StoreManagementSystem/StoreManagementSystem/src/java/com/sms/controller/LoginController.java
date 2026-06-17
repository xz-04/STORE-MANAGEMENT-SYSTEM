package com.sms.controller;

import com.sms.dao.UserDAO;
import com.sms.model.User;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * @author fuyan_iqg
 */
@WebServlet("/LoginController")
public class LoginController extends HttpServlet {

    private UserDAO userDAO;

    @Override
    public void init() {
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Bounce manual GET requests securely back to the login entrance interface
        response.sendRedirect("login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get parameters matching the form component name attributes inside login.jsp
        String userId = request.getParameter("UserId");
        String pass = request.getParameter("Password");

        try {
            // Validate credentials against database rows securely
            User user = userDAO.validateUser(userId, pass);

            if (user != null) {
                // Success: initialize state session mapping data
                HttpSession session = request.getSession();
                session.setAttribute("currentUser", user);

                // Redirects directly to the user controller routing matrix
                response.sendRedirect("UserController?action=view");
            } else {
                // Failure: invalid credentials entered
                request.setAttribute("error", "Invalid User ID or Password");
                request.getRequestDispatcher("login.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // Database runtime connection error backup fallback alert mapping route
            request.setAttribute("error", "Database connection system exception error. Please try again.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }

    @Override
    public String getServletInfo() {
        return "Login Controller Handles Authentication Mapping Contexts";
    }
}
