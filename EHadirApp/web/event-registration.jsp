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

    String errorMessage = (String) request.getAttribute("errorMessage");
    SimpleDateFormat dateFmt = new SimpleDateFormat("dd MMMM yyyy");
    SimpleDateFormat timeFmt = new SimpleDateFormat("hh:mm a");
    boolean isFull = event.getAvailableTickets() <= 0;
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>E-Hadir UiTM - Event Registration</title>
    <link rel="stylesheet" href="style.css">
</head>
<body class="dashboard-page">

    <header class="dashboard-header">
        <h1>E-HADIR UiTM</h1>
        <p>Student Event &amp; Workshop Ticketing</p>
        <a href="EventServlet?action=list">Back to Events</a>
    </header>

    <main class="dashboard-container">
        <h2>Event Registration</h2>
        <p>Review the event information before confirming your registration.</p>

        <section class="event-section">
            <div class="event-card">
                <h3><%= event.getEventName() %></h3>

                <p><strong>Club:</strong> <%= event.getClubName() != null ? event.getClubName() : "-" %></p>
                <p><strong>Category:</strong> <%= event.getCategoryName() != null ? event.getCategoryName() : "-" %></p>
                <p><strong>Date:</strong> <%= event.getEventDate() != null ? dateFmt.format(event.getEventDate()) : "-" %></p>
                <p><strong>Time:</strong> <%= event.getEventDate() != null ? timeFmt.format(event.getEventDate()) : "-" %></p>
                <p><strong>Venue:</strong> <%= event.getVenue() %></p>
                <p><strong>Capacity:</strong> <%= event.getCapacity() %> Students</p>
                <p><strong>Available Tickets:</strong> <%= event.getAvailableTickets() %></p>
                <p><strong>Status:</strong> <%= event.getStatus() %></p>

                <% if (isFull) { %>
                    <p class="registration-message error">
                        Tiket telah penuh (0 baki). Pendaftaran anda akan dimasukkan ke dalam senarai menunggu (WAITLIST) dan dinaik taraf secara automatik jika ada pembatalan.
                    </p>
                <% } %>

                <hr>

                <h3>Student Information</h3>
                <p><strong>Name:</strong> <%= currentUser.getFullName() %></p>
                <p><strong>Student ID:</strong> <%= currentUser.getStudentId() != null ? currentUser.getStudentId() : "-" %></p>
                <p><strong>Email:</strong> <%= currentUser.getEmail() %></p>

                <% if (errorMessage != null) { %>
                    <p class="registration-message error"><%= errorMessage %></p>
                <% } %>

                <form action="RegistrationServlet" method="post">
                    <input type="hidden" name="action" value="register">
                    <input type="hidden" name="eventId" value="<%= event.getEventId() %>">

                    <div class="registration-confirm">
                        <input type="checkbox" id="confirmEvent" name="confirmEvent" value="yes">
                        <label for="confirmEvent">
                            I confirm that I want to register for this event.
                        </label>
                    </div>

                    <button type="submit" class="event-register-button">
                        <%= isFull ? "Join Waitlist" : "Confirm Registration" %>
                    </button>
                </form>
            </div>
        </section>
    </main>

</body>
</html>