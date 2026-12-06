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
    if (!"ADMIN".equals(role)) {
        response.sendRedirect("DashboardServlet");
        return;
    }

    String msg = request.getParameter("msg");
    Map<String, Integer> summaryStats = (Map<String, Integer>) request.getAttribute("summaryStats");
    if (summaryStats == null) {
        String redirectUrl = "DashboardServlet";
        if (msg != null && !msg.trim().isEmpty()) {
            redirectUrl += "?msg=" + msg.trim();
        }
        response.sendRedirect(redirectUrl);
        return;
    }

    List<Event> cancelledEvents = (List<Event>) request.getAttribute("cancelledEvents");
    List<ClubStat> topClubs = (List<ClubStat>) request.getAttribute("topClubs");
    List<MonthlyStat> monthlyRates = (List<MonthlyStat>) request.getAttribute("monthlyRates");
    List<VenueStat> venueStats = (List<VenueStat>) request.getAttribute("venueStats");

    int totalEvents = summaryStats.get("totalEvents") != null ? summaryStats.get("totalEvents") : 0;
    int totalRegistrations = summaryStats.get("totalRegistrations") != null ? summaryStats.get("totalRegistrations") : 0;
    int presentCount = summaryStats.get("presentCount") != null ? summaryStats.get("presentCount") : 0;

    SimpleDateFormat dateFmt = new SimpleDateFormat("dd MMM yyyy");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>E-Hadir UiTM - Admin Dashboard</title>
    <link rel="stylesheet" href="style.css">
</head>
<body class="dashboard-page">

    <header class="dashboard-header">
        <h1>E-HADIR UiTM</h1>
        <p>Administrator Dashboard</p>
        <a href="LogoutServlet">Logout</a>
    </header>

    <main class="dashboard-container">
        <h2>Welcome, <%= currentUser.getFullName() %>!</h2>
        <p>Manage cancelled events and monitor overall E-Hadir analytics.</p>

        <% if ("deleted".equals(msg)) { %>
            <p class="delete-message">Acara yang dibatalkan berjaya dipadam daripada pangkalan data.</p>
        <% } %>

        <section class="dashboard-stats">
            <div class="stat-card">
                <h3>Total Events</h3>
                <p class="stat-number"><%= totalEvents %></p>
            </div>

            <div class="stat-card">
                <h3>Active Registrations</h3>
                <p class="stat-number"><%= totalRegistrations %></p>
            </div>

            <div class="stat-card">
                <h3>Total Attendance (Present)</h3>
                <p class="stat-number"><%= presentCount %></p>
            </div>
        </section>

        <section class="committee-section">
            <div class="event-card">
                <h3>Cancelled Events</h3>
                <div class="table-scroll">
                    <table class="committee-table">
                        <thead>
                            <tr>
                                <th>Event Name</th>
                                <th>Club</th>
                                <th>Date</th>
                                <th>Status</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (cancelledEvents == null || cancelledEvents.isEmpty()) { %>
                                <tr>
                                    <td colspan="5" style="text-align: center; padding: 20px;">
                                        No cancelled events available.
                                    </td>
                                </tr>
                            <% } else { %>
                                <% for (Event ev : cancelledEvents) { %>
                                    <tr>
                                        <td><%= ev.getEventName() %></td>
                                        <td><%= ev.getClubName() != null ? ev.getClubName() : "-" %></td>
                                        <td><%= ev.getEventDate() != null ? dateFmt.format(ev.getEventDate()) : "-" %></td>
                                        <td><span class="event-status status-completed"><%= ev.getStatus() %></span></td>
                                        <td>
                                            <form action="EventServlet" method="post" style="margin: 0;"
                                                  onsubmit="return confirm('Adakah anda pasti mahu memadam acara ini secara kekal?');">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="eventId" value="<%= ev.getEventId() %>">
                                                <button type="submit" class="delete-button">Delete</button>
                                            </form>
                                        </td>
                                    </tr>
                                <% } %>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        </section>

        <section class="committee-section">
            <h2>System Analytics</h2>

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
    </main>

</body>
</html>