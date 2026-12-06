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

    if (request.getAttribute("registrationList") == null) {
        response.sendRedirect("RegistrationServlet?action=myTickets");
        return;
    }

    List<Registration> registrationList = (List<Registration>) request.getAttribute("registrationList");
    String msg = request.getParameter("msg");
    SimpleDateFormat dateFmt = new SimpleDateFormat("dd MMMM yyyy, hh:mm a");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>E-Hadir UiTM - My Digital Ticket</title>
    <link rel="stylesheet" href="style.css">
</head>
<body class="dashboard-page">

    <header class="dashboard-header">
        <h1>E-HADIR UiTM</h1>
        <p>Student Event &amp; Workshop Ticketing</p>
        <a href="DashboardServlet">Back to Dashboard</a>
    </header>

    <main class="dashboard-container">
        <h2>My Digital Tickets</h2>
        <p>View your confirmed event tickets, waitlist status, or cancel a registration.</p>

        <% if ("confirmed".equals(msg)) { %>
            <p class="registration-message success">Pendaftaran disahkan! Tiket digital anda telah dijana.</p>
        <% } else if ("waitlisted".equals(msg)) { %>
            <p class="registration-message error">Kapasiti acara telah penuh. Anda telah dimasukkan ke dalam senarai menunggu (WAITLIST).</p>
        <% } else if ("cancelled".equals(msg)) { %>
            <p class="registration-message success">Pendaftaran berjaya dibatalkan. Jika ada peserta dalam senarai menunggu, tempat telah dinaik taraf secara automatik.</p>
        <% } else if ("cancelFailed".equals(msg)) { %>
            <p class="registration-message error">Pembatalan gagal diproses.</p>
        <% } %>

        <% if (registrationList == null || registrationList.isEmpty()) { %>
            <div class="event-card" style="margin-top: 20px;">
                <p>Anda belum mempunyai sebarang tiket digital.
                    <a href="EventServlet?action=list" style="color: #c99337; font-weight: bold;">Browse Events</a>
                </p>
            </div>
        <% } else { %>
            <% for (Registration reg : registrationList) {
                   boolean isConfirmed = "CONFIRMED".equalsIgnoreCase(reg.getStatus());
                   boolean isWaitlisted = "WAITLISTED".equalsIgnoreCase(reg.getStatus());
            %>
                <article class="ticket-card">
                    <div class="ticket-header">
                        <h2>E-HADIR</h2>
                        <p>STUDENT EVENT TICKET</p>
                    </div>

                    <div class="ticket-content">
                        <h3><%= reg.getEventName() %></h3>
                        <hr>

                        <p><strong>Student Name:</strong> <%= reg.getStudentName() %></p>
                        <p><strong>Student ID:</strong> <%= reg.getStudentId() != null ? reg.getStudentId() : "-" %></p>
                        <p><strong>Registered On:</strong>
                            <%= reg.getRegistrationDate() != null ? dateFmt.format(reg.getRegistrationDate()) : "-" %>
                        </p>
                        <p><strong>Ticket Status:</strong>
                            <% if (isConfirmed) { %>
                                <span class="event-status status-upcoming">CONFIRMED</span>
                            <% } else if (isWaitlisted) { %>
                                <span class="event-status status-completed">WAITLISTED (Queue #<%= reg.getWaitlistOrder() %>)</span>
                            <% } else { %>
                                <span class="event-status status-completed">CANCELLED</span>
                            <% } %>
                        </p>

                        <hr>

                        <div class="ticket-code">
                            <p>TICKET CODE</p>
                            <h2><%= reg.getTicketCode() %></h2>
                        </div>

                        <% if (isConfirmed || isWaitlisted) { %>
                            <form action="RegistrationServlet" method="post" style="margin-top: 20px; text-align: center;"
                                  onsubmit="return confirm('Anda pasti mahu membatalkan pendaftaran untuk acara ini?');">
                                <input type="hidden" name="action" value="cancel">
                                <input type="hidden" name="registrationId" value="<%= reg.getRegistrationId() %>">
                                <button type="submit" class="delete-button">Cancel Registration</button>
                            </form>
                        <% } %>
                    </div>
                </article>
            <% } %>
        <% } %>
    </main>

</body>
</html>