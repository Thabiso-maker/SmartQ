package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.ReportDAO;
import za.ac.spu.smartq.dao.ServiceDAO;
import za.ac.spu.smartq.model.Admin;
import za.ac.spu.smartq.model.Report;
import za.ac.spu.smartq.model.Service;
import za.ac.spu.smartq.util.AppBranding;

import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class ReportGenerationScreen extends JFrame {

    private final Admin admin;
    private final JComboBox<String> serviceFilterCombo;
    private final JTextArea resultArea = new JTextArea(12, 45);
    private Report lastReport;

    public ReportGenerationScreen(Admin admin) {
        this.admin = admin;
        setTitle("SmartQ - Report Generation");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        AppBranding.applyIcon(this);
        setSize(560, 520);
        setLocationRelativeTo(null);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        JLabel title = new JLabel("Generate Custom Report");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));

        List<Service> services = new ServiceDAO().listAll();
        String[] options = new String[services.size() + 1];
        options[0] = "All Services";
        for (int i = 0; i < services.size(); i++) options[i + 1] = services.get(i).getServiceName();
        serviceFilterCombo = new JComboBox<>(options);

        JButton generateBtn = new JButton("Generate");
        generateBtn.addActionListener(e -> generate());

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterRow.add(new JLabel("Scope (Today's data):"));
        filterRow.add(serviceFilterCombo);
        filterRow.add(generateBtn);

        top.add(title);
        top.add(filterRow);

        resultArea.setEditable(false);
        resultArea.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JPanel bottom = new JPanel();
        JButton printBtn = new JButton("Print");
        printBtn.addActionListener(e -> {
            try {
                resultArea.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Printing not available in this environment.");
            }
        });
        JButton exportBtn = new JButton("Export CSV");
        exportBtn.addActionListener(e -> exportCsv());
        JButton backBtn = new JButton("Back to Dashboard");
        backBtn.addActionListener(e -> {
            new AdminDashboardScreen(admin).setVisible(true);
            dispose();
        });
        bottom.add(printBtn);
        bottom.add(exportBtn);
        bottom.add(backBtn);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(resultArea), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void generate() {
        List<Service> services = new ServiceDAO().listAll();
        Integer serviceID = null;
        int idx = serviceFilterCombo.getSelectedIndex();
        if (idx > 0) serviceID = services.get(idx - 1).getServiceID();

        lastReport = new ReportDAO().generateDailyReport(admin.getAdminID(), serviceID);
        resultArea.setText(
                "SmartQ Operational Report\n"
                        + "==========================\n"
                        + "Date:               " + lastReport.getReportDate() + "\n"
                        + "Scope:              " + serviceFilterCombo.getSelectedItem() + "\n"
                        + "Total Served:       " + lastReport.getTotalServed() + "\n"
                        + "Average Wait Time:  " + String.format("%.1f", lastReport.getAvgWaitTime()) + " minutes\n"
                        + "Peak Hour:          " + (lastReport.getPeakHour() != null ? lastReport.getPeakHour() : "N/A") + "\n"
                        + "Generated At:       " + lastReport.getGeneratedTime() + "\n"
                        + "Report ID:          #" + lastReport.getReportID() + "\n"
        );
    }

    private void exportCsv() {
        if (lastReport == null) {
            JOptionPane.showMessageDialog(this, "Generate a report first.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("smartq_report_" + lastReport.getReportDate() + ".csv"));
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        try (FileWriter fw = new FileWriter(chooser.getSelectedFile())) {
            fw.write("Field,Value\n");
            fw.write("Date," + lastReport.getReportDate() + "\n");
            fw.write("TotalServed," + lastReport.getTotalServed() + "\n");
            fw.write("AvgWaitTime," + lastReport.getAvgWaitTime() + "\n");
            fw.write("PeakHour," + (lastReport.getPeakHour() != null ? lastReport.getPeakHour() : "") + "\n");
            JOptionPane.showMessageDialog(this, "Exported to " + chooser.getSelectedFile().getName());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Export failed: " + e.getMessage());
        }
    }
}
