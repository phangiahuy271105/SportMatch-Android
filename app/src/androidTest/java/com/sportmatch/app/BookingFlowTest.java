package com.sportmatch.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.view.inspector.WindowInspector;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.filters.SdkSuppress;

import com.sportmatch.app.data.BookingStore;
import com.sportmatch.app.data.BookingTime;
import com.sportmatch.app.data.CurrentUser;
import com.sportmatch.app.model.Booking;
import com.sportmatch.app.model.User;
import com.sportmatch.app.utils.SharedPrefManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Calendar;

import static org.junit.Assert.*;

/** Dữ liệu thử chỉ dùng trong bài kiểm tra; khôi phục lịch cũ sau mỗi bài. */
@RunWith(AndroidJUnit4.class)
@SdkSuppress(minSdkVersion = 29)
public class BookingFlowTest {
    private Context context;
    private SharedPreferences preferences;
    private String originalBookings;
    private BookingStore store;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        preferences = context.getSharedPreferences("sportmatch_demo", Context.MODE_PRIVATE);
        originalBookings = preferences.getString("bookings", null);
        assertTrue(preferences.edit().putString("bookings", "[]").commit());
        store = new BookingStore(context);
    }

    @After
    public void restoreBookings() {
        if (originalBookings == null) preferences.edit().remove("bookings").commit();
        else preferences.edit().putString("bookings", originalBookings).commit();
    }

    private Intent selectSlotIntent() {
        return new Intent(context, SelectTimeSlotActivity.class)
                .putExtra("VENUE_ID", "venue_1")
                .putExtra("COURT_ID", "court_1_1")
                .putExtra("PLAY_DATE", "2099-02-01");
    }

    private void saveBooking(String id, String date, int hour) {
        assertTrue(store.save(new Booking(id, CurrentUser.getId(context), "court_1_1", date,
                hour, "Người thử", "0900000000", "", 220000, Booking.CONFIRMED)));
    }

    @Test
    public void selectedDateAndHourSurviveRecreationButBookedHourIsRejected() {
        try (ActivityScenario<SelectTimeSlotActivity> scenario = ActivityScenario.launch(selectSlotIntent())) {
            scenario.onActivity(activity -> {
                ViewGroup container = activity.findViewById(R.id.slots_container);
                ((ViewGroup) container.getChildAt(0)).getChildAt(0).performClick();
            });
            scenario.recreate();
            scenario.onActivity(activity -> {
                TextView summary = activity.findViewById(R.id.tv_selection_summary);
                assertTrue(summary.getText().toString().contains("06:00"));
                assertTrue(summary.getText().toString().contains("01/02/2099"));
                assertTrue(activity.findViewById(R.id.btn_continue).isEnabled());
            });
            saveBooking("TEST_SELECTED", "2099-02-01", 6);
            scenario.recreate();
            scenario.onActivity(activity ->
                    assertFalse(activity.findViewById(R.id.btn_continue).isEnabled()));
        }
    }

    @Test
    public void fullDayShowsAlternativeDateAndDisablesContinue() {
        for (int hour = 6; hour < 23; hour++) saveBooking("TEST_FULL_" + hour, "2099-02-01", hour);
        try (ActivityScenario<SelectTimeSlotActivity> scenario = ActivityScenario.launch(selectSlotIntent())) {
            scenario.onActivity(activity -> {
                assertEquals(View.VISIBLE, activity.findViewById(R.id.layout_no_slots).getVisibility());
                assertFalse(activity.findViewById(R.id.btn_continue).isEnabled());
                activity.findViewById(R.id.btn_choose_another_date).performClick();
            });
            scenario.onActivity(activity -> {
                boolean foundPicker = false;
                for (View root : WindowInspector.getGlobalWindowViews()) {
                    DatePicker picker = findDatePicker(root);
                    if (picker == null) continue;
                    foundPicker = true;
                    assertEquals(2099, picker.getYear());
                    assertEquals(1, picker.getMonth());
                    assertEquals(1, picker.getDayOfMonth());
                    picker.updateDate(2099, 1, 2);
                    root.findViewById(android.R.id.button1).performClick();
                    break;
                }
                assertTrue("Nút chọn ngày khác phải mở lịch", foundPicker);
            });
            // Nút OK gửi sự kiện qua hàng đợi của Android; chờ xử lý rồi mới kiểm tra.
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(activity -> {
                assertEquals(View.GONE, activity.findViewById(R.id.layout_no_slots).getVisibility());
                TextView dateChip = activity.findViewById(R.id.chip_other_date);
                assertTrue(dateChip.getText().toString().contains("02/02/2099"));
            });
        }
    }

    @Test
    public void bookingsAreSeparatedIntoThreeTabsAndDetailMatches() {
        Calendar now = BookingTime.now();
        saveBooking("TEST_ACTIVE", BookingTime.toIsoDate(now), now.get(Calendar.HOUR_OF_DAY));
        saveBooking("TEST_FUTURE", BookingTime.tomorrow(), 6);
        Calendar yesterday = BookingTime.now();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        saveBooking("TEST_PAST", BookingTime.toIsoDate(yesterday), 6);
        try (ActivityScenario<MyBookingsActivity> scenario = ActivityScenario.launch(MyBookingsActivity.class)) {
            scenario.onActivity(activity -> {
                RecyclerView list = activity.findViewById(R.id.rv_bookings);
                assertEquals(1, list.getAdapter().getItemCount());
                activity.findViewById(R.id.tab_ongoing).performClick();
                assertEquals(1, list.getAdapter().getItemCount());
                activity.findViewById(R.id.tab_past).performClick();
                assertEquals(1, list.getAdapter().getItemCount());
            });
            scenario.recreate();
            scenario.onActivity(activity -> assertTrue(activity.findViewById(R.id.tab_past).isSelected()));
        }
        Intent detail = new Intent(context, BookingDetailActivity.class).putExtra("BOOKING_ID", "TEST_ACTIVE");
        try (ActivityScenario<BookingDetailActivity> scenario = ActivityScenario.launch(detail)) {
            scenario.onActivity(activity -> {
                TextView status = activity.findViewById(R.id.tv_booking_detail_status);
                assertEquals(activity.getString(R.string.booking_status_ongoing), status.getText().toString());
                assertEquals(View.GONE, activity.findViewById(R.id.btn_cancel_booking).getVisibility());
                assertEquals(View.GONE, activity.findViewById(R.id.btn_find_players_for_booking).getVisibility());
            });
        }
    }

    @Test
    public void cancelUpcomingBookingReleasesSlotAndMovesToEndedTab() {
        saveBooking("TEST_CANCEL", "2099-02-01", 6);
        assertTrue(store.isSlotBooked("court_1_1", "2099-02-01", 6));

        Intent detail = new Intent(context, BookingDetailActivity.class).putExtra("BOOKING_ID", "TEST_CANCEL");
        try (ActivityScenario<BookingDetailActivity> scenario = ActivityScenario.launch(detail)) {
            scenario.onActivity(activity -> {
                assertEquals(View.VISIBLE, activity.findViewById(R.id.btn_cancel_booking).getVisibility());
                assertEquals(View.VISIBLE, activity.findViewById(R.id.btn_find_players_for_booking).getVisibility());
                activity.findViewById(R.id.btn_cancel_booking).performClick();
            });
            scenario.onActivity(activity -> {
                boolean confirmed = false;
                for (View root : WindowInspector.getGlobalWindowViews()) {
                    View confirm = root.findViewById(R.id.btn_confirm_cancel_booking);
                    if (confirm != null && confirm.isShown()) {
                        confirm.performClick();
                        confirmed = true;
                        break;
                    }
                }
                assertTrue("Nút Hủy lịch đặt phải mở bảng xác nhận hủy", confirmed);
            });
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(activity -> {
                TextView status = activity.findViewById(R.id.tv_booking_detail_status);
                assertEquals(activity.getString(R.string.booking_status_cancelled), status.getText().toString());
                assertEquals(View.GONE, activity.findViewById(R.id.btn_cancel_booking).getVisibility());
                assertEquals(View.GONE, activity.findViewById(R.id.btn_find_players_for_booking).getVisibility());
            });
        }

        assertFalse(store.isSlotBooked("court_1_1", "2099-02-01", 6));
        Calendar now = BookingTime.now();
        saveBooking("TEST_ONGOING_NO_CANCEL", BookingTime.toIsoDate(now), now.get(Calendar.HOUR_OF_DAY));
        assertFalse(store.cancel("TEST_ONGOING_NO_CANCEL", CurrentUser.getId(context)));

        try (ActivityScenario<MyBookingsActivity> scenario = ActivityScenario.launch(MyBookingsActivity.class)) {
            scenario.onActivity(activity -> {
                RecyclerView list = activity.findViewById(R.id.rv_bookings);
                assertEquals(0, list.getAdapter().getItemCount());
                activity.findViewById(R.id.tab_past).performClick();
                assertEquals(1, list.getAdapter().getItemCount());
            });
        }
    }

    @Test
    public void createPostPrefillsFromBookingIntent() {
        SharedPreferences authPref = context.getSharedPreferences("sportmatch_pref", Context.MODE_PRIVATE);
        String originalEmail = authPref.getString("current_email", null);
        String testEmail = "test_bridge@sportmatch.vn";
        SharedPrefManager.getInstance(context).setCurrentUser(
                new User("u_test_bridge", testEmail, "Phan Gia Huy", "0912345678", "Bóng đá mini", "Nam"));
        try {
            Intent intent = new Intent(context, CreatePostActivity.class)
                    .putExtra(CreatePostActivity.EXTRA_SPORT, "Bóng đá mini")
                    .putExtra(CreatePostActivity.EXTRA_LOCATION, "Sân bóng Bình Thạnh – Sân số 1")
                    .putExtra(CreatePostActivity.EXTRA_TIME, "18:00 – 19:00 | 01/02/2099")
                    .putExtra(CreatePostActivity.EXTRA_MAX_PLAYERS, "2")
                    .putExtra(CreatePostActivity.EXTRA_PHONE, "0912345678")
                    .putExtra(CreatePostActivity.EXTRA_DESCRIPTION, "Cần tìm người đá phụ");
            try (ActivityScenario<CreatePostActivity> scenario = ActivityScenario.launch(intent)) {
                scenario.onActivity(activity -> {
                    assertEquals("Bóng đá mini", ((EditText) activity.findViewById(R.id.edtSport)).getText().toString());
                    assertEquals("Sân bóng Bình Thạnh – Sân số 1", ((EditText) activity.findViewById(R.id.edtLocation)).getText().toString());
                    assertEquals("18:00 – 19:00 | 01/02/2099", ((EditText) activity.findViewById(R.id.edtTime)).getText().toString());
                    assertEquals("2", ((EditText) activity.findViewById(R.id.edtMaxPlayers)).getText().toString());
                    assertEquals("0912345678", ((EditText) activity.findViewById(R.id.edtPhone)).getText().toString());
                    assertEquals("Cần tìm người đá phụ", ((EditText) activity.findViewById(R.id.edtDescription)).getText().toString());
                });
            }
        } finally {
            SharedPreferences.Editor editor = authPref.edit();
            String prefix = "user_" + testEmail + "_";
            for (String suffix : new String[]{"id", "email", "password", "fullName", "phoneNumber", "favoriteSport", "gender"}) {
                editor.remove(prefix + suffix);
            }
            if (originalEmail == null) editor.remove("current_email");
            else editor.putString("current_email", originalEmail);
            editor.commit();
        }
    }

    private DatePicker findDatePicker(View view) {
        if (view instanceof DatePicker) return (DatePicker) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                DatePicker result = findDatePicker(group.getChildAt(i));
                if (result != null) return result;
            }
        }
        return null;
    }
}
