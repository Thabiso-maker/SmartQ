package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.QueueDAO;
import za.ac.spu.smartq.model.Queue;
import za.ac.spu.smartq.model.User;
import za.ac.spu.smartq.util.AppBranding;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class QueueStatusScreen extends JFrame {

    private final User user;
    private Queue queue;
    private final JLabel numberLabel = new JLabel();
    private final JLabel statusBadge = new JLabel();
    private final JLabel aheadLabel = new JLabel();
    private final JLabel waitLabel = new JLabel();
    private final JLabel detailsLabel = new JLabel();
    private final Timer refreshTimer;

    public QueueStatusScreen(User user, Queue queue) {
        this.user = user;
        this.queue = queue;
        setTitle("SmartQ - Queue Status");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        AppBranding.applyIcon(this);
        setSize(420, 440);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout());
        JLabel logo = new JLabel("  SmartQ");
        logo.setFont(new Font("SansSerif", Font.BOLD, 16));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            new LoginScreen().setVisible(true);
            dispose();
        });
        top.add(logo, BorderLayout.WEST);
        top.add(logoutBtn, BorderLayout.EAST);
        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));

        numberLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        numberLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusBadge.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusBadge.setOpaque(true);

        JPanel tiles = new JPanel(new GridLayout(1, 2, 10, 0));
        JPanel aheadTile = tilePanel("People Ahead", aheadLabel);
        JPanel waitTile = tilePanel("Estimated Wait", waitLabel);
        tiles.add(aheadTile);
        tiles.add(waitTile);
        tiles.setMaximumSize(new Dimension(320, 70));
        tiles.setAlignmentX(Component.CENTER_ALIGNMENT);

        detailsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton cancelBtn = new JButton("Cancel Queue");
        cancelBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        cancelBtn.addActionListener(e -> cancelQueue());

        JButton homeBtn = new JButton("Back to Home");
        homeBtn.setBorderPainted(false);
        homeBtn.setContentAreaFilled(false);
        homeBtn.setForeground(Color.BLUE);
        homeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        homeBtn.addActionListener(e -> {
            new CustomerHomeScreen(user).setVisible(true);
            dispose();
        });

        center.add(new JLabel("Your Queue Number") {{ setAlignmentX(Component.CENTER_ALIGNMENT); }});
        center.add(numberLabel);
        center.add(statusBadge);
        center.add(Box.createVerticalStrut(15));
        center.add(tiles);
        center.add(Box.createVerticalStrut(15));
        center.add(detailsLabel);
        center.add(Box.createVerticalStrut(20));
        center.add(cancelBtn);
        center.add(homeBtn);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        refresh();

        // Auto-refresh every 5 seconds so the position updates without a manual reload,
        // matching the "updates automatically" navigation requirement in the design spec.
        refreshTimer = new Timer(5000, e -> refresh());
        refreshTimer.start();
    }

    private JPanel tilePanel(String label, JLabel valueLabel) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        JLabel l = new JLabel(label);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        p.add(l);
        p.add(valueLabel);
        return p;
    }

    private void refresh() {
        QueueDAO queueDAO = new QueueDAO();
        Queue updated = queueDAO.findById(queue.getQueueID());
        if (updated == null) return;
        this.queue = updated;

        numberLabel.setText("#" + queue.getQueueNumber());
        statusBadge.setText(" " + queue.getStatus() + " ");
        switch (queue.getStatus()) {
            case "Waiting": statusBadge.setBackground(new Color(255, 230, 150)); break;
            case "Notified": statusBadge.setBackground(new Color(255, 200, 120)); break;
            case "BeingServed": statusBadge.setBackground(new Color(160, 220, 160)); break;
            default: statusBadge.setBackground(Color.LIGHT_GRAY);
        }

        if ("Completed".equals(queue.getStatus()) || "Cancelled".equals(queue.getStatus())) {
            if (refreshTimer != null) refreshTimer.stop();
        }

        int ahead = queueDAO.countAhead(queue);
        aheadLabel.setText(String.valueOf(ahead));
        waitLabel.setText((queue.getEstimatedWaitTime() != null ? queue.getEstimatedWaitTime() : 0) + " min");

        String joined = queue.getJoinTime() != null
                ? queue.getJoinTime().format(DateTimeFormatter.ofPattern("hh:mm a")) : "--";
        detailsLabel.setText("<html><center>Service: " + queue.getServiceName()
                + "<br>Joined At: " + joined
                + "<br>Status: " + queue.getStatus() + "</center></html>");

        if ("BeingServed".equals(queue.getStatus())) {
            getToolkit().beep();
        }
    }

    private void cancelQueue() {
        int confirm = JOptionPane.showConfirmDialog(this, "Cancel your place in the queue?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new QueueDAO().cancel(queue.getQueueID());
            if (refreshTimer != null) refreshTimer.stop();
            new CustomerHomeScreen(user).setVisible(true);
            dispose();
        }
    }
}
