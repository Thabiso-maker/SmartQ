-- ============================================================
-- SmartQ - Smart Queue and Service Optimization System
-- Database Schema (MySQL 8.0+)
-- Matches Phase 3 Design Specification, Section 3
-- ============================================================

DROP DATABASE IF EXISTS smartq;
CREATE DATABASE smartq CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE smartq;

CREATE TABLE User (
    userID           INT AUTO_INCREMENT PRIMARY KEY,
    firstName        VARCHAR(50)  NOT NULL,
    lastName         VARCHAR(50)  NOT NULL,
    idNumber         VARCHAR(20)  NOT NULL UNIQUE,
    email            VARCHAR(100) NOT NULL UNIQUE,
    phoneNumber      VARCHAR(15),
    password         VARCHAR(255) NOT NULL,
    serviceType      VARCHAR(50),
    registrationDate DATE NOT NULL DEFAULT (CURRENT_DATE),
    status           VARCHAR(20) NOT NULL DEFAULT 'Active'
);

CREATE TABLE Staff (
    staffID    INT AUTO_INCREMENT PRIMARY KEY,
    firstName  VARCHAR(50) NOT NULL,
    lastName   VARCHAR(50) NOT NULL,
    role       VARCHAR(50) NOT NULL,
    username   VARCHAR(50) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    email      VARCHAR(100),
    department VARCHAR(100),
    status     VARCHAR(20) NOT NULL DEFAULT 'Active',
    lastLogin  DATETIME NULL
);

CREATE TABLE Admin (
    adminID     INT AUTO_INCREMENT PRIMARY KEY,
    firstName   VARCHAR(50) NOT NULL,
    lastName    VARCHAR(50) NOT NULL,
    username    VARCHAR(50) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    email       VARCHAR(100),
    createdDate DATE NOT NULL DEFAULT (CURRENT_DATE)
);

CREATE TABLE Service (
    serviceID         INT AUTO_INCREMENT PRIMARY KEY,
    serviceName       VARCHAR(100) NOT NULL,
    description       TEXT,
    estimatedDuration INT NOT NULL DEFAULT 15,
    isActive          BOOLEAN NOT NULL DEFAULT TRUE,
    createdBy         INT,
    CONSTRAINT fk_service_admin FOREIGN KEY (createdBy) REFERENCES Admin(adminID)
        ON DELETE SET NULL
);

CREATE TABLE ServiceCounter (
    counterID     INT AUTO_INCREMENT PRIMARY KEY,
    counterNumber INT NOT NULL,
    serviceID     INT,
    staffID       INT,
    status        VARCHAR(10) NOT NULL DEFAULT 'Closed',
    location      VARCHAR(100),
    CONSTRAINT fk_counter_service FOREIGN KEY (serviceID) REFERENCES Service(serviceID)
        ON DELETE SET NULL,
    CONSTRAINT fk_counter_staff FOREIGN KEY (staffID) REFERENCES Staff(staffID)
        ON DELETE SET NULL
);

CREATE TABLE Queue (
    queueID            INT AUTO_INCREMENT PRIMARY KEY,
    userID             INT NOT NULL,
    serviceID          INT NOT NULL,
    queueNumber        INT NOT NULL,
    estimatedWaitTime  INT,
    actualWaitTime     INT,
    status             VARCHAR(20) NOT NULL DEFAULT 'Waiting',
    joinTime           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    servedTime         DATETIME NULL,
    staffID            INT NULL,
    counterID          INT NULL,
    isPriority         BOOLEAN NOT NULL DEFAULT FALSE,
    notes              TEXT,
    CONSTRAINT fk_queue_user FOREIGN KEY (userID) REFERENCES User(userID)
        ON DELETE CASCADE,
    CONSTRAINT fk_queue_service FOREIGN KEY (serviceID) REFERENCES Service(serviceID),
    CONSTRAINT fk_queue_staff FOREIGN KEY (staffID) REFERENCES Staff(staffID)
        ON DELETE SET NULL,
    CONSTRAINT fk_queue_counter FOREIGN KEY (counterID) REFERENCES ServiceCounter(counterID)
        ON DELETE SET NULL,
    CONSTRAINT chk_queue_status CHECK (status IN ('Waiting','Notified','BeingServed','Completed','Cancelled'))
);

CREATE TABLE Notification (
    notificationID   INT AUTO_INCREMENT PRIMARY KEY,
    userID           INT NOT NULL,
    message          TEXT NOT NULL,
    notificationType VARCHAR(30) NOT NULL DEFAULT 'System',
    sentTime         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    isRead           BOOLEAN NOT NULL DEFAULT FALSE,
    channel          VARCHAR(20) NOT NULL DEFAULT 'In-App',
    CONSTRAINT fk_notification_user FOREIGN KEY (userID) REFERENCES User(userID)
        ON DELETE CASCADE
);

CREATE TABLE Appointment (
    appointmentID   INT AUTO_INCREMENT PRIMARY KEY,
    userID          INT NOT NULL,
    serviceID       INT NOT NULL,
    appointmentDate DATE NOT NULL,
    appointmentTime TIME NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'Pending',
    createdDate     DATE NOT NULL DEFAULT (CURRENT_DATE),
    notes           TEXT,
    CONSTRAINT fk_appointment_user FOREIGN KEY (userID) REFERENCES User(userID)
        ON DELETE CASCADE,
    CONSTRAINT fk_appointment_service FOREIGN KEY (serviceID) REFERENCES Service(serviceID)
);

CREATE TABLE Report (
    reportID      INT AUTO_INCREMENT PRIMARY KEY,
    generatedBy   INT NOT NULL,
    reportDate    DATE NOT NULL,
    totalServed   INT DEFAULT 0,
    avgWaitTime   DECIMAL(5,2) DEFAULT 0,
    peakHour      TIME NULL,
    generatedTime DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    serviceID     INT NULL,
    CONSTRAINT fk_report_admin FOREIGN KEY (generatedBy) REFERENCES Admin(adminID),
    CONSTRAINT fk_report_service FOREIGN KEY (serviceID) REFERENCES Service(serviceID)
        ON DELETE SET NULL
);

CREATE TABLE AuditLog (
    logID       INT AUTO_INCREMENT PRIMARY KEY,
    userID      INT NOT NULL,
    userRole    VARCHAR(20) NOT NULL,
    action      VARCHAR(100) NOT NULL,
    description TEXT,
    timestamp   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ipAddress   VARCHAR(45)
);

CREATE INDEX idx_queue_status ON Queue(status);
CREATE INDEX idx_queue_service ON Queue(serviceID);
CREATE INDEX idx_notification_user ON Notification(userID, isRead);
CREATE INDEX idx_appointment_date ON Appointment(appointmentDate);

-- ============================================================
-- Seed data for development/testing
-- ============================================================
-- Passwords below are salted SHA-256 hashes (see util.PasswordUtil) for:
-- admin -> admin123 | staff (both) -> staff123 | John Doe -> password1
INSERT INTO Admin (firstName, lastName, username, password, email)
VALUES ('System', 'Administrator', 'admin',
        'yTbUcg+5n1Bc6HDcj2zi/Q==:yuMgTwweFT8WY+JJnvgbaOY/bD9TeWmDgdoks69fQ3M=', 'admin@smartq.com');

INSERT INTO Service (serviceName, description, estimatedDuration, createdBy) VALUES
('Smart ID', 'Smart ID application and collection', 20, 1),
('Passport', 'Passport application and collection', 25, 1),
('Collections', 'Document collection', 10, 1),
('Healthcare', 'General healthcare consultation', 15, 1);

INSERT INTO Staff (firstName, lastName, role, username, password, email, department) VALUES
('Nomsa', 'Dube', 'Receptionist', 'nomsa.dube',
 '4+5mbi7Lz9HcOEd0dwB+bw==:zYonUsxJOBi3sBwM21HDicrHmusqcbxImsiAFMKZBqs=', 'nomsa@smartq.com', 'Front Desk'),
('Sipho', 'Khumalo', 'Officer', 'sipho.khumalo',
 '4+5mbi7Lz9HcOEd0dwB+bw==:zYonUsxJOBi3sBwM21HDicrHmusqcbxImsiAFMKZBqs=', 'sipho@smartq.com', 'Smart ID');

INSERT INTO ServiceCounter (counterNumber, serviceID, staffID, status, location) VALUES
(1, 1, 2, 'Open', 'Room 4A'),
(2, 2, NULL, 'Closed', 'Room 4B'),
(3, 4, NULL, 'Closed', 'Room 2C');

INSERT INTO User (firstName, lastName, idNumber, email, phoneNumber, password, serviceType) VALUES
('John', 'Doe', '9001015800083', 'john.doe@example.com', '0821234567',
 'bQLWpyF8YHvvNautlO96LA==:tUZUBV5oOH3CHTfDLmVbuj/ulXGpVLGNx4hhmXk8DEs=', 'Smart ID');
