package com.hospital.controller;

import com.hospital.dao.AppointmentDAO;
import com.hospital.model.Patient;
import com.hospital.util.Slots;
import com.hospital.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

/** Patient's appointment history (GET) and cancellation (POST). */
@WebServlet("/patient/appointments")
public class PatientAppointmentsServlet extends HttpServlet {
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Patient patient = (Patient) req.getSession().getAttribute("user");
        try {
            req.setAttribute("appointments", appointmentDAO.forPatient(patient.getId()));
            req.setAttribute("today", Slots.today());
            req.getRequestDispatcher("/WEB-INF/views/patient/appointments.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Patient patient = (Patient) session.getAttribute("user");
        try {
            int id = Web.toInt(req.getParameter("id"), -1);
            if (appointmentDAO.cancelByPatient(id, patient.getId()))
                Web.flash(session, "success", "Appointment cancelled.");
            else
                Web.flash(session, "danger", "That appointment can't be cancelled.");
            resp.sendRedirect(req.getContextPath() + "/patient/appointments");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
