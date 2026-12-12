package com.hospital.controller;

import com.hospital.dao.AppointmentDAO;
import com.hospital.model.Appointment;
import com.hospital.model.Patient;
import com.hospital.util.Slots;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet("/patient/dashboard")
public class PatientDashboardServlet extends HttpServlet {
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Patient patient = (Patient) req.getSession().getAttribute("user");
        try {
            List<Appointment> all = appointmentDAO.forPatient(patient.getId());
            LocalDate today = Slots.today();
            List<Appointment> upcoming = all.stream()
                    .filter(a -> "BOOKED".equals(a.getStatus()) && !a.getDate().isBefore(today))
                    .sorted((a, b) -> {
                        int c = a.getDate().compareTo(b.getDate());
                        return c != 0 ? c : a.getTimeSlot().compareTo(b.getTimeSlot());
                    })
                    .collect(Collectors.toList());
            req.setAttribute("upcoming", upcoming);
            req.setAttribute("totalCount", all.size());
            req.setAttribute("completedCount", all.stream().filter(a -> "COMPLETED".equals(a.getStatus())).count());
            req.getRequestDispatcher("/WEB-INF/views/patient/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
