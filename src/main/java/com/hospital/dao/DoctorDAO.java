package com.hospital.dao;

import com.hospital.model.Doctor;
import com.hospital.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {

    private Doctor map(ResultSet rs) throws SQLException {
        Doctor d = new Doctor();
        d.setId(rs.getInt("id"));
        d.setName(rs.getString("name"));
        d.setEmail(rs.getString("email"));
        d.setPasswordHash(rs.getString("password_hash"));
        d.setSpecialization(rs.getString("specialization"));
        d.setExperienceYears(rs.getInt("experience_years"));
        d.setConsultationFee(rs.getDouble("consultation_fee"));
        d.setAvailable(rs.getBoolean("available"));
        return d;
    }

    public Doctor findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM doctors WHERE email = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public Doctor findById(int id) throws SQLException {
        String sql = "SELECT * FROM doctors WHERE id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    /** All doctors, optionally filtered by specialization. */
    public List<Doctor> findAll(String specialization) throws SQLException {
        boolean filter = specialization != null && !specialization.isBlank();
        String sql = "SELECT * FROM doctors" + (filter ? " WHERE specialization = ?" : "") + " ORDER BY name";
        List<Doctor> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (filter) ps.setString(1, specialization);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<String> findSpecializations() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT specialization FROM doctors ORDER BY specialization";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(rs.getString(1));
        }
        return list;
    }

    public void setAvailability(int doctorId, boolean available) throws SQLException {
        String sql = "UPDATE doctors SET available = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, available);
            ps.setInt(2, doctorId);
            ps.executeUpdate();
        }
    }
}
