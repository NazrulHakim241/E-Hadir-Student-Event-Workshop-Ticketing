package controller;

import dao.DashboardDAO;
import dao.DashboardDAO.ClubStat;
import dao.DashboardDAO.MonthlyStat;
import dao.DashboardDAO.VenueStat;
import dao.EventDAO;
import dao.RegistrationDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Event;
import model.Registration;
import model.User;

@WebServlet(name = "DashboardServlet", urlPatterns = {"/DashboardServlet"})
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            response.sendRedirect("index.jsp");
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        String role = (currentUser.getRole() == null)
                ? "STUDENT"
                : currentUser.getRole().trim().toUpperCase();

        DashboardDAO dashboardDAO = new DashboardDAO();
        EventDAO eventDAO = new EventDAO();
        RegistrationDAO registrationDAO = new RegistrationDAO();

        try {
            if ("ADMIN".equals(role)) {
                Map<String, Integer> summaryStats = dashboardDAO.getSummaryStats();
                List<ClubStat> topClubs = dashboardDAO.getTop5ClubsTurnout();
                List<MonthlyStat> monthlyRates = dashboardDAO.getMonthlyEngagementRates();
                List<VenueStat> venueStats = dashboardDAO.getVenueUtilization();
                List<Event> cancelledEvents = eventDAO.getCancelledEvents();

                request.setAttribute("summaryStats", summaryStats);
                request.setAttribute("topClubs", topClubs);
                request.setAttribute("monthlyRates", monthlyRates);
                request.setAttribute("venueStats", venueStats);
                request.setAttribute("cancelledEvents", cancelledEvents);

                request.getRequestDispatcher("admin-dashboard.jsp").forward(request, response);

            } else if ("COMMITTEE".equals(role)) {
                Map<String, Integer> summaryStats = dashboardDAO.getSummaryStats();
                List<ClubStat> topClubs = dashboardDAO.getTop5ClubsTurnout();
                List<MonthlyStat> monthlyRates = dashboardDAO.getMonthlyEngagementRates();
                List<VenueStat> venueStats = dashboardDAO.getVenueUtilization();
                List<Event> eventList = eventDAO.getAllEvents();

                request.setAttribute("summaryStats", summaryStats);
                request.setAttribute("topClubs", topClubs);
                request.setAttribute("monthlyRates", monthlyRates);
                request.setAttribute("venueStats", venueStats);
                request.setAttribute("eventList", eventList);

                request.getRequestDispatcher("committee-dashboard.jsp").forward(request, response);

            } else {
                // Lalai: STUDENT
                List<Event> eventList = eventDAO.getAllEvents();
                List<Registration> myRegistrations = registrationDAO.getRegistrationsByUser(currentUser.getUserId());

                int activeRegCount = 0;
                int confirmedTicketCount = 0;

                for (Registration reg : myRegistrations) {
                    if (!"CANCELLED".equalsIgnoreCase(reg.getStatus())) {
                        activeRegCount++;
                    }
                    if ("CONFIRMED".equalsIgnoreCase(reg.getStatus())) {
                        confirmedTicketCount++;
                    }
                }

                request.setAttribute("totalEvents", eventList.size());
                request.setAttribute("myRegistrationCount", activeRegCount);
                request.setAttribute("myTicketCount", confirmedTicketCount);
                request.setAttribute("myRegistrations", myRegistrations);

                request.getRequestDispatcher("student-dashboard.jsp").forward(request, response);
            }

        } catch (SQLException ex) {
            throw new ServletException("Ralat pangkalan data semasa memuatkan dashboard.", ex);
        }
    }
}