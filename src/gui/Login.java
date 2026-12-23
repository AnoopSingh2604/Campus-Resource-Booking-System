package gui;

import model.PasswordUtil;
import service.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Random;

public class Login extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JTextField captchaInputField;
    private JLabel captchaDisplayLabel;
    private String currentCaptcha;
    private boolean passwordVisible = false;
    private JButton togglePassBtn;

    public Login() {
        ThemeManager.initializeTheme();

        setTitle("Graphic Era Hill University - Campus Resource Booking System");
        setSize(460, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(ThemeManager.getBackground());

        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildFormPanel(), BorderLayout.CENTER);
        add(buildQuickDemoBar(), BorderLayout.SOUTH);

        generateNewCaptcha();

        ThemeManager.addThemeChangeListener(isDark -> {
            getContentPane().setBackground(ThemeManager.getBackground());
            repaint();
        });
    }

    private JPanel buildHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(ThemeManager.getPrimary());
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(new EmptyBorder(18, 20, 16, 20));

        // Top right theme toggle row
        JPanel topActionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topActionRow.setOpaque(false);
        topActionRow.setMaximumSize(new Dimension(500, 30));
        JButton themeBtn = ThemeManager.createThemeToggleButton(this);
        topActionRow.add(themeBtn);
        headerPanel.add(topActionRow);

        // Logo
        JLabel crest = new JLabel();
        crest.setAlignmentX(Component.CENTER_ALIGNMENT);
        crest.setHorizontalAlignment(SwingConstants.CENTER);
        crest.setPreferredSize(new Dimension(75, 75));
        crest.setMaximumSize(new Dimension(75, 75));

        try {
            ImageIcon originalIcon = new ImageIcon("images/logo.png");
            Image scaledImage = originalIcon.getImage().getScaledInstance(75, 75, Image.SCALE_SMOOTH);
            crest.setIcon(new ImageIcon(scaledImage));
        } catch (Exception ex) {
            crest.setText("GEHU");
            crest.setForeground(Color.WHITE);
            crest.setFont(new Font("Segoe UI", Font.BOLD, 22));
        }

        JLabel universityLabel = new JLabel("GRAPHIC ERA HILL UNIVERSITY", SwingConstants.CENTER);
        universityLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        universityLabel.setForeground(Color.WHITE);
        universityLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel taglineLabel = new JLabel("Smart Campus Resource Booking & AI Allocation", SwingConstants.CENTER);
        taglineLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        taglineLabel.setForeground(ThemeManager.getAccent());
        taglineLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(crest);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        headerPanel.add(universityLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        headerPanel.add(taglineLabel);

        return headerPanel;
    }

    private JPanel buildFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setBackground(ThemeManager.getBackground());
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(new EmptyBorder(20, 36, 12, 36));

        // Email
        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        emailLabel.setForeground(ThemeManager.getTextSecondary());
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        emailField = new JTextField();
        emailField.setMaximumSize(new Dimension(400, 38));
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Password with eye button
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passwordLabel.setForeground(ThemeManager.getTextSecondary());
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel passRow = new JPanel(new BorderLayout(5, 0));
        passRow.setOpaque(false);
        passRow.setMaximumSize(new Dimension(400, 38));
        passRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        togglePassBtn = new JButton("👁");
        togglePassBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        togglePassBtn.setFocusPainted(false);
        togglePassBtn.setToolTipText("Show/Hide password");
        togglePassBtn.addActionListener(e -> {
            passwordVisible = !passwordVisible;
            if (passwordVisible) {
                passwordField.setEchoChar((char) 0);
                togglePassBtn.setText("🙈");
            } else {
                passwordField.setEchoChar('•');
                togglePassBtn.setText("👁");
            }
        });

        passRow.add(passwordField, BorderLayout.CENTER);
        passRow.add(togglePassBtn, BorderLayout.EAST);

        // Captcha Row
        JLabel captchaTitleLabel = new JLabel("Security Verification");
        captchaTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        captchaTitleLabel.setForeground(ThemeManager.getTextSecondary());
        captchaTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel captchaRow = new JPanel(new BorderLayout(8, 0));
        captchaRow.setOpaque(false);
        captchaRow.setMaximumSize(new Dimension(400, 40));
        captchaRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        captchaDisplayLabel = new JLabel("", SwingConstants.CENTER);
        captchaDisplayLabel.setOpaque(true);
        captchaDisplayLabel.setBackground(new Color(230, 235, 245));
        captchaDisplayLabel.setForeground(new Color(25, 55, 109));
        captchaDisplayLabel.setFont(new Font("Courier New", Font.BOLD, 20));
        captchaDisplayLabel.setPreferredSize(new Dimension(130, 40));
        captchaDisplayLabel.setBorder(BorderFactory.createLineBorder(new Color(180, 200, 230), 1, true));

        JButton refreshCaptchaBtn = new JButton("🔄");
        refreshCaptchaBtn.setToolTipText("Get new code");
        refreshCaptchaBtn.setFocusPainted(false);
        refreshCaptchaBtn.addActionListener(e -> generateNewCaptcha());

        captchaRow.add(captchaDisplayLabel, BorderLayout.CENTER);
        captchaRow.add(refreshCaptchaBtn, BorderLayout.EAST);

        captchaInputField = new JTextField();
        captchaInputField.setMaximumSize(new Dimension(400, 38));
        captchaInputField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        captchaInputField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Login Button
        JButton loginButton = ThemeManager.createPrimaryButton("SECURE LOGIN");
        loginButton.setMaximumSize(new Dimension(400, 42));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.addActionListener(e -> attemptLogin(loginButton));

        formPanel.add(emailLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        formPanel.add(emailField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        formPanel.add(passwordLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        formPanel.add(passRow);
        formPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        formPanel.add(captchaTitleLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        formPanel.add(captchaRow);
        formPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        formPanel.add(captchaInputField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        formPanel.add(loginButton);

        return formPanel;
    }

    private JPanel buildQuickDemoBar() {
        JPanel bar = new JPanel();
        bar.setLayout(new BoxLayout(bar, BoxLayout.Y_AXIS));
        bar.setBackground(ThemeManager.getSurface());
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeManager.getBorder()),
                new EmptyBorder(12, 20, 14, 20)
        ));

        JLabel demoTitle = new JLabel("Quick 1-Click Demo Login:");
        demoTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        demoTitle.setForeground(ThemeManager.getTextSecondary());
        demoTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        btnRow.setOpaque(false);

        JButton adminDemoBtn = new JButton("👑 Admin Demo");
        adminDemoBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        adminDemoBtn.setFocusPainted(false);
        adminDemoBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        adminDemoBtn.addActionListener(e -> {
            emailField.setText("admin@test.com");
            passwordField.setText("1234");
            captchaInputField.setText(currentCaptcha);
        });

        JButton teacherDemoBtn = new JButton("👨‍🏫 Teacher Demo");
        teacherDemoBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        teacherDemoBtn.setFocusPainted(false);
        teacherDemoBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        teacherDemoBtn.addActionListener(e -> {
            emailField.setText("bipin@test.com");
            passwordField.setText("1234");
            captchaInputField.setText(currentCaptcha);
        });

        btnRow.add(adminDemoBtn);
        btnRow.add(teacherDemoBtn);

        bar.add(demoTitle);
        bar.add(btnRow);
        return bar;
    }

    private void generateNewCaptcha() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder();
        Random r = new Random();
        for (int i = 0; i < 5; i++) {
            sb.append(chars.charAt(r.nextInt(chars.length())));
        }
        currentCaptcha = sb.toString();
        captchaDisplayLabel.setText(currentCaptcha);
        captchaInputField.setText("");
    }

    private void attemptLogin(JButton loginButton) {
        String enteredEmail = emailField.getText().trim();
        String enteredPassword = new String(passwordField.getPassword());
        String enteredCaptcha = captchaInputField.getText().trim();

        if (enteredEmail.isEmpty() || enteredPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both email and password.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!enteredCaptcha.equalsIgnoreCase(currentCaptcha)) {
            JOptionPane.showMessageDialog(this, "Security code does not match. Please try again.", "Captcha Failed", JOptionPane.ERROR_MESSAGE);
            generateNewCaptcha();
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("Verifying Credentials...");

        new Thread(() -> {
            try {
                String hashedPassword = PasswordUtil.hashPassword(enteredPassword);

                try (Connection con = DBConnection.getConnection();
                     PreparedStatement ps = con.prepareStatement("SELECT id, name, role, email FROM users WHERE email = ? AND password = ?")) {
                    ps.setString(1, enteredEmail);
                    ps.setString(2, hashedPassword);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            int userId = rs.getInt("id");
                            String name = rs.getString("name");
                            String role = rs.getString("role");

                            SwingUtilities.invokeLater(() -> {
                                dispose();
                                if ("ADMIN".equalsIgnoreCase(role)) {
                                    new AdminDashboard(name).setVisible(true);
                                } else {
                                    new TeacherDashboard(userId, name).setVisible(true);
                                }
                            });
                        } else {
                            SwingUtilities.invokeLater(() -> {
                                JOptionPane.showMessageDialog(Login.this, "Invalid email or password!", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
                                loginButton.setEnabled(true);
                                loginButton.setText("SECURE LOGIN");
                                generateNewCaptcha();
                            });
                        }
                    }
                }
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(Login.this, "Database Connection Error: " + ex.getMessage(), "Connection Failed", JOptionPane.ERROR_MESSAGE);
                    loginButton.setEnabled(true);
                    loginButton.setText("SECURE LOGIN");
                });
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }
}