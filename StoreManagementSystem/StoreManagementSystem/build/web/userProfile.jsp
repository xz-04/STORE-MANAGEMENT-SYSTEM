<%-- 
    Document   : userProfile
    Created on : May 13, 2026, 3:23:17 PM
    Author     : fuyan_iqg
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<link rel="stylesheet" type="text/css" href="style.css">
<!DOCTYPE html>
<html>
    <head>
        <title>My Profile</title>
    </head>
    <body>
        <div class="app-wrapper">
            <%@include file="sidebar.jsp" %>

            <div class="main-area">
                <h1 class="page-title">User Profile</h1>
                <div class="content-area">
                    <div class="panel">

                        <form action="UserController" method="POST">
                            <%-- Tell the servlet this is an update --%>
                            <input type="hidden" name="action" value="update"> 

                            <div class="field-grid">
                                <div class="field-group">
                                    <label class="field-label">User ID (Read Only)</label> 
                                    <input type="text" name="UserId" value="${user.id}" readonly> 
                                </div>

                                <div class="field-group"> 
                                    <label class="field-label">User Name</label> 
                                    <input type="text" name="Username" value="${user.username}" required> 
                                </div>

                                <div class="field-group"> 
                                    <label class="field-label">Email</label> 
                                    <input type="text" name="Email" value="${user.email}" required> 
                                </div>

                                <div class="field-group"> 
                                    <label class="field-label">Phone Number</label> 
                                    <input type="text" name="PhoneNumber" value="${user.phoneNumber}" required> 
                                </div>

                                <div class="field-group"> 
                                    <label class="field-label">Password</label> 
                                    <input type="text" name="Password" value="${user.password}" required> 
                                </div>
                            </div>

                            <%-- Roles field is hidden from editing --%>
                            <input type="hidden" name="Roles" value="${user.roles}"> 
                            <div style="margin-top: 20px;">
                                <input type="submit" value="Update My Profile" class="btn btn-primary"> 
                            </div>
                        </form>

                    </div>
                </div>
            </div>
        </div>
    </body>
</html>