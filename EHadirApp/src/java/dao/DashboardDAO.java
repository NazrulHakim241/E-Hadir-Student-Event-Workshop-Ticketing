package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import util.DBConnection;

public class DashboardDAO {

    public static class ClubStat {
        private int rank;
        private String clubName;
        private int turnoutCount;
        private int totalRegistrations;

        public int getRank() {
            return rank;
        }

        public void setRank(int rank) {
            this.rank = rank;
        }

        public String getClubName() {
            return clubName;
        }

        public void setClubName(String clubName) {
            this.clubName = clubName;
        }

        public int getTurnoutCount() {
            return turnoutCount;
        }

        public void setTurnoutCount(int turnoutCount) {
            this.turnoutCount = turnoutCount;
        }

        public int getTotalRegistrations() {
            return totalRegistrations;
        }

        public void setTotalRegistrations(int totalRegistrations) {
            this.totalRegistrations = totalRegistrations;
        }
    }

    public static class MonthlyStat {
        private String month;
        private int registrations;
        private int presentCount;
        private double engagementRate;

        public String getMonth() {
            return month;
        }

        public void setMonth(String month) {
            this.month = month;
        }

        public int getRegistrations() {
            return registrations;
        }

        public void setRegistrations(int registrations) {
            this.registrations = registrations;
        }

        public int getPresentCount() {
            return presentCount;
        }

        public void setPresentCount(int presentCount) {
            this.presentCount = presentCount;
        }

        public double getEngagementRate() {
            return engagementRate;
        }

        public void setEngagementRate(double engagementRate) {
            this.engagementRate = engagementRate;
        }
    }

    public static class VenueStat {
        private String venue;
        private int totalCapacity;
        private int usedSeats;
        private double utilizationRate;

        public String getVenue() {
            return venue;
        }

        public void setVenue(String venue) {
            this.venue = venue;
        }

        public int getTotalCapacity() {
            return totalCapacity;
        }

        public void setTotalCapacity(int totalCapacity) {
            this.totalCapacity = totalCapacity;
        }

        public int getUsedSeats() {
            return usedSeats;
        }

        public void setUsedSeats(int usedSeats) {
            this.usedSeats = usedSeats;
        }

        public double getUtilizationRate() {
            return utilizationRate;
        }

        public void setUtilizationRate(double utilizationRate) {
            this.utilizationRate = utilizationRate;
        }
    }

    public int getCount(String sql) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public Map<String, Integer> getSummaryStats() throws SQLException {
        Map<String, Integer> stats = new LinkedHashMap<String, Integer>();
        stats.put("totalEvents", getCount("SELECT COUNT(*) FROM EVENTS"));
        stats.put("upcomingEvents", getCount("SELECT COUNT(*) FROM EVENTS WHERE UPPER(STATUS) = 'UPCOMING'"));
        stats.put("totalRegistrations", getCount("SELECT COUNT(*) FROM REGISTRATIONS WHERE UPPER(STATUS) <> 'CANCELLED'"));
        stats.put("confirmedRegistrations", getCount("SELECT COUNT(*) FROM REGISTRATIONS WHERE UPPER(STATUS) = 'CONFIRMED'"));
        stats.put("waitlistedRegistrations", getCount("SELECT COUNT(*) FROM REGISTRATIONS WHERE UPPER(STATUS) = 'WAITLISTED'"));
        stats.put("presentCount", getCount("SELECT COUNT(*) FROM ATTENDANCE WHERE UPPER(ATTENDANCE_STATUS) = 'PRESENT'"));
        return stats;
    }

    public List<ClubStat> getTop5ClubsTurnout() throws SQLException {
        List<ClubStat> topClubs = new ArrayList<ClubStat>();
        String sql = "SELECT e.CLUB_NAME, "
                   + "COUNT(CASE WHEN UPPER(a.ATTENDANCE_STATUS) = 'PRESENT' THEN 1 END) AS TURNOUT_COUNT, "
                   + "COUNT(r.REGISTRATION_ID) AS TOTAL_REGISTRATIONS "
                   + "FROM EVENTS e "
                   + "LEFT JOIN REGISTRATIONS r ON e.EVENT_ID = r.EVENT_ID AND UPPER(r.STATUS) <> 'CANCELLED' "
                   + "LEFT JOIN ATTENDANCE a ON r.REGISTRATION_ID = a.REGISTRATION_ID "
                   + "GROUP BY e.CLUB_NAME "
                   + "ORDER BY TURNOUT_COUNT DESC, TOTAL_REGISTRATIONS DESC, e.CLUB_NAME ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int rank = 0;
            while (rs.next() && rank < 5) {
                rank++;
                ClubStat item = new ClubStat();
                item.setRank(rank);
                item.setClubName(rs.getString("CLUB_NAME"));
                item.setTurnoutCount(rs.getInt("TURNOUT_COUNT"));
                item.setTotalRegistrations(rs.getInt("TOTAL_REGISTRATIONS"));
                topClubs.add(item);
            }
        }
        return topClubs;
    }

    public List<MonthlyStat> getMonthlyEngagementRates() throws SQLException {
        List<MonthlyStat> monthlyList = new ArrayList<MonthlyStat>();
        String sql = "SELECT e.EVENT_DATE, r.REGISTRATION_ID, a.ATTENDANCE_STATUS "
                   + "FROM EVENTS e "
                   + "LEFT JOIN REGISTRATIONS r ON e.EVENT_ID = r.EVENT_ID AND UPPER(r.STATUS) <> 'CANCELLED' "
                   + "LEFT JOIN ATTENDANCE a ON r.REGISTRATION_ID = a.REGISTRATION_ID "
                   + "ORDER BY e.EVENT_DATE ASC";

        Map<String, int[]> groupedByMonth = new LinkedHashMap<String, int[]>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("EVENT_DATE");
                String monthKey = "Unknown";
                if (ts != null) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(ts);
                    int year = cal.get(Calendar.YEAR);
                    int month = cal.get(Calendar.MONTH) + 1;
                    monthKey = String.format("%04d-%02d", year, month);
                }

                int[] counts = groupedByMonth.get(monthKey);
                if (counts == null) {
                    counts = new int[]{0, 0};
                    groupedByMonth.put(monthKey, counts);
                }

                if (rs.getObject("REGISTRATION_ID") != null) {
                    counts[0]++;
                }

                String attStatus = rs.getString("ATTENDANCE_STATUS");
                if ("PRESENT".equalsIgnoreCase(attStatus)) {
                    counts[1]++;
                }
            }
        }

        for (Map.Entry<String, int[]> entry : groupedByMonth.entrySet()) {
            int regs = entry.getValue()[0];
            int present = entry.getValue()[1];
            double rate = (regs > 0) ? ((double) present / regs) * 100.0 : 0.0;

            MonthlyStat item = new MonthlyStat();
            item.setMonth(entry.getKey());
            item.setRegistrations(regs);
            item.setPresentCount(present);
            item.setEngagementRate(Math.round(rate * 10.0) / 10.0);
            monthlyList.add(item);
        }

        return monthlyList;
    }

    public List<VenueStat> getVenueUtilization() throws SQLException {
        List<VenueStat> venues = new ArrayList<VenueStat>();
        String sql = "SELECT e.VENUE, "
                   + "COALESCE(SUM(e.CAPACITY), 0) AS TOTAL_CAPACITY, "
                   + "COALESCE(SUM(CASE WHEN e.CAPACITY > e.AVAILABLE_TICKETS "
                   + "THEN (e.CAPACITY - e.AVAILABLE_TICKETS) ELSE 0 END), 0) AS USED_SEATS "
                   + "FROM EVENTS e "
                   + "WHERE UPPER(e.STATUS) <> 'CANCELLED' "
                   + "GROUP BY e.VENUE "
                   + "ORDER BY e.VENUE ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int totalCap = rs.getInt("TOTAL_CAPACITY");
                int usedSeats = rs.getInt("USED_SEATS");
                double utilizationPct = (totalCap > 0) ? ((double) usedSeats / totalCap) * 100.0 : 0.0;

                VenueStat item = new VenueStat();
                item.setVenue(rs.getString("VENUE"));
                item.setTotalCapacity(totalCap);
                item.setUsedSeats(usedSeats);
                item.setUtilizationRate(Math.round(utilizationPct * 10.0) / 10.0);
                venues.add(item);
            }
        }
        return venues;
    }
}