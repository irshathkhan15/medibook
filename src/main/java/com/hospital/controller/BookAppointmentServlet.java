package com.hospital.controller;

import com.hospital.dao.AppointmentDAO;
import com.hospital.dao.DoctorDAO;
import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.util.Slots;
import com.hospital.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/patient/book")
public class BookAppointmentServlet extends HttpServlet {
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();

    /** Parse a date, falling back to today if missing/invalid, and clamp it to the booking window. */
    private LocalDate parseDate(String s) {
        LocalDate today = Slots.today();
        LocalDate max = today.plusDays(Slots.BOOKING_WINDOW_DAYS);
        try {
            LocalDate d = LocalDate.parse(Web.clean(s));
            if (d.isBefore(today)) return today;
            if (d.isAfter(max)) return max;
            return d;
        } catch (DateTimeParseException e) {
            return today;
        }
    }

    private List<String> availableSlots(int doctorId, LocalDate date) throws SQLException {
        List<String> booked = appointmentDAO.bookedSlots(doctorId, date);
        List<String> free = new ArrayList<>();
        boolean isToday = date.equals(Slots.today());
        LocalTime now = Slots.now();
        for (String slot : Slots.ALL) {
            if (booked.contains(slot)) continue;
            if (isToday && !LocalTime.parse(slot).isAfter(now)) continue;   // slot already passed
            free.add(slot);
        }
        return free;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Doctor doctor = doctorDAO.findById(Web.toInt(req.getParameter("doctorId"), -1));
            if (doctor == null) {
                resp.sendRedirect(req.getContextPath() + "/patient/doctors");
                return;
            }
            LocalDate date = parseDate(req.getParameter("date"));
            req.setAttribute("doctor", doctor);
            req.setAttribute("date", date);
            req.setAttribute("minDate", Slots.today());
            req.setAttribute("maxDate", Slots.today().plusDays(Slots.BOOKING_WINDOW_DAYS));
            req.setAttribute("slots", availableSlots(doctor.getId(), date));
            req.getRequestDispatcher("/WEB-INF/views/patient/book.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        Patient patient = (Patient) session.getAttribute("user");
        String ctx = req.getContextPath();

        try {
            int doctorId = Web.toInt(req.getParameter("doctorId"), -1);
            Doctor doctor = doctorDAO.findById(doctorId);
            LocalDate date = parseDate(req.getParameter("date"));
            String slot = Web.clean(req.getParameter("slot"));
            String reason = Web.clean(req.getParameter("reason"));
            if (reason.length() > 255) reason = reason.substring(0, 255);

            String back = ctx + "/patient/book?doctorId=" + doctorId + "&date=" + date;

            if (doctor == null) {
                resp.sendRedirect(ctx + "/patient/doctors");
                return;
            }
            if (!doctor.isAvailable()) {
                Web.flash(session, "danger", doctor.getName() + " is not taking appointments right now.");
                resp.sendRedirect(ctx + "/patient/doctors");
                return;
            }
            if (!availableSlots(doctorId, date).contains(slot)) {
                Web.flash(session, "danger", "That time is no longer available. Pick another slot.");
                resp.sendRedirect(back);
                return;
            }

            Appointment a = new Appointment();
            a.setPatientId(patient.getId());
            a.setDoctorId(doctorId);
            a.setDate(date);
            a.setTimeSlot(slot);
            a.setReason(reason);

            if (appointmentDAO.book(a)) {
                Web.flash(session, "success", "Appointment booked with " + doctor.getName() + " on " + date + " at " + slot + ".");
                resp.sendRedirect(ctx + "/patient/appointments");
            } else {
                Web.flash(session, "danger", "Someone just booked that slot. Pick another time.");
                resp.sendRedirect(back);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
