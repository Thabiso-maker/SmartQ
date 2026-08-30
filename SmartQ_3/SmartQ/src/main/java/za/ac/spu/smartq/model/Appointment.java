package za.ac.spu.smartq.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    private int appointmentID, userID, serviceID;
    private LocalDate appointmentDate, createdDate;
    private LocalTime appointmentTime;
    private String status, notes;

    public Appointment() { }

    public int getAppointmentID() { return appointmentID; }
    public void setAppointmentID(int v) { appointmentID = v; }
    public int getUserID() { return userID; }
    public void setUserID(int v) { userID = v; }
    public int getServiceID() { return serviceID; }
    public void setServiceID(int v) { serviceID = v; }
    public LocalDate getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(LocalDate v) { appointmentDate = v; }
    public LocalTime getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(LocalTime v) { appointmentTime = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { status = v; }
    public String getNotes() { return notes; }
    public void setNotes(String v) { notes = v; }
    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate v) { createdDate = v; }
}
