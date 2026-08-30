package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.*;
import za.ac.spu.smartq.model.Queue;
import za.ac.spu.smartq.model.Service;
import za.ac.spu.smartq.model.Staff;
import za.ac.spu.smartq.model.User;
import za.ac.spu.smartq.util.AppBranding;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class WalkInRegistrationScreen extends JFrame {

    private final Staff staff;
    private final JTextField nameField = new JTextField(18);
    private final JTextField lastNameField = new JTextField(18);
    private final JTextField idField = new JTextField(18);
    private final JTextField phoneField = new JTextField(18);
    private final JComboBox<Service> serviceCombo;
    private final JLabel errorLabel = new JLabel(" ");

    public WalkInRegistrationScreen(Staff staff) {
        this.staff = staff;
        setTitle("SmartQ - Walk-In Registration");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        AppBranding.applyIcon(this);
        setSize(420, 460);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel title = new JLabel("Register Walk-In Customer");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        List<Service> services = new ServiceDAO().listActive();
        serviceCombo = new JComboBox<>(services.toArray(new Service[0]));

        errorLabel.setForeground(Color.RED);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton registerBtn = new JButton("Register & Issue Ticket");
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.addActionListener(e -> register());

        JButton backBtn = new JButton("Back to Dashboard");
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setForeground(Color.BLUE);
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> {
            new StaffDashboardScreen(staff).setVisible(true);
            dispose();
        });

        panel.add(title);
        panel.add(Box.createVerticalStrut(15));
        panel.add(field("First Name", nameField));
        panel.add(field("Last Name", lastNameField));
        panel.add(field("ID / Passport Number", idField));
        panel.add(field("Phone Number (optional)", phoneField));
        panel.add(field("Service", serviceCombo));
        panel.add(errorLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(registerBtn);
        panel.add(backBtn);

        setContentPane(panel);
    }

    private JPanel field(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        p.add(new JLabel(label), BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void register() {
        String first = nameField.getText().trim();
        String last = lastNameField.getText().trim();
        String idNum = idField.getText().trim();
        String phone = phoneField.getText().trim();
        Service svc = (Service) serviceCombo.getSelectedItem();

        if (first.isEmpty() || last.isEmpty() || idNum.isEmpty() || svc == null) {
            errorLabel.setText("Name, ID/Passport, and service are required.");
            return;
        }

        String guestEmail = "walkin." + idNum + "@smartq.local";
        UserDAO userDAO = new UserDAO();
        User existing = userDAO.findByEmail(guestEmail);
        int userId;
        if (existing != null) {
            userId = existing.getUserID();
        } else {
            User guest = new User(first, last, idNum, guestEmail, phone, "walkin", svc.getServiceName());
            userId = userDAO.register(guest);
        }
        if (userId == -1) {
            errorLabel.setText("Could not register walk-in. Try again.");
            return;
        }

        Queue q = new QueueDAO().joinQueue(userId, svc.getServiceID(), false, "Walk-in registration");
        if (q == null) {
            errorLabel.setText("Could not create a queue entry.");
            return;
        }

        JOptionPane.showMessageDialog(this, "Ticket issued: #" + q.getQueueNumber()
                + "\nEstimated wait: " + q.getEstimatedWaitTime() + " min");
        new StaffDashboardScreen(staff).setVisible(true);
        dispose();
    }
}
