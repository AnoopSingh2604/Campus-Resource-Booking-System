package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import ai.AIDataSeeder;
import ai.RoomRecommender;
import service.BookingService;
import service.DBConnection;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeacherDashboard extends JFrame {

    private int teacherId;
    private String teacherName;

    private CardLayout cardLayout;
    private JPanel mainContent;

    private static final String HOME_PANEL = "HOME";
    private static final String TIMETABLE_PANEL = "TIMETABLE";
    private static final String ROOMS_PANEL = "ROOMS";
    private static final String BOOKINGS_PANEL = "BOOKINGS";
    private static final String AI_RECOMMENDER_PANEL = "AI_RECOMMENDER";
    private static final String AI_ML_HUB_PANEL = "AI_ML_HUB";

    private AIMLHubPanel aimlHubPanel;

    private JTextField dateField, startField, endField;
    private DefaultTableModel roomsTableModel;
    private TableRowSorter<DefaultTableModel> roomsSorter;

    private DefaultTableModel myBookingsTableModel;
    private JTable myBookingsTable;
    private TableRowSorter<DefaultTableModel> myBookingsSorter;

    private JPanel homeStatsPanel;

    // AI Recommender fields
    private JComboBox<String> aiTypeCombo;
    private JTextField aiAttendeesField;
    private JTextField aiDateField, aiStartField, aiEndField;
    private DefaultTableModel aiRecommenderModel;
    private JTable aiRecommenderTable;
    private RoomRecommender roomRecommender = new RoomRecommender();
    private CampusTimetablePanel timetablePanel;

    public TeacherDashboard(int teacherId, String teacherName) {
        this.teacherId = teacherId;
        this.teacherName = teacherName;

        AIDataSeeder.seedIfNeeded();

        setTitle("Faculty Portal - " + teacherName);
        setSize(1060, 720);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(ThemeManager.getBackground());

        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildSideMenu(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        mainContent = new JPanel(cardLayout);
        mainContent.setBackground(ThemeManager.getBackground());

        mainContent.add(buildHomePanel(), HOME_PANEL);

        timetablePanel = new CampusTimetablePanel(teacherId);
        mainContent.add(timetablePanel, TIMETABLE_PANEL);

        mainContent.add(buildAIRecommenderPanel(), AI_RECOMMENDER_PANEL);
        mainContent.add(buildRoomsPanel(), ROOMS_PANEL);
        mainContent.add(buildMyBookingsPanel(), BOOKINGS_PANEL);

        aimlHubPanel = new AIMLHubPanel();
        mainContent.add(aimlHubPanel, AI_ML_HUB_PANEL);

        add(mainContent, BorderLayout.CENTER);

        cardLayout.show(mainContent, HOME_PANEL);

        ThemeManager.addThemeChangeListener(isDark -> {
            getContentPane().setBackground(ThemeManager.getBackground());
            mainContent.setBackground(ThemeManager.getBackground());
            repaint();
        });
    }

    // ===================== HEADER =====================
    private JPanel buildHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(ThemeManager.getPrimary());
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(14, 22, 14, 22));

        JLabel titleLabel = new JLabel("🏫  Graphic Era Hill University • Faculty Portal");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titleLabel.setForeground(Color.WHITE);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);

        JLabel userLabel = new JLabel("Faculty: " + teacherName);
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        userLabel.setForeground(ThemeManager.getAccent());

        JButton themeBtn = ThemeManager.createThemeToggleButton(this);

        rightPanel.add(userLabel);
        rightPanel.add(themeBtn);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);
        return headerPanel;
    }

    // ===================== SIDE MENU =====================
    private JPanel buildSideMenu() {
        JPanel sideMenu = new JPanel();
        sideMenu.setBackground(ThemeManager.getSurface());
        sideMenu.setLayout(new BoxLayout(sideMenu, BoxLayout.Y_AXIS));
        sideMenu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, ThemeManager.getBorder()),
                new EmptyBorder(16, 10, 16, 10)
        ));
        sideMenu.setPreferredSize(new Dimension(215, 0));

        JButton homeBtn = createMenuButton("🏠 Home Overview");
        JButton quickBookBtn = createMenuButton("⚡ Express Quick-Book");
        JButton timetableBtn = createMenuButton("📅 Campus Timetable");
        JButton aimlHubBtn = createMenuButton("🤖 AI/ML Command Hub");
        JButton aiRecommenderBtn = createMenuButton("🌟 AI Recommender");
        JButton aiChatBtn = createMenuButton("💬 Campus AI Assistant");
        JButton roomsBtn = createMenuButton("🔍 Check Availability");
        JButton bookBtn = createMenuButton("➕ Custom Reservation");
        JButton bookingsBtn = createMenuButton("📑 My Bookings");
        JButton logoutBtn = createMenuButton("🚪 Logout Session");
        logoutBtn.setBackground(new Color(185, 28, 28));

        sideMenu.add(homeBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(quickBookBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(timetableBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(aimlHubBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(aiRecommenderBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(aiChatBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(roomsBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(bookBtn);
        sideMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        sideMenu.add(bookingsBtn);
        sideMenu.add(Box.createVerticalGlue());
        sideMenu.add(logoutBtn);

        homeBtn.addActionListener(e -> {
            cardLayout.show(mainContent, HOME_PANEL);
            loadFacultyStats();
        });

        quickBookBtn.addActionListener(e -> {
            QuickBookingDialog dialog = new QuickBookingDialog(this, teacherId);
            dialog.setVisible(true);
            refreshMyBookings();
            loadFacultyStats();
        });

        timetableBtn.addActionListener(e -> {
            cardLayout.show(mainContent, TIMETABLE_PANEL);
            timetablePanel.refreshTimetable();
        });

        aimlHubBtn.addActionListener(e -> {
            cardLayout.show(mainContent, AI_ML_HUB_PANEL);
            aimlHubPanel.refreshAllMLData();
        });

        aiRecommenderBtn.addActionListener(e -> {
            cardLayout.show(mainContent, AI_RECOMMENDER_PANEL);
            runAIRecommendation();
        });

        aiChatBtn.addActionListener(e -> {
            AIAssistantDialog dialog = new AIAssistantDialog(this, teacherId, "TEACHER");
            dialog.setVisible(true);
        });

        roomsBtn.addActionListener(e -> {
            cardLayout.show(mainContent, ROOMS_PANEL);
            refreshRoomsTable();
        });

        bookBtn.addActionListener(e -> {
            BookingForm form = new BookingForm(teacherId);
            form.setVisible(true);
        });

        bookingsBtn.addActionListener(e -> {
            cardLayout.show(mainContent, BOOKINGS_PANEL);
            refreshMyBookings();
        });

        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to log out?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new Login().setVisible(true);
            }
        });

        return sideMenu;
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(195, 38));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(ThemeManager.getSurface());
        button.setForeground(ThemeManager.getTextPrimary());
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(8, 14, 8, 14));
        return button;
    }

    // ===================== HOME PANEL =====================
    private JPanel buildHomePanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(ThemeManager.getBackground());
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Welcome Header
        JPanel welcomeRow = new JPanel(new BorderLayout());
        welcomeRow.setOpaque(false);

        JLabel welcome = new JLabel(
            "<html><span style='font-size:18pt; font-weight:bold;'>Welcome back, " + teacherName + " 👋</span><br>"
            + "<span style='font-size:10pt; color:#64748B;'>Campus Smart Scheduling & AI Room Allocation Hub</span></html>"
        );
        welcomeRow.add(welcome, BorderLayout.WEST);
        panel.add(welcomeRow, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        // Stats Row
        homeStatsPanel = new JPanel(new GridLayout(1, 4, 14, 0));
        homeStatsPanel.setOpaque(false);
        homeStatsPanel.setMaximumSize(new Dimension(2000, 105));

        homeStatsPanel.add(createModernStatCard("My Total Bookings", "...", "📑", new Color(37, 99, 235)));
        homeStatsPanel.add(createModernStatCard("Pending Approval", "...", "⏳", new Color(217, 119, 6)));
        homeStatsPanel.add(createModernStatCard("Approved & Confirmed", "...", "✅", new Color(22, 101, 52)));
        homeStatsPanel.add(createModernStatCard("Available Facilities", "...", "🏢", new Color(13, 148, 136)));

        center.add(homeStatsPanel);
        center.add(Box.createRigidArea(new Dimension(0, 20)));

        // Feature Action Cards
        JPanel actionCards = new JPanel(new GridLayout(1, 4, 14, 0));
        actionCards.setOpaque(false);
        actionCards.setMaximumSize(new Dimension(2000, 130));

        actionCards.add(createActionCard("⚡ Express Quick-Book", "1-click reservation finder with automatic slot matching", "Quick Book Now", () -> {
            new QuickBookingDialog(this, teacherId).setVisible(true);
            refreshMyBookings();
            loadFacultyStats();
        }));

        actionCards.add(createActionCard("🤖 AI/ML Command Hub", "No-show risk, energy forecaster & K-Means clustering", "Open AI/ML Hub", () -> {
            cardLayout.show(mainContent, AI_ML_HUB_PANEL);
            aimlHubPanel.refreshAllMLData();
        }));

        actionCards.add(createActionCard("📅 Campus Timetable", "View room occupancy heatmap & click vacant slots to reserve", "Open Timetable", () -> {
            cardLayout.show(mainContent, TIMETABLE_PANEL);
            timetablePanel.refreshTimetable();
        }));

        actionCards.add(createActionCard("🌟 AI Room Recommender", "Machine Learning capacity fit scoring & clash check", "Find Best Match", () -> {
            cardLayout.show(mainContent, AI_RECOMMENDER_PANEL);
            runAIRecommendation();
        }));

        center.add(actionCards);

        panel.add(center, BorderLayout.CENTER);

        SwingUtilities.invokeLater(this::loadFacultyStats);

        return panel;
    }

    private JPanel createModernStatCard(String label, String value, String icon, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(8, 6));
        card.setBackground(ThemeManager.getSurface());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(accentColor);

        JLabel textLabel = new JLabel(label);
        textLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        textLabel.setForeground(ThemeManager.getTextSecondary());

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(valueLabel);
        textPanel.add(textLabel);

        card.add(iconLabel, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        card.putClientProperty("valueLabel", valueLabel);
        return card;
    }

    private JPanel createActionCard(String title, String desc, String btnText, Runnable action) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(ThemeManager.getSurface());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLbl.setForeground(ThemeManager.getTextPrimary());

        JLabel descLbl = new JLabel("<html><span style='color:#64748B; font-size:10pt;'>" + desc + "</span></html>");

        JButton btn = ThemeManager.createPrimaryButton(btnText);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.addActionListener(e -> action.run());

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titleLbl, BorderLayout.NORTH);
        top.add(descLbl, BorderLayout.CENTER);

        card.add(top, BorderLayout.CENTER);
        card.add(btn, BorderLayout.SOUTH);
        return card;
    }

    private void loadFacultyStats() {
        if (homeStatsPanel == null) return;

        try (Connection con = DBConnection.getConnection()) {
            int total = 0, pending = 0, approved = 0, resources = 0;

            PreparedStatement ps1 = con.prepareStatement("SELECT COUNT(*) FROM bookings WHERE teacher_id = ?");
            ps1.setInt(1, teacherId);
            ResultSet rs1 = ps1.executeQuery();
            if (rs1.next()) total = rs1.getInt(1);

            PreparedStatement ps2 = con.prepareStatement("SELECT COUNT(*) FROM bookings WHERE teacher_id = ? AND status = 'PENDING'");
            ps2.setInt(1, teacherId);
            ResultSet rs2 = ps2.executeQuery();
            if (rs2.next()) pending = rs2.getInt(1);

            PreparedStatement ps3 = con.prepareStatement("SELECT COUNT(*) FROM bookings WHERE teacher_id = ? AND status = 'APPROVED'");
            ps3.setInt(1, teacherId);
            ResultSet rs3 = ps3.executeQuery();
            if (rs3.next()) approved = rs3.getInt(1);

            Statement stmt = con.createStatement();
            ResultSet rs4 = stmt.executeQuery("SELECT COUNT(*) FROM resources WHERE status = 'AVAILABLE'");
            if (rs4.next()) resources = rs4.getInt(1);

            int[] vals = {total, pending, approved, resources};
            for (int i = 0; i < homeStatsPanel.getComponentCount(); i++) {
                JPanel card = (JPanel) homeStatsPanel.getComponent(i);
                JLabel valLbl = (JLabel) card.getClientProperty("valueLabel");
                if (valLbl != null) valLbl.setText(String.valueOf(vals[i]));
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // ===================== AI RECOMMENDER PANEL =====================
    private JPanel buildAIRecommenderPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(ThemeManager.getBackground());
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel headerWrap = new JPanel(new BorderLayout(8, 8));
        headerWrap.setOpaque(false);

        JLabel heading = new JLabel("🌟 AI Smart Room Recommender (Multi-Factor Fit Model)");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(ThemeManager.getTextPrimary());
        headerWrap.add(heading, BorderLayout.NORTH);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterRow.setOpaque(false);

        aiTypeCombo = new JComboBox<>(new String[]{"Any", "Lab", "Classroom", "Seminar Hall", "Conference Room"});
        aiAttendeesField = new JTextField("40", 4);
        aiDateField = new JTextField(java.time.LocalDate.now().toString(), 9);
        aiStartField = new JTextField("10:00:00", 6);
        aiEndField = new JTextField("11:00:00", 6);

        JButton runAiBtn = ThemeManager.createPrimaryButton("⚡ Run AI Matcher");
        runAiBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));

        filterRow.add(new JLabel("Type:"));
        filterRow.add(aiTypeCombo);
        filterRow.add(new JLabel("Students:"));
        filterRow.add(aiAttendeesField);
        filterRow.add(new JLabel("Date:"));
        filterRow.add(aiDateField);
        filterRow.add(new JLabel("Start:"));
        filterRow.add(aiStartField);
        filterRow.add(new JLabel("End:"));
        filterRow.add(aiEndField);
        filterRow.add(runAiBtn);

        headerWrap.add(filterRow, BorderLayout.SOUTH);
        panel.add(headerWrap, BorderLayout.NORTH);

        String[] columns = {"ID", "Resource Name", "Facility Type", "Capacity", "AI Match Score", "AI Diagnostics"};
        aiRecommenderModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        aiRecommenderTable = new JTable(aiRecommenderModel);
        ThemeManager.applyModernTableStyle(aiRecommenderTable);

        aiRecommenderTable.getColumnModel().getColumn(2).setCellRenderer(new StatusPillCellRenderer());
        aiRecommenderTable.getColumnModel().getColumn(4).setCellRenderer(new StatusPillCellRenderer());
        aiRecommenderTable.getColumnModel().getColumn(4).setPreferredWidth(140);
        aiRecommenderTable.getColumnModel().getColumn(5).setPreferredWidth(260);

        JScrollPane scrollPane = new JScrollPane(aiRecommenderTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                new EmptyBorder(0, 0, 0, 0)
        ));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomAction = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        bottomAction.setOpaque(false);

        JButton bookSelectedBtn = ThemeManager.createPrimaryButton("🚀 Book Selected AI Match Now");
        bookSelectedBtn.addActionListener(e -> bookSelectedAIRecommendation());

        bottomAction.add(bookSelectedBtn);
        panel.add(bottomAction, BorderLayout.SOUTH);

        runAiBtn.addActionListener(e -> runAIRecommendation());

        return panel;
    }

    private void runAIRecommendation() {
        if (aiRecommenderModel == null) return;
        aiRecommenderModel.setRowCount(0);

        String type = (String) aiTypeCombo.getSelectedItem();
        int attendees = 40;
        try { attendees = Integer.parseInt(aiAttendeesField.getText().trim()); } catch (Exception ignored) {}

        String date = aiDateField.getText().trim();
        String start = aiStartField.getText().trim();
        String end = aiEndField.getText().trim();

        List<RoomRecommender.Recommendation> recs = roomRecommender.recommendRooms(teacherId, type, attendees, date, start, end);

        if (recs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No available resources matching criteria on this slot.", "AI Recommender", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        for (RoomRecommender.Recommendation r : recs) {
            String diag = String.join("; ", r.getReasons());
            Object[] row = {
                r.getResourceId(),
                r.getResourceName(),
                r.getResourceType(),
                r.getCapacity() + " seats",
                r.getPrimaryBadge(),
                diag
            };
            aiRecommenderModel.addRow(row);
        }
    }

    private void bookSelectedAIRecommendation() {
        int row = aiRecommenderTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an AI recommended room from the table!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int resourceId = (int) aiRecommenderModel.getValueAt(row, 0);
        String roomName = (String) aiRecommenderModel.getValueAt(row, 1);
        String date = aiDateField.getText().trim();
        String start = aiStartField.getText().trim();
        String end = aiEndField.getText().trim();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirm booking for \"" + roomName + "\" on " + date + " from " + start + " to " + end + "?",
                "Confirm AI Booking", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            BookingService service = new BookingService();
            boolean success = service.createBooking(teacherId, resourceId, date, start, end);
            if (success) {
                ThemeManager.showToast(this, "Booking request submitted for " + roomName, ThemeManager.ToastType.SUCCESS);
                cardLayout.show(mainContent, BOOKINGS_PANEL);
                refreshMyBookings();
                loadFacultyStats();
            } else {
                JOptionPane.showMessageDialog(this, "Selected slot was just taken. Please choose another match.", "Conflict", JOptionPane.WARNING_MESSAGE);
                runAIRecommendation();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error booking resource: " + ex.getMessage());
        }
    }

    // ===================== AVAILABLE ROOMS PANEL =====================
    private JPanel buildRoomsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(ThemeManager.getBackground());
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel topWrap = new JPanel(new BorderLayout(8, 8));
        topWrap.setOpaque(false);

        JLabel heading = new JLabel("Campus Facility Availability Explorer");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(ThemeManager.getTextPrimary());

        JTextField searchField = new JTextField(14);
        searchField.putClientProperty("JTextField.placeholderText", "🔍 Live search rooms...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
            private void filter() {
                String q = searchField.getText().trim();
                if (q.isEmpty()) roomsSorter.setRowFilter(null);
                else roomsSorter.setRowFilter(RowFilter.regexFilter("(?i)" + q));
            }
        });

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterPanel.setOpaque(false);

        dateField = new JTextField(java.time.LocalDate.now().toString(), 9);
        startField = new JTextField("09:00:00", 6);
        endField = new JTextField("10:00:00", 6);
        JButton checkButton = ThemeManager.createPrimaryButton("🔍 Check Availability");

        filterPanel.add(new JLabel("Date:"));
        filterPanel.add(dateField);
        filterPanel.add(new JLabel("Start:"));
        filterPanel.add(startField);
        filterPanel.add(new JLabel("End:"));
        filterPanel.add(endField);
        filterPanel.add(checkButton);

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(heading, BorderLayout.WEST);
        headerRow.add(searchField, BorderLayout.EAST);

        topWrap.add(headerRow, BorderLayout.NORTH);
        topWrap.add(filterPanel, BorderLayout.SOUTH);
        panel.add(topWrap, BorderLayout.NORTH);

        String[] columns = {"ID", "Name", "Facility Type", "Capacity", "Availability"};
        roomsTableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };

        JTable table = new JTable(roomsTableModel);
        ThemeManager.applyModernTableStyle(table);

        roomsSorter = new TableRowSorter<>(roomsTableModel);
        table.setRowSorter(roomsSorter);

        table.getColumnModel().getColumn(2).setCellRenderer(new StatusPillCellRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusPillCellRenderer());

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                new EmptyBorder(0, 0, 0, 0)
        ));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        bottomPanel.setOpaque(false);

        JButton bookDirectBtn = ThemeManager.createPrimaryButton("📅 Book Selected Room");
        bookDirectBtn.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel == -1) {
                JOptionPane.showMessageDialog(this, "Please select a room from the table!");
                return;
            }
            int mRow = table.convertRowIndexToModel(sel);
            String rName = (String) roomsTableModel.getValueAt(mRow, 1);
            BookingForm form = new BookingForm(teacherId);
            form.prefillBooking(rName, dateField.getText().trim(), startField.getText().trim(), endField.getText().trim());
            form.setVisible(true);
        });

        bottomPanel.add(bookDirectBtn);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        checkButton.addActionListener(e -> refreshRoomsTable());

        return panel;
    }

    private void refreshRoomsTable() {
        roomsTableModel.setRowCount(0);
        String date = dateField.getText().trim();
        String start = startField.getText().trim();
        String end = endField.getText().trim();

        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT resource_id, resource_name, resource_type, capacity FROM resources WHERE status = 'AVAILABLE'";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            BookingService service = new BookingService();
            while (rs.next()) {
                int id = rs.getInt("resource_id");
                String name = rs.getString("resource_name");
                String type = rs.getString("resource_type");
                int capacity = rs.getInt("capacity");

                String availability;
                try {
                    boolean free = service.isAvailable(id, date, start, end);
                    availability = free ? "AVAILABLE" : "BOOKED";
                } catch (SQLException ex) {
                    availability = "UNKNOWN";
                }

                roomsTableModel.addRow(new Object[]{id, name, type, capacity, availability});
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    // ===================== MY BOOKINGS PANEL =====================
    private JPanel buildMyBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(ThemeManager.getBackground());
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel heading = new JLabel("My Campus Reservation History");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(ThemeManager.getTextPrimary());

        JTextField searchField = new JTextField(14);
        searchField.putClientProperty("JTextField.placeholderText", "🔍 Live search my bookings...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
            private void filter() {
                String q = searchField.getText().trim();
                if (q.isEmpty()) myBookingsSorter.setRowFilter(null);
                else myBookingsSorter.setRowFilter(RowFilter.regexFilter("(?i)" + q));
            }
        });

        topRow.add(heading, BorderLayout.WEST);
        topRow.add(searchField, BorderLayout.EAST);
        panel.add(topRow, BorderLayout.NORTH);

        String[] columns = {"Booking ID", "Resource", "Date", "Start", "End", "Status"};
        myBookingsTableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };

        myBookingsTable = new JTable(myBookingsTableModel);
        ThemeManager.applyModernTableStyle(myBookingsTable);

        myBookingsSorter = new TableRowSorter<>(myBookingsTableModel);
        myBookingsTable.setRowSorter(myBookingsSorter);
        myBookingsTable.getColumnModel().getColumn(5).setCellRenderer(new StatusPillCellRenderer());

        JScrollPane scrollPane = new JScrollPane(myBookingsTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                new EmptyBorder(0, 0, 0, 0)
        ));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        bottomPanel.setOpaque(false);

        JButton refreshBtn = new JButton("🔄 Refresh");
        JButton cancelBtn = new JButton("🚫 Cancel Selected Booking");
        cancelBtn.setBackground(new Color(185, 28, 28));
        cancelBtn.setForeground(Color.WHITE);

        for (JButton b : new JButton[]{refreshBtn, cancelBtn}) {
            b.setFont(new Font("Segoe UI", Font.BOLD, 12));
            b.setFocusPainted(false);
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        refreshBtn.addActionListener(e -> refreshMyBookings());
        cancelBtn.addActionListener(e -> cancelSelectedBooking());

        bottomPanel.add(refreshBtn);
        bottomPanel.add(cancelBtn);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshMyBookings() {
        myBookingsTableModel.setRowCount(0);

        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT b.booking_id, r.resource_name, b.booking_date, " +
                           "b.start_time, b.end_time, b.status " +
                           "FROM bookings b " +
                           "JOIN resources r ON b.resource_id = r.resource_id " +
                           "WHERE b.teacher_id = ? " +
                           "ORDER BY b.booking_date DESC, b.start_time DESC";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, teacherId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("booking_id"),
                    rs.getString("resource_name"),
                    rs.getString("booking_date"),
                    rs.getString("start_time"),
                    rs.getString("end_time"),
                    rs.getString("status")
                };
                myBookingsTableModel.addRow(row);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void cancelSelectedBooking() {
        int selectedRow = myBookingsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to cancel!");
            return;
        }

        int mRow = myBookingsTable.convertRowIndexToModel(selectedRow);
        int bookingId = (int) myBookingsTableModel.getValueAt(mRow, 0);
        String currentStatus = (String) myBookingsTableModel.getValueAt(mRow, 5);

        if ("CANCELLED".equalsIgnoreCase(currentStatus)) {
            JOptionPane.showMessageDialog(this, "This booking is already cancelled.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to cancel booking #" + bookingId + "?",
            "Confirm Cancellation",
            JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            BookingService service = new BookingService();
            boolean ok = service.cancelBooking(bookingId, teacherId, false);
            if (ok) {
                ThemeManager.showToast(this, "Booking #" + bookingId + " has been cancelled.", ThemeManager.ToastType.INFO);
                refreshMyBookings();
                loadFacultyStats();
            } else {
                JOptionPane.showMessageDialog(this, "Could not cancel booking. (Only PENDING bookings can be cancelled by faculty).", "Notice", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }
}