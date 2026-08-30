package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.QueueDAO;
import za.ac.spu.smartq.dao.ServiceCounterDAO;
import za.ac.spu.smartq.dao.ServiceDAO;
import za.ac.spu.smartq.model.Admin;
import za.ac.spu.smartq.model.Queue;
import za.ac.spu.smartq.model.Service;
import za.ac.spu.smartq.model.ServiceCounter;
import za.ac.spu.smartq.util.AppBranding;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


public class AdminDashboardScreen extends JFrame {

    private final Admin admin;

    public AdminDashboardScreen(Admin admin) {
        this.admin = admin;
        setTitle("SmartQ - Admin Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        AppBranding.applyIcon(this);
        setSize(780, 540);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel who = new JLabel("Admin: " + admin.getFullName());
        who.setFont(new Font("SansSerif", Font.BOLD, 14));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            new StaffAdminLoginScreen().setVisible(true);
            dispose();
        });
        top.add(who, BorderLayout.WEST);
        top.add(logoutBtn, BorderLayout.EAST);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        sidebar.setPreferredSize(new Dimension(200, 0));

        JButton countersBtn = sidebarButton("Manage Counters");
        countersBtn.addActionListener(e -> {
            new ServiceCounterManagementScreen(admin).setVisible(true);
            dispose();
        });
        JButton servicesBtn = sidebarButton("Manage Services");
        servicesBtn.addActionListener(e -> showServiceManager());
        JButton reportsBtn = sidebarButton("Generate Reports");
        reportsBtn.addActionListener(e -> {
            new ReportGenerationScreen(admin).setVisible(true);
            dispose();
        });
        JButton exportBtn = sidebarButton("Export Today's Report");
        exportBtn.addActionListener(e -> {
            new ReportGenerationScreen(admin).setVisible(true);
            dispose();
        });
        JButton waitingRoomBtn = sidebarButton("Launch Waiting Room Display");
        waitingRoomBtn.addActionListener(e -> new WaitingRoomDisplayScreen().setVisible(true));

        sidebar.add(countersBtn);
        sidebar.add(servicesBtn);
        sidebar.add(reportsBtn);
        sidebar.add(exportBtn);
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(waitingRoomBtn);

        JPanel kpiPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        kpiPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        List<Queue> activeQueue = new QueueDAO().listActive(null);
        List<ServiceCounter> counters = new ServiceCounterDAO().listAll();
        long openCounters = counters.stream().filter(c -> "Open".equals(c.getStatus())).count();
        kpiPanel.add(kpiCard("People Waiting", String.valueOf(activeQueue.size())));
        kpiPanel.add(kpiCard("Open Counters", openCounters + " / " + counters.size()));
        kpiPanel.add(kpiCard("Active Services", String.valueOf(new ServiceDAO().listActive().size())));

        JPanel center = new JPanel(new BorderLayout());
        center.add(kpiPanel, BorderLayout.NORTH);
        JLabel hint = new JLabel("<html><center>Use the sidebar to manage counters, services, and reports.<br>"
                + "The Waiting Room Display opens as a separate full-screen window for public monitors.</center></html>",
                SwingConstants.CENTER);
        hint.setForeground(Color.GRAY);
        center.add(hint, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(center, BorderLayout.CENTER);
    }

    private JButton sidebarButton(String text) {
        JButton b = new JButton(text);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(180, 36));
        return b;
    }

    private JPanel kpiCard(String label, String value) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        JLabel l = new JLabel(label);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel v = new JLabel(value);
        v.setFont(new Font("SansSerif", Font.BOLD, 20));
        v.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(l);
        p.add(v);
        return p;
    }

    private void showServiceManager() {
        String[] cols = {"ID", "Service Name", "Description", "Duration (min)", "Active"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Service s : new ServiceDAO().listAll()) {
            model.addRow(new Object[]{s.getServiceID(), s.getServiceName(), s.getDescription(),
                    s.getEstimatedDuration(), s.isActive() ? "Yes" : "No"});
        }
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(500, 250));

        JButton addBtn = new JButton("Add New Service");
        addBtn.addActionListener(e -> addService(model));
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(scrollPane, BorderLayout.CENTER);
        JPanel actions = new JPanel();
        actions.add(addBtn);
        wrapper.add(actions, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(this, wrapper, "Manage Services", JOptionPane.PLAIN_MESSAGE);
    }

    private void addService(DefaultTableModel model) {
        JTextField nameField = new JTextField();
        JTextField descField = new JTextField();
        JTextField durationField = new JTextField("15");
        JPanel p = new JPanel(new GridLayout(0, 1));
        p.add(new JLabel("Service name:")); p.add(nameField);
        p.add(new JLabel("Description:")); p.add(descField);
        p.add(new JLabel("Estimated duration (min):")); p.add(durationField);

        int result = JOptionPane.showConfirmDialog(this, p, "Add New Service", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        Service s = new Service();
        s.setServiceName(nameField.getText().trim());
        s.setDescription(descField.getText().trim());
        try {
            s.setEstimatedDuration(Integer.parseInt(durationField.getText().trim()));
        } catch (NumberFormatException ex) {
            s.setEstimatedDuration(15);
        }
        s.setActive(true);
        s.setCreatedBy(admin.getAdminID());

        if (s.getServiceName().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Service name is required.");
            return;
        }
        boolean ok = new ServiceDAO().create(s);
        if (ok) {
            model.addRow(new Object[]{"-", s.getServiceName(), s.getDescription(), s.getEstimatedDuration(), "Yes"});
        } else {
            JOptionPane.showMessageDialog(this, "Could not create service.");
        }
    }
}
