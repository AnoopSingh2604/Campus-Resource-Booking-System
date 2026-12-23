package gui;

import ai.CampusAIAssistant;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AIAssistantDialog extends JDialog {

    private int userId;
    private String userRole;
    private JEditorPane chatPane;
    private JTextField inputField;
    private StringBuilder chatHistory = new StringBuilder();
    private CampusAIAssistant assistant = new CampusAIAssistant();

    public AIAssistantDialog(JFrame parent, int userId, String userRole) {
        super(parent, "🤖 Campus AI Assistant", false);
        this.userId = userId;
        this.userRole = userRole;

        setSize(580, 660);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(ThemeManager.getBackground());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildChatArea(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        // Initial welcome message
        appendAIMessage("Hello! I am your <b>Campus AI Scheduling Assistant</b> 🎓.<br>" +
                "I can recommend rooms, forecast peak congestion hours, and check resource availability.<br><br>" +
                "<i>Tip: Try asking in plain English or click a quick suggestion below!</i>");
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ThemeManager.getPrimary());
        header.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel("🤖 Campus AI Assistant");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("NLP & Machine Learning Powered");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(ThemeManager.getAccent());

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);
        return header;
    }

    private JComponent buildChatArea() {
        chatPane = new JEditorPane();
        chatPane.setContentType("text/html");
        chatPane.setEditable(false);
        chatPane.setBackground(Color.WHITE);
        chatPane.setBorder(new EmptyBorder(14, 14, 14, 14));

        JScrollPane scrollPane = new JScrollPane(chatPane);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                new EmptyBorder(0, 0, 0, 0)
        ));
        return scrollPane;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBackground(ThemeManager.getBackground());
        bottom.setBorder(new EmptyBorder(8, 14, 14, 14));

        // Quick Suggestion Chips
        JPanel chipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        chipsPanel.setOpaque(false);

        String[] quickPrompts = {
            "Find a lab tomorrow at 10 AM",
            "Predict peak hours",
            "Recommend room for 50 students",
            "Show my bookings"
        };

        for (String prompt : quickPrompts) {
            JButton chip = new JButton(prompt);
            chip.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            chip.setBackground(ThemeManager.getSurface());
            chip.setForeground(ThemeManager.getPrimary());
            chip.setFocusPainted(false);
            chip.setCursor(new Cursor(Cursor.HAND_CURSOR));
            chip.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ThemeManager.getBorder(), 1, true),
                    new EmptyBorder(4, 10, 4, 10)
            ));
            chip.addActionListener(e -> {
                inputField.setText(prompt);
                handleSendMessage();
            });
            chipsPanel.add(chip);
        }

        // Input row
        JPanel inputRow = new JPanel(new BorderLayout(8, 0));
        inputRow.setOpaque(false);

        inputField = new JTextField();
        inputField.putClientProperty("JTextField.placeholderText", "Ask anything about room booking or campus demand...");
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton sendBtn = ThemeManager.createPrimaryButton("Send");
        sendBtn.setPreferredSize(new Dimension(85, 38));

        sendBtn.addActionListener(e -> handleSendMessage());
        inputField.addActionListener(e -> handleSendMessage());

        inputRow.add(inputField, BorderLayout.CENTER);
        inputRow.add(sendBtn, BorderLayout.EAST);

        bottom.add(chipsPanel);
        bottom.add(Box.createRigidArea(new Dimension(0, 6)));
        bottom.add(inputRow);

        return bottom;
    }

    private void handleSendMessage() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;

        appendUserMessage(text);
        inputField.setText("");

        SwingUtilities.invokeLater(() -> {
            CampusAIAssistant.AIResponse resp = assistant.processQuery(text, userId, userRole);
            appendAIMessage(formatResponseHtml(resp.getText()));
        });
    }

    private String formatResponseHtml(String raw) {
        String html = raw.replace("\n", "<br>")
                         .replaceAll("\\*\\*(.*?)\\*\\*", "<b>$1</b>")
                         .replaceAll("\\*(.*?)\\*", "<i>$1</i>")
                         .replaceAll("`(.*?)`", "<code style='background:#f0f0f0;padding:2px;'>$1</code>");
        return html;
    }

    private void appendUserMessage(String message) {
        chatHistory.append("<div style='margin-bottom:12px; text-align:right;'>")
                   .append("<span style='background:#1E3A8A; color:white; padding:8px 14px; border-radius:12px; display:inline-block; font-family:Segoe UI; font-size:12px;'>")
                   .append(message)
                   .append("</span></div>");
        updateChat();
    }

    private void appendAIMessage(String htmlMessage) {
        chatHistory.append("<div style='margin-bottom:12px; text-align:left;'>")
                   .append("<div style='background:#F1F5F9; color:#0F172A; padding:10px 14px; border-radius:12px; display:inline-block; max-width:85%; font-family:Segoe UI; font-size:12px; border:1px solid #CBD5E1;'>")
                   .append("<b>🤖 Campus AI:</b><br>")
                   .append(htmlMessage)
                   .append("</div></div>");
        updateChat();
    }

    private void updateChat() {
        chatPane.setText("<html><body style='font-family:Segoe UI; padding:6px; background:#FFFFFF;'>" + chatHistory.toString() + "</body></html>");
        chatPane.setCaretPosition(chatPane.getDocument().getLength());
    }
}
