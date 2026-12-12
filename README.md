# MediBook - Hospital Appointment Booking System

Java Servlets + JSP + JDBC + MySQL. Three-tier: JSP (presentation) -> Servlets (controllers) -> DAO classes (JDBC).

**Features**
- Patients: register, log in, filter doctors by specialization, see free slots, book, view history, cancel.
- Doctors: separate login and dashboard: today's / upcoming / past patients with details, pause or resume bookings, mark appointments completed or cancelled.
- Double-booking is blocked by the database itself (UNIQUE key on an "active slot" column).
- Passwords are hashed with BCrypt. All SQL uses `PreparedStatement`. Pages are protected by `AuthFilter`.

**Demo doctor logins** (password `doctor123`): `arun@medibook.com`, `priya@medibook.com`, `karthik@medibook.com`, `meena@medibook.com`, `rajesh@medibook.com`, `lakshmi@medibook.com`, `suresh@medibook.com`, `anitha@medibook.com`.
Patients register themselves. Tables and doctors are created automatically on first start.

## Run locally in VS Code

Install: JDK 17, Maven, VS Code + "Extension Pack for Java". 

**Option A - Docker (easiest, includes MySQL)**
```
docker compose up --build
```
Open http://localhost:8080

**Option B - Maven + your own MySQL**
1. Start MySQL. Set the credentials (defaults are user `root`, password `root`, db `hospital_db`):
   - PowerShell: `$env:DB_PASSWORD="your_password"`
   - Mac/Linux: `export DB_PASSWORD=your_password`
   (also available: `DB_USER`, `DB_URL`)
2. `mvn package cargo:run`  (downloads Tomcat 10.1 automatically)
3. Open http://localhost:8080

The database is created if missing (`createDatabaseIfNotExist=true`). `database/schema.sql` is the same schema for your report.

## Host it online (free tiers)

You need two things: a MySQL database and a place to run the Docker image. Free-plan terms change, so check each site's current plan.

1. **Database**: create a MySQL service on Aiven (free plan) or Railway. Copy host, port, user, password, db name.
2. **Push to GitHub** (below).
3. **Web app**: on Render create a *New > Web Service*, connect the repo, choose **Docker**. Add environment variables:
   - `DB_URL` = `jdbc:mysql://HOST:PORT/DBNAME?sslMode=REQUIRED&serverTimezone=UTC`
   - `DB_USER` = your DB user
   - `DB_PASSWORD` = your DB password
4. Deploy. Free web services sleep when idle, so the first visit after a while takes ~1 minute. Open the site before your demo.

## GitHub for the team
```
git init
git add .
git commit -m "Initial commit: MediBook"
git branch -M main
git remote add origin https://github.com/<you>/medibook.git
git push -u origin main
```
Teammates: `git clone ...`, work on a branch (`git checkout -b feature/doctor-ui`), push, open a Pull Request.

## Project structure
```
src/main/java/com/hospital/
  model/       Patient, Doctor, Appointment
  dao/         PatientDAO, DoctorDAO, AppointmentDAO   (all JDBC)
  controller/  Register, Login, Logout, PatientDashboard, DoctorList,
               BookAppointment, PatientAppointments, DoctorDashboard
  filter/      AuthFilter
  listener/    DatabaseInitializer (creates tables + seeds doctors)
  util/        DBConnection, PasswordUtil, Slots, Web
src/main/webapp/
  index.jsp, css/style.css
  WEB-INF/views/   login, register, patient/*, doctor/*, error
  WEB-INF/jspf/    header, footer, doctorTable
database/schema.sql
```

## Viva talking points
- Why a servlet controller before every JSP: JSPs live in `WEB-INF`, so they can't be opened directly.
- How double-booking is prevented: `slot_key` is a generated column that is NULL for cancelled rows, with a UNIQUE index. Two active bookings for the same doctor, date and time can't coexist, even if two users click at the same moment.
- Why BCrypt and PreparedStatement: protects against leaked-password reuse and SQL injection.
- Ideas for future work: email reminders, admin panel, CSRF tokens, connection pooling.
