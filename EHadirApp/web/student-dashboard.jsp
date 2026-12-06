<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.text.SimpleDateFormat"%>
<%@page import="model.Registration"%>
<%@page import="model.User"%>
<%
    User currentUser = (User) session.getAttribute("currentUser");
    if (currentUser == null) {
        response.sendRedirect("index.jsp");
        return;
    }

    if (request.getAttribute("myRegistrations") == null) {
        response.sendRedirect("DashboardServlet");
        return;
    }

    Integer totalEvents = (Integer) request.getAttribute("totalEvents");
    Integer myRegistrationCount = (Integer) request.getAttribute("myRegistrationCount");
    Integer myTicketCount = (Integer) request.getAttribute("myTicketCount");
    List<Registration> myRegistrations = (List<Registration>) request.getAttribute("myRegistrations");

    if (totalEvents == null) totalEvents = 0;
    if (myRegistrationCount == null) myRegistrationCount = 0;
    if (myTicketCount == null) myTicketCount = 0;

    SimpleDateFormat dateFmt = new SimpleDateFormat("dd MMM yyyy, hh:mm a");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>E-Hadir UiTM - Student Dashboard</title>
    <link rel="stylesheet" href="style.css">
</head>
<body class="dashboard-page">

    <header class="dashboard-header">
        <h1>E-HADIR UiTM</h1>
        <p>Student Event &amp; Workshop Ticketing</p>
        <a href="LogoutServlet">Logout</a>
    </header>

    <main class="dashboard-container">
        <h2>Welcome, <%= currentUser.getFullName() %>!</h2>
        <p>Student ID: <%= currentUser.getStudentId() != null ? currentUser.getStudentId() : "-" %></p>

        <nav class="dashboard-nav">
            <a href="EventServlet?action=list">Browse Events</a>
            <a href="RegistrationServlet?action=myTickets">My Digital Ticket</a>
        </nav>

        <section class="dashboard-stats">
            <div class="stat-card">
                <h3>Total Events</h3>
                <p class="stat-number"><%= totalEvents %></p>
            </div>

            <div class="stat-card">
                <h3>My Registrations</h3>
                <p class="stat-number"><%= myRegistrationCount %></p>
            </div>

            <div class="stat-card">
                <h3>My Confirmed Tickets</h3>
                <p class="stat-number"><%= myTicketCount %></p>
            </div>
        </section>

        <section class="event-section">
            <h2>My Registered Events</h2>

            <% if (myRegistrations == null || myRegistrations.isEmpty()) { %>
                <div class="event-card">
                    <p>Anda belum mendaftar mana-mana acara lagi. Klik <strong>Browse Events</strong> untuk bermula.</p>
                </div>
            <% } else { %>
                <% for (Registration reg : myRegistrations) { %>
                    <div class="event-card">
                        <h3><%= reg.getEventName() %></h3>
                        <p><strong>Ticket Code:</strong> <%= reg.getTicketCode() %></p>
                        <p><strong>Registered On:</strong>
                            <%= reg.getRegistrationDate() != null ? dateFmt.format(reg.getRegistrationDate()) : "-" %>
                        </p>
                        <p><strong>Status:</strong>
                            <% if ("CONFIRMED".equalsIgnoreCase(reg.getStatus())) { %>
                                <span class="event-status status-upcoming">CONFIRMED</span>
                            <% } else if ("WAITLISTED".equalsIgnoreCase(reg.getStatus())) { %>
                                <span class="event-status status-completed">WAITLISTED (Queue #<%= reg.getWaitlistOrder() %>)</span>
                            <% } else { %>
                                <span class="event-status status-completed">CANCELLED</span>
                            <% } %>
                        </p>
                        <a href="RegistrationServlet?action=myTickets" class="event-link">View Ticket</a>
                    </div>
                <% } %>
            <% } %>
        </section>
    </main>

</body>
</html>