package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class AddResourceDialog extends JDialog {

    private JTextField nameField;
    private JComboBox<String> typeDropdown;
    private JTextField capacityField;

    public AddResourceDialog(JFrame parent) {
        super(parent, "Add New Resource", true);

        setSize(350, 220);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(4, 2, 10, 10));

        add(new JLabel("Resource Name:"));
        nameField = new JTextField();
        add(nameField);

        add(new JLabel("Type:"));
        typeDropdown = new JComboBox<>(new String[]{
            "CLASSROOM", "LAB", "PROJECTOR", "SEMINAR_HALL", "CAMERA", "SPORTS_EQUIPMENT"
        });
        add(typeDropdown);

        add(new JLabel("Capacity (optional):"));
        capacityField = new JTextField();
        add(capacityField);

        JButton saveButton = new JButton("Save Resource");
        add(new JLabel());
        add(saveButton);

        saveButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveResource();
            }
        });
    }

    private void saveResource() {
        String name = nameField.getText();
        String type = (String) typeDropdown.getSelectedItem();
        String capacityText = capacityField.getText();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a resource name!");
            return;
        }

        try {
            Connection con = service.DBConnection.getConnection();

            String query = "INSERT INTO resources (resource_name, resource_type, capacity, status) VALUES (?, ?, ?, 'AVAILABLE')";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, type);

            if (capacityText.isEmpty()) {
                ps.setNull(3, java.sql.Types.INTEGER);
            } else {
                ps.setInt(3, Integer.parseInt(capacityText));
            }

            ps.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(this, "Resource added successfully!");
            this.dispose();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Capacity must be a number!");
        }
    }
}