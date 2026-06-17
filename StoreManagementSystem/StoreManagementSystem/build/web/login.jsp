<%-- Cleaned login.jsp --%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Login - SMS</title>
        <link rel="stylesheet" href="style.css">
    </head>
    <body style="display: flex; justify-content: center; align-items: center; height: 100vh; background: radial-gradient(ellipse at center, #001266 0%, #000a30 55%, #000510 100%);">

        <div class="panel" style="width: 420px; box-shadow: 0 0 30px rgba(0, 140, 255, 0.25); border-radius: 16px;">
            <h1 class="page-title" style="margin-bottom: 25px; letter-spacing: 2px;">SMS LOGIN</h1>

            <% if (request.getAttribute("error") != null) {%>
            <div class="error-box" style="font-weight: 600;"><%= request.getAttribute("error")%></div>
            <% }%>

            <form action="LoginController" method="POST">
                <div class="field-group">
                    <label class="field-label" style="color: var(--blue-bright); font-size: 15px; letter-spacing: 1px;">User ID</label>
                    <input type="text" name="UserId" class="login-input" required placeholder="Enter your ID" autocomplete="off">
                </div>

                <div class="field-group" style="margin-bottom: 25px;">
                    <label class="field-label" style="color: var(--blue-bright); font-size: 15px; letter-spacing: 1px;">Password</label>
                    <input type="password" name="Password" class="login-input" required placeholder="Enter password">
                </div>

                <input type="submit" value="Login" class="btn btn-primary login-btn" style="width: 100%;">
            </form>
        </div>
    </body>
</html>