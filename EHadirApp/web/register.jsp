<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    String errorMessage = (String) request.getAttribute("errorMessage");
    String fullName = (String) request.getAttribute("fullName");
    String studentId = (String) request.getAttribute("studentId");
    String email = (String) request.getAttribute("email");

    if (fullName == null) fullName = "";
    if (studentId == null) studentId = "";
    if (email == null) email = "";
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>E-Hadir UiTM - Student Registration</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>

    <div class="login-box register-box">
        <img src="images/logo-ehadir.png" alt="Logo E-Hadir UiTM" class="logo">

        <h2>Student Registration</h2>

        <% if (errorMessage != null) { %>
            <p class="registration-message error"><%= errorMessage %></p>
        <% } %>

        <form action="RegisterServlet" method="post">
            <label for="fullName">Full Name:</label>
            <input type="text"
                   id="fullName"
                   name="fullName"
                   value="<%= fullName %>"
                   placeholder="Enter your full name"
                   required>

            <label for="studentId">Student ID:</label>
            <input type="text"
                   id="studentId"
                   name="studentId"
                   value="<%= studentId %>"
                   placeholder="e.g. 20260001"
                   required>

            <label for="email">Email Address:</label>
            <input type="email"
                   id="email"
                   name="email"
                   value="<%= email %>"
                   placeholder="Enter your email"
                   required>

            <label for="password">Password:</label>
            <input type="password"
                   id="password"
                   name="password"
                   placeholder="Minimum 8 characters"
                   minlength="8"
                   required>

            <label for="confirmPassword">Confirm Password:</label>
            <input type="password"
                   id="confirmPassword"
                   name="confirmPassword"
                   placeholder="Confirm your password"
                   minlength="8"
                   required>

            <button type="submit">Create Account</button>
        </form>

        <p style="margin-top: 20px;">
            Already have an account?
            <a href="index.jsp">Login Here</a>
        </p>
    </div>

</body>
</html>