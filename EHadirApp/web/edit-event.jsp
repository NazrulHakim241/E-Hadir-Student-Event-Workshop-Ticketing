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

    String role = currentUser.getRole() != null ? currentUser.getRole().trim().toUpperCase() : "";
    if (!"COMMITTEE".equals(role) && !"ADMIN".equals(role)) {
        response.sendRedirect("DashboardServlet");
        return;
    }

    Event event = (Event) request.getAttribute("event");
    if (event == null) {
        response.sendRedirect("EventServlet?action=manage");
        return;
    }

    String errorMessage = (String) request.getAttribute("errorMessage");
    SimpleDateFormat inputDateFmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
    String dateValue = event.getEventDate() != null ? inputDateFmt.format(event.getEventDate()) : "";
    String catName = event.getCategoryName() != null ? event.getCategoryName() : "";
    String statusVal = event.getStatus() != null ? event.getStatus().toUpperCase() : "UPCOMING";
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>E-Hadir UiTM - Update Event</title>
    <link rel="stylesheet" href="style.css">
</head>
<body class="dashboard-page">

    <header class="dashboard-header">
        <h1>E-HADIR UiTM</h1>
        <p>Committee - Update Event</p>
        <a href="EventServlet?action=manage">Back to Manage Events</a>
    </header>

    <main class="dashboard-container">
        <h2>Update Event</h2>
        <p>Modify the event information below.</p>

        <section class="committee-section">
            <div class="event-card">
                <% if (errorMessage != null) { %>
                    <p class="registration-message error"><%= errorMessage %></p>
                <% } %>

                <form action="EventServlet" method="post" class="create-event-form">
                    <input type="hidden" name="action" value="update">
                    <input type="hidden" name="eventId" value="<%= event.getEventId() %>">

                    <label for="eventName">Event Name:</label>
                    <input type="text"
                           id="eventName"
                           name="eventName"
                           value="<%= event.getEventName() %>"
                           maxlength="150"
                           required>

                    <label for="clubName">Organizing Club Name:</label>
                    <input type="text"
                           id="clubName"
                           name="clubName"
                           value="<%= event.getClubName() != null ? event.getClubName() : "" %>"
                           maxlength="150"
                           required>

                    <label for="category">Category:</label>
                    <select id="category" name="category" required>
                        <option value="Workshop" <%= "Workshop".equalsIgnoreCase(catName) ? "selected" : "" %>>Workshop</option>
                        <option value="Seminar" <%= "Seminar".equalsIgnoreCase(catName) ? "selected" : "" %>>Seminar</option>
                        <option value="Competition" <%= "Competition".equalsIgnoreCase(catName) ? "selected" : "" %>>Competition</option>
                    </select>

                    <label for="description">Event Description:</label>
                    <textarea id="description"
                              name="description"
                              rows="4"
                              required><%= event.getDescription() != null ? event.getDescription() : "" %></textarea>

                    <label for="eventDate">Event Date &amp; Time:</label>
                    <input type="datetime-local"
                           id="eventDate"
                           name="eventDate"
                           value="<%= dateValue %>"
                           required>

                    <label for="venue">Venue:</label>
                    <input type="text"
                           id="venue"
                           name="venue"
                           value="<%= event.getVenue() %>"
                           maxlength="150"
                           required>

                    <label for="capacity">Capacity (Students):</label>
                    <input type="number"
                           id="capacity"
                           name="capacity"
                           value="<%= event.getCapacity() %>"
                           min="1"
                           step="1"
                           required>

                    <label for="status">Event Status:</label>
                    <select id="status" name="status" required>
                        <option value="UPCOMING" <%= "UPCOMING".equals(statusVal) ? "selected" : "" %>>UPCOMING</option>
                        <option value="COMPLETED" <%= "COMPLETED".equals(statusVal) ? "selected" : "" %>>COMPLETED</option>
                        <option value="CANCELLED" <%= "CANCELLED".equals(statusVal) ? "selected" : "" %>>CANCELLED</option>
                    </select>

                    <button type="submit">Save Changes</button>
                </form>
            </div>
        </section>
    </main>

</body>
</html>