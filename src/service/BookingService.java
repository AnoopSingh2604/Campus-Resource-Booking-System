package service;

import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class BookingService {

    public static class ConflictInfo {
        public final boolean hasConflict;
        public final String teacherName;
        public final String startTime;
        public final String endTime;
        public final String status;

        public ConflictInfo(boolean hasConflict, String teacherName, String startTime, String endTime, String status) {
            this.hasConflict = hasConflict;
            this.teacherName = teacherName;
            this.startTime = startTime;
            this.endTime = endTime;
            this.status = status;
        }

        public static ConflictInfo noConflict() {
            return new ConflictInfo(false, "", "", "", "");
        }
    }

    public static class AlternativeSlot {
        public final String startTime;
        public final String endTime;

        public AlternativeSlot(String startTime, String endTime) {
            this.startTime = startTime;
            this.endTime = endTime;
        }

        @Override
        public String toString() {
            return startTime.substring(0, 5) + " - " + endTime.substring(0, 5);
        }
    }

    public static class ResourceInfo {
        public final int resourceId;
        public final String name;
        public final String type;
        public final int capacity;

        public ResourceInfo(int resourceId, String name, String type, int capacity) {
            this.resourceId = resourceId;
            this.name = name;
            this.type = type;
            this.capacity = capacity;
        }
    }

    public boolean isAvailable(int resourceId, String date, String startTime, String endTime) throws SQLException {
        String query = "SELECT COUNT(*) FROM bookings WHERE resource_id = ? AND booking_date = ? " +
                       "AND status IN ('PENDING','APPROVED') " +
                       "AND (start_time < ? AND end_time > ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, resourceId);
            ps.setString(2, date);
            ps.setString(3, endTime);
            ps.setString(4, startTime);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) == 0;
                }
            }
        }
        return false;
    }

    public ConflictInfo getConflictDetails(int resourceId, String date, String startTime, String endTime) throws SQLException {
        String query = "SELECT b.start_time, b.end_time, b.status, u.name AS teacher_name " +
                       "FROM bookings b " +
                       "LEFT JOIN users u ON b.teacher_id = u.id " +
                       "WHERE b.resource_id = ? AND b.booking_date = ? " +
                       "AND b.status IN ('PENDING','APPROVED') " +
                       "AND (b.start_time < ? AND b.end_time > ?) " +
                       "LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, resourceId);
            ps.setString(2, date);
            ps.setString(3, endTime);
            ps.setString(4, startTime);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ConflictInfo(true,
                            rs.getString("teacher_name") != null ? rs.getString("teacher_name") : "Faculty Member",
                            rs.getString("start_time"),
                            rs.getString("end_time"),
                            rs.getString("status"));
                }
            }
        }
        return ConflictInfo.noConflict();
    }

    public boolean createBooking(int teacherId, int resourceId, String date, String startTime, String endTime) throws SQLException {
        if (!isAvailable(resourceId, date, startTime, endTime)) {
            System.out.println("Sorry, room is already booked at this time!");
            return false;
        }

        String insertQuery = "INSERT INTO bookings (teacher_id, resource_id, booking_date, start_time, end_time, status) " +
                             "VALUES (?, ?, ?, ?, ?, 'PENDING')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(insertQuery)) {
            ps.setInt(1, teacherId);
            ps.setInt(2, resourceId);
            ps.setString(3, date);
            ps.setString(4, startTime);
            ps.setString(5, endTime);

            int rowsInserted = ps.executeUpdate();
            return rowsInserted > 0;
        }
    }

    public List<AlternativeSlot> findAlternativeSlots(int resourceId, String date) {
        List<AlternativeSlot> slots = new ArrayList<>();
        int[][] standardHours = {
            {9, 10}, {10, 11}, {11, 12}, {12, 13}, {13, 14}, {14, 15}, {15, 16}, {16, 17}, {17, 18}
        };

        for (int[] slot : standardHours) {
            String s = String.format("%02d:00:00", slot[0]);
            String e = String.format("%02d:00:00", slot[1]);
            try {
                if (isAvailable(resourceId, date, s, e)) {
                    slots.add(new AlternativeSlot(s, e));
                    if (slots.size() >= 3) break;
                }
            } catch (SQLException ignored) {
            }
        }
        return slots;
    }

    public List<ResourceInfo> findAlternativeRooms(String resourceType, int minCapacity, String date, String startTime, String endTime) {
        List<ResourceInfo> rooms = new ArrayList<>();
        String query = "SELECT resource_id, resource_name, resource_type, capacity FROM resources " +
                       "WHERE status = 'AVAILABLE' AND capacity >= ? " +
                       (resourceType != null && !resourceType.equalsIgnoreCase("Any") ? "AND resource_type = ? " : "") +
                       "ORDER BY capacity ASC LIMIT 5";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, Math.max(0, minCapacity - 10));
            if (resourceType != null && !resourceType.equalsIgnoreCase("Any")) {
                ps.setString(2, resourceType);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int rId = rs.getInt("resource_id");
                    if (isAvailable(rId, date, startTime, endTime)) {
                        rooms.add(new ResourceInfo(
                                rId,
                                rs.getString("resource_name"),
                                rs.getString("resource_type"),
                                rs.getInt("capacity")
                        ));
                    }
                }
            }
        } catch (SQLException ignored) {
        }
        return rooms;
    }

    public boolean cancelBooking(int bookingId, int teacherId, boolean isAdmin) throws SQLException {
        String sql = isAdmin ?
                "UPDATE bookings SET status = 'CANCELLED' WHERE booking_id = ?" :
                "UPDATE bookings SET status = 'CANCELLED' WHERE booking_id = ? AND teacher_id = ? AND status = 'PENDING'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            if (!isAdmin) {
                ps.setInt(2, teacherId);
            }
            return ps.executeUpdate() > 0;
        }
    }
}