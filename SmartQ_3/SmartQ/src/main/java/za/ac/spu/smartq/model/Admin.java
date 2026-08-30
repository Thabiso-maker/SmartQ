package za.ac.spu.smartq.model;

import java.time.LocalDate;

public class Admin {
    private int adminID;
    private String firstName, lastName, username, password, email;
    private LocalDate createdDate;

    public Admin() { }

    public int getAdminID() { return adminID; }
    public void setAdminID(int v) { adminID = v; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String v) { firstName = v; }
    public String getLastName() { return lastName; }
    public void setLastName(String v) { lastName = v; }
    public String getUsername() { return username; }
    public void setUsername(String v) { username = v; }
    public String getPassword() { return password; }
    public void setPassword(String v) { password = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate v) { createdDate = v; }
    public String getFullName() { return firstName + " " + lastName; }
}
