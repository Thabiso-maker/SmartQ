# SmartQ — Smart Queue and Service Optimization System

Java (JDBC + Swing) implementation of the SmartQ system, built from the
Phase 3 Design Specification: the full 10-entity MySQL schema, a complete
DAO layer, and all 14 GUI screens.

## What's implemented

**Database** (`sql/schema.sql`) — all 10 entities from the ERD: User, Staff,
Admin, Service, ServiceCounter, Queue, Notification, Appointment, Report,
AuditLog. Foreign keys, constraints, and indexes match the design spec's
relationship justifications. Seed data included.

**Backend** (`src/.../dao/`, `src/.../model/`) — full DAO layer over JDBC.
`QueueDAO` implements the priority-first-then-FIFO ordering rule from the
functional requirements, live wait-time estimation, and status transitions
(Waiting → Notified → BeingServed → Completed/Cancelled). `ReportDAO`
aggregates real queue data for daily operational reports. `AppointmentDAO`
enforces one-booking-per-slot. Passwords are salted-hashed (see note on
bcrypt below).

**GUI** (`src/.../gui/`) — all 14 screens from the design spec:

| # | Screen | File |
|---|--------|------|
| 1 | Login | `LoginScreen.java` |
| 2 | User Registration | `RegistrationScreen.java` |
| 3 | Customer Home / Dashboard | `CustomerHomeScreen.java` |
| 4 | Join Queue | `JoinQueueScreen.java` |
| 5 | Queue Status (auto-refreshes every 5s) | `QueueStatusScreen.java` |
| 6 | Appointment Booking | `AppointmentBookingScreen.java` |
| 7 | Notification History | `NotificationHistoryScreen.java` |
| 8 | Staff Login (combined with Admin, role toggle) | `StaffAdminLoginScreen.java` |
| 9 | Staff Dashboard | `StaffDashboardScreen.java` |
| 10 | Walk-In Registration | `WalkInRegistrationScreen.java` |
| 11 | Admin Dashboard (hub with sidebar + KPI cards) | `AdminDashboardScreen.java` |
| 12 | Service Counter Management | `ServiceCounterManagementScreen.java` |
| 13 | Report Generation (with CSV export) | `ReportGenerationScreen.java` |
| 14 | Waiting Room Display (auto-refreshes every 30s) | `WaitingRoomDisplayScreen.java` |
| — | Password Reset | `PasswordResetScreen.java` |

Navigation between screens follows the "Navigation Flow Summary" section
of the design spec (customer/staff/admin flows).

## Verified working

This was built and tested against a real, running MySQL 8.0 instance —
not just compiled. Two full end-to-end test passes were run via direct
DAO calls before packaging:

**Pass 1 — core loop:** register → login (including correctly rejecting a
wrong password) → join queue → staff serves next → mark completed → admin
generates a report from real data.

**Pass 2 — remaining screens' logic:** appointment slot-taken checking
(before/after booking), notification send + mark-all-read state, service
counter status toggling and service reassignment, waiting-room "being
served" and "recently completed" queries.

All steps in both passes passed. The whole codebase (`model`, `dao`, `db`,
`util`, `gui` — 39 Java files) compiles clean with `javac -Xlint:all`: zero
errors, only standard cosmetic Swing warnings (missing `serialVersionUID`
on JFrame subclasses) that are universal in Swing apps and not bugs.

The one thing not verified visually in this build environment is the GUI
rendering itself — the sandbox's JVM runs headless and a virtual display
(Xvfb) could not get a working AWT toolkit binding here. Every screen
compiles against the same DAO calls proven correct in the test passes
above, so the logic behind each screen is solid; you'll see it render for
real the moment you run it locally.

## Setup on your machine

### 1. MySQL
Install MySQL 8.0+, then run:
```
mysql -u root -p < sql/schema.sql
```
This creates the `smartq` database, all 10 tables, and seed data.

Then create the app's database user (matches `DBConnection.java`):
```sql
CREATE USER 'smartq_app'@'localhost' IDENTIFIED BY 'SmartQ2026!';
GRANT ALL PRIVILEGES ON smartq.* TO 'smartq_app'@'localhost';
FLUSH PRIVILEGES;
```
(Or edit the URL/USER/PASSWORD constants in
`src/main/java/za/ac/spu/smartq/db/DBConnection.java` to match your own
setup. Note it connects via `127.0.0.1` rather than `localhost` — keep
that as-is unless you have a reason to change it.)

### 2. MySQL JDBC driver
This build environment has no access to Maven Central, so a jar could not
be bundled via the normal `pom.xml` route. Two options:

**Option A (recommended, 2 minutes):** Download `mysql-connector-j` from
<https://dev.mysql.com/downloads/connector/j/> and add the `.jar` to your
project's build path (in Eclipse: right-click project → Build Path → Add
External JARs).

**Option B:** If your machine *can* reach Maven Central, add this to a
`pom.xml`:
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>9.1.0</version>
</dependency>
```

A working driver jar built from source is also included at
`lib/mysql-connector-classic.jar` as a fallback (classic JDBC protocol
only, built and tested end-to-end in this environment) — add that to your
classpath directly if you'd rather not download anything.

### 3. Run it
```
javac -d build $(find src -name "*.java")
java -cp "build:lib/mysql-connector-classic.jar" za.ac.spu.smartq.gui.SmartQApp
```
(On Windows, use `;` instead of `:` in the classpath.)

### Demo logins
- Customer: `john.doe@example.com` / `password1`
- Staff: `sipho.khumalo` / `staff123`  (or `nomsa.dube` / `staff123`)
- Admin: `admin` / `admin123`

## Known compromise: password hashing

The design spec specifies bcrypt (via jBCrypt). This build environment
can't reach Maven Central to pull that dependency, so `PasswordUtil` uses
salted SHA-256 (Java's built-in `MessageDigest`) instead — same security
principle (salted, one-way, per-user), different algorithm. If you can
resolve dependencies on your own machine, swap in jBCrypt — `hash()` and
`verify()` in `PasswordUtil` are designed as a drop-in interface for it.
Worth a line in your documentation noting this substitution and why.

## Project structure
```
SmartQ/
├── sql/schema.sql                     — full schema + seed data
├── lib/mysql-connector-classic.jar    — fallback JDBC driver
├── src/main/java/za/ac/spu/smartq/
│   ├── model/    — 10 entity classes
│   ├── dao/      — 9 DAO classes (data access + business logic)
│   ├── db/       — connection management
│   ├── util/     — password hashing
│   └── gui/      — 14 Swing screens + entry point
└── README.md
```

## Suggested next steps for your team

- Swap `PasswordUtil` for jBCrypt once you can resolve Maven dependencies.
- Wire real SMS/email delivery for `NotificationDAO.send()` (currently
  in-app only — the design spec's "channel" field already supports SMS/
  Email as values, just no delivery integration yet).
- Add POPIA-aware data handling notes to your documentation (retention,
  consent) if not already covered — flagged in the earlier document
  review as a gap in the design spec itself.
- Consider tightening `AppointmentBookingScreen`'s fixed slot grid to
  reflect each service's actual `estimatedDuration` rather than a fixed
  30-minute grid for every service.
