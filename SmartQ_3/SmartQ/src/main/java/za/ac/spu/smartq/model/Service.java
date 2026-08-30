package za.ac.spu.smartq.model;

public class Service {
    private int serviceID;
    private String serviceName, description;
    private int estimatedDuration;
    private boolean active;
    private int createdBy;

    public Service() { }

    public int getServiceID() { return serviceID; }
    public void setServiceID(int v) { serviceID = v; }
    public String getServiceName() { return serviceName; }
    public void setServiceName(String v) { serviceName = v; }
    public String getDescription() { return description; }
    public void setDescription(String v) { description = v; }
    public int getEstimatedDuration() { return estimatedDuration; }
    public void setEstimatedDuration(int v) { estimatedDuration = v; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { active = v; }
    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int v) { createdBy = v; }

    @Override
    public String toString() { return serviceName; }
}
