package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.*;
import za.ac.spu.smartq.model.Queue;
import za.ac.spu.smartq.model.ServiceCounter;
import za.ac.spu.smartq.model.Staff;
import za.ac.spu.smartq.util.AppBranding;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class StaffDashboardScreen extends JFrame {

    private final Staff staff;
    private final QueueDAO queueDAO = new QueueDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel waitingLabel = new JLabel();
    private final JLabel avgWaitLabel = new JLabel();
    private final JLabel servedTodayLabel = new JLabel();
    private ServiceCounter myCounter;

    public StaffDashboardScreen(Staff staff) {
        this.staff = staff;
        setTitle("SmartQ - Staff Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        AppBranding.applyIcon(this);
        setSize(760, 520);
        setLocationRelativeTo(null);

        // -- Top bar --
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel who = new JLabel(staff.getFullName() + "  |  " + staff.getRole()
                + "  |  Counter: " + counterLabel());
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            new StaffAdminLoginScreen().setVisible(true);
            dispose();
        });
        top.add(who, BorderLayout.WEST);
        top.add(logoutBtn, BorderLayout.EAST);

        // -- Overview panel --
        JPanel overview = new JPanel(new GridLayout(1, 3, 10, 0));
        overview.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        overview.add(statTile("Total Waiting", waitingLabel));
        overview.add(statTile("Avg Wait (min)", avgWaitLabel));
        overview.add(statTile("Served Today", servedTodayLabel));

        // -- Table --
        String[] cols = {"Queue #", "Name", "Service", "Joined", "Priority", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        // -- Action buttons --
        JPanel actions = new JPanel();
        JButton serveNextBtn = new JButton("Serve Next");
        serveNextBtn.addActionListener(e -> serveNext());
        JButton markServedBtn = new JButton("Mark as Served");
        markServedBtn.addActionListener(e -> markServed());
        JButton flagUrgentBtn = new JButton("Flag Urgent");
        flagUrgentBtn.addActionListener(e -> flagUrgent());
        JButton walkInBtn = new JButton("Register Walk-In");
        walkInBtn.addActionListener(e -> {
            new WalkInRegistrationScreen(staff).setVisible(true);
            dispose();
        });
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());
        actions.add(serveNextBtn);
        actions.add(markServedBtn);
        actions.add(flagUrgentBtn);
        actions.add(walkInBtn);
        actions.add(refreshBtn);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.add(overview, BorderLayout.NORTH);
        centerWrap.add(scrollPane, BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);

        refresh();

        Timer autoRefresh = new Timer(5000, e -> refresh());
        autoRefresh.start();
    }

    private String counterLabel() {
        List<ServiceCounter> counters = new ServiceCounterDAO().listAll();
        for (ServiceCounter c : counters) {
            if (c.getStaffID() == staff.getStaffID()) {
                myCounter = c;
                return "#" + c.getCounterNumber() + " (" + c.getStatus() + ")";
            }
        }
        return "Unassigned";
    }

    private JPanel statTile(String label, JLabel valueLabel) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        JLabel l = new JLabel(label);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        p.add(l);
        p.add(valueLabel);
        return p;
    }

    private void refresh() {
        List<Queue> active = queueDAO.listActive(null);
        tableModel.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("hh:mm a");
        for (Queue q : active) {
            tableModel.addRow(new Object[]{
                    q.getQueueNumber(), q.getUserFullName(), q.getServiceName(),
                    q.getJoinTime() != null ? q.getJoinTime().format(fmt) : "",
                    q.isPriority() ? "URGENT" : "",
                    q.getStatus()
            });
        }
        waitingLabel.setText(String.valueOf(active.size()));
        int totalWait = active.stream().mapToInt(q -> q.getEstimatedWaitTime() != null ? q.getEstimatedWaitTime() : 0).sum();
        avgWaitLabel.setText(active.isEmpty() ? "0" : String.valueOf(totalWait / active.size()));
        servedTodayLabel.setText("--"); // populated via Report Generation screen (next iteration)
    }

    private void serveNext() {
        Integer counterId = myCounter != null ? myCounter.getCounterID() : null;
        Queue served = queueDAO.serveNext(staff.getStaffID(), counterId, null);
        if (served == null) {
            JOptionPane.showMessageDialog(this, "No customers waiting.");
            return;
        }
        new NotificationDAO().send(new za.ac.spu.smartq.model.Notification(
                served.getUserID(),
                "It's your turn! Please proceed to Counter " + (myCounter != null ? myCounter.getCounterNumber() : "-") + ".",
                "Queue", "In-App"));
        JOptionPane.showMessageDialog(this, "Now serving #" + served.getQueueNumber() + " - " + served.getUserFullName());
        refresh();
    }

    private void markServed() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a customer in the table first.");
            return;
        }
        int queueNumber = (int) tableModel.getValueAt(row, 0);
        List<Queue> active = queueDAO.listActive(null);
        active.stream().filter(q -> q.getQueueNumber() == queueNumber).findFirst()
                .ifPresent(q -> queueDAO.markStatus(q.getQueueID(), "Completed", staff.getStaffID(),
                        myCounter != null ? myCounter.getCounterID() : null));
        refresh();
    }

    private void flagUrgent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a customer in the table first.");
            return;
        }
        int queueNumber = (int) tableModel.getValueAt(row, 0);
        List<Queue> active = queueDAO.listActive(null);
        active.stream().filter(q -> q.getQueueNumber() == queueNumber).findFirst()
                .ifPresent(q -> queueDAO.flagPriority(q.getQueueID()));
        refresh();
    }

}
