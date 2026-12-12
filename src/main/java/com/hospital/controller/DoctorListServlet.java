package com.hospital.controller;

import com.hospital.dao.DoctorDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

/** Lists doctors, optionally filtered by specialization (?specialization=Cardiology). */
@WebServlet("/patient/doctors")
public class DoctorListServlet extends HttpServlet {
    private final DoctorDAO doctorDAO = new DoctorDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String specialization = req.getParameter("specialization");
        try {
            req.setAttribute("doctors", doctorDAO.findAll(specialization));
            req.setAttribute("specializations", doctorDAO.findSpecializations());
            req.setAttribute("selectedSpecialization", specialization == null ? "" : specialization);
            req.getRequestDispatcher("/WEB-INF/views/patient/doctors.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
