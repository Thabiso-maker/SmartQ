package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.AdminDAO;
import za.ac.spu.smartq.dao.PasswordResetDAO;
import za.ac.spu.smartq.dao.StaffDAO;
import za.ac.spu.smartq.model.Admin;
import za.ac.spu.smartq.model.Staff;
import za.ac.spu.smartq.util.AppBranding;
import za.ac.spu.smartq.util.EmailService;

import javax.swing.*;
import java.awt.*;
import java.util.regex.Pattern;

public class StaffAdminPasswordResetScreen extends JFrame {

    // Staff/Admin usernames are their institutional number followed by @spu.ac.za, e.g. 202425147@spu.ac.za
    private static final Pattern SPU_USERNAME_RE = Pattern.compile("^\\d+@spu\\.ac\\.za$");

    private final JTextField usernameField = new JTextField(20);
    private final JRadioButton staffRadio = new JRadioButton("Staff", true);
    private final JRadioButton adminRadio = new JRadioButton("Admin");
    private final JLabel statusLabel = new JLabel(" ");

    public StaffAdminPasswordResetScreen() {
        setTitle("SmartQ - Staff/Admin Password Reset");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 380);
        setLocationRelativeTo(null);
        AppBranding.applyIcon(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        JLabel title = new JLabel("Reset Staff/Admin Password");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("<html><center>Enter your SPU username.<br>A code will be emailed to your Outlook address.</center></html>");
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));

        ButtonGroup group = new ButtonGroup();
        group.add(staffRadio);
        group.add(adminRadio);
        JPanel radioPanel = new JPanel();
        radioPanel.add(staffRadio);
        radioPanel.add(adminRadio);
        radioPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        usernameField.setMaximumSize(new Dimension(260, 30));

        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setForeground(new Color(0, 130, 0));

        JButton sendBtn = new JButton("Send Code");
        sendBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        sendBtn.addActionListener(e -> sendResetCode());

        JButton backBtn = new JButton("Back to Staff/Admin Sign In");
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setForeground(Color.BLUE);
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> {
            new StaffAdminLoginScreen().setVisible(true);
            dispose();
        });

        panel.add(AppBranding.createLogoLabel(80));
        panel.add(Box.createVerticalStrut(10));
        panel.add(title);
        panel.add(subtitle);
        panel.add(radioPanel);
        panel.add(new JLabel("Username (e.g. 202425147@spu.ac.za)") {{ setAlignmentX(Component.CENTER_ALIGNMENT); }});
        panel.add(usernameField);
        panel.add(Box.createVerticalStrut(10));
        panel.add(statusLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(sendBtn);
        panel.add(backBtn);

        setContentPane(panel);
    }

    private void sendResetCode() {
        String username = usernameField.getText().trim();
        if (!SPU_USERNAME_RE.matcher(username).matches()) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("<html>Username must be your SPU number<br>ending in @spu.ac.za</html>");
            return;
        }

        String accountType = staffRadio.isSelected() ? "STAFF" : "ADMIN";
        boolean exists;
        if (staffRadio.isSelected()) {
            Staff staff = new StaffDAO().findByUsername(username);
            exists = staff != null;
        } else {
            Admin admin = new AdminDAO().findByUsername(username);
            exists = admin != null;
        }

        if (!exists) {
            statusLabel.setForeground(new Color(0, 130, 0));
            statusLabel.setText("<html>If that account exists,<br>a code has been sent.</html>");
            return;
        }

        String code = new PasswordResetDAO().generateCode(accountType, username);
        if (code == null) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Something went wrong. Please try again.");
            return;
        }

        try {
            EmailService.sendViaOutlook(username, "SmartQ Password Reset Code",
                    "Your SmartQ reset code is: " + code + "\nIt expires in 15 minutes.");
            statusLabel.setForeground(new Color(0, 130, 0));
            statusLabel.setText("<html>If that account exists,<br>a code has been sent.</html>");
            new VerifyCodeScreen(accountType, username).setVisible(true);
            dispose();
        } catch (Exception ex) {
            System.err.println("StaffAdminPasswordResetScreen: " + ex.getMessage());
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Could not send code. Please try again.");
        }
    }
}
