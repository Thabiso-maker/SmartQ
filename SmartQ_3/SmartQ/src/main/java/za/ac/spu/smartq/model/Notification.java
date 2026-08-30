package za.ac.spu.smartq.model;

import java.time.LocalDateTime;

public class Notification {
    private int notificationID, userID;
    private String message, notificationType, channel;
    private LocalDateTime sentTime;
    private boolean read;

    public Notification() { }

    public Notification(int userID, String message, String notificationType, String channel) {
        this.userID = userID; this.message = message;
        this.notificationType = notificationType; this.channel = channel;
    }

    public int getNotificationID() { return notificationID; }
    public void setNotificationID(int v) { notificationID = v; }
    public int getUserID() { return userID; }
    public void setUserID(int v) { userID = v; }
    public String getMessage() { return message; }
    public void setMessage(String v) { message = v; }
    public String getNotificationType() { return notificationType; }
    public void setNotificationType(String v) { notificationType = v; }
    public String getChannel() { return channel; }
    public void setChannel(String v) { channel = v; }
    public LocalDateTime getSentTime() { return sentTime; }
    public void setSentTime(LocalDateTime v) { sentTime = v; }
    public boolean isRead() { return read; }
    public void setRead(boolean v) { read = v; }
}
