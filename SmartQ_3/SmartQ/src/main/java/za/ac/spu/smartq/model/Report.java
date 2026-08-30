package za.ac.spu.smartq.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Report {
    private int reportID, generatedBy, totalServed;
    private LocalDate reportDate;
    private double avgWaitTime;
    private LocalTime peakHour;
    private LocalDateTime generatedTime;
    private Integer serviceID;

    public Report() { }

    public int getReportID() { return reportID; }
    public void setReportID(int v) { reportID = v; }
    public int getGeneratedBy() { return generatedBy; }
    public void setGeneratedBy(int v) { generatedBy = v; }
    public LocalDate getReportDate() { return reportDate; }
    public void setReportDate(LocalDate v) { reportDate = v; }
    public int getTotalServed() { return totalServed; }
    public void setTotalServed(int v) { totalServed = v; }
    public double getAvgWaitTime() { return avgWaitTime; }
    public void setAvgWaitTime(double v) { avgWaitTime = v; }
    public LocalTime getPeakHour() { return peakHour; }
    public void setPeakHour(LocalTime v) { peakHour = v; }
    public LocalDateTime getGeneratedTime() { return generatedTime; }
    public void setGeneratedTime(LocalDateTime v) { generatedTime = v; }
    public Integer getServiceID() { return serviceID; }
    public void setServiceID(Integer v) { serviceID = v; }
}
