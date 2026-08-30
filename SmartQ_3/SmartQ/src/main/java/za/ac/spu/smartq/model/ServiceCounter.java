package za.ac.spu.smartq.model;

public class ServiceCounter {
    private int counterID, counterNumber, serviceID, staffID;
    private String status, location;

    public ServiceCounter() { }

    public int getCounterID() { return counterID; }
    public void setCounterID(int v) { counterID = v; }
    public int getCounterNumber() { return counterNumber; }
    public void setCounterNumber(int v) { counterNumber = v; }
    public int getServiceID() { return serviceID; }
    public void setServiceID(int v) { serviceID = v; }
    public int getStaffID() { return staffID; }
    public void setStaffID(int v) { staffID = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { status = v; }
    public String getLocation() { return location; }
    public void setLocation(String v) { location = v; }
}
