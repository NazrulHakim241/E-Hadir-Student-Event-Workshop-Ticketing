<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="java.text.SimpleDateFormat"%>
<%@page import="dao.DashboardDAO.ClubStat"%>
<%@page import="dao.DashboardDAO.MonthlyStat"%>
<%@page import="dao.DashboardDAO.VenueStat"%>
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

    Map<String, Integer> summaryStats = (Map<String, Integer>) request.getAttribute("summaryStats");
    if (summaryStats == null) {
        response.sendRedirect("DashboardServlet");
        return;
    }

    List<ClubStat> topClubs = (List<ClubStat>) request.getAttribute("topClubs");
    List<MonthlyStat> monthlyRates = (List<MonthlyStat>) request.getAttribute("monthlyRates");
    List<VenueStat> venueStats = (List<VenueStat>) request.getAttribute("venueStats");
    List<Event> eventList = (List<Event>) request.getAttribute("eventList");

    int totalEvents = summaryStats.get("totalEvents") != null ? summaryStats.get("totalEvents") : 0;
    int upcomingEvents = summaryStats.get("upcomingEvents") != null ? summaryStats.get("upcomingEvents") : 0;
    int totalRegistrations = summaryStats.get("totalRegistrations") != null ? summaryStats.get("totalRegistrations") : 0;

    SimpleDateFormat dateFmt = new SimpleDateFormat("dd MMMM yyyy");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>E-Hadir UiTM - Committee Dashboard</title>
    <link rel="stylesheet" href="style.css">
</head>
<body class="dashboard-page">

    <header class="dashboard-header">
        <h1>E-HADIR UiTM</h1>
        <p>Committee Dashboard</p>
        <a href="LogoutServlet">Logout</a>
    </header>

    <main class="dashboard-container">
        <h2>Welcome, <%= currentUser.getFullName() %>!</h2>
        <p>Manage your university events, student registrations, attendance, and analytics.</p>

        <section class="dashboard-stats">
            <div class="stat-card">
                <h3>Total Events</h3>
                <p class="stat-number"><%= totalEvents %></p>
            </div>

            <div class="stat-card">
                <h3>Upcoming Events</h3>
                <p class="stat-number"><%= upcomingEvents %></p>
            </div>

            <div class="stat-card">
                <h3>Active Registrations</h3>
                <p class="stat-number"><%= totalRegistrations %></p>
            </div>
        </section>

        <section class="committee-section">
            <h2>Committee Menu</h2>
            <nav class="committee-menu">
                <a href="EventServlet?action=manage" class="committee-link">Manage Events</a>
                <a href="create-event.jsp" class="committee-link">Create New Event</a>
                <a href="RegistrationServlet?action=attendance" class="committee-link">Manage Attendance</a>
                <a href="#analyticsSection" class="committee-link">View Analytics</a>
            </nav>
        </section>

        <section class="committee-section" id="analyticsSection">
            <h2>Dashboard Analytics</h2>

            <div class="event-card">
                <h3>Top 5 Clubs (Highest Turnout)</h3>
                <div class="table-scroll">
                    <table class="committee-table">
                        <thead>
                            <tr>
                                <th>Rank</th>
                                <th>Club Name</th>
                                <th>Total Registrations</th>
                                <th>Turnout (Present)</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (topClubs == null || topClubs.isEmpty()) { %>
                                <tr><td colspan="4" style="text-align: center;">No club data available yet.</td></tr>
                            <% } else { %>
                                <% for (ClubStat club : topClubs) { %>
                                    <tr>
                                        <td>#<%= club.getRank() %></td>
                                        <td><%= club.getClubName() %></td>
                                        <td><%= club.getTotalRegistrations() %></td>
                                        <td><strong><%= club.getTurnoutCount() %></strong></td>
                                    </tr>
                                <% } %>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>

            <div class="event-card">
                <h3>Monthly Engagement Rates</h3>
                <div class="table-scroll">
                    <table class="committee-table">
                        <thead>
                            <tr>
                                <th>Month</th>
                                <th>Registrations</th>
                                <th>Attended (Present)</th>
                                <th>Engagement Rate (%)</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (monthlyRates == null || monthlyRates.isEmpty()) { %>
                                <tr><td colspan="4" style="text-align: center;">No engagement data available yet.</td></tr>
                            <% } else { %>
                                <% for (MonthlyStat ms : monthlyRates) { %>
                                    <tr>
                                        <td><%= ms.getMonth() %></td>
                                        <td><%= ms.getRegistrations() %></td>
                                        <td><%= ms.getPresentCount() %></td>
                                        <td><strong><%= ms.getEngagementRate() %>%</strong></td>
                                    </tr>
                                <% } %>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>

            <div class="event-card">
                <h3>Venue Utilization</h3>
                <div class="table-scroll">
                    <table class="committee-table">
                        <thead>
                            <tr>
                                <th>Venue</th>
                                <th>Booked Seats</th>
                                <th>Total Capacity</th>
                                <th>Utilization Rate (%)</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (venueStats == null || venueStats.isEmpty()) { %>
                                <tr><td colspan="4" style="text-align: center;">No venue data available yet.</td></tr>
                            <% } else { %>
                                <% for (VenueStat vs : venueStats) { %>
                                    <tr>
                                        <td><%= vs.getVenue() %></td>
                                        <td><%= vs.getUsedSeats() %></td>
                                        <td><%= vs.getTotalCapacity() %></td>
                                        <td><strong><%= vs.getUtilizationRate() %>%</strong></td>
                                    </tr>
                                <% } %>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        </section>

        <section class="committee-section" id="eventOverview">
            <h2>Event Overview</h2>

            <% if (eventList == null || eventList.isEmpty()) { %>
                <div class="event-card">
                    <p>No events found.</p>
                </div>
            <% } else { %>
                <% for (Event ev : eventList) { %>
                    <div class="event-card">
                        <h3><%= ev.getEventName() %></h3>
                        <p><strong>Club:</strong> <%= ev.getClubName() != null ? ev.getClubName() : "-" %></p>
                        <p><strong>Date:</strong> <%= ev.getEventDate() != null ? dateFmt.format(ev.getEventDate()) : "-" %></p>
                        <p><strong>Venue:</strong> <%= ev.getVenue() %></p>
                        <p><strong>Capacity:</strong> <%= ev.getCapacity() %> Students (Available: <%= ev.getAvailableTickets() %>)</p>
                        <p><strong>Status:</strong> <%= ev.getStatus() %></p>
                    </div>
                <% } %>
            <% } %>
        </section>
    </main>

</body>
</html>