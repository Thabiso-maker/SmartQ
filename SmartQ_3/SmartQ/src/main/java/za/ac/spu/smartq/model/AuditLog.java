package za.ac.spu.smartq.model;

import java.time.LocalDateTime;

public class AuditLog {
    private int logID, userID;
    private String userRole, action, description, ipAddress;
    private LocalDateTime timestamp;

    public AuditLog() { }

    public AuditLog(int userID, String userRole, String action, String description) {
        this.userID = userID; this.userRole = userRole;
        this.action = action; this.description = description;
    }

    public int getLogID() { return logID; }
    public void setLogID(int v) { logID = v; }
    public int getUserID() { return userID; }
    public void setUserID(int v) { userID = v; }
    public String getUserRole() { return userRole; }
    public void setUserRole(String v) { userRole = v; }
    public String getAction() { return action; }
    public void setAction(String v) { action = v; }
    public String getDescription() { return description; }
    public void setDescription(String v) { description = v; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime v) { timestamp = v; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String v) { ipAddress = v; }
}
