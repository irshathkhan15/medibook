package com.hospital.controller;

import com.hospital.dao.AppointmentDAO;
import com.hospital.dao.DoctorDAO;
import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.util.Slots;
import com.hospital.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Doctor's view.
 * GET  : today's, upcoming and past appointments.
 * POST : action=availability (toggle) or action=status (mark COMPLETED / CANCELLED).
 */
@WebServlet("/doctor/dashboard")
public class DoctorDashboardServlet extends HttpServlet {
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Doctor doctor = (Doctor) req.getSession().getAttribute("user");
        LocalDate today = Slots.today();
        try {
            List<Appointment> todayList = appointmentDAO.forDoctorOn(doctor.getId(), today);
            List<Appointment> upcoming = appointmentDAO.forDoctorAfter(doctor.getId(), today);
            req.setAttribute("todayList", todayList);
            req.setAttribute("upcomingList", upcoming);
            req.setAttribute("pastList", appointmentDAO.forDoctorBefore(doctor.getId(), today));
            req.setAttribute("todayPending", todayList.stream().filter(a -> "BOOKED".equals(a.getStatus())).count());
            req.setAttribute("upcomingPending", upcoming.stream().filter(a -> "BOOKED".equals(a.getStatus())).count());
            req.setAttribute("today", today);
            req.getRequestDispatcher("/WEB-INF/views/doctor/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Doctor doctor = (Doctor) session.getAttribute("user");
        String action = Web.clean(req.getParameter("action"));
        try {
            if ("availability".equals(action)) {
                boolean available = "true".equals(req.getParameter("available"));
                doctorDAO.setAvailability(doctor.getId(), available);
                doctor.setAvailable(available);   // keep the session copy in sync
                Web.flash(session, "success", available
                        ? "You are now accepting new appointments."
                        : "You are marked unavailable. Patients can't book you until you switch back.");
            } else if ("status".equals(action)) {
                String status = Web.clean(req.getParameter("status"));
                int id = Web.toInt(req.getParameter("id"), -1);
                if (("COMPLETED".equals(status) || "CANCELLED".equals(status))
                        && appointmentDAO.updateStatus(id, doctor.getId(), status)) {
                    Web.flash(session, "success", "Appointment marked " + status.toLowerCase() + ".");
                } else {
                    Web.flash(session, "danger", "Could not update that appointment.");
                }
            }
            resp.sendRedirect(req.getContextPath() + "/doctor/dashboard");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
