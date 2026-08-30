package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.AdminDAO;
import za.ac.spu.smartq.dao.AuditLogDAO;
import za.ac.spu.smartq.dao.StaffDAO;
import za.ac.spu.smartq.model.Admin;
import za.ac.spu.smartq.model.Staff;
import za.ac.spu.smartq.util.AppBranding;

import javax.swing.*;
import java.awt.*;
import java.util.regex.Pattern;

public class StaffAdminLoginScreen extends JFrame {

    // Staff/Admin usernames are their institutional number followed by @spu.ac.za, e.g. 202425147@spu.ac.za
    private static final Pattern SPU_USERNAME_RE = Pattern.compile("^\\d+@spu\\.ac\\.za$");

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JRadioButton staffRadio = new JRadioButton("Staff", true);
    private final JRadioButton adminRadio = new JRadioButton("Admin");
    private final JLabel errorLabel = new JLabel(" ");

    public StaffAdminLoginScreen() {
        setTitle("SmartQ - Staff / Admin Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(400, 400);
        setLocationRelativeTo(null);
        AppBranding.applyIcon(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel title = new JLabel("Secure Administrator / Staff Access");
        title.setFont(new Font("SansSerif", Font.BOLD, 15));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel hint = new JLabel("<html><center>Username: your SPU number ending in<br>@spu.ac.za (e.g. 202425147@spu.ac.za)</center></html>");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint.setForeground(Color.DARK_GRAY);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        hint.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

        ButtonGroup group = new ButtonGroup();
        group.add(staffRadio);
        group.add(adminRadio);
        JPanel radioPanel = new JPanel();
        radioPanel.add(staffRadio);
        radioPanel.add(adminRadio);
        radioPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        errorLabel.setForeground(Color.RED);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton signInBtn = new JButton("Sign In");
        signInBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        signInBtn.addActionListener(e -> attemptLogin());

        JButton forgotPasswordLink = new JButton("Forgot Password?");
        forgotPasswordLink.setBorderPainted(false);
        forgotPasswordLink.setContentAreaFilled(false);
        forgotPasswordLink.setForeground(Color.BLUE);
        forgotPasswordLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        forgotPasswordLink.addActionListener(e -> {
            new StaffAdminPasswordResetScreen().setVisible(true);
            dispose();
        });

        JButton backLink = new JButton("← Back to User Login");
        backLink.setBorderPainted(false);
        backLink.setContentAreaFilled(false);
        backLink.setForeground(Color.BLUE);
        backLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        backLink.addActionListener(e -> {
            new LoginScreen().setVisible(true);
            dispose();
        });

        panel.add(AppBranding.createLogoLabel(80));
        panel.add(Box.createVerticalStrut(8));
        panel.add(title);
        panel.add(hint);
        panel.add(Box.createVerticalStrut(10));
        panel.add(radioPanel);
        panel.add(field("Username", usernameField));
        panel.add(field("Password", passwordField));
        panel.add(errorLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(signInBtn);
        panel.add(forgotPasswordLink);
        panel.add(backLink);

        setContentPane(panel);
    }

    private JPanel field(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        p.add(new JLabel(label), BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter username and password.");
            return;
        }
        if (!SPU_USERNAME_RE.matcher(username).matches()) {
            errorLabel.setText("<html>Username must be your SPU number<br>ending in @spu.ac.za</html>");
            return;
        }

        if (staffRadio.isSelected()) {
            Staff staff = new StaffDAO().login(username, password);
            if (staff == null) {
                errorLabel.setText("Invalid staff credentials.");
                return;
            }
            new AuditLogDAO().log(staff.getStaffID(), "Staff", "LOGIN", "Staff logged in: " + username);
            new StaffDashboardScreen(staff).setVisible(true);
            dispose();
        } else {
            Admin admin = new AdminDAO().login(username, password);
            if (admin == null) {
                errorLabel.setText("Invalid admin credentials.");
                return;
            }
            new AuditLogDAO().log(admin.getAdminID(), "Admin", "LOGIN", "Admin logged in: " + username);
            new AdminDashboardScreen(admin).setVisible(true);
            dispose();
        }
    }
}
