package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.AdminDAO;
import za.ac.spu.smartq.dao.StaffDAO;
import za.ac.spu.smartq.dao.UserDAO;
import za.ac.spu.smartq.util.AppBranding;

import javax.swing.*;
import java.awt.*;

public class SetNewPasswordScreen extends JFrame {

    private final String accountType;
    private final String identifier;
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JPasswordField confirmField = new JPasswordField(20);
    private final JLabel statusLabel = new JLabel(" ");

    public SetNewPasswordScreen(String accountType, String identifier) {
        this.accountType = accountType;
        this.identifier = identifier;

        setTitle("SmartQ - Set New Password");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(400, 340);
        setLocationRelativeTo(null);
        AppBranding.applyIcon(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        JLabel title = new JLabel("Set a new password");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordField.setMaximumSize(new Dimension(240, 30));
        confirmField.setAlignmentX(Component.CENTER_ALIGNMENT);
        confirmField.setMaximumSize(new Dimension(240, 30));

        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setForeground(Color.RED);

        JButton saveBtn = new JButton("Save New Password");
        saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveBtn.addActionListener(e -> save());

        panel.add(AppBranding.createLogoLabel(80));
        panel.add(Box.createVerticalStrut(10));
        panel.add(title);
        panel.add(Box.createVerticalStrut(15));
        panel.add(new JLabel("New Password") {{ setAlignmentX(Component.CENTER_ALIGNMENT); }});
        panel.add(passwordField);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Confirm Password") {{ setAlignmentX(Component.CENTER_ALIGNMENT); }});
        panel.add(confirmField);
        panel.add(Box.createVerticalStrut(10));
        panel.add(statusLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(saveBtn);

        setContentPane(panel);
    }

    private void save() {
        String pw = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (pw.length() < 8) {
            statusLabel.setText("Password must be at least 8 characters.");
            return;
        }
        if (!pw.equals(confirm)) {
            statusLabel.setText("Passwords do not match.");
            return;
        }

        boolean updated;
        switch (accountType) {
            case "STAFF":
                updated = new StaffDAO().updatePassword(identifier, pw);
                break;
            case "ADMIN":
                updated = new AdminDAO().updatePassword(identifier, pw);
                break;
            default:
                updated = new UserDAO().updatePassword(identifier, pw);
        }

        if (updated) {
            JOptionPane.showMessageDialog(this, "Password updated! Please sign in.");
            if ("CUSTOMER".equals(accountType)) {
                new LoginScreen().setVisible(true);
            } else {
                new StaffAdminLoginScreen().setVisible(true);
            }
            dispose();
        } else {
            statusLabel.setText("Could not update password. Try again.");
        }
    }
}
