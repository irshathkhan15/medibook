package com.hospital.controller;

import com.hospital.dao.PatientDAO;
import com.hospital.model.Patient;
import com.hospital.util.PasswordUtil;
import com.hospital.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Set;
import java.util.regex.Pattern;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Set<String> GENDERS = Set.of("Male", "Female", "Other");
    private final PatientDAO patientDAO = new PatientDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String name = Web.clean(req.getParameter("name"));
        String email = Web.clean(req.getParameter("email")).toLowerCase();
        String password = Web.clean(req.getParameter("password"));
        String phone = Web.clean(req.getParameter("phone"));
        int age = Web.toInt(req.getParameter("age"), -1);
        String gender = Web.clean(req.getParameter("gender"));

        String error = null;
        if (name.length() < 2 || name.length() > 100) error = "Enter your full name.";
        else if (!EMAIL.matcher(email).matches()) error = "Enter a valid email address.";
        else if (password.length() < 6) error = "Password must be at least 6 characters.";
        else if (!phone.matches("\\d{10}")) error = "Phone number must be 10 digits.";
        else if (age < 1 || age > 120) error = "Age must be between 1 and 120.";
        else if (!GENDERS.contains(gender)) error = "Select a gender.";

        try {
            if (error == null && patientDAO.emailExists(email)) error = "An account with this email already exists. Log in instead.";

            if (error != null) {
                req.setAttribute("error", error);
                req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
                return;
            }

            Patient p = new Patient();
            p.setName(name);
            p.setEmail(email);
            p.setPasswordHash(PasswordUtil.hash(password));
            p.setPhone(phone);
            p.setAge(age);
            p.setGender(gender);
            patientDAO.register(p);

            Web.flash(req.getSession(), "success", "Account created. You can log in now.");
            resp.sendRedirect(req.getContextPath() + "/login");
        } catch (SQLException e) {
            throw new ServletException("Registration failed", e);
        }
    }
}
