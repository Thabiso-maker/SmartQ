package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.QueueDAO;
import za.ac.spu.smartq.model.Queue;
import za.ac.spu.smartq.util.AppBranding;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;



public class WaitingRoomDisplayScreen extends JFrame {

    private final JLabel clockLabel = new JLabel();
    private final JPanel nowServingPanel = new JPanel();
    private final JPanel recentCallsPanel = new JPanel();

    public WaitingRoomDisplayScreen() {
        setTitle("SmartQ - Waiting Room Display");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        AppBranding.applyIcon(this);
        setSize(900, 600);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.BLACK);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.BLACK);
        top.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JLabel logo = new JLabel("SmartQ — Queue Management System");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("SansSerif", Font.BOLD, 20));
        clockLabel.setForeground(Color.WHITE);
        clockLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        top.add(logo, BorderLayout.WEST);
        top.add(clockLabel, BorderLayout.EAST);

        nowServingPanel.setBackground(Color.BLACK);
        nowServingPanel.setLayout(new BoxLayout(nowServingPanel, BoxLayout.Y_AXIS));

        recentCallsPanel.setBackground(Color.BLACK);
        recentCallsPanel.setLayout(new BoxLayout(recentCallsPanel, BoxLayout.Y_AXIS));
        JLabel recentTitle = new JLabel("Recent Calls");
        recentTitle.setForeground(Color.LIGHT_GRAY);
        recentTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        recentTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Color.BLACK);
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        JLabel notice = new JLabel("Please listen for your ticket number and proceed to the designated counter when called.",
                SwingConstants.CENTER);
        notice.setForeground(Color.LIGHT_GRAY);
        bottom.add(recentTitle, BorderLayout.NORTH);
        bottom.add(recentCallsPanel, BorderLayout.CENTER);
        bottom.add(notice, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(nowServingPanel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refresh();
        Timer clockTimer = new Timer(1000, e -> updateClock());
        clockTimer.start();
        Timer dataTimer = new Timer(30000, e -> refresh());
        dataTimer.start();
        updateClock();
    }

    private void updateClock() {
        clockLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy   hh:mm:ss a")));
    }

    private void refresh() {
        QueueDAO dao = new QueueDAO();
        List<Queue> serving = dao.listBeingServed();

        nowServingPanel.removeAll();
        nowServingPanel.add(Box.createVerticalGlue());
        if (serving.isEmpty()) {
            JLabel none = new JLabel("Waiting for next ticket...");
            none.setForeground(Color.LIGHT_GRAY);
            none.setFont(new Font("SansSerif", Font.PLAIN, 20));
            none.setAlignmentX(Component.CENTER_ALIGNMENT);
            nowServingPanel.add(none);
        } else {
            Queue q = serving.get(0);
            JLabel nowServingLabel = new JLabel("NOW SERVING");
            nowServingLabel.setForeground(Color.LIGHT_GRAY);
            nowServingLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
            nowServingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel ticket = new JLabel("B" + String.format("%03d", q.getQueueNumber()));
            ticket.setOpaque(true);
            ticket.setBackground(new Color(230, 126, 34));
            ticket.setForeground(Color.WHITE);
            ticket.setFont(new Font("SansSerif", Font.BOLD, 64));
            ticket.setHorizontalAlignment(SwingConstants.CENTER);
            ticket.setAlignmentX(Component.CENTER_ALIGNMENT);
            ticket.setBorder(BorderFactory.createEmptyBorder(15, 40, 15, 40));
            ticket.setMaximumSize(new Dimension(260, 110));

            JLabel counter = new JLabel("Counter " + (q.getCounterNumber() != null ? q.getCounterNumber() : "-"));
            counter.setOpaque(true);
            counter.setBackground(new Color(41, 128, 185));
            counter.setForeground(Color.WHITE);
            counter.setFont(new Font("SansSerif", Font.BOLD, 28));
            counter.setHorizontalAlignment(SwingConstants.CENTER);
            counter.setAlignmentX(Component.CENTER_ALIGNMENT);
            counter.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
            counter.setMaximumSize(new Dimension(220, 60));

            JLabel proceed = new JLabel("Please proceed to Counter " + (q.getCounterNumber() != null ? q.getCounterNumber() : "-"));
            proceed.setForeground(Color.WHITE);
            proceed.setFont(new Font("SansSerif", Font.PLAIN, 16));
            proceed.setAlignmentX(Component.CENTER_ALIGNMENT);

            nowServingPanel.add(nowServingLabel);
            nowServingPanel.add(Box.createVerticalStrut(15));
            nowServingPanel.add(ticket);
            nowServingPanel.add(Box.createVerticalStrut(15));
            nowServingPanel.add(counter);
            nowServingPanel.add(Box.createVerticalStrut(10));
            nowServingPanel.add(proceed);
        }
        nowServingPanel.add(Box.createVerticalGlue());
        nowServingPanel.revalidate();
        nowServingPanel.repaint();

        recentCallsPanel.removeAll();
        JPanel row = new JPanel(new GridLayout(1, 4, 10, 0));
        row.setBackground(Color.BLACK);
        List<Queue> recent = dao.listRecentlyCompleted(4);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("hh:mm a");
        for (Queue q : recent) {
            JLabel card = new JLabel("<html><center>B" + String.format("%03d", q.getQueueNumber())
                    + "<br><small>" + (q.getServedTime() != null ? q.getServedTime().format(fmt) : "")
                    + " - Counter " + (q.getCounterNumber() != null ? q.getCounterNumber() : "-") + "</small></center></html>");
            card.setForeground(Color.WHITE);
            card.setHorizontalAlignment(SwingConstants.CENTER);
            card.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            row.add(card);
        }
        recentCallsPanel.add(row);
        recentCallsPanel.revalidate();
        recentCallsPanel.repaint();
    }
}
