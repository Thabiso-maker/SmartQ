package za.ac.spu.smartq.model;

import java.time.LocalDateTime;

public class Staff {
    private int staffID;
    private String firstName, lastName, role, username, password, email, department, status;
    private LocalDateTime lastLogin;

    public Staff() { }

    public int getStaffID() { return staffID; }
    public void setStaffID(int v) { staffID = v; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String v) { firstName = v; }
    public String getLastName() { return lastName; }
    public void setLastName(String v) { lastName = v; }
    public String getRole() { return role; }
    public void setRole(String v) { role = v; }
    public String getUsername() { return username; }
    public void setUsername(String v) { username = v; }
    public String getPassword() { return password; }
    public void setPassword(String v) { password = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public String getDepartment() { return department; }
    public void setDepartment(String v) { department = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { status = v; }
    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime v) { lastLogin = v; }
    public String getFullName() { return firstName + " " + lastName; }
}
