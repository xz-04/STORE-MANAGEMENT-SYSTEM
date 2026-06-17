<%-- 
    Document   : userList
    Created on : May 13, 2026, 3:15:30 PM
    Author     : fuyan_iqg
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.sms.model.User"%> <!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>User Management - SMS</title>
        <link rel="stylesheet" href="style.css">
    </head>
    <body>
        <div class="app-wrapper">
            <%-- FIXED: Include the correct sidebar file --%>
            <%@include file="sidebar.jsp" %>

            <div class="main-area">
                <h1 class="page-title">User Management Center</h1>

                <div class="content-area">
                    <div class="panel">

                        <%-- Table for displaying user data --%>
                        <table class="modern-table">
                            <thead>
                                <tr>
                                    <th>User ID</th>
                                    <th>Username</th>
                                    <th>Email</th>
                                    <th>Phone Number</th>
                                    <th>Role</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <%
                                    List<User> listUser = (List<User>) request.getAttribute("listUser");
                                    if (listUser != null) {
                                        for (User user : listUser) {
                                %>
                                <tr>
                                    <td><%= user.getId()%></td>
                                    <td><%= user.getUsername()%></td>
                                    <td><%= user.getEmail()%></td>
                                    <td><%= user.getPhoneNumber()%></td>
                                    <td>
                                        <span class="location-tag"><%= user.getRoles()%></span>
                                    </td>
                                    <td style="display: flex; gap: 8px;">                                    
                                        <%-- Edit Button --%>
                                        <a href="UserController?action=edit&userId=<%= user.getId()%>" 
                                           class="btn-action btn-edit" 
                                           style="padding: 4px 8px; background-color: #2e7d32; color: white; text-decoration: none; border-radius: 4px;">Edit</a>

                                        <%-- FIXED: Delete Link routed via UserController --%>
                                        <a href="UserController?action=delete&userId=<%= user.getId()%>" 
                                           class="btn-action btn-delete"
                                           style="padding: 4px 8px; background-color: #c62828; color: white; text-decoration: none; border-radius: 4px;"
                                           onclick="return confirm('Are you sure you want to delete this user?')">Delete</a>
                                    </td>
                                </tr>
                                <%
                                        }
                                    }
                                %>
                            </tbody>
                        </table>

                        <%-- Footer Action --%>
                        <div style="margin-top: 20px;">
                            <a href="UserController?action=register" class="btn btn-primary">Add New Staff</a>
                        </div>

                    </div>
                </div>
            </div>
        </div>
    </body>
</html>