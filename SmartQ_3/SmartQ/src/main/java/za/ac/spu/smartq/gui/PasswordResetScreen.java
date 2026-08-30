package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.PasswordResetDAO;
import za.ac.spu.smartq.dao.UserDAO;
import za.ac.spu.smartq.model.User;
import za.ac.spu.smartq.util.AppBranding;
import za.ac.spu.smartq.util.EmailService;
import za.ac.spu.smartq.util.SmsService;

import javax.swing.*;
import java.awt.*;
import java.util.regex.Pattern;

public class PasswordResetScreen extends JFrame {

    private static final Pattern EMAIL_RE = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private final JTextField emailField = new JTextField(20);
    private final JRadioButton emailOption = new JRadioButton("Email me a code", true);
    private final JRadioButton smsOption = new JRadioButton("Text me a code (SMS)");
    private final JLabel statusLabel = new JLabel(" ");

    public PasswordResetScreen() {
        setTitle("SmartQ - Reset Your Password");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 400);
        setLocationRelativeTo(null);
        AppBranding.applyIcon(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        JLabel title = new JLabel("Forgot your password?");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("<html><center>Enter your email and choose how<br>you'd like to receive your reset code.</center></html>");
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));

        emailField.setAlignmentX(Component.CENTER_ALIGNMENT);
        emailField.setMaximumSize(new Dimension(260, 30));

        ButtonGroup group = new ButtonGroup();
        group.add(emailOption);
        group.add(smsOption);
        emailOption.setAlignmentX(Component.CENTER_ALIGNMENT);
        smsOption.setAlignmentX(Component.CENTER_ALIGNMENT);

        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setForeground(new Color(0, 130, 0));

        JButton sendBtn = new JButton("Send Code");
        sendBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        sendBtn.addActionListener(e -> sendResetCode());

        JButton backBtn = new JButton("Back to Sign In");
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setForeground(Color.BLUE);
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> {
            new LoginScreen().setVisible(true);
            dispose();
        });

        panel.add(AppBranding.createLogoLabel(90));
        panel.add(Box.createVerticalStrut(10));
        panel.add(title);
        panel.add(subtitle);
        panel.add(new JLabel("Email Address") {{ setAlignmentX(Component.CENTER_ALIGNMENT); }});
        panel.add(emailField);
        panel.add(Box.createVerticalStrut(10));
        panel.add(emailOption);
        panel.add(smsOption);
        panel.add(Box.createVerticalStrut(10));
        panel.add(statusLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(sendBtn);
        panel.add(backBtn);

        setContentPane(panel);
    }

    private void sendResetCode() {
        String email = emailField.getText().trim();
        if (!EMAIL_RE.matcher(email).matches()) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Please enter a valid email address.");
            return;
        }

        User user = new UserDAO().findByEmail(email);
        if (user == null) {
            statusLabel.setForeground(new Color(0, 130, 0));
            statusLabel.setText("<html>If an account exists for that email,<br>a code has been sent.</html>");
            return;
        }

        String code = new PasswordResetDAO().generateCode("CUSTOMER", email);
        if (code == null) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Something went wrong. Please try again.");
            return;
        }

        boolean sent;
        if (smsOption.isSelected()) {
            String phone = user.getPhoneNumber();
            sent = SmsService.sendSms(phone, "Your SmartQ reset code is: " + code);
        } else {
            try {
                EmailService.sendViaGmail(email, "SmartQ Password Reset Code",
                        "Your SmartQ reset code is: " + code + "\nIt expires in 15 minutes.");
                sent = true;
            } catch (Exception ex) {
                System.err.println("PasswordResetScreen: " + ex.getMessage());
                sent = false;
            }
        }

        if (sent) {
            statusLabel.setForeground(new Color(0, 130, 0));
            statusLabel.setText("<html>If an account exists for that email,<br>a code has been sent.</html>");
            new VerifyCodeScreen("CUSTOMER", email).setVisible(true);
            dispose();
        } else {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Could not send code. Please try again.");
        }
    }
}
