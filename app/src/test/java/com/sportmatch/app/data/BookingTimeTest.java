package com.sportmatch.app.data;

import org.junit.Test;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.Assert.assertEquals;

public class BookingTimeTest {
    @Test
    public void phaseChangesExactlyAtStartAndEnd() {
        Calendar start = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        start.clear();
        start.set(2026, Calendar.NOVEMBER, 2, 16, 0, 0);
        long time = start.getTimeInMillis();
        assertEquals(BookingTime.UPCOMING, BookingTime.getPhase("2026-11-02", 16, time - 1));
        assertEquals(BookingTime.ONGOING, BookingTime.getPhase("2026-11-02", 16, time));
        assertEquals(BookingTime.ONGOING, BookingTime.getPhase("2026-11-02", 16, time + 3599999));
        assertEquals(BookingTime.ENDED, BookingTime.getPhase("2026-11-02", 16, time + 3600000));
    }

    @Test
    public void lastSlotEndsAtMidnightInVietnam() {
        Calendar midnight = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        midnight.clear();
        midnight.set(2026, Calendar.NOVEMBER, 3, 0, 0, 0);
        long time = midnight.getTimeInMillis();
        assertEquals(BookingTime.ONGOING, BookingTime.getPhase("2026-11-02", 23, time - 1));
        assertEquals(BookingTime.ENDED, BookingTime.getPhase("2026-11-02", 23, time));
    }
}
