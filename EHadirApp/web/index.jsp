<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    String errorMessage = (String) request.getAttribute("errorMessage");
    String successMessage = (String) request.getAttribute("successMessage");
    String msg = request.getParameter("msg");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>E-Hadir UiTM - Login</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>

    <div class="login-box">
        <img src="images/logo-ehadir.png" alt="Logo E-Hadir UiTM" class="logo">

        <h1>Welcome to E-Hadir UiTM</h1>
        <p>Student Event &amp; Workshop Ticketing System</p>

        <h2>Login Page</h2>

        <% if (errorMessage != null) { %>
            <p class="registration-message error"><%= errorMessage %></p>
        <% } %>

        <% if (successMessage != null) { %>
            <p class="registration-message success"><%= successMessage %></p>
        <% } else if ("loggedOut".equals(msg)) { %>
            <p class="registration-message success">Anda telah berjaya log keluar.</p>
        <% } %>

        <form action="LoginServlet" method="post">
            <label for="email">Email Address:</label>
            <input type="email"
                   id="email"
                   name="email"
                   placeholder="Enter your email"
                   required>

            <label for="password">Password:</label>
            <input type="password"
                   id="password"
                   name="password"
                   placeholder="Enter your password"
                   required>

            <button type="submit">Login</button>
        </form>

        <p style="margin-top: 20px;">
            Don't have an account?
            <a href="register.jsp" style="color: #c99337; font-weight: bold; text-decoration: none;">
                Register Here
            </a>
        </p>
    </div>

</body>
</html>