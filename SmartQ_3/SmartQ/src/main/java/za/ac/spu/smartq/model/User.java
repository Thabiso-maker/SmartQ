package za.ac.spu.smartq.model;

import java.time.LocalDate;

public class User {
    private int userID;
    private String firstName, lastName, idNumber, email, phoneNumber, password, serviceType, status;
    private LocalDate registrationDate;

    public User() { }

    public User(String firstName, String lastName, String idNumber, String email,
                String phoneNumber, String password, String serviceType) {
        this.firstName = firstName; this.lastName = lastName; this.idNumber = idNumber;
        this.email = email; this.phoneNumber = phoneNumber; this.password = password;
        this.serviceType = serviceType;
    }

    public int getUserID() { return userID; }
    public void setUserID(int userID) { this.userID = userID; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String v) { firstName = v; }
    public String getLastName() { return lastName; }
    public void setLastName(String v) { lastName = v; }
    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String v) { idNumber = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String v) { phoneNumber = v; }
    public String getPassword() { return password; }
    public void setPassword(String v) { password = v; }
    public String getServiceType() { return serviceType; }
    public void setServiceType(String v) { serviceType = v; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate v) { registrationDate = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { status = v; }
    public String getFullName() { return firstName + " " + lastName; }
}
