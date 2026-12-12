package com.hospital.util;

import jakarta.servlet.http.HttpSession;

/** Small helpers shared by servlets. */
public class Web {
    public static String clean(String s) { return s == null ? "" : s.trim(); }

    /** One-time message shown on the next page (type = success | danger | info). */
    public static void flash(HttpSession session, String type, String message) {
        session.setAttribute("flash", message);
        session.setAttribute("flashType", type);
    }

    public static int toInt(String s, int fallback) {
        try { return Integer.parseInt(clean(s)); } catch (NumberFormatException e) { return fallback; }
    }
}
