<%@page contentType="text/html" pageEncoding="UTF-8"%>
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

    String errorMessage = (String) request.getAttribute("errorMessage");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>E-Hadir UiTM - Create Event</title>
    <link rel="stylesheet" href="style.css">
</head>
<body class="dashboard-page">

    <header class="dashboard-header">
        <h1>E-HADIR UiTM</h1>
        <p>Committee - Create Event</p>
        <a href="EventServlet?action=manage">Back to Manage Events</a>
    </header>

    <main class="dashboard-container">
        <h2>Create New Event</h2>
        <p>Fill in the event information below.</p>

        <section class="committee-section">
            <div class="event-card">
                <% if (errorMessage != null) { %>
                    <p class="registration-message error"><%= errorMessage %></p>
                <% } %>

                <form action="EventServlet" method="post" class="create-event-form">
                    <input type="hidden" name="action" value="create">

                    <label for="eventName">Event Name:</label>
                    <input type="text"
                           id="eventName"
                           name="eventName"
                           placeholder="Enter event name"
                           maxlength="150"
                           required>

                    <label for="clubName">Organizing Club Name:</label>
                    <input type="text"
                           id="clubName"
                           name="clubName"
                           placeholder="e.g. AI &amp; Data Society"
                           maxlength="150"
                           required>

                    <label for="category">Category:</label>
                    <select id="category" name="category" required>
                        <option value="">Select Category</option>
                        <option value="Workshop">Workshop</option>
                        <option value="Seminar">Seminar</option>
                        <option value="Competition">Competition</option>
                    </select>

                    <label for="description">Event Description:</label>
                    <textarea id="description"
                              name="description"
                              rows="4"
                              placeholder="Enter event description"
                              required></textarea>

                    <label for="eventDate">Event Date &amp; Time:</label>
                    <input type="datetime-local"
                           id="eventDate"
                           name="eventDate"
                           required>

                    <label for="venue">Venue:</label>
                    <input type="text"
                           id="venue"
                           name="venue"
                           placeholder="Enter event venue"
                           maxlength="150"
                           required>

                    <label for="capacity">Capacity (Students):</label>
                    <input type="number"
                           id="capacity"
                           name="capacity"
                           min="1"
                           step="1"
                           placeholder="e.g. 40"
                           required>

                    <button type="submit">Create Event</button>
                </form>
            </div>
        </section>
    </main>

</body>
</html>