package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.PasswordResetDAO;
import za.ac.spu.smartq.util.AppBranding;

import javax.swing.*;
import java.awt.*;

public class VerifyCodeScreen extends JFrame {

    private final String accountType;
    private final String identifier;
    private final JTextField codeField = new JTextField(10);
    private final JLabel statusLabel = new JLabel(" ");

    public VerifyCodeScreen(String accountType, String identifier) {
        this.accountType = accountType;
        this.identifier = identifier;

        setTitle("SmartQ - Verify Code");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(380, 300);
        setLocationRelativeTo(null);
        AppBranding.applyIcon(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        JLabel title = new JLabel("Enter your 6-digit code");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        codeField.setAlignmentX(Component.CENTER_ALIGNMENT);
        codeField.setMaximumSize(new Dimension(150, 30));
        codeField.setHorizontalAlignment(JTextField.CENTER);

        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setForeground(Color.RED);

        JButton verifyBtn = new JButton("Verify");
        verifyBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        verifyBtn.addActionListener(e -> verify());

        JButton backBtn = new JButton("Back to Sign In");
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setForeground(Color.BLUE);
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> goBack());

        panel.add(AppBranding.createLogoLabel(80));
        panel.add(Box.createVerticalStrut(10));
        panel.add(title);
        panel.add(Box.createVerticalStrut(15));
        panel.add(codeField);
        panel.add(Box.createVerticalStrut(10));
        panel.add(statusLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(verifyBtn);
        panel.add(backBtn);

        setContentPane(panel);
    }

    private void verify() {
        String entered = codeField.getText().trim();
        boolean valid = new PasswordResetDAO().verifyCode(accountType, identifier, entered);
        if (valid) {
            new SetNewPasswordScreen(accountType, identifier).setVisible(true);
            dispose();
        } else {
            statusLabel.setText("Invalid or expired code. Try again.");
        }
    }

    private void goBack() {
        if ("CUSTOMER".equals(accountType)) {
            new LoginScreen().setVisible(true);
        } else {
            new StaffAdminLoginScreen().setVisible(true);
        }
        dispose();
    }
}
