package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.UserDAO;
import za.ac.spu.smartq.model.User;
import za.ac.spu.smartq.util.AppBranding;

import javax.swing.*;
import java.awt.*;
import java.util.regex.Pattern;

public class RegistrationScreen extends JFrame {

    private static final Pattern EMAIL_RE = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final JTextField firstNameField = new JTextField(18);
    private final JTextField lastNameField = new JTextField(18);
    private final JTextField idField = new JTextField(18);
    private final JTextField emailField = new JTextField(18);
    private final JTextField phoneField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JPasswordField confirmField = new JPasswordField(18);
    private final JLabel errorLabel = new JLabel(" ");

    public RegistrationScreen() {
        setTitle("SmartQ - User Registration");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        AppBranding.applyIcon(this);
        setSize(440, 560);
        setLocationRelativeTo(null);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        form.add(AppBranding.createLogoLabel(70));
        form.add(Box.createVerticalStrut(6));

        JLabel title = new JLabel("Create your account");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Register to join the digital queue");
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        errorLabel.setForeground(Color.RED);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton createBtn = new JButton("Create Account");
        createBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        createBtn.addActionListener(e -> attemptRegister());

        JButton loginLink = new JButton("Already have an account? Sign in");
        loginLink.setBorderPainted(false);
        loginLink.setContentAreaFilled(false);
        loginLink.setForeground(Color.BLUE);
        loginLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginLink.addActionListener(e -> {
            new LoginScreen().setVisible(true);
            dispose();
        });

        form.add(title);
        form.add(subtitle);
        form.add(field("Full Name", firstNameField));
        form.add(field("Last Name", lastNameField));
        form.add(field("SA ID or Passport Number", idField));
        form.add(field("Email Address", emailField));
        form.add(field("Phone Number", phoneField));
        form.add(field("Password (min. 8 chars, 1 uppercase, 1 number)", passwordField));
        form.add(field("Confirm Password", confirmField));
        form.add(Box.createVerticalStrut(10));
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(10));
        form.add(createBtn);
        form.add(loginLink);

        setContentPane(new JScrollPane(form));
    }

    private JPanel field(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        p.add(new JLabel(label), BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void attemptRegister() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String idNumber = idField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (firstName.isEmpty() || lastName.isEmpty() || idNumber.isEmpty() || email.isEmpty()) {
            errorLabel.setText("Please fill in all required fields.");
            return;
        }
        if (!EMAIL_RE.matcher(email).matches()) {
            errorLabel.setText("Please enter a valid email address.");
            return;
        }
        if (password.length() < 8 || !password.matches(".*[A-Z].*") || !password.matches(".*\\d.*")) {
            errorLabel.setText("Password needs 8+ chars, 1 uppercase letter, 1 number.");
            return;
        }
        if (!password.equals(confirm)) {
            errorLabel.setText("Passwords do not match.");
            return;
        }

        UserDAO userDAO = new UserDAO();
        if (userDAO.emailExists(email)) {
            errorLabel.setText("An account with this email already exists.");
            return;
        }

        User user = new User(firstName, lastName, idNumber, email, phone, password, null);
        int newId = userDAO.register(user);
        if (newId == -1) {
            errorLabel.setText("Registration failed. Please try again.");
            return;
        }

        JOptionPane.showMessageDialog(this, "Account created successfully! Please sign in.");
        new LoginScreen().setVisible(true);
        dispose();
    }
}
