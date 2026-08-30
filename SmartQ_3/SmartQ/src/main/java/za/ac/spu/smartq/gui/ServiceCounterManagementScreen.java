package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.ServiceCounterDAO;
import za.ac.spu.smartq.dao.ServiceDAO;
import za.ac.spu.smartq.model.Admin;
import za.ac.spu.smartq.model.Service;
import za.ac.spu.smartq.model.ServiceCounter;
import za.ac.spu.smartq.util.AppBranding;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ServiceCounterManagementScreen extends JFrame {

    private final Admin admin;
    private final DefaultTableModel model;
    private final JTable table;

    public ServiceCounterManagementScreen(Admin admin) {
        this.admin = admin;
        setTitle("SmartQ - Service Counter Management");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        AppBranding.applyIcon(this);
        setSize(700, 460);
        setLocationRelativeTo(null);

        JLabel title = new JLabel("  Service Counter Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        String[] cols = {"Counter #", "Location", "Service", "Staff", "Status"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        load();

        JPanel actions = new JPanel();
        JButton openBtn = new JButton("Open Counter");
        openBtn.addActionListener(e -> setStatus("Open"));
        JButton closeBtn = new JButton("Close Counter");
        closeBtn.addActionListener(e -> setStatus("Closed"));
        JButton assignBtn = new JButton("Reassign Service");
        assignBtn.addActionListener(e -> reassignService());
        JButton saveBtn = new JButton("Save & Back to Dashboard");
        saveBtn.addActionListener(e -> {
            new AdminDashboardScreen(admin).setVisible(true);
            dispose();
        });
        actions.add(openBtn);
        actions.add(closeBtn);
        actions.add(assignBtn);
        actions.add(saveBtn);

        setLayout(new BorderLayout());
        add(title, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    private void load() {
        model.setRowCount(0);
        List<ServiceCounter> counters = new ServiceCounterDAO().listAll();
        List<Service> services = new ServiceDAO().listAll();
        for (ServiceCounter c : counters) {
            String svcName = services.stream().filter(s -> s.getServiceID() == c.getServiceID())
                    .map(Service::getServiceName).findFirst().orElse("Unassigned");
            model.addRow(new Object[]{c.getCounterNumber(), c.getLocation(), svcName,
                    c.getStaffID() > 0 ? "Staff #" + c.getStaffID() : "Unassigned", c.getStatus()});
        }
    }

    private ServiceCounter selectedCounter() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a counter first.");
            return null;
        }
        int counterNumber = (int) model.getValueAt(row, 0);
        return new ServiceCounterDAO().listAll().stream()
                .filter(c -> c.getCounterNumber() == counterNumber).findFirst().orElse(null);
    }

    private void setStatus(String status) {
        ServiceCounter c = selectedCounter();
        if (c == null) return;
        new ServiceCounterDAO().updateStatus(c.getCounterID(), status);
        load();
    }

    private void reassignService() {
        ServiceCounter c = selectedCounter();
        if (c == null) return;
        List<Service> services = new ServiceDAO().listActive();
        Service chosen = (Service) JOptionPane.showInputDialog(this, "Assign counter " + c.getCounterNumber() + " to:",
                "Reassign Service", JOptionPane.PLAIN_MESSAGE, null, services.toArray(), null);
        if (chosen == null) return;
        new ServiceCounterDAO().reassignService(c.getCounterID(), chosen.getServiceID());
        JOptionPane.showMessageDialog(this, "Counter " + c.getCounterNumber() + " reassigned to " + chosen.getServiceName() + ".");
        load();
    }
}
