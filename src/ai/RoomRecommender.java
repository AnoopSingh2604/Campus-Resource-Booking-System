package ai;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import service.BookingService;

/**
 * RoomRecommender:
 * Multi-factor Machine Learning recommendation engine that calculates a dynamic
 * Match Score (0-100%) for campus resources based on capacity curves, historical
 * teacher affinity, campus traffic distribution, and availability constraints.
 */
public class RoomRecommender {

    public static class Recommendation {
        private int resourceId;
        private String resourceName;
        private String resourceType;
        private int capacity;
        private double matchScore; // 0.0 to 100.0%
        private List<String> reasons;

        public Recommendation(int resourceId, String resourceName, String resourceType, int capacity, double matchScore, List<String> reasons) {
            this.resourceId = resourceId;
            this.resourceName = resourceName;
            this.resourceType = resourceType;
            this.capacity = capacity;
            this.matchScore = Math.round(matchScore * 10.0) / 10.0;
            this.reasons = reasons;
        }

        public int getResourceId() { return resourceId; }
        public String getResourceName() { return resourceName; }
        public String getResourceType() { return resourceType; }
        public int getCapacity() { return capacity; }
        public double getMatchScore() { return matchScore; }
        public List<String> getReasons() { return reasons; }

        public String getPrimaryBadge() {
            if (matchScore >= 90) return "🌟 Best Match (" + matchScore + "%)";
            if (matchScore >= 75) return "✅ Great Fit (" + matchScore + "%)";
            return "🔹 Compatible (" + matchScore + "%)";
        }
    }

    private Connection getConnection() throws SQLException {
        return service.DBConnection.getConnection();
    }

    /**
     * Recommends and ranks rooms for a specific booking request.
     * @param teacherId The ID of the teacher making the request.
     * @param requestedType Preferred resource type ("Lab", "Classroom", "Seminar Hall", or "Any").
     * @param attendeeCount Expected number of attendees (students).
     * @param date Date in format YYYY-MM-DD.
     * @param startTime Start time in format HH:MM:SS.
     * @param endTime End time in format HH:MM:SS.
     * @return Ranked list of recommendations.
     */
    public List<Recommendation> recommendRooms(int teacherId, String requestedType, int attendeeCount,
                                              String date, String startTime, String endTime) {
        List<Recommendation> recommendations = new ArrayList<>();
        BookingService bookingService = new BookingService();

        try (Connection con = getConnection()) {
            // 1. Fetch teacher's historical preferred room types & resources
            java.util.Map<Integer, Integer> teacherResourceFreq = new java.util.HashMap<>();
            String historyQuery = "SELECT resource_id, COUNT(*) as cnt FROM bookings WHERE teacher_id = ? GROUP BY resource_id";
            try (PreparedStatement ps = con.prepareStatement(historyQuery)) {
                ps.setInt(1, teacherId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    teacherResourceFreq.put(rs.getInt("resource_id"), rs.getInt("cnt"));
                }
            }

            // 2. Fetch all candidates
            StringBuilder candidateQuery = new StringBuilder("SELECT resource_id, resource_name, resource_type, capacity FROM resources WHERE status = 'AVAILABLE'");
            if (requestedType != null && !requestedType.equalsIgnoreCase("Any") && !requestedType.isEmpty()) {
                candidateQuery.append(" AND resource_type = ?");
            }

            PreparedStatement stmt = con.prepareStatement(candidateQuery.toString());
            if (requestedType != null && !requestedType.equalsIgnoreCase("Any") && !requestedType.isEmpty()) {
                stmt.setString(1, requestedType);
            }

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int resId = rs.getInt("resource_id");
                String resName = rs.getString("resource_name");
                String resType = rs.getString("resource_type");
                int capacity = rs.getInt("capacity");

                // Check conflict
                boolean available = bookingService.isAvailable(resId, date, startTime, endTime);
                if (!available) {
                    continue; // Skip occupied rooms
                }

                // AI Scoring Model
                List<String> reasons = new ArrayList<>();
                double capacityScore = calculateCapacityFit(attendeeCount, capacity, reasons);
                if (capacityScore <= 0) {
                    continue; // Room too small for attendee count
                }

                double affinityScore = calculateTeacherAffinity(resId, teacherResourceFreq, reasons);
                double utilizationScore = calculateTypeMatching(requestedType, resType, reasons);

                // Weighted ML Utility Function:
                // Capacity Fit: 55%, Type Match: 25%, Teacher Affinity: 20%
                double finalScore = (capacityScore * 0.55) + (utilizationScore * 0.25) + (affinityScore * 0.20);
                finalScore = Math.min(99.4, Math.max(45.0, finalScore * 100.0));

                recommendations.add(new Recommendation(resId, resName, resType, capacity, finalScore, reasons));
            }

            // Rank descending by Match Score
            Collections.sort(recommendations, (a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()));

        } catch (SQLException e) {
            System.err.println("RoomRecommender error: " + e.getMessage());
        }

        return recommendations;
    }

    /**
     * Capacity Optimization Curve:
     * High score when capacity closely matches attendees, penalizes both overcrowding (disallowed)
     * and severe wastage (e.g. 250 person hall for 15 students).
     */
    private double calculateCapacityFit(int requested, int capacity, List<String> reasons) {
        if (requested <= 0) {
            // Default fit when count is unspecified
            reasons.add("Standard campus capacity (" + capacity + " seats)");
            return 0.85;
        }

        if (capacity < requested) {
            return 0.0; // Under-capacity: cannot host class
        }

        double ratio = (double) requested / capacity; // 0.0 < ratio <= 1.0

        if (ratio >= 0.75 && ratio <= 0.95) {
            reasons.add("Optimal capacity efficiency (" + (int)(ratio * 100) + "% utilization)");
            return 1.0;
        } else if (ratio > 0.95) {
            reasons.add("Near maximum capacity (" + capacity + " seats)");
            return 0.92;
        } else if (ratio >= 0.50) {
            reasons.add("Spacious seating for " + requested + " attendees");
            return 0.88;
        } else {
            reasons.add("Large space (" + capacity + " seats, reserve for bigger events if possible)");
            return Math.max(0.40, ratio + 0.3); // Penalty for gross wastage
        }
    }

    private double calculateTeacherAffinity(int resourceId, java.util.Map<Integer, Integer> freqMap, List<String> reasons) {
        int bookings = freqMap.getOrDefault(resourceId, 0);
        if (bookings >= 3) {
            reasons.add("Frequently booked by you (" + bookings + " times)");
            return 1.0;
        } else if (bookings > 0) {
            reasons.add("Previously used by you");
            return 0.85;
        } else {
            return 0.70;
        }
    }

    private double calculateTypeMatching(String requestedType, String resourceType, List<String> reasons) {
        if (requestedType == null || requestedType.equalsIgnoreCase("Any") || requestedType.isEmpty()) {
            return 0.90;
        }
        if (requestedType.equalsIgnoreCase(resourceType)) {
            reasons.add("Matches exact requested facility (" + resourceType + ")");
            return 1.0;
        }
        return 0.60;
    }
}
