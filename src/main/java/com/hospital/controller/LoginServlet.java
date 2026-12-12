package com.hospital.controller;

import com.hospital.dao.DoctorDAO;
import com.hospital.dao.PatientDAO;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.util.PasswordUtil;
import com.hospital.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = Web.clean(req.getParameter("email")).toLowerCase();
        String password = Web.clean(req.getParameter("password"));
        String role = "doctor".equals(req.getParameter("role")) ? "doctor" : "patient";

        try {
            Object user = null;
            if (role.equals("doctor")) {
                Doctor d = doctorDAO.findByEmail(email);
                if (d != null && PasswordUtil.matches(password, d.getPasswordHash())) user = d;
            } else {
                Patient p = patientDAO.findByEmail(email);
                if (p != null && PasswordUtil.matches(password, p.getPasswordHash())) user = p;
            }

            if (user == null) {
                req.setAttribute("error", "Incorrect email or password.");
                req.setAttribute("selectedRole", role);
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }

            HttpSession old = req.getSession(false);
            if (old != null) old.invalidate();            // new session on login (prevents session fixation)
            HttpSession session = req.getSession(true);
            session.setAttribute("user", user);
            session.setAttribute("role", role);
            session.setMaxInactiveInterval(30 * 60);
            resp.sendRedirect(req.getContextPath() + "/" + role + "/dashboard");
        } catch (SQLException e) {
            throw new ServletException("Login failed", e);
        }
    }
}
