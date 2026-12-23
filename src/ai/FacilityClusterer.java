package ai;

import service.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * FacilityClusterer:
 * Unsupervised Machine Learning (K-Means Clustering, k=3)
 * Segregates campus facilities into operational clusters based on capacity,
 * historical booking velocity, and average reservation duration.
 */
public class FacilityClusterer {

    public static class FacilityPoint {
        public int resourceId;
        public String name;
        public String type;
        public double capacity;
        public double bookingCount;
        public double avgDurationMinutes;
        public int assignedCluster = -1;

        public FacilityPoint(int resourceId, String name, String type, double capacity, double bookingCount, double avgDurationMinutes) {
            this.resourceId = resourceId;
            this.name = name;
            this.type = type;
            this.capacity = capacity;
            this.bookingCount = bookingCount;
            this.avgDurationMinutes = avgDurationMinutes;
        }
    }

    public static class ClusterSummary {
        public int clusterId;
        public String name;
        public String description;
        public String colorHex;
        public int facilityCount;
        public double centroidCapacity;
        public double centroidBookings;
        public List<String> memberNames = new ArrayList<>();

        public ClusterSummary(int id, String name, String desc, String color) {
            this.clusterId = id;
            this.name = name;
            this.description = desc;
            this.colorHex = color;
        }
    }

    public List<ClusterSummary> runClustering() {
        List<FacilityPoint> points = loadFacilityData();
        if (points.isEmpty()) return new ArrayList<>();

        int k = 3;
        double[][] centroids = new double[k][3];

        // Normalization bounds
        double maxCap = 1, maxCount = 1, maxDur = 1;
        for (FacilityPoint p : points) {
            if (p.capacity > maxCap) maxCap = p.capacity;
            if (p.bookingCount > maxCount) maxCount = p.bookingCount;
            if (p.avgDurationMinutes > maxDur) maxDur = p.avgDurationMinutes;
        }

        // Initialize centroids using K-Means++ inspired spread
        centroids[0] = new double[]{40.0 / maxCap, 12.0 / maxCount, 60.0 / maxDur};
        centroids[1] = new double[]{200.0 / maxCap, 4.0 / maxCount, 120.0 / maxDur};
        centroids[2] = new double[]{60.0 / maxCap, 8.0 / maxCount, 55.0 / maxDur};

        // K-Means Iteration Loop
        boolean changed = true;
        int iter = 0;
        while (changed && iter < 100) {
            changed = false;
            iter++;

            // 1. Assign each point to closest centroid
            for (FacilityPoint p : points) {
                double pCap = p.capacity / maxCap;
                double pCnt = p.bookingCount / maxCount;
                double pDur = p.avgDurationMinutes / maxDur;

                int bestCluster = 0;
                double minDist = Double.MAX_VALUE;

                for (int c = 0; c < k; c++) {
                    double d = Math.pow(pCap - centroids[c][0], 2) +
                               Math.pow(pCnt - centroids[c][1], 2) +
                               Math.pow(pDur - centroids[c][2], 2);
                    if (d < minDist) {
                        minDist = d;
                        bestCluster = c;
                    }
                }

                if (p.assignedCluster != bestCluster) {
                    p.assignedCluster = bestCluster;
                    changed = true;
                }
            }

            // 2. Recompute centroids
            for (int c = 0; c < k; c++) {
                double sumCap = 0, sumCnt = 0, sumDur = 0;
                int count = 0;
                for (FacilityPoint p : points) {
                    if (p.assignedCluster == c) {
                        sumCap += (p.capacity / maxCap);
                        sumCnt += (p.bookingCount / maxCount);
                        sumDur += (p.avgDurationMinutes / maxDur);
                        count++;
                    }
                }
                if (count > 0) {
                    centroids[c][0] = sumCap / count;
                    centroids[c][1] = sumCnt / count;
                    centroids[c][2] = sumDur / count;
                }
            }
        }

        // Build presentation clusters
        ClusterSummary[] clusters = new ClusterSummary[k];
        clusters[0] = new ClusterSummary(0, "Cluster A: High-Velocity Tech Labs",
                "High request frequency, 30-50 seats, dense technology demands", "#2563EB");
        clusters[1] = new ClusterSummary(1, "Cluster B: Mass Assembly Halls",
                "High capacity (100-250+ seats), symposiums and keynote convocations", "#7C3AED");
        clusters[2] = new ClusterSummary(2, "Cluster C: Core Academic Classrooms",
                "Balanced 45-80 seats, routine daily scholastic lectures", "#059669");

        for (FacilityPoint p : points) {
            int c = Math.max(0, Math.min(k - 1, p.assignedCluster));
            clusters[c].memberNames.add(p.name + " (" + (int) p.capacity + " seats)");
            clusters[c].facilityCount++;
            clusters[c].centroidCapacity += p.capacity;
            clusters[c].centroidBookings += p.bookingCount;
        }

        List<ClusterSummary> result = new ArrayList<>();
        for (ClusterSummary cs : clusters) {
            if (cs.facilityCount > 0) {
                cs.centroidCapacity = Math.round(cs.centroidCapacity / cs.facilityCount);
                cs.centroidBookings = Math.round(cs.centroidBookings / cs.facilityCount * 10.0) / 10.0;
            }
            result.add(cs);
        }

        return result;
    }

    private List<FacilityPoint> loadFacilityData() {
        List<FacilityPoint> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT r.resource_id, r.resource_name, r.resource_type, r.capacity, " +
                           "COUNT(b.booking_id) AS booking_count, " +
                           "COALESCE(AVG(TIMESTAMPDIFF(MINUTE, b.start_time, b.end_time)), 60) AS avg_duration " +
                           "FROM resources r " +
                           "LEFT JOIN bookings b ON r.resource_id = b.resource_id " +
                           "GROUP BY r.resource_id, r.resource_name, r.resource_type, r.capacity";

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);

            while (rs.next()) {
                list.add(new FacilityPoint(
                        rs.getInt("resource_id"),
                        rs.getString("resource_name"),
                        rs.getString("resource_type"),
                        rs.getInt("capacity"),
                        rs.getInt("booking_count"),
                        rs.getDouble("avg_duration")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
