<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.text.SimpleDateFormat"%>
<%@page import="model.Event"%>
<%@page import="model.User"%>
<%
    User currentUser = (User) session.getAttribute("currentUser");
    if (currentUser == null) {
        response.sendRedirect("index.jsp");
        return;
    }

    Event event = (Event) request.getAttribute("event");
    if (event == null) {
        response.sendRedirect("EventServlet?action=list");
        return;
    }

    SimpleDateFormat dateFmt = new SimpleDateFormat("dd MMMM yyyy");
    SimpleDateFormat timeFmt = new SimpleDateFormat("hh:mm a");
    boolean isUpcoming = "UPCOMING".equalsIgnoreCase(event.getStatus());
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>E-Hadir UiTM - Event Details</title>
    <link rel="stylesheet" href="style.css">
</head>
<body class="dashboard-page">

    <header class="dashboard-header">
        <h1>E-HADIR UiTM</h1>
        <p>Student Event &amp; Workshop Ticketing</p>
        <a href="EventServlet?action=list">Back to Events</a>
    </header>

    <main class="dashboard-container">
        <h2>Event Details</h2>

        <section class="event-section">
            <div class="event-card">
                <h3><%= event.getEventName() %></h3>

                <p><strong>Club:</strong> <%= event.getClubName() != null ? event.getClubName() : "-" %></p>
                <p><strong>Category:</strong> <%= event.getCategoryName() != null ? event.getCategoryName() : "-" %></p>
                <p><strong>Date:</strong> <%= event.getEventDate() != null ? dateFmt.format(event.getEventDate()) : "-" %></p>
                <p><strong>Time:</strong> <%= event.getEventDate() != null ? timeFmt.format(event.getEventDate()) : "-" %></p>
                <p><strong>Venue:</strong> <%= event.getVenue() %></p>
                <p><strong>Capacity:</strong> <%= event.getCapacity() %> Students (Available Tickets: <%= event.getAvailableTickets() %>)</p>
                <p><strong>Status:</strong> <%= event.getStatus() %></p>

                <h3 style="margin-top: 25px;">Event Description</h3>
                <p><%= event.getDescription() != null ? event.getDescription() : "-" %></p>

                <% if (isUpcoming) { %>
                    <a href="RegistrationServlet?action=form&amp;eventId=<%= event.getEventId() %>" class="event-link">
                        <%= event.getAvailableTickets() > 0 ? "Register Now" : "Join Waitlist" %>
                    </a>
                <% } else { %>
                    <p class="registration-closed">Registration Closed</p>
                <% } %>
            </div>
        </section>
    </main>

</body>
</html>