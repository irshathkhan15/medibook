package com.hospital.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;

/** Protects /patient/* and /doctor/* : you must be logged in with the matching role. */
@WebFilter(urlPatterns = {"/patient/*", "/doctor/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(false);
        String role = session == null ? null : (String) session.getAttribute("role");
        String required = request.getServletPath().startsWith("/doctor") ? "doctor" : "patient";

        if (!required.equals(role)) {
            response.sendRedirect(request.getContextPath() + "/login?role=" + required);
            return;
        }
        // stop the browser showing protected pages from cache after logout
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        chain.doFilter(req, res);
    }
}
