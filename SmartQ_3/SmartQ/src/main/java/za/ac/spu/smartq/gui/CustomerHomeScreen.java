package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.NotificationDAO;
import za.ac.spu.smartq.dao.QueueDAO;
import za.ac.spu.smartq.model.Queue;
import za.ac.spu.smartq.model.User;
import za.ac.spu.smartq.util.AppBranding;

import javax.swing.*;
import java.awt.*;

public class CustomerHomeScreen extends JFrame {

    private final User user;

    public CustomerHomeScreen(User user) {
        this.user = user;
        setTitle("SmartQ - Customer Home");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        AppBranding.applyIcon(this);
        setSize(480, 420);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout());
        JLabel logo = new JLabel("  SmartQ");
        logo.setFont(new Font("SansSerif", Font.BOLD, 18));
        JPanel userInfo = new JPanel();
        userInfo.add(new JLabel(user.getFullName() + " (" + user.getEmail() + ")"));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            new LoginScreen().setVisible(true);
            dispose();
        });
        userInfo.add(logoutBtn);
        top.add(logo, BorderLayout.WEST);
        top.add(userInfo, BorderLayout.EAST);
        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));

        JLabel welcome = new JLabel("Welcome back, " + user.getFirstName() + "!");
        welcome.setFont(new Font("SansSerif", Font.BOLD, 18));
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        QueueDAO queueDAO = new QueueDAO();
        Queue active = queueDAO.findActiveForUser(user.getUserID());

        JButton joinQueueBtn = bigButton(active != null ? "View My Queue Status" : "Join a Queue");
        joinQueueBtn.addActionListener(e -> {
            if (active != null) {
                new QueueStatusScreen(user, active).setVisible(true);
            } else {
                new JoinQueueScreen(user).setVisible(true);
            }
            dispose();
        });

        JButton appointmentBtn = bigButton("Book an Appointment");
        appointmentBtn.addActionListener(e -> {
            new AppointmentBookingScreen(user).setVisible(true);
            dispose();
        });

        JButton notificationsBtn = bigButton("My Notifications");
        notificationsBtn.addActionListener(e -> {
            new NotificationHistoryScreen(user).setVisible(true);
            dispose();
        });

        center.add(welcome);
        center.add(Box.createVerticalStrut(25));
        center.add(joinQueueBtn);
        center.add(Box.createVerticalStrut(10));
        center.add(appointmentBtn);
        center.add(Box.createVerticalStrut(10));
        center.add(notificationsBtn);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private JButton bigButton(String text) {
        JButton b = new JButton(text);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(300, 45));
        b.setFont(new Font("SansSerif", Font.PLAIN, 14));
        return b;
    }
}
