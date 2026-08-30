package za.ac.spu.smartq.model;

import java.time.LocalDateTime;

public class Queue {
    private int queueID, userID, serviceID, queueNumber;
    private Integer estimatedWaitTime, actualWaitTime, staffID, counterID;
    private String status, notes;
    private LocalDateTime joinTime, servedTime;
    private boolean priority;

    // Joined display fields (not DB columns, populated by DAO joins for the UI)
    private String userFullName, serviceName;
    private Integer counterNumber;

    public Queue() { }

    public int getQueueID() { return queueID; }
    public void setQueueID(int v) { queueID = v; }
    public int getUserID() { return userID; }
    public void setUserID(int v) { userID = v; }
    public int getServiceID() { return serviceID; }
    public void setServiceID(int v) { serviceID = v; }
    public int getQueueNumber() { return queueNumber; }
    public void setQueueNumber(int v) { queueNumber = v; }
    public Integer getEstimatedWaitTime() { return estimatedWaitTime; }
    public void setEstimatedWaitTime(Integer v) { estimatedWaitTime = v; }
    public Integer getActualWaitTime() { return actualWaitTime; }
    public void setActualWaitTime(Integer v) { actualWaitTime = v; }
    public Integer getStaffID() { return staffID; }
    public void setStaffID(Integer v) { staffID = v; }
    public Integer getCounterID() { return counterID; }
    public void setCounterID(Integer v) { counterID = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { status = v; }
    public String getNotes() { return notes; }
    public void setNotes(String v) { notes = v; }
    public LocalDateTime getJoinTime() { return joinTime; }
    public void setJoinTime(LocalDateTime v) { joinTime = v; }
    public LocalDateTime getServedTime() { return servedTime; }
    public void setServedTime(LocalDateTime v) { servedTime = v; }
    public boolean isPriority() { return priority; }
    public void setPriority(boolean v) { priority = v; }
    public String getUserFullName() { return userFullName; }
    public void setUserFullName(String v) { userFullName = v; }
    public String getServiceName() { return serviceName; }
    public void setServiceName(String v) { serviceName = v; }
    public Integer getCounterNumber() { return counterNumber; }
    public void setCounterNumber(Integer v) { counterNumber = v; }
}
