package com.hospital.listener;

import com.hospital.util.DBConnection;
import com.hospital.util.PasswordUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.*;

/**
 * Runs once when the app starts: creates the tables if they do not exist
 * and seeds sample doctors. So a fresh database needs no manual SQL.
 */
@WebListener
public class DatabaseInitializer implements ServletContextListener {

    private static final String PATIENTS =
        "CREATE TABLE IF NOT EXISTS patients (" +
        " id INT AUTO_INCREMENT PRIMARY KEY," +
        " name VARCHAR(100) NOT NULL," +
        " email VARCHAR(120) NOT NULL UNIQUE," +
        " password_hash VARCHAR(100) NOT NULL," +
        " phone VARCHAR(15) NOT NULL," +
        " age INT NOT NULL," +
        " gender VARCHAR(10) NOT NULL," +
        " created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

    private static final String DOCTORS =
        "CREATE TABLE IF NOT EXISTS doctors (" +
        " id INT AUTO_INCREMENT PRIMARY KEY," +
        " name VARCHAR(100) NOT NULL," +
        " email VARCHAR(120) NOT NULL UNIQUE," +
        " password_hash VARCHAR(100) NOT NULL," +
        " specialization VARCHAR(60) NOT NULL," +
        " experience_years INT NOT NULL DEFAULT 0," +
        " consultation_fee DECIMAL(8,2) NOT NULL," +
        " available BOOLEAN NOT NULL DEFAULT TRUE)";

    private static final String APPOINTMENTS =
        "CREATE TABLE IF NOT EXISTS appointments (" +
        " id INT AUTO_INCREMENT PRIMARY KEY," +
        " patient_id INT NOT NULL," +
        " doctor_id INT NOT NULL," +
        " appointment_date DATE NOT NULL," +
        " time_slot VARCHAR(5) NOT NULL," +
        " reason VARCHAR(255)," +
        " status ENUM('BOOKED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'BOOKED'," +
        " created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
        " slot_key VARCHAR(40) GENERATED ALWAYS AS " +
        "   (IF(status = 'CANCELLED', NULL, CONCAT(doctor_id, '|', appointment_date, '|', time_slot))) STORED," +
        " UNIQUE KEY uq_active_slot (slot_key)," +
        " FOREIGN KEY (patient_id) REFERENCES patients(id)," +
        " FOREIGN KEY (doctor_id) REFERENCES doctors(id))";

    // name, email, specialization, experience, fee
    private static final Object[][] DOCTOR_SEED = {
        {"Dr. Arun Kumar",          "arun@medibook.com",     "Cardiology",       15, 800},
        {"Dr. Priya Raman",         "priya@medibook.com",    "Dermatology",       9, 600},
        {"Dr. Karthik Subramanian", "karthik@medibook.com",  "Neurology",        12, 900},
        {"Dr. Meena Iyer",          "meena@medibook.com",    "Pediatrics",       10, 500},
        {"Dr. Rajesh Nair",         "rajesh@medibook.com",   "Orthopedics",      18, 750},
        {"Dr. Lakshmi Narayanan",   "lakshmi@medibook.com",  "General Medicine",  7, 400},
        {"Dr. Suresh Babu",         "suresh@medibook.com",   "ENT",               8, 550},
        {"Dr. Anitha Venkatesh",    "anitha@medibook.com",   "Gynecology",       14, 700}
    };
    private static final String DEFAULT_DOCTOR_PASSWORD = "doctor123";

    @Override
    public void contextInitialized(ServletContextEvent event) {
        for (int attempt = 1; attempt <= 10; attempt++) {
            try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement()) {
                st.execute(PATIENTS);
                st.execute(DOCTORS);
                st.execute(APPOINTMENTS);
                seedDoctors(c);
                event.getServletContext().log("MediBook: database ready.");
                return;
            } catch (SQLException e) {
                event.getServletContext().log("MediBook: database not ready (attempt " + attempt + "/10): " + e.getMessage());
                try { Thread.sleep(3000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); return; }
            }
        }
        event.getServletContext().log("MediBook: could not initialise the database. Check DB_URL, DB_USER, DB_PASSWORD.");
    }

    private void seedDoctors(Connection c) throws SQLException {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM doctors")) {
            rs.next();
            if (rs.getInt(1) > 0) return;
        }
        String hash = PasswordUtil.hash(DEFAULT_DOCTOR_PASSWORD);
        String sql = "INSERT INTO doctors (name, email, password_hash, specialization, experience_years, consultation_fee) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (Object[] d : DOCTOR_SEED) {
                ps.setString(1, (String) d[0]);
                ps.setString(2, (String) d[1]);
                ps.setString(3, hash);
                ps.setString(4, (String) d[2]);
                ps.setInt(5, (Integer) d[3]);
                ps.setInt(6, (Integer) d[4]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
