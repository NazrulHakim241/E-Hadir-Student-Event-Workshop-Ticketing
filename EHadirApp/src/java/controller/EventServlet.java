package controller;

import dao.EventDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Event;
import model.User;

@WebServlet(name = "EventServlet", urlPatterns = {"/EventServlet"})
public class EventServlet extends HttpServlet {

    // Tukar format input HTML datetime-local (yyyy-MM-dd'T'HH:mm) kepada java.sql.Timestamp
    private Timestamp parseDateTimeLocal(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            return null;
        }
        String formatted = dateTimeStr.trim().replace("T", " ");
        if (formatted.length() == 16) {
            formatted = formatted + ":00";
        }
        return Timestamp.valueOf(formatted);
    }

    // Ambil pengguna yang sedang log masuk daripada session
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
            action = "list";
        }

        EventDAO eventDAO = new EventDAO();

        try {
            if ("manage".equalsIgnoreCase(action)) {
                List<Event> eventList = eventDAO.getAllEvents();
                request.setAttribute("eventList", eventList);
                request.getRequestDispatcher("manage-events.jsp").forward(request, response);

            } else if ("details".equalsIgnoreCase(action)) {
                int eventId = Integer.parseInt(request.getParameter("eventId"));
                Event event = eventDAO.getEventById(eventId);
                request.setAttribute("event", event);
                request.getRequestDispatcher("event-details.jsp").forward(request, response);

            } else if ("editForm".equalsIgnoreCase(action)) {
                int eventId = Integer.parseInt(request.getParameter("eventId"));
                Event event = eventDAO.getEventById(eventId);
                request.setAttribute("event", event);
                request.getRequestDispatcher("edit-event.jsp").forward(request, response);

            } else if ("cancelled".equalsIgnoreCase(action)) {
                List<Event> cancelledEvents = eventDAO.getCancelledEvents();
                request.setAttribute("cancelledEvents", cancelledEvents);
                request.getRequestDispatcher("admin-dashboard.jsp").forward(request, response);

            } else {
                // Lalai: paparkan senarai acara untuk pelajar (events.jsp)
                List<Event> eventList = eventDAO.getAllEvents();
                request.setAttribute("eventList", eventList);
                request.getRequestDispatcher("events.jsp").forward(request, response);
            }

        } catch (NumberFormatException ex) {
            response.sendRedirect("EventServlet?action=list");
        } catch (SQLException ex) {
            throw new ServletException("Ralat pangkalan data semasa memuatkan acara.", ex);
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

        try {
            if ("create".equalsIgnoreCase(action)) {
                handleCreateEvent(request, response, currentUser, eventDAO);

            } else if ("update".equalsIgnoreCase(action)) {
                handleUpdateEvent(request, response, eventDAO);

            } else if ("delete".equalsIgnoreCase(action)) {
                handleDeleteCancelledEvent(request, response, currentUser, eventDAO);

            } else {
                response.sendRedirect("EventServlet?action=list");
            }

        } catch (SQLException ex) {
            throw new ServletException("Ralat pangkalan data semasa memproses acara.", ex);
        }
    }

    private void handleCreateEvent(HttpServletRequest request, HttpServletResponse response,
            User currentUser, EventDAO eventDAO) throws ServletException, IOException, SQLException {

        String eventName = request.getParameter("eventName");
        String categoryName = request.getParameter("category");
        String clubName = request.getParameter("clubName");
        String description = request.getParameter("description");
        String eventDateStr = request.getParameter("eventDate");
        String venue = request.getParameter("venue");
        String capacityStr = request.getParameter("capacity");

        if (eventName == null || eventName.trim().isEmpty()
                || categoryName == null || categoryName.trim().isEmpty()
                || description == null || description.trim().isEmpty()
                || eventDateStr == null || eventDateStr.trim().isEmpty()
                || venue == null || venue.trim().isEmpty()
                || capacityStr == null || capacityStr.trim().isEmpty()) {

            request.setAttribute("errorMessage", "Sila lengkapkan semua maklumat acara.");
            request.getRequestDispatcher("create-event.jsp").forward(request, response);
            return;
        }

        int capacity;
        Timestamp eventDate;
        try {
            capacity = Integer.parseInt(capacityStr.trim());
            if (capacity < 1) {
                throw new NumberFormatException();
            }
            eventDate = parseDateTimeLocal(eventDateStr);
            if (eventDate == null) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException ex) {
            request.setAttribute("errorMessage", "Sila masukkan tarikh dan kapasiti (nombor positif) yang sah.");
            request.getRequestDispatcher("create-event.jsp").forward(request, response);
            return;
        }

        Event newEvent = new Event();
        newEvent.setEventName(eventName.trim());
        newEvent.setCategoryName(categoryName.trim());
        newEvent.setClubName((clubName == null || clubName.trim().isEmpty()) ? "UiTM Student Club" : clubName.trim());
        newEvent.setCreatedBy(currentUser.getUserId());
        newEvent.setDescription(description.trim());
        newEvent.setEventDate(eventDate);
        newEvent.setVenue(venue.trim());
        newEvent.setCapacity(capacity);
        newEvent.setAvailableTickets(capacity);
        newEvent.setStatus("UPCOMING");

        boolean created = eventDAO.createEvent(newEvent);
        if (created) {
            response.sendRedirect("EventServlet?action=manage&msg=created");
        } else {
            request.setAttribute("errorMessage", "Gagal mencipta acara. Sila cuba lagi.");
            request.getRequestDispatcher("create-event.jsp").forward(request, response);
        }
    }

    private void handleUpdateEvent(HttpServletRequest request, HttpServletResponse response,
            EventDAO eventDAO) throws ServletException, IOException, SQLException {

        String eventIdStr = request.getParameter("eventId");
        String eventName = request.getParameter("eventName");
        String categoryName = request.getParameter("category");
        String clubName = request.getParameter("clubName");
        String description = request.getParameter("description");
        String eventDateStr = request.getParameter("eventDate");
        String venue = request.getParameter("venue");
        String capacityStr = request.getParameter("capacity");
        String status = request.getParameter("status");

        int eventId;
        int capacity;
        Timestamp eventDate;

        try {
            eventId = Integer.parseInt(eventIdStr.trim());
            capacity = Integer.parseInt(capacityStr.trim());
            if (capacity < 1) {
                throw new NumberFormatException();
            }
            eventDate = parseDateTimeLocal(eventDateStr);
            if (eventDate == null) {
                throw new IllegalArgumentException();
            }
        } catch (Exception ex) {
            request.setAttribute("errorMessage", "Data kemas kini tidak sah. Sila semak semula.");
            request.getRequestDispatcher("edit-event.jsp").forward(request, response);
            return;
        }

        Event updatedEvent = new Event();
        updatedEvent.setEventId(eventId);
        updatedEvent.setEventName(eventName.trim());
        updatedEvent.setCategoryName(categoryName.trim());
        updatedEvent.setClubName(clubName);
        updatedEvent.setDescription(description.trim());
        updatedEvent.setEventDate(eventDate);
        updatedEvent.setVenue(venue.trim());
        updatedEvent.setCapacity(capacity);
        updatedEvent.setStatus(status);

        boolean updated = eventDAO.updateEvent(updatedEvent);
        if (updated) {
            response.sendRedirect("EventServlet?action=manage&msg=updated");
        } else {
            request.setAttribute("errorMessage", "Gagal mengemas kini acara.");
            request.setAttribute("event", updatedEvent);
            request.getRequestDispatcher("edit-event.jsp").forward(request, response);
        }
    }

    private void handleDeleteCancelledEvent(HttpServletRequest request, HttpServletResponse response,
            User currentUser, EventDAO eventDAO) throws IOException, SQLException {

        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendRedirect("EventServlet?action=list");
            return;
        }

        String eventIdStr = request.getParameter("eventId");
        try {
            int eventId = Integer.parseInt(eventIdStr.trim());
            eventDAO.deleteCancelledEvent(eventId);
            response.sendRedirect("EventServlet?action=cancelled&msg=deleted");
        } catch (NumberFormatException ex) {
            response.sendRedirect("EventServlet?action=cancelled");
        }
    }
}