package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.AppointmentDAO;
import za.ac.spu.smartq.dao.ServiceDAO;
import za.ac.spu.smartq.model.Appointment;
import za.ac.spu.smartq.model.Service;
import za.ac.spu.smartq.model.User;
import za.ac.spu.smartq.util.AppBranding;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AppointmentBookingScreen extends JFrame {

    private final User user;
    private final JComboBox<Service> serviceCombo;
    private final JComboBox<String> dateCombo;
    private final JComboBox<LocalTime> timeCombo;
    private final JLabel summaryLabel = new JLabel();
    private final JTextArea notesArea = new JTextArea(3, 20);

    // Fixed daily slot grid (9:00 - 15:30, 30-min increments) matching the wireframe's "available slots" grid
    private static final LocalTime[] SLOTS = buildSlots();

    private static LocalTime[] buildSlots() {
        LocalTime start = LocalTime.of(9, 0);
        LocalTime end = LocalTime.of(15, 30);
        java.util.List<LocalTime> list = new java.util.ArrayList<>();
        LocalTime t = start;
        while (!t.isAfter(end)) {
            list.add(t);
            t = t.plusMinutes(30);
        }
        return list.toArray(new LocalTime[0]);
    }

    public AppointmentBookingScreen(User user) {
        this.user = user;
        setTitle("SmartQ - Book an Appointment");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        AppBranding.applyIcon(this);
        setSize(460, 480);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel title = new JLabel("Book an Appointment");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        List<Service> services = new ServiceDAO().listActive();
        serviceCombo = new JComboBox<>(services.toArray(new Service[0]));
        serviceCombo.setAlignmentX(Component.CENTER_ALIGNMENT);
        serviceCombo.addActionListener(e -> updateSummary());

        // Next 14 days, excluding today (matches "limited to future dates" in the spec)
        String[] dates = new String[14];
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE, yyyy/MM/dd");
        for (int i = 0; i < 14; i++) {
            dates[i] = LocalDate.now().plusDays(i + 1).format(fmt);
        }
        dateCombo = new JComboBox<>(dates);
        dateCombo.setAlignmentX(Component.CENTER_ALIGNMENT);
        dateCombo.addActionListener(e -> updateSummary());

        timeCombo = new JComboBox<>(SLOTS);
        timeCombo.setAlignmentX(Component.CENTER_ALIGNMENT);
        timeCombo.addActionListener(e -> updateSummary());

        notesArea.setLineWrap(true);
        notesArea.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        summaryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        summaryLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JButton confirmBtn = new JButton("Confirm Booking");
        confirmBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        confirmBtn.addActionListener(e -> confirmBooking());

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBorderPainted(false);
        cancelBtn.setContentAreaFilled(false);
        cancelBtn.setForeground(Color.BLUE);
        cancelBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        cancelBtn.addActionListener(e -> {
            new CustomerHomeScreen(user).setVisible(true);
            dispose();
        });

        JLabel reminder = new JLabel("<html><center><i>You may reschedule or cancel up to 24 hours before your appointment.</i></center></html>");
        reminder.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(15));
        panel.add(new JLabel("Service Type"));
        panel.add(serviceCombo);
        panel.add(Box.createVerticalStrut(8));
        panel.add(new JLabel("Date"));
        panel.add(dateCombo);
        panel.add(Box.createVerticalStrut(8));
        panel.add(new JLabel("Time Slot"));
        panel.add(timeCombo);
        panel.add(Box.createVerticalStrut(8));
        panel.add(new JLabel("Notes (optional)"));
        panel.add(new JScrollPane(notesArea));
        panel.add(summaryLabel);
        panel.add(confirmBtn);
        panel.add(cancelBtn);
        panel.add(reminder);

        setContentPane(new JScrollPane(panel));
        updateSummary();
    }

    private LocalDate selectedDate() {
        int idx = dateCombo.getSelectedIndex();
        return LocalDate.now().plusDays(idx + 1);
    }

    private void updateSummary() {
        Service s = (Service) serviceCombo.getSelectedItem();
        LocalTime t = (LocalTime) timeCombo.getSelectedItem();
        if (s == null || t == null) return;
        boolean taken = new AppointmentDAO().isSlotTaken(s.getServiceID(), selectedDate(), t);
        summaryLabel.setForeground(taken ? Color.RED : new Color(0, 130, 0));
        summaryLabel.setText("<html><center>" + s.getServiceName() + " on " + dateCombo.getSelectedItem()
                + " at " + t + (taken ? "<br><b>This slot is already booked — choose another.</b>" : "<br>Slot available")
                + "</center></html>");
    }

    private void confirmBooking() {
        Service s = (Service) serviceCombo.getSelectedItem();
        LocalTime t = (LocalTime) timeCombo.getSelectedItem();
        if (s == null || t == null) return;

        AppointmentDAO dao = new AppointmentDAO();
        if (dao.isSlotTaken(s.getServiceID(), selectedDate(), t)) {
            JOptionPane.showMessageDialog(this, "That time slot is already booked. Please select another.");
            return;
        }

        Appointment a = new Appointment();
        a.setUserID(user.getUserID());
        a.setServiceID(s.getServiceID());
        a.setAppointmentDate(selectedDate());
        a.setAppointmentTime(t);
        a.setNotes(notesArea.getText().trim());

        boolean ok = dao.book(a);
        if (!ok) {
            JOptionPane.showMessageDialog(this, "Could not book the appointment. Please try again.");
            return;
        }

        JOptionPane.showMessageDialog(this, "Appointment confirmed for " + dateCombo.getSelectedItem() + " at " + t + ".");
        new CustomerHomeScreen(user).setVisible(true);
        dispose();
    }
}
