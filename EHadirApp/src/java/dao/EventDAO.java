package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Event;
import util.DBConnection;

public class EventDAO {

    // Dapatkan atau cipta CATEGORY_ID berdasarkan nama kategori
    private int resolveCategoryId(Connection conn, String categoryName) throws SQLException {
        String selectSql = "SELECT CATEGORY_ID FROM CATEGORIES WHERE LOWER(CATEGORY_NAME) = LOWER(?)";
        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setString(1, categoryName.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("CATEGORY_ID");
                }
            }
        }

        String insertSql = "INSERT INTO CATEGORIES (CATEGORY_NAME) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, categoryName.trim());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setString(1, categoryName.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("CATEGORY_ID");
                }
            }
        }

        throw new SQLException("Gagal mendapatkan CATEGORY_ID untuk kategori: " + categoryName);
    }

    // Cipta acara baharu (AVAILABLE_TICKETS dimulakan sama dengan CAPACITY)
    public boolean createEvent(Event event) throws SQLException {
        String sql = "INSERT INTO EVENTS (CATEGORY_ID, CREATED_BY, CLUB_NAME, EVENT_NAME, "
                   + "DESCRIPTION, EVENT_DATE, VENUE, CAPACITY, AVAILABLE_TICKETS, STATUS) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String status = (event.getStatus() == null || event.getStatus().trim().isEmpty())
                ? "UPCOMING"
                : event.getStatus().trim().toUpperCase();

        String clubName = (event.getClubName() == null || event.getClubName().trim().isEmpty())
                ? "UiTM Student Club"
                : event.getClubName().trim();

        int available = (event.getAvailableTickets() > 0 || event.getCapacity() == 0)
                ? event.getAvailableTickets()
                : event.getCapacity();

        try (Connection conn = DBConnection.getConnection()) {
            int categoryId = event.getCategoryId() > 0
                    ? event.getCategoryId()
                    : resolveCategoryId(conn, event.getCategoryName());

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, categoryId);
                ps.setInt(2, event.getCreatedBy());
                ps.setString(3, clubName);
                ps.setString(4, event.getEventName().trim());
                ps.setString(5, event.getDescription());
                ps.setTimestamp(6, event.getEventDate());
                ps.setString(7, event.getVenue().trim());
                ps.setInt(8, event.getCapacity());
                ps.setInt(9, available);
                ps.setString(10, status);

                return ps.executeUpdate() > 0;
            }
        }
    }

    // Baca semua acara beserta nama kategori
    public List<Event> getAllEvents() throws SQLException {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT e.EVENT_ID, e.CATEGORY_ID, c.CATEGORY_NAME, e.CREATED_BY, "
                   + "e.CLUB_NAME, e.EVENT_NAME, e.DESCRIPTION, e.EVENT_DATE, e.VENUE, "
                   + "e.CAPACITY, e.AVAILABLE_TICKETS, e.STATUS "
                   + "FROM EVENTS e "
                   + "LEFT JOIN CATEGORIES c ON e.CATEGORY_ID = c.CATEGORY_ID "
                   + "ORDER BY e.EVENT_DATE DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToEvent(rs));
            }
        }
        return list;
    }

    // Baca satu acara mengikut EVENT_ID
    public Event getEventById(int eventId) throws SQLException {
        String sql = "SELECT e.EVENT_ID, e.CATEGORY_ID, c.CATEGORY_NAME, e.CREATED_BY, "
                   + "e.CLUB_NAME, e.EVENT_NAME, e.DESCRIPTION, e.EVENT_DATE, e.VENUE, "
                   + "e.CAPACITY, e.AVAILABLE_TICKETS, e.STATUS "
                   + "FROM EVENTS e "
                   + "LEFT JOIN CATEGORIES c ON e.CATEGORY_ID = c.CATEGORY_ID "
                   + "WHERE e.EVENT_ID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToEvent(rs);
                }
            }
        }
        return null;
    }

    // Kemas kini maklumat acara serta laraskan AVAILABLE_TICKETS secara selamat
    public boolean updateEvent(Event event) throws SQLException {
        Event existing = getEventById(event.getEventId());
        if (existing == null) {
            return false;
        }

        int capacityDiff = event.getCapacity() - existing.getCapacity();
        int newAvailable = existing.getAvailableTickets() + capacityDiff;
        if (newAvailable < 0) {
            newAvailable = 0;
        }
        if (newAvailable > event.getCapacity()) {
            newAvailable = event.getCapacity();
        }

        String status = (event.getStatus() == null || event.getStatus().trim().isEmpty())
                ? existing.getStatus()
                : event.getStatus().trim().toUpperCase();

        String clubName = (event.getClubName() == null || event.getClubName().trim().isEmpty())
                ? existing.getClubName()
                : event.getClubName().trim();

        String sql = "UPDATE EVENTS SET CATEGORY_ID = ?, CLUB_NAME = ?, EVENT_NAME = ?, "
                   + "DESCRIPTION = ?, EVENT_DATE = ?, VENUE = ?, CAPACITY = ?, "
                   + "AVAILABLE_TICKETS = ?, STATUS = ? WHERE EVENT_ID = ?";

        try (Connection conn = DBConnection.getConnection()) {
            int categoryId = event.getCategoryId() > 0
                    ? event.getCategoryId()
                    : resolveCategoryId(conn, event.getCategoryName());

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, categoryId);
                ps.setString(2, clubName);
                ps.setString(3, event.getEventName().trim());
                ps.setString(4, event.getDescription());
                ps.setTimestamp(5, event.getEventDate());
                ps.setString(6, event.getVenue().trim());
                ps.setInt(7, event.getCapacity());
                ps.setInt(8, newAvailable);
                ps.setString(9, status);
                ps.setInt(10, event.getEventId());

                return ps.executeUpdate() > 0;
            }
        }
    }

    // Senarai acara berstatus CANCELLED untuk dipaparkan kepada Admin
    public List<Event> getCancelledEvents() throws SQLException {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT e.EVENT_ID, e.CATEGORY_ID, c.CATEGORY_NAME, e.CREATED_BY, "
                   + "e.CLUB_NAME, e.EVENT_NAME, e.DESCRIPTION, e.EVENT_DATE, e.VENUE, "
                   + "e.CAPACITY, e.AVAILABLE_TICKETS, e.STATUS "
                   + "FROM EVENTS e "
                   + "LEFT JOIN CATEGORIES c ON e.CATEGORY_ID = c.CATEGORY_ID "
                   + "WHERE UPPER(e.STATUS) = 'CANCELLED' "
                   + "ORDER BY e.EVENT_DATE DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToEvent(rs));
            }
        }
        return list;
    }

    // Admin memadam acara yang dibatalkan (bersihkan kehadiran & pendaftaran berkaitan dahulu)
    public boolean deleteCancelledEvent(int eventId) throws SQLException {
        String deleteAttSql = "DELETE FROM ATTENDANCE WHERE REGISTRATION_ID IN "
                            + "(SELECT REGISTRATION_ID FROM REGISTRATIONS WHERE EVENT_ID = ?)";
        String deleteRegSql = "DELETE FROM REGISTRATIONS WHERE EVENT_ID = ?";
        String deleteEvtSql = "DELETE FROM EVENTS WHERE EVENT_ID = ? AND UPPER(STATUS) = 'CANCELLED'";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psAtt = conn.prepareStatement(deleteAttSql)) {
                    psAtt.setInt(1, eventId);
                    psAtt.executeUpdate();
                }
                try (PreparedStatement psReg = conn.prepareStatement(deleteRegSql)) {
                    psReg.setInt(1, eventId);
                    psReg.executeUpdate();
                }
                int rowsDeleted;
                try (PreparedStatement psEvt = conn.prepareStatement(deleteEvtSql)) {
                    psEvt.setInt(1, eventId);
                    rowsDeleted = psEvt.executeUpdate();
                }

                conn.commit();
                return rowsDeleted > 0;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private Event mapRowToEvent(ResultSet rs) throws SQLException {
        Event ev = new Event();
        ev.setEventId(rs.getInt("EVENT_ID"));
        ev.setCategoryId(rs.getInt("CATEGORY_ID"));
        ev.setCategoryName(rs.getString("CATEGORY_NAME"));
        ev.setCreatedBy(rs.getInt("CREATED_BY"));
        ev.setClubName(rs.getString("CLUB_NAME"));
        ev.setEventName(rs.getString("EVENT_NAME"));
        ev.setDescription(rs.getString("DESCRIPTION"));
        ev.setEventDate(rs.getTimestamp("EVENT_DATE"));
        ev.setVenue(rs.getString("VENUE"));
        ev.setCapacity(rs.getInt("CAPACITY"));
        ev.setAvailableTickets(rs.getInt("AVAILABLE_TICKETS"));
        ev.setStatus(rs.getString("STATUS"));
        return ev;
    }
}