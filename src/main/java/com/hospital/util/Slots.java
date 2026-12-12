package com.hospital.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Consultation slots (30 min): 09:00-13:00 and 14:00-17:00, India time. */
public final class Slots {
    public static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    public static final int BOOKING_WINDOW_DAYS = 30;
    public static final List<String> ALL = build();

    private Slots() {}

    private static List<String> build() {
        List<String> list = new ArrayList<>();
        for (LocalTime t = LocalTime.of(9, 0); t.isBefore(LocalTime.of(13, 0)); t = t.plusMinutes(30)) list.add(t.toString());
        for (LocalTime t = LocalTime.of(14, 0); t.isBefore(LocalTime.of(17, 0)); t = t.plusMinutes(30)) list.add(t.toString());
        return Collections.unmodifiableList(list);
    }

    public static LocalDate today() { return LocalDate.now(ZONE); }
    public static LocalTime now() { return LocalTime.now(ZONE); }
}
