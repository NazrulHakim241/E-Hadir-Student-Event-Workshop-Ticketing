<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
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

    List<Event> eventList = (List<Event>) request.getAttribute("eventList");
    if (eventList == null) {
        response.sendRedirect("EventServlet?action=manage");
        return;
    }

    String msg = request.getParameter("msg");
    SimpleDateFormat dateFmt = new SimpleDateFormat("dd MMM yyyy, hh:mm a");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>E-Hadir UiTM - Manage Events</title>
    <link rel="stylesheet" href="style.css">
</head>
<body class="dashboard-page">

    <header class="dashboard-header">
        <h1>E-HADIR UiTM</h1>
        <p>Committee - Event Management</p>
        <a href="DashboardServlet">Back to Committee Dashboard</a>
    </header>

    <main class="dashboard-container">
        <h2>Manage Events</h2>
        <p>View, create, and update university events.</p>

        <% if ("created".equals(msg)) { %>
            <p class="registration-message success">Acara baharu berjaya dicipta!</p>
        <% } else if ("updated".equals(msg)) { %>
            <p class="registration-message success">Maklumat acara berjaya dikemas kini!</p>
        <% } %>

        <div class="dashboard-nav">
            <a href="create-event.jsp">+ Create New Event</a>
        </div>

        <section class="committee-section">
            <div class="event-card">
                <h3>Event List</h3>
                <div class="table-scroll">
                    <table class="committee-table">
                        <thead>
                            <tr>
                                <th>Event Name</th>
                                <th>Club</th>
                                <th>Category</th>
                                <th>Date</th>
                                <th>Tickets (Avail/Cap)</th>
                                <th>Status</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (eventList.isEmpty()) { %>
                                <tr>
                                    <td colspan="7" style="text-align: center;">No events created yet.</td>
                                </tr>
                            <% } else { %>
                                <% for (Event ev : eventList) {
                                       boolean isUpcoming = "UPCOMING".equalsIgnoreCase(ev.getStatus());
                                %>
                                    <tr>
                                        <td><%= ev.getEventName() %></td>
                                        <td><%= ev.getClubName() != null ? ev.getClubName() : "-" %></td>
                                        <td><%= ev.getCategoryName() != null ? ev.getCategoryName() : "-" %></td>
                                        <td><%= ev.getEventDate() != null ? dateFmt.format(ev.getEventDate()) : "-" %></td>
                                        <td><%= ev.getAvailableTickets() %> / <%= ev.getCapacity() %></td>
                                        <td>
                                            <span class="event-status <%= isUpcoming ? "status-upcoming" : "status-completed" %>">
                                                <%= ev.getStatus() %>
                                            </span>
                                        </td>
                                        <td>
                                            <a href="EventServlet?action=details&amp;eventId=<%= ev.getEventId() %>" class="manage-link">View</a>
                                            |
                                            <a href="EventServlet?action=editForm&amp;eventId=<%= ev.getEventId() %>" class="manage-link">Edit</a>
                                        </td>
                                    </tr>
                                <% } %>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        </section>
    </main>

</body>
</html>