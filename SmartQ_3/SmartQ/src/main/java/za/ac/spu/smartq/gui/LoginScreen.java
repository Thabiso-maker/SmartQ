package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.AuditLogDAO;
import za.ac.spu.smartq.dao.UserDAO;
import za.ac.spu.smartq.model.User;
import za.ac.spu.smartq.util.AppBranding;

import javax.swing.*;
import java.awt.*;

public class LoginScreen extends JFrame {

    private final JTextField emailField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JLabel errorLabel = new JLabel(" ");

    public LoginScreen() {
        setTitle("SmartQ - Digital Queue Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 460);
        setLocationRelativeTo(null);
        setResizable(false);
        AppBranding.applyIcon(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("SmartQ");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Digital Queue Management System");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel heading = new JLabel("Sign in to track your queue status");
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);
        heading.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        errorLabel.setForeground(Color.RED);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton signInBtn = new JButton("Sign In");
        signInBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        signInBtn.addActionListener(e -> attemptLogin());

        JButton registerLink = new JButton("Don't have an account? Register");
        registerLink.setBorderPainted(false);
        registerLink.setContentAreaFilled(false);
        registerLink.setForeground(Color.BLUE);
        registerLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerLink.addActionListener(e -> {
            new RegistrationScreen().setVisible(true);
            dispose();
        });

        JButton staffAdminLink = new JButton("Staff / Admin Login →");
        staffAdminLink.setBorderPainted(false);
        staffAdminLink.setContentAreaFilled(false);
        staffAdminLink.setForeground(Color.DARK_GRAY);
        staffAdminLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        staffAdminLink.addActionListener(e -> {
            new StaffAdminLoginScreen().setVisible(true);
            dispose();
        });

        JButton forgotPasswordLink = new JButton("Forgot Password?");
        forgotPasswordLink.setBorderPainted(false);
        forgotPasswordLink.setContentAreaFilled(false);
        forgotPasswordLink.setForeground(Color.BLUE);
        forgotPasswordLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        forgotPasswordLink.addActionListener(e -> {
            new PasswordResetScreen().setVisible(true);
            dispose();
        });


        panel.add(AppBranding.createLogoLabel(90));
        panel.add(Box.createVerticalStrut(6));
        panel.add(title);
        panel.add(subtitle);
        panel.add(heading);
        panel.add(labeled("Email Address", emailField));
        panel.add(Box.createVerticalStrut(10));
        panel.add(labeled("Password", passwordField));
        panel.add(Box.createVerticalStrut(10));
        panel.add(errorLabel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(signInBtn);
        panel.add(registerLink);
        panel.add(staffAdminLink);
        panel.add(forgotPasswordLink);

        setContentPane(panel);
    }

    private JPanel labeled(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout());
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(new JLabel(label), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private void attemptLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both email and password.");
            return;
        }

        UserDAO userDAO = new UserDAO();
        User user = userDAO.login(email, password);
        if (user == null) {
            errorLabel.setText("Invalid username or password.");
            return;
        }

        new AuditLogDAO().log(user.getUserID(), "Customer", "LOGIN", "Customer logged in: " + email);
        new CustomerHomeScreen(user).setVisible(true);
        dispose();
    }
}
