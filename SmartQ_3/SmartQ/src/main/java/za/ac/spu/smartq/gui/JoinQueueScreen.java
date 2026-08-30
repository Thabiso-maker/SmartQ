package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.NotificationDAO;
import za.ac.spu.smartq.dao.QueueDAO;
import za.ac.spu.smartq.dao.ServiceDAO;
import za.ac.spu.smartq.model.Notification;
import za.ac.spu.smartq.model.Queue;
import za.ac.spu.smartq.model.Service;
import za.ac.spu.smartq.model.User;
import za.ac.spu.smartq.util.AppBranding;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class JoinQueueScreen extends JFrame {

    private final User user;
    private final JComboBox<Service> serviceCombo;
    private final JLabel peopleAheadLabel = new JLabel("--");
    private final JLabel waitLabel = new JLabel("--");

    public JoinQueueScreen(User user) {
        this.user = user;
        setTitle("SmartQ - Join Queue");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        AppBranding.applyIcon(this);
        setSize(420, 380);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel title = new JLabel("Join Queue");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Select a service type and join the digital queue");
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        List<Service> services = new ServiceDAO().listActive();
        serviceCombo = new JComboBox<>(services.toArray(new Service[0]));
        serviceCombo.setAlignmentX(Component.CENTER_ALIGNMENT);
        serviceCombo.addActionListener(e -> refreshQueueInfo());

        JPanel infoPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        infoPanel.add(new JLabel("People in queue:"));
        infoPanel.add(peopleAheadLabel);
        infoPanel.add(new JLabel("Estimated wait:"));
        infoPanel.add(waitLabel);
        infoPanel.setMaximumSize(new Dimension(300, 60));
        infoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton joinBtn = new JButton("Join Queue");
        joinBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        joinBtn.addActionListener(e -> joinQueue());

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBorderPainted(false);
        cancelBtn.setContentAreaFilled(false);
        cancelBtn.setForeground(Color.BLUE);
        cancelBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        cancelBtn.addActionListener(e -> {
            new CustomerHomeScreen(user).setVisible(true);
            dispose();
        });

        panel.add(title);
        panel.add(subtitle);
        panel.add(new JLabel("Service Type"));
        panel.add(serviceCombo);
        panel.add(Box.createVerticalStrut(15));
        panel.add(infoPanel);
        panel.add(Box.createVerticalStrut(20));
        panel.add(joinBtn);
        panel.add(cancelBtn);

        setContentPane(panel);
        refreshQueueInfo();
    }

    private void refreshQueueInfo() {
        Service selected = (Service) serviceCombo.getSelectedItem();
        if (selected == null) return;
        // Quick live count via a lightweight query through QueueDAO.listActive
        List<Queue> ahead = new QueueDAO().listActive(selected.getServiceID());
        peopleAheadLabel.setText(String.valueOf(ahead.size()));
        int est = ahead.size() * selected.getEstimatedDuration();
        waitLabel.setText(est + " min");
    }

    private void joinQueue() {
        Service selected = (Service) serviceCombo.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "No active services available.");
            return;
        }
        Queue q = new QueueDAO().joinQueue(user.getUserID(), selected.getServiceID(), false, null);
        if (q == null) {
            JOptionPane.showMessageDialog(this, "Could not join the queue. Please try again.");
            return;
        }
        new NotificationDAO().send(new Notification(user.getUserID(),
                "You joined the " + selected.getServiceName() + " queue. Your ticket is #" + q.getQueueNumber() + ".",
                "Queue", "In-App"));

        JOptionPane.showMessageDialog(this, "You're in! Ticket #" + q.getQueueNumber()
                + "\nEstimated wait: " + q.getEstimatedWaitTime() + " min");
        new QueueStatusScreen(user, q).setVisible(true);
        dispose();
    }
}
