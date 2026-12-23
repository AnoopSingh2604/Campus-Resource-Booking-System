package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import model.PasswordUtil;

public class AddTeacherDialog extends JDialog {

    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JComboBox<String> roleDropdown;
    private JLabel statusLabel;

    public AddTeacherDialog(JFrame parent) {
        super(parent, "Add New User", true);

        setSize(350, 290);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(6, 2, 10, 10));

        add(new JLabel("Name:"));
        nameField = new JTextField();
        add(nameField);

        add(new JLabel("Email:"));
        emailField = new JTextField();
        add(emailField);

        add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        add(passwordField);

        add(new JLabel("Role:"));
        roleDropdown = new JComboBox<>(new String[]{"TEACHER", "ADMIN"});
        add(roleDropdown);

        JButton saveButton = new JButton("Save User");
        add(new JLabel());
        add(saveButton);

        statusLabel = new JLabel(" ");
        add(statusLabel);
        add(new JLabel());

        saveButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveUser();
            }
        });
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        if (!email.contains("@") || !email.contains(".")) {
            return false;
        }
        int atIndex = email.indexOf("@");
        if (atIndex == 0 || atIndex == email.length() - 1) {
            return false;
        }
        if (email.contains(" ")) {
            return false;
        }
        return true;
    }

    // Checks if an account with this email already exists
    private boolean emailAlreadyExists(String email, Connection con) throws SQLException {
        String query = "SELECT COUNT(*) FROM users WHERE email = ?";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setString(1, email);
        ResultSet rs = ps.executeQuery();
        rs.next();
        return rs.getInt(1) > 0;
    }

    private void saveUser() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = (String) roleDropdown.getSelectedItem();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Please fill all fields!");
            return;
        }

        if (!isValidEmail(email)) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Enter a valid email address!");
            return;
        }

        if (password.length() < 4) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Password must be at least 4 characters!");
            return;
        }

        try {
            Connection con = service.DBConnection.getConnection();

            // Check for duplicate email BEFORE inserting
            if (emailAlreadyExists(email, con)) {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("An account with this email already exists!");
                con.close();
                return;
            }

            String query = "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, PasswordUtil.hashPassword(password));
            ps.setString(4, role);
            ps.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(this, role + " account created successfully!");
            this.dispose();

        } catch (SQLException ex) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Error: " + ex.getMessage());
        }
    }
}