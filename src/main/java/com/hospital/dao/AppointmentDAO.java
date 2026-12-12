package com.hospital.dao;

import com.hospital.model.Appointment;
import com.hospital.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    private static final String BASE =
        "SELECT a.id, a.patient_id, a.doctor_id, a.appointment_date, a.time_slot, a.reason, a.status, " +
        "p.name AS patient_name, p.phone AS patient_phone, p.age AS patient_age, p.gender AS patient_gender, " +
        "d.name AS doctor_name, d.specialization " +
        "FROM appointments a " +
        "JOIN patients p ON a.patient_id = p.id " +
        "JOIN doctors d ON a.doctor_id = d.id ";

    private Appointment map(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setId(rs.getInt("id"));
        a.setPatientId(rs.getInt("patient_id"));
        a.setDoctorId(rs.getInt("doctor_id"));
        a.setDate(rs.getDate("appointment_date").toLocalDate());
        a.setTimeSlot(rs.getString("time_slot"));
        a.setReason(rs.getString("reason"));
        a.setStatus(rs.getString("status"));
        a.setPatientName(rs.getString("patient_name"));
        a.setPatientPhone(rs.getString("patient_phone"));
        a.setPatientAge(rs.getInt("patient_age"));
        a.setPatientGender(rs.getString("patient_gender"));
        a.setDoctorName(rs.getString("doctor_name"));
        a.setSpecialization(rs.getString("specialization"));
        return a;
    }

    private List<Appointment> query(String tail, Object... params) throws SQLException {
        List<Appointment> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(BASE + tail)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** @return true if booked, false if the slot was taken by someone else (UNIQUE key violation). */
    public boolean book(Appointment a) throws SQLException {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, time_slot, reason) VALUES (?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, a.getPatientId());
            ps.setInt(2, a.getDoctorId());
            ps.setObject(3, a.getDate());
            ps.setString(4, a.getTimeSlot());
            ps.setString(5, a.getReason());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) return false;   // duplicate entry -> slot already booked
            throw e;
        }
    }

    public List<String> bookedSlots(int doctorId, LocalDate date) throws SQLException {
        List<String> slots = new ArrayList<>();
        String sql = "SELECT time_slot FROM appointments WHERE doctor_id = ? AND appointment_date = ? AND status <> 'CANCELLED'";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setObject(2, date);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) slots.add(rs.getString(1));
            }
        }
        return slots;
    }

    public List<Appointment> forPatient(int patientId) throws SQLException {
        return query("WHERE a.patient_id = ? ORDER BY a.appointment_date DESC, a.time_slot DESC", patientId);
    }

    public List<Appointment> forDoctorOn(int doctorId, LocalDate date) throws SQLException {
        return query("WHERE a.doctor_id = ? AND a.appointment_date = ? ORDER BY a.time_slot", doctorId, date);
    }

    public List<Appointment> forDoctorAfter(int doctorId, LocalDate date) throws SQLException {
        return query("WHERE a.doctor_id = ? AND a.appointment_date > ? ORDER BY a.appointment_date, a.time_slot", doctorId, date);
    }

    public List<Appointment> forDoctorBefore(int doctorId, LocalDate date) throws SQLException {
        return query("WHERE a.doctor_id = ? AND a.appointment_date < ? ORDER BY a.appointment_date DESC, a.time_slot DESC LIMIT 50", doctorId, date);
    }

    /** Doctor marks a BOOKED appointment as COMPLETED or CANCELLED. */
    public boolean updateStatus(int appointmentId, int doctorId, String newStatus) throws SQLException {
        String sql = "UPDATE appointments SET status = ? WHERE id = ? AND doctor_id = ? AND status = 'BOOKED'";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, appointmentId);
            ps.setInt(3, doctorId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Patient cancels their own BOOKED appointment. */
    public boolean cancelByPatient(int appointmentId, int patientId) throws SQLException {
        String sql = "UPDATE appointments SET status = 'CANCELLED' WHERE id = ? AND patient_id = ? AND status = 'BOOKED'";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            ps.setInt(2, patientId);
            return ps.executeUpdate() > 0;
        }
    }
}
