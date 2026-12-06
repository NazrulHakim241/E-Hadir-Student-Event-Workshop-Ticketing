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

    if (request.getAttribute("eventList") == null) {
        response.sendRedirect("EventServlet?action=list");
        return;
    }

    List<Event> eventList = (List<Event>) request.getAttribute("eventList");
    SimpleDateFormat dateFmt = new SimpleDateFormat("dd MMMM yyyy");
    SimpleDateFormat timeFmt = new SimpleDateFormat("hh:mm a");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>E-Hadir UiTM - Browse Events</title>
    <link rel="stylesheet" href="style.css">
</head>
<body class="dashboard-page">

    <header class="dashboard-header">
        <h1>E-HADIR UiTM</h1>
        <p>Student Event &amp; Workshop Ticketing</p>
        <a href="DashboardServlet">Back to Dashboard</a>
    </header>

    <main class="dashboard-container">
        <h2>Browse Events</h2>
        <p>Explore university events and workshops.</p>

        <section class="event-section">
            <%
                int shownCount = 0;
                if (eventList != null) {
                    for (Event ev : eventList) {
                        if ("CANCELLED".equalsIgnoreCase(ev.getStatus())) {
                            continue;
                        }
                        shownCount++;
                        boolean isUpcoming = "UPCOMING".equalsIgnoreCase(ev.getStatus());
            %>
                <div class="event-card">
                    <h3><%= ev.getEventName() %></h3>
                    <p><strong>Club:</strong> <%= ev.getClubName() != null ? ev.getClubName() : "-" %></p>
                    <p><strong>Category:</strong> <%= ev.getCategoryName() != null ? ev.getCategoryName() : "-" %></p>
                    <p><strong>Date:</strong> <%= ev.getEventDate() != null ? dateFmt.format(ev.getEventDate()) : "-" %></p>
                    <p><strong>Time:</strong> <%= ev.getEventDate() != null ? timeFmt.format(ev.getEventDate()) : "-" %></p>
                    <p><strong>Venue:</strong> <%= ev.getVenue() %></p>
                    <p><strong>Capacity:</strong> <%= ev.getCapacity() %> Students (Available Tickets: <%= ev.getAvailableTickets() %>)</p>
                    <p><strong>Status:</strong> <%= ev.getStatus() %></p>

                    <div style="margin-top: 15px;">
                        <% if (isUpcoming) { %>
                            <a href="RegistrationServlet?action=form&amp;eventId=<%= ev.getEventId() %>" class="event-link">
                                <%= ev.getAvailableTickets() > 0 ? "Register Now" : "Join Waitlist" %>
                            </a>
                        <% } %>
                        <a href="EventServlet?action=details&amp;eventId=<%= ev.getEventId() %>" class="event-link" style="margin-left: 8px; background-color: #101b30;">
                            View Details
                        </a>
                    </div>
                </div>
            <%
                    }
                }
                if (shownCount == 0) {
            %>
                <div class="event-card">
                    <p>Tiada acara tersedia buat masa ini.</p>
                </div>
            <% } %>
        </section>
    </main>

</body>
</html>