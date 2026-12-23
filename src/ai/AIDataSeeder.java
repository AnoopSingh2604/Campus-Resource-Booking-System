package ai;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Random;

/**
 * AIDataSeeder:
 * Ensures the database contains realistic campus resources (Labs, Lecture Halls,
 * Classrooms, Seminar Rooms) and historical booking records so that AI & Machine
 * Learning models have sufficient data for training, regression, and recommendations.
 */
public class AIDataSeeder {

    private static Connection getConnection() throws SQLException {
        return service.DBConnection.getConnection();
    }

    public static void seedIfNeeded() {
        try (Connection con = getConnection()) {
            // Check if resources exist
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM resources");
            rs.next();
            int resourceCount = rs.getInt(1);

            if (resourceCount < 20) {
                seedResources(con);
            }

            // Check bookings count
            rs = stmt.executeQuery("SELECT COUNT(*) FROM bookings");
            rs.next();
            int bookingCount = rs.getInt(1);

            if (bookingCount < 20) {
                seedHistoricalBookings(con);
            }

        } catch (SQLException e) {
            System.err.println("AIDataSeeder notice: " + e.getMessage());
        }
    }

    private static void seedResources(Connection con) throws SQLException {
        String insertSQL = "INSERT INTO resources (resource_name, resource_type, capacity, status) VALUES (?, ?, ?, ?)";
        String checkSQL = "SELECT COUNT(*) FROM resources WHERE resource_name = ?";
        PreparedStatement checkPs = con.prepareStatement(checkSQL);
        PreparedStatement ps = con.prepareStatement(insertSQL);

        Object[][] resources = {
            // Labs
            {"Computer Lab 101", "Lab", 45, "AVAILABLE"},
            {"AI & Robotics Lab", "Lab", 35, "AVAILABLE"},
            {"Electronics & IoT Lab", "Lab", 40, "AVAILABLE"},
            {"Cloud Computing & DevOps Center", "Lab", 50, "AVAILABLE"},
            {"Cybersecurity & Forensics Lab", "Lab", 35, "AVAILABLE"},
            {"Data Science & ML Research Lab", "Lab", 40, "AVAILABLE"},
            {"Apple Mac Design & Multimedia Studio", "Lab", 30, "AVAILABLE"},
            {"Mechanical CAD/CAM Simulation Lab", "Lab", 40, "AVAILABLE"},
            {"Physics Optics & Photonics Lab", "Lab", 30, "AVAILABLE"},
            {"Chemistry & Materials Research Lab", "Lab", 30, "AVAILABLE"},
            {"Electrical Machines & Power Systems Lab", "Lab", 35, "AVAILABLE"},
            {"Campus Startup & Incubation Cell", "Lab", 40, "AVAILABLE"},

            // Classrooms & Lecture Halls
            {"Lecture Hall 201", "Classroom", 80, "AVAILABLE"},
            {"Lecture Hall 202", "Classroom", 75, "AVAILABLE"},
            {"Classroom 301", "Classroom", 50, "AVAILABLE"},
            {"Classroom 302", "Classroom", 45, "AVAILABLE"},
            {"Smart Classroom 401 (Block A)", "Classroom", 60, "AVAILABLE"},
            {"Smart Classroom 402 (Block A)", "Classroom", 60, "AVAILABLE"},
            {"Mathematics & Stats Room 204", "Classroom", 55, "AVAILABLE"},
            {"Lecture Theatre 301 (Tiered)", "Classroom", 90, "AVAILABLE"},
            {"Lecture Theatre 302 (Tiered)", "Classroom", 85, "AVAILABLE"},
            {"Central Library Collaborative Zone", "Classroom", 50, "AVAILABLE"},

            // Seminar Halls & Auditoriums
            {"Auditorium - Main Campus", "Seminar Hall", 250, "AVAILABLE"},
            {"Seminar Hall B", "Seminar Hall", 120, "AVAILABLE"},
            {"Swami Vivekananda Convention Hall", "Seminar Hall", 250, "AVAILABLE"},
            {"Dr. APJ Abdul Kalam Memorial Hall", "Seminar Hall", 180, "AVAILABLE"},
            {"Open Air Amphitheatre", "Seminar Hall", 150, "AVAILABLE"},
            {"Moot Court Hall (Law Faculty)", "Seminar Hall", 65, "AVAILABLE"},

            // Conference & Meeting Rooms
            {"Executive Conference Room", "Conference Room", 25, "AVAILABLE"},
            {"Faculty Syndicate Room 1", "Conference Room", 20, "AVAILABLE"},
            {"Faculty Syndicate Room 2", "Conference Room", 20, "AVAILABLE"},
            {"Research Scholars Colloquium Room", "Conference Room", 15, "AVAILABLE"},
            {"International Affairs Conference Suite", "Conference Room", 30, "AVAILABLE"}
        };

        for (Object[] r : resources) {
            checkPs.setString(1, (String) r[0]);
            ResultSet rs = checkPs.executeQuery();
            rs.next();
            if (rs.getInt(1) == 0) {
                ps.setString(1, (String) r[0]);
                ps.setString(2, (String) r[1]);
                ps.setInt(3, (int) r[2]);
                ps.setString(4, (String) r[3]);
                ps.executeUpdate();
            }
        }
        System.out.println("AIDataSeeder: Seeded campus resources catalog.");
    }

    private static void seedHistoricalBookings(Connection con) throws SQLException {
        // Ensure we have at least 2 teachers
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT id FROM users WHERE role = 'TEACHER'");
        java.util.List<Integer> teacherIds = new java.util.ArrayList<>();
        while (rs.next()) {
            teacherIds.add(rs.getInt(1));
        }

        if (teacherIds.isEmpty()) {
            // Seed a sample teacher if none exists
            st.executeUpdate("INSERT INTO users (name, email, password, role) VALUES " +
                    "('Dr. Sharma', 'sharma@gehu.ac.in', 'c4ca4238a0b923820dcc509a6f75849b', 'TEACHER')," +
                    "('Prof. Verma', 'verma@gehu.ac.in', 'c4ca4238a0b923820dcc509a6f75849b', 'TEACHER')");
            rs = st.executeQuery("SELECT id FROM users WHERE role = 'TEACHER'");
            while (rs.next()) teacherIds.add(rs.getInt(1));
        }

        // Get resource IDs
        rs = st.executeQuery("SELECT resource_id FROM resources");
        java.util.List<Integer> resourceIds = new java.util.ArrayList<>();
        while (rs.next()) {
            resourceIds.add(rs.getInt(1));
        }

        if (resourceIds.isEmpty()) return;

        Random rand = new Random(42); // Deterministic seed for reproducible ML training
        LocalDate today = LocalDate.now();

        String insertBooking = "INSERT INTO bookings (teacher_id, resource_id, booking_date, start_time, end_time, status) " +
                               "VALUES (?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(insertBooking);

        String[] statuses = {"APPROVED", "APPROVED", "APPROVED", "REJECTED", "CANCELLED"};
        int[] startHours = {9, 10, 11, 12, 14, 15, 16};

        // Generate past 45 days of realistic booking history
        for (int i = 1; i <= 60; i++) {
            int daysAgo = rand.nextInt(45) + 1;
            LocalDate bookingDate = today.minusDays(daysAgo);

            // Skip Sundays for realistic university schedule
            if (bookingDate.getDayOfWeek() == java.time.DayOfWeek.SUNDAY) {
                bookingDate = bookingDate.minusDays(1);
            }

            int teacherId = teacherIds.get(rand.nextInt(teacherIds.size()));
            int resourceId = resourceIds.get(rand.nextInt(resourceIds.size()));
            int startHour = startHours[rand.nextInt(startHours.length)];
            int duration = (rand.nextDouble() < 0.7) ? 1 : 2; // 1 or 2 hours
            int endHour = startHour + duration;

            String startTime = String.format("%02d:00:00", startHour);
            String endTime = String.format("%02d:00:00", endHour);
            String status = statuses[rand.nextInt(statuses.length)];

            ps.setInt(1, teacherId);
            ps.setInt(2, resourceId);
            ps.setDate(3, java.sql.Date.valueOf(bookingDate));
            ps.setTime(4, java.sql.Time.valueOf(startTime));
            ps.setTime(5, java.sql.Time.valueOf(endTime));
            ps.setString(6, status);
            ps.executeUpdate();
        }

        // Add 2 realistic pending requests for the future
        LocalDate tomorrow = today.plusDays(1);
        ps.setInt(1, teacherIds.get(0));
        ps.setInt(2, resourceIds.get(0));
        ps.setDate(3, java.sql.Date.valueOf(tomorrow));
        ps.setTime(4, java.sql.Time.valueOf("10:00:00"));
        ps.setTime(5, java.sql.Time.valueOf("11:30:00"));
        ps.setString(6, "PENDING");
        ps.executeUpdate();

        if (resourceIds.size() > 7) {
            ps.setInt(1, teacherIds.get(teacherIds.size() - 1));
            ps.setInt(2, resourceIds.get(7)); // Auditorium
            ps.setDate(3, java.sql.Date.valueOf(tomorrow.plusDays(1)));
            ps.setTime(4, java.sql.Time.valueOf("14:00:00"));
            ps.setTime(5, java.sql.Time.valueOf("16:00:00"));
            ps.setString(6, "PENDING");
            ps.executeUpdate();
        }

        System.out.println("AIDataSeeder: Seeded realistic historical and pending bookings.");
    }
}
