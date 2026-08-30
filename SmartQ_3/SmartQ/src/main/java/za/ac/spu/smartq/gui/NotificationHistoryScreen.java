package za.ac.spu.smartq.gui;

import za.ac.spu.smartq.dao.NotificationDAO;
import za.ac.spu.smartq.model.Notification;
import za.ac.spu.smartq.model.User;
import za.ac.spu.smartq.util.AppBranding;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class NotificationHistoryScreen extends JFrame {

    private final User user;
    private final DefaultListModel<Notification> listModel = new DefaultListModel<>();
    private final JList<Notification> list = new JList<>(listModel);
    private String filter = "All";

    public NotificationHistoryScreen(User user) {
        this.user = user;
        setTitle("SmartQ - My Notifications");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        AppBranding.applyIcon(this);
        setSize(460, 520);
        setLocationRelativeTo(null);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("My Notifications");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(title);

        JPanel filterBar = new JPanel();
        for (String f : new String[]{"All", "Unread", "Queue", "Appointments"}) {
            JButton fb = new JButton(f);
            fb.addActionListener(e -> {
                filter = f;
                refresh();
            });
            filterBar.add(fb);
        }
        top.add(filterBar);

        JPanel actionsTop = new JPanel();
        JButton markReadBtn = new JButton("Mark All as Read");
        markReadBtn.addActionListener(e -> {
            new NotificationDAO().markAllRead(user.getUserID());
            refresh();
        });
        actionsTop.add(markReadBtn);
        top.add(actionsTop);

        list.setCellRenderer(new NotificationCellRenderer());
        JScrollPane scrollPane = new JScrollPane(list);

        JButton homeBtn = new JButton("Back to Home");
        homeBtn.addActionListener(e -> {
            new CustomerHomeScreen(user).setVisible(true);
            dispose();
        });

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(homeBtn, BorderLayout.SOUTH);

        refresh();
    }

    private void refresh() {
        listModel.clear();
        List<Notification> all = new NotificationDAO().listForUser(user.getUserID());
        for (Notification n : all) {
            if (filter.equals("Unread") && n.isRead()) continue;
            if (filter.equals("Queue") && !"Queue".equals(n.getNotificationType())) continue;
            if (filter.equals("Appointments") && !"Appointment".equals(n.getNotificationType())) continue;
            listModel.addElement(n);
        }
        if (listModel.isEmpty()) {
            listModel.addElement(null); // renders as empty-state message
        }
    }

    private static class NotificationCellRenderer extends JPanel implements ListCellRenderer<Notification> {
        private final JLabel label = new JLabel();

        NotificationCellRenderer() {
            setLayout(new BorderLayout());
            add(label, BorderLayout.CENTER);
            setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Notification> jList, Notification n,
                                                        int index, boolean isSelected, boolean cellHasFocus) {
            if (n == null) {
                label.setText("<html><i>No notifications yet.</i></html>");
                setBackground(Color.WHITE);
                return this;
            }
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM d, hh:mm a");
            String when = n.getSentTime() != null ? n.getSentTime().format(fmt) : "";
            String dot = n.isRead() ? "" : "<font color='blue'>&#9679;</font> ";
            label.setText("<html>" + dot + "<b>[" + n.getNotificationType() + "]</b> " + n.getMessage()
                    + "<br><span style='color:gray;font-size:90%'>" + when + "</span></html>");
            setBackground(isSelected ? new Color(230, 240, 255) : Color.WHITE);
            return this;
        }
    }
}
