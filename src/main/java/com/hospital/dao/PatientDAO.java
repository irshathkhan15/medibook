package com.hospital.dao;

import com.hospital.model.Patient;
import com.hospital.util.DBConnection;

import java.sql.*;

public class PatientDAO {

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM patients WHERE email = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public void register(Patient p) throws SQLException {
        String sql = "INSERT INTO patients (name, email, password_hash, phone, age, gender) VALUES (?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getEmail());
            ps.setString(3, p.getPasswordHash());
            ps.setString(4, p.getPhone());
            ps.setInt(5, p.getAge());
            ps.setString(6, p.getGender());
            ps.executeUpdate();
        }
    }

    public Patient findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM patients WHERE email = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Patient p = new Patient();
                p.setId(rs.getInt("id"));
                p.setName(rs.getString("name"));
                p.setEmail(rs.getString("email"));
                p.setPasswordHash(rs.getString("password_hash"));
                p.setPhone(rs.getString("phone"));
                p.setAge(rs.getInt("age"));
                p.setGender(rs.getString("gender"));
                return p;
            }
        }
    }
}
