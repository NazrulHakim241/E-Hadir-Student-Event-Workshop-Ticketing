package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import model.Registration;
import util.DBConnection;

public class RegistrationDAO {

    // Jana kod tiket unik untuk setiap pendaftaran
    private String generateTicketCode(int eventId, int userId) {
        String shortUuid = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "EHD-" + eventId + "-" + userId + "-" + shortUuid;
    }

    // Semak sama ada pelajar sudah mendaftar acara ini (CONFIRMED atau WAITLISTED)
    public boolean isAlreadyRegistered(int userId, int eventId) throws SQLException {
        String sql = "SELECT REGISTRATION_ID FROM REGISTRATIONS "
                   + "WHERE USER_ID = ? AND EVENT_ID = ? AND UPPER(STATUS) IN ('CONFIRMED', 'WAITLISTED')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, eventId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Daftar acara: tolak 1 tiket jika AVAILABLE_TICKETS > 0; jika 0, masuk WAITLISTED
    public Registration registerForEvent(int userId, int eventId) throws SQLException {
        String lockEventSql = "SELECT AVAILABLE_TICKETS, STATUS FROM EVENTS WHERE EVENT_ID = ?";
        String decrementTicketSql = "UPDATE EVENTS SET AVAILABLE_TICKETS = AVAILABLE_TICKETS - 1 "
                                  + "WHERE EVENT_ID = ? AND AVAILABLE_TICKETS > 0";
        String nextWaitlistSql = "SELECT COALESCE(MAX(WAITLIST_ORDER), 0) + 1 AS NEXT_ORDER "
                               + "FROM REGISTRATIONS WHERE EVENT_ID = ? AND UPPER(STATUS) = 'WAITLISTED'";
        String insertRegSql = "INSERT INTO REGISTRATIONS (USER_ID, EVENT_ID, TICKET_CODE, STATUS, WAITLIST_ORDER) "
                            + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int availableTickets;
                String eventStatus;

                try (PreparedStatement psLock = conn.prepareStatement(lockEventSql)) {
                    psLock.setInt(1, eventId);
                    try (ResultSet rs = psLock.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return null;
                        }
                        availableTickets = rs.getInt("AVAILABLE_TICKETS");
                        eventStatus = rs.getString("STATUS");
                    }
                }

                if ("CANCELLED".equalsIgnoreCase(eventStatus) || "COMPLETED".equalsIgnoreCase(eventStatus)) {
                    conn.rollback();
                    return null;
                }

                String regStatus;
                int waitlistOrder = 0;

                if (availableTickets > 0) {
                    int updatedRows;
                    try (PreparedStatement psDec = conn.prepareStatement(decrementTicketSql)) {
                        psDec.setInt(1, eventId);
                        updatedRows = psDec.executeUpdate();
                    }
                    if (updatedRows == 0) {
                        conn.rollback();
                        return null;
                    }
                    regStatus = "CONFIRMED";
                } else {
                    regStatus = "WAITLISTED";
                    try (PreparedStatement psOrder = conn.prepareStatement(nextWaitlistSql)) {
                        psOrder.setInt(1, eventId);
                        try (ResultSet rsOrder = psOrder.executeQuery()) {
                            if (rsOrder.next()) {
                                waitlistOrder = rsOrder.getInt("NEXT_ORDER");
                            }
                        }
                    }
                }

                String ticketCode = generateTicketCode(eventId, userId);

                try (PreparedStatement psIns = conn.prepareStatement(insertRegSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    psIns.setInt(1, userId);
                    psIns.setInt(2, eventId);
                    psIns.setString(3, ticketCode);
                    psIns.setString(4, regStatus);
                    psIns.setInt(5, waitlistOrder);
                    psIns.executeUpdate();

                    Registration reg = new Registration();
                    try (ResultSet keys = psIns.getGeneratedKeys()) {
                        if (keys.next()) {
                            reg.setRegistrationId(keys.getInt(1));
                        }
                    }
                    reg.setUserId(userId);
                    reg.setEventId(eventId);
                    reg.setTicketCode(ticketCode);
                    reg.setStatus(regStatus);
                    reg.setWaitlistOrder(waitlistOrder);

                    conn.commit();
                    return reg;
                }
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Batalkan pendaftaran: jika CONFIRMED, naik taraf automatik pemohon WAITLISTED terawal; jika tiada waitlist, pulangkan 1 tiket
    public boolean cancelRegistration(int registrationId, int userId) throws SQLException {
        String getRegSql = "SELECT EVENT_ID, STATUS FROM REGISTRATIONS WHERE REGISTRATION_ID = ? AND USER_ID = ?";
        String markCancelledSql = "UPDATE REGISTRATIONS SET STATUS = 'CANCELLED', WAITLIST_ORDER = 0 "
                              + "WHERE REGISTRATION_ID = ?";
        String findEarliestWaitlistSql = "SELECT REGISTRATION_ID FROM REGISTRATIONS "
                                     + "WHERE EVENT_ID = ? AND UPPER(STATUS) = 'WAITLISTED' "
                                     + "ORDER BY WAITLIST_ORDER ASC, REGISTRATION_DATE ASC, REGISTRATION_ID ASC";
        String promoteWaitlistSql = "UPDATE REGISTRATIONS SET STATUS = 'CONFIRMED', WAITLIST_ORDER = 0 "
                                + "WHERE REGISTRATION_ID = ?";
        String returnTicketSql = "UPDATE EVENTS SET AVAILABLE_TICKETS = AVAILABLE_TICKETS + 1 "
                               + "WHERE EVENT_ID = ? AND AVAILABLE_TICKETS < CAPACITY";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int eventId;
                String currentStatus;

                try (PreparedStatement psGet = conn.prepareStatement(getRegSql)) {
                    psGet.setInt(1, registrationId);
                    psGet.setInt(2, userId);
                    try (ResultSet rs = psGet.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        eventId = rs.getInt("EVENT_ID");
                        currentStatus = rs.getString("STATUS");
                    }
                }

                if ("CANCELLED".equalsIgnoreCase(currentStatus)) {
                    conn.rollback();
                    return false;
                }

                try (PreparedStatement psCancel = conn.prepareStatement(markCancelledSql)) {
                    psCancel.setInt(1, registrationId);
                    psCancel.executeUpdate();
                }

                if ("CONFIRMED".equalsIgnoreCase(currentStatus)) {
                    Integer nextRegId = null;
                    try (PreparedStatement psWait = conn.prepareStatement(findEarliestWaitlistSql)) {
                        psWait.setInt(1, eventId);
                        try (ResultSet rsWait = psWait.executeQuery()) {
                            if (rsWait.next()) {
                                nextRegId = rsWait.getInt("REGISTRATION_ID");
                            }
                        }
                    }

                    if (nextRegId != null) {
                        try (PreparedStatement psPromo = conn.prepareStatement(promoteWaitlistSql)) {
                            psPromo.setInt(1, nextRegId);
                            psPromo.executeUpdate();
                        }
                    } else {
                        try (PreparedStatement psRet = conn.prepareStatement(returnTicketSql)) {
                            psRet.setInt(1, eventId);
                            psRet.executeUpdate();
                        }
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Dapatkan senarai pendaftaran milik seorang pelajar
    public List<Registration> getRegistrationsByUser(int userId) throws SQLException {
        List<Registration> list = new ArrayList<>();
        String sql = "SELECT r.REGISTRATION_ID, r.USER_ID, u.FULL_NAME AS STUDENT_NAME, u.STUDENT_ID, "
                   + "r.EVENT_ID, e.EVENT_NAME, r.TICKET_CODE, r.REGISTRATION_DATE, r.STATUS, r.WAITLIST_ORDER "
                   + "FROM REGISTRATIONS r "
                   + "JOIN USERS u ON r.USER_ID = u.USER_ID "
                   + "JOIN EVENTS e ON r.EVENT_ID = e.EVENT_ID "
                   + "WHERE r.USER_ID = ? "
                   + "ORDER BY r.REGISTRATION_DATE DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToRegistration(rs));
                }
            }
        }
        return list;
    }

    // Dapatkan senarai pendaftaran bagi sesuatu acara (untuk jawatankuasa / kehadiran)
    public List<Registration> getRegistrationsByEvent(int eventId) throws SQLException {
        List<Registration> list = new ArrayList<>();
        String sql = "SELECT r.REGISTRATION_ID, r.USER_ID, u.FULL_NAME AS STUDENT_NAME, u.STUDENT_ID, "
                   + "r.EVENT_ID, e.EVENT_NAME, r.TICKET_CODE, r.REGISTRATION_DATE, r.STATUS, r.WAITLIST_ORDER "
                   + "FROM REGISTRATIONS r "
                   + "JOIN USERS u ON r.USER_ID = u.USER_ID "
                   + "JOIN EVENTS e ON r.EVENT_ID = e.EVENT_ID "
                   + "WHERE r.EVENT_ID = ? "
                   + "ORDER BY r.REGISTRATION_ID ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToRegistration(rs));
                }
            }
        }
        return list;
    }

    // Kemas kini status kehadiran dalam jadual ATTENDANCE
    public boolean saveAttendance(int registrationId, String attendanceStatus) throws SQLException {
        String updateSql = "UPDATE ATTENDANCE SET ATTENDANCE_STATUS = ?, CHECK_IN_TIME = ? WHERE REGISTRATION_ID = ?";
        String insertSql = "INSERT INTO ATTENDANCE (REGISTRATION_ID, ATTENDANCE_STATUS, CHECK_IN_TIME) VALUES (?, ?, ?)";
        Timestamp now = new Timestamp(System.currentTimeMillis());

        try (Connection conn = DBConnection.getConnection()) {
            int updated;
            try (PreparedStatement psUpd = conn.prepareStatement(updateSql)) {
                psUpd.setString(1, attendanceStatus.trim().toUpperCase());
                psUpd.setTimestamp(2, now);
                psUpd.setInt(3, registrationId);
                updated = psUpd.executeUpdate();
            }

            if (updated > 0) {
                return true;
            }

            try (PreparedStatement psIns = conn.prepareStatement(insertSql)) {
                psIns.setInt(1, registrationId);
                psIns.setString(2, attendanceStatus.trim().toUpperCase());
                psIns.setTimestamp(3, now);
                return psIns.executeUpdate() > 0;
            }
        }
    }

    private Registration mapRowToRegistration(ResultSet rs) throws SQLException {
        Registration reg = new Registration();
        reg.setRegistrationId(rs.getInt("REGISTRATION_ID"));
        reg.setUserId(rs.getInt("USER_ID"));
        reg.setStudentName(rs.getString("STUDENT_NAME"));
        reg.setStudentId(rs.getString("STUDENT_ID"));
        reg.setEventId(rs.getInt("EVENT_ID"));
        reg.setEventName(rs.getString("EVENT_NAME"));
        reg.setTicketCode(rs.getString("TICKET_CODE"));
        reg.setRegistrationDate(rs.getTimestamp("REGISTRATION_DATE"));
        reg.setStatus(rs.getString("STATUS"));
        reg.setWaitlistOrder(rs.getInt("WAITLIST_ORDER"));
        return reg;
    }
}