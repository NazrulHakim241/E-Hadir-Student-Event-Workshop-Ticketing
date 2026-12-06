package controller;

import dao.EventDAO;
import dao.RegistrationDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Event;
import model.Registration;
import model.User;

@WebServlet(name = "RegistrationServlet", urlPatterns = {"/RegistrationServlet"})
public class RegistrationServlet extends HttpServlet {

    private User getLoggedInUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        return (User) session.getAttribute("currentUser");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User currentUser = getLoggedInUser(request);
        if (currentUser == null) {
            response.sendRedirect("index.jsp");
            return;
        }

        String action = request.getParameter("action");
        if (action == null || action.trim().isEmpty()) {
            action = "myTickets";
        }

        EventDAO eventDAO = new EventDAO();
        RegistrationDAO registrationDAO = new RegistrationDAO();

        try {
            if ("form".equalsIgnoreCase(action)) {
                int eventId = Integer.parseInt(request.getParameter("eventId"));
                Event event = eventDAO.getEventById(eventId);
                if (event == null) {
                    response.sendRedirect("EventServlet?action=list");
                    return;
                }
                request.setAttribute("event", event);
                request.getRequestDispatcher("event-registration.jsp").forward(request, response);

            } else if ("attendance".equalsIgnoreCase(action)) {
                if (!"COMMITTEE".equalsIgnoreCase(currentUser.getRole())
                        && !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
                    response.sendRedirect("student-dashboard.jsp");
                    return;
                }

                String eventIdStr = request.getParameter("eventId");
                List<Event> allEvents = eventDAO.getAllEvents();
                request.setAttribute("eventList", allEvents);

                if (eventIdStr != null && !eventIdStr.trim().isEmpty()) {
                    int eventId = Integer.parseInt(eventIdStr.trim());
                    Event selectedEvent = eventDAO.getEventById(eventId);
                    List<Registration> registrations = registrationDAO.getRegistrationsByEvent(eventId);
                    request.setAttribute("event", selectedEvent);
                    request.setAttribute("registrationList", registrations);
                } else if (!allEvents.isEmpty()) {
                    Event firstEvent = allEvents.get(0);
                    List<Registration> registrations = registrationDAO.getRegistrationsByEvent(firstEvent.getEventId());
                    request.setAttribute("event", firstEvent);
                    request.setAttribute("registrationList", registrations);
                }

                request.getRequestDispatcher("attendance.jsp").forward(request, response);

            } else {
                // Lalai: paparkan senarai tiket & status pendaftaran milik pelajar
                List<Registration> myRegistrations = registrationDAO.getRegistrationsByUser(currentUser.getUserId());
                request.setAttribute("registrationList", myRegistrations);
                request.getRequestDispatcher("digital-ticket.jsp").forward(request, response);
            }

        } catch (NumberFormatException ex) {
            response.sendRedirect("EventServlet?action=list");
        } catch (SQLException ex) {
            throw new ServletException("Ralat pangkalan data semasa memuatkan pendaftaran.", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        User currentUser = getLoggedInUser(request);
        if (currentUser == null) {
            response.sendRedirect("index.jsp");
            return;
        }

        String action = request.getParameter("action");
        if (action == null) {
            action = "";
        }

        EventDAO eventDAO = new EventDAO();
        RegistrationDAO registrationDAO = new RegistrationDAO();

        try {
            if ("register".equalsIgnoreCase(action)) {
                handleRegisterEvent(request, response, currentUser, eventDAO, registrationDAO);

            } else if ("cancel".equalsIgnoreCase(action)) {
                handleCancelRegistration(request, response, currentUser, registrationDAO);

            } else if ("saveAttendance".equalsIgnoreCase(action)) {
                handleSaveAttendance(request, response, currentUser, registrationDAO);

            } else {
                response.sendRedirect("RegistrationServlet?action=myTickets");
            }

        } catch (SQLException ex) {
            throw new ServletException("Ralat pangkalan data semasa memproses pendaftaran.", ex);
        }
    }

    private void handleRegisterEvent(HttpServletRequest request, HttpServletResponse response,
            User currentUser, EventDAO eventDAO, RegistrationDAO registrationDAO)
            throws ServletException, IOException, SQLException {

        String eventIdStr = request.getParameter("eventId");
        String confirmEvent = request.getParameter("confirmEvent");

        int eventId;
        try {
            eventId = Integer.parseInt(eventIdStr.trim());
        } catch (Exception ex) {
            response.sendRedirect("EventServlet?action=list");
            return;
        }

        Event event = eventDAO.getEventById(eventId);
        if (event == null) {
            response.sendRedirect("EventServlet?action=list");
            return;
        }

        // 1. Semak kotak pengesahan (checkbox)
        if (confirmEvent == null) {
            request.setAttribute("event", event);
            request.setAttribute("errorMessage", "Sila tandakan kotak pengesahan sebelum mendaftar.");
            request.getRequestDispatcher("event-registration.jsp").forward(request, response);
            return;
        }

        // 2. Semak jika pelajar sudah mendaftar acara yang sama
        if (registrationDAO.isAlreadyRegistered(currentUser.getUserId(), eventId)) {
            request.setAttribute("event", event);
            request.setAttribute("errorMessage", "Anda sudah mendaftar untuk acara ini.");
            request.getRequestDispatcher("event-registration.jsp").forward(request, response);
            return;
        }

        // 3. Jalankan algoritma kapasiti & waitlist dalam RegistrationDAO
        Registration result = registrationDAO.registerForEvent(currentUser.getUserId(), eventId);
        if (result == null) {
            request.setAttribute("event", event);
            request.setAttribute("errorMessage", "Pendaftaran gagal atau acara ini telah ditutup/dibatalkan.");
            request.getRequestDispatcher("event-registration.jsp").forward(request, response);
            return;
        }

        if ("WAITLISTED".equalsIgnoreCase(result.getStatus())) {
            response.sendRedirect("RegistrationServlet?action=myTickets&msg=waitlisted");
        } else {
            response.sendRedirect("RegistrationServlet?action=myTickets&msg=confirmed");
        }
    }

    private void handleCancelRegistration(HttpServletRequest request, HttpServletResponse response,
            User currentUser, RegistrationDAO registrationDAO) throws IOException, SQLException {

        String regIdStr = request.getParameter("registrationId");
        try {
            int registrationId = Integer.parseInt(regIdStr.trim());
            boolean cancelled = registrationDAO.cancelRegistration(registrationId, currentUser.getUserId());
            if (cancelled) {
                response.sendRedirect("RegistrationServlet?action=myTickets&msg=cancelled");
            } else {
                response.sendRedirect("RegistrationServlet?action=myTickets&msg=cancelFailed");
            }
        } catch (Exception ex) {
            response.sendRedirect("RegistrationServlet?action=myTickets");
        }
    }

    private void handleSaveAttendance(HttpServletRequest request, HttpServletResponse response,
            User currentUser, RegistrationDAO registrationDAO) throws IOException, SQLException {

        if (!"COMMITTEE".equalsIgnoreCase(currentUser.getRole())
                && !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendRedirect("student-dashboard.jsp");
            return;
        }

        String eventIdStr = request.getParameter("eventId");
        String[] registrationIds = request.getParameterValues("registrationIds");

        int savedCount = 0;
        if (registrationIds != null) {
            for (String regIdStr : registrationIds) {
                try {
                    int regId = Integer.parseInt(regIdStr.trim());
                    String status = request.getParameter("status_" + regId);
                    if ("PRESENT".equalsIgnoreCase(status) || "ABSENT".equalsIgnoreCase(status)) {
                        registrationDAO.saveAttendance(regId, status);
                        savedCount++;
                    }
                } catch (NumberFormatException ex) {
                    // Langkau ID yang tidak sah
                }
            }
        }

        String redirectUrl = "RegistrationServlet?action=attendance";
        if (eventIdStr != null && !eventIdStr.trim().isEmpty()) {
            redirectUrl += "&eventId=" + eventIdStr.trim();
        }
        redirectUrl += (savedCount > 0) ? "&msg=saved" : "&msg=empty";
        response.sendRedirect(redirectUrl);
    }
}