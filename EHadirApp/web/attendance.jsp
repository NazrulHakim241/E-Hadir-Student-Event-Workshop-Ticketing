<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.text.SimpleDateFormat"%>
<%@page import="model.Event"%>
<%@page import="model.Registration"%>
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
        response.sendRedirect("RegistrationServlet?action=attendance");
        return;
    }

    Event selectedEvent = (Event) request.getAttribute("event");
    List<Registration> registrationList = (List<Registration>) request.getAttribute("registrationList");
    String msg = request.getParameter("msg");

    SimpleDateFormat dateFmt = new SimpleDateFormat("dd MMMM yyyy");
    SimpleDateFormat timeFmt = new SimpleDateFormat("hh:mm a");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>E-Hadir UiTM - Attendance Management</title>
    <link rel="stylesheet" href="style.css">
</head>
<body class="dashboard-page">

    <header class="dashboard-header">
        <h1>E-HADIR UiTM</h1>
        <p>Committee - Attendance Management</p>
        <a href="DashboardServlet">Back to Committee Dashboard</a>
    </header>

    <main class="dashboard-container">
        <h2>Manage Attendance</h2>
        <p>Select an event and record student attendance.</p>

        <section class="committee-section">
            <div class="event-card">
                <h3>Select Event</h3>
                <form action="RegistrationServlet" method="get" class="create-event-form">
                    <input type="hidden" name="action" value="attendance">
                    <select name="eventId" onchange="this.form.submit()">
                        <% for (Event ev : eventList) {
                               boolean isSelected = (selectedEvent != null && selectedEvent.getEventId() == ev.getEventId());
                        %>
                            <option value="<%= ev.getEventId() %>" <%= isSelected ? "selected" : "" %>>
                                <%= ev.getEventName() %> (<%= ev.getStatus() %>)
                            </option>
                        <% } %>
                    </select>
                </form>
            </div>
        </section>

        <% if (selectedEvent != null) { %>
            <section class="committee-section">
                <div class="event-card">
                    <h3><%= selectedEvent.getEventName() %></h3>
                    <p><strong>Date:</strong> <%= selectedEvent.getEventDate() != null ? dateFmt.format(selectedEvent.getEventDate()) : "-" %></p>
                    <p><strong>Time:</strong> <%= selectedEvent.getEventDate() != null ? timeFmt.format(selectedEvent.getEventDate()) : "-" %></p>
                    <p><strong>Venue:</strong> <%= selectedEvent.getVenue() %></p>
                    <p><strong>Status:</strong> <%= selectedEvent.getStatus() %></p>
                </div>
            </section>

            <section class="committee-section">
                <div class="event-card">
                    <h3>Student Attendance List</h3>

                    <% if ("saved".equals(msg)) { %>
                        <p class="attendance-message success">Kehadiran berjaya disimpan ke pangkalan data!</p>
                    <% } else if ("empty".equals(msg)) { %>
                        <p class="attendance-message error">Sila pilih status Present atau Absent sebelum menekan Save Attendance.</p>
                    <% } %>

                    <form action="RegistrationServlet" method="post">
                        <input type="hidden" name="action" value="saveAttendance">
                        <input type="hidden" name="eventId" value="<%= selectedEvent.getEventId() %>">

                        <div class="table-scroll">
                            <table class="committee-table">
                                <thead>
                                    <tr>
                                        <th>Reg ID</th>
                                        <th>Student Name</th>
                                        <th>Ticket Code</th>
                                        <th>Booking Status</th>
                                        <th>Attendance Status</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <%
                                        int confirmedRows = 0;
                                        if (registrationList != null) {
                                            for (Registration reg : registrationList) {
                                                if (!"CONFIRMED".equalsIgnoreCase(reg.getStatus())) {
                                                    continue;
                                                }
                                                confirmedRows++;
                                    %>
                                        <tr>
                                            <td>
                                                <%= reg.getRegistrationId() %>
                                                <input type="hidden" name="registrationIds" value="<%= reg.getRegistrationId() %>">
                                            </td>
                                            <td><%= reg.getStudentName() %></td>
                                            <td><%= reg.getTicketCode() %></td>
                                            <td><span class="event-status status-upcoming"><%= reg.getStatus() %></span></td>
                                            <td>
                                                <select name="status_<%= reg.getRegistrationId() %>" class="attendance-select">
                                                    <option value="PENDING">Not Marked</option>
                                                    <option value="PRESENT">Present</option>
                                                    <option value="ABSENT">Absent</option>
                                                </select>
                                            </td>
                                        </tr>
                                    <%
                                            }
                                        }
                                        if (confirmedRows == 0) {
                                    %>
                                        <tr>
                                            <td colspan="5" style="text-align: center;">No confirmed students registered for this event yet.</td>
                                        </tr>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>

                        <% if (confirmedRows > 0) { %>
                            <button type="submit" class="attendance-button">Save Attendance</button>
                        <% } %>
                    </form>
                </div>
            </section>
        <% } %>
    </main>

</body>
</html>