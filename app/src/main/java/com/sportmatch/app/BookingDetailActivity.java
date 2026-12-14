package com.sportmatch.app;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import com.sportmatch.app.data.BookingStore;
import com.sportmatch.app.data.BookingTime;
import com.sportmatch.app.data.CurrentUser;
import com.sportmatch.app.data.SampleData;
import com.sportmatch.app.model.Booking;
import com.sportmatch.app.model.Court;
import com.sportmatch.app.model.Venue;

/** Màn chi tiết đọc lại lịch đã lưu, không nhận giá/ngày giờ từ màn trước. */
public class BookingDetailActivity extends AppCompatActivity {
    static final String EXTRA_AUTO_OPEN_CREATE_POST = "AUTO_OPEN_CREATE_POST";
    static final String EXTRA_FIND_PLAYERS_SUBSTITUTE = "FIND_PLAYERS_SUBSTITUTE";

    private BookingStore store;
    private Booking booking;
    private Court court;
    private Venue venue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_detail);
        UiInsets.apply(this, R.id.booking_detail_root);
        ((ImageButton) findViewById(R.id.btn_back)).setOnClickListener(v -> finish());

        store = new BookingStore(this);
        booking = store.getBooking(getIntent().getStringExtra("BOOKING_ID"),
                CurrentUser.getId(this));
        court = booking == null ? null : SampleData.getCourtById(booking.getCourtId());
        venue = court == null ? null : SampleData.getVenueById(court.getVenueId());
        if (booking == null || court == null || venue == null) {
            Toast.makeText(this, "Không tìm thấy lịch đặt", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tv_booking_detail_code)).setText(booking.getId());
        ((TextView) findViewById(R.id.tv_detail_venue_name)).setText(venue.getName());
        ((TextView) findViewById(R.id.tv_detail_venue_address)).setText(venue.getAddress());
        ((TextView) findViewById(R.id.tv_detail_court_name)).setText(court.getName());
        ((TextView) findViewById(R.id.tv_detail_sport_badge)).setText(
                SampleData.SPORT_BADMINTON.equals(court.getSportId())
                        ? R.string.sport_badminton : R.string.sport_football);
        ((TextView) findViewById(R.id.tv_detail_booking_date))
                .setText(BookingTime.displayDate(booking.getPlayDate()));
        ((TextView) findViewById(R.id.tv_detail_booking_time))
                .setText(BookingTime.displaySlot(booking.getStartHour()));
        ((TextView) findViewById(R.id.tv_detail_customer_name))
                .setText(booking.getCustomerName());
        ((TextView) findViewById(R.id.tv_detail_customer_phone))
                .setText(booking.getCustomerPhone());
        if (!booking.getNote().isEmpty()) {
            findViewById(R.id.booking_note_row).setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.tv_detail_booking_note)).setText(booking.getNote());
        }
        String price = BookingTime.displayPrice(booking.getTotalPrice());
        ((TextView) findViewById(R.id.tv_detail_court_fee)).setText(price);
        ((TextView) findViewById(R.id.tv_detail_total_amount)).setText(price);
        ((TextView) findViewById(R.id.tv_detail_payment_method)).setText(
                Booking.PAY_AT_VENUE.equals(booking.getPaymentMethod())
                        ? R.string.payment_at_venue : R.string.payment_not_selected);
        ((TextView) findViewById(R.id.tv_detail_payment_status)).setText(
                getString(R.string.payment_status_line, getString(
                        Booking.UNPAID.equals(booking.getPaymentStatus())
                                ? R.string.payment_unpaid : R.string.payment_unknown)));

        // Các sân là dữ liệu hư cấu nên không có số điện thoại để gọi.
        findViewById(R.id.btn_contact_venue).setVisibility(View.GONE);
        findViewById(R.id.btn_find_players_for_booking).setOnClickListener(
                v -> showFindPlayersChooser());
        findViewById(R.id.btn_cancel_booking).setOnClickListener(v -> confirmCancelBooking());
        findViewById(R.id.btn_back_to_home).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        if (savedInstanceState == null
                && getIntent().getBooleanExtra(EXTRA_AUTO_OPEN_CREATE_POST, false)
                && Booking.CONFIRMED.equals(booking.getStatus())
                && BookingTime.getPhase(booking.getPlayDate(), booking.getStartHour())
                        == BookingTime.UPCOMING) {
            openCreatePost(getIntent().getBooleanExtra(EXTRA_FIND_PLAYERS_SUBSTITUTE, false));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (booking == null) return;
        Booking latest = store.getBooking(booking.getId(), CurrentUser.getId(this));
        if (latest != null) booking = latest;
        updateStatusUi();
    }

    private void confirmCancelBooking() {
        if (booking == null) return;
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheet = getLayoutInflater().inflate(R.layout.bottom_sheet_cancel_booking, null);
        dialog.setContentView(sheet);
        sheet.findViewById(R.id.btn_keep_booking).setOnClickListener(v -> dialog.dismiss());
        sheet.findViewById(R.id.btn_confirm_cancel_booking).setOnClickListener(v -> {
            boolean cancelled = store.cancel(booking.getId(), CurrentUser.getId(this));
            Booking latest = store.getBooking(booking.getId(), CurrentUser.getId(this));
            if (latest != null) booking = latest;
            updateStatusUi();
            dialog.dismiss();
            Toast.makeText(this, cancelled ? R.string.cancel_booking_success
                    : R.string.cancel_booking_failed, Toast.LENGTH_SHORT).show();
        });
        dialog.show();
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
    }

    private void updateStatusUi() {
        boolean cancelled = Booking.CANCELLED.equals(booking.getStatus());
        int phase = BookingTime.getPhase(booking.getPlayDate(), booking.getStartHour());
        boolean ended = phase == BookingTime.ENDED;
        TextView status = findViewById(R.id.tv_booking_detail_status);
        TextView bannerTitle = findViewById(R.id.tv_detail_status_banner_title);
        ImageView bannerIcon = findViewById(R.id.iv_detail_status_icon);
        View cancelButton = findViewById(R.id.btn_cancel_booking);
        View findPlayersButton = findViewById(R.id.btn_find_players_for_booking);

        if (cancelled) {
            status.setText(R.string.booking_status_cancelled);
            status.setBackgroundResource(R.drawable.bg_status_cancelled);
            status.setTextColor(ContextCompat.getColor(this, R.color.sportmatch_error));
            bannerTitle.setText(R.string.booking_detail_cancelled_title);
            bannerTitle.setTextColor(ContextCompat.getColor(this, R.color.sportmatch_error));
            ImageViewCompat.setImageTintList(bannerIcon,
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.sportmatch_error)));
            cancelButton.setVisibility(View.GONE);
            findPlayersButton.setVisibility(View.GONE);
            return;
        }

        ImageViewCompat.setImageTintList(bannerIcon,
                ColorStateList.valueOf(ContextCompat.getColor(this, R.color.sportmatch_accent)));

        status.setText(ended ? R.string.booking_status_completed
                : phase == BookingTime.ONGOING ? R.string.booking_status_ongoing
                : R.string.booking_status_upcoming);
        status.setBackgroundResource(ended ? R.drawable.bg_status_completed
                : phase == BookingTime.ONGOING ? R.drawable.bg_status_ongoing
                : R.drawable.bg_status_confirmed);
        status.setTextColor(ContextCompat.getColor(this, ended ? R.color.sportmatch_text_secondary
                : phase == BookingTime.ONGOING ? R.color.sportmatch_badge_pending_text
                : R.color.sportmatch_accent_dark));
        bannerTitle.setText(ended
                ? R.string.booking_detail_past_title
                : phase == BookingTime.ONGOING ? R.string.booking_detail_ongoing_title
                : R.string.booking_detail_status_banner_title);
        bannerTitle.setTextColor(ContextCompat.getColor(this, R.color.sportmatch_accent));
        boolean upcoming = phase == BookingTime.UPCOMING;
        cancelButton.setVisibility(upcoming ? View.VISIBLE : View.GONE);
        findPlayersButton.setVisibility(upcoming ? View.VISIBLE : View.GONE);
    }

    private void showFindPlayersChooser() {
        if (booking == null || court == null || venue == null) return;
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheet = getLayoutInflater().inflate(R.layout.bottom_sheet_find_players, null);
        dialog.setContentView(sheet);
        sheet.findViewById(R.id.btn_close_find_players).setOnClickListener(v -> dialog.dismiss());
        sheet.findViewById(R.id.card_option_teammate).setOnClickListener(v -> {
            dialog.dismiss();
            openCreatePost(false);
        });
        sheet.findViewById(R.id.card_option_substitute).setOnClickListener(v -> {
            dialog.dismiss();
            openCreatePost(true);
        });
        dialog.show();
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
    }

    private void openCreatePost(boolean substitute) {
        boolean badminton = SampleData.SPORT_BADMINTON.equals(court.getSportId());
        String sport = getString(badminton ? R.string.sport_badminton : R.string.sport_football);
        String location = venue.getName() + " – " + court.getName() + ", " + venue.getAddress();
        String time = BookingTime.displaySlot(booking.getStartHour())
                + " | " + BookingTime.displayDate(booking.getPlayDate());
        String maxPlayers = substitute ? "2"
                : badminton ? "4"
                : court.getName().contains("7") ? "7" : "5";
        String description = getString(substitute
                ? R.string.find_players_desc_substitute
                : R.string.find_players_desc_teammate, booking.getId());

        Intent intent = new Intent(this, CreatePostActivity.class);
        intent.putExtra(CreatePostActivity.EXTRA_SPORT, sport);
        intent.putExtra(CreatePostActivity.EXTRA_LOCATION, location);
        intent.putExtra(CreatePostActivity.EXTRA_TIME, time);
        intent.putExtra(CreatePostActivity.EXTRA_MAX_PLAYERS, maxPlayers);
        intent.putExtra(CreatePostActivity.EXTRA_PHONE, booking.getCustomerPhone());
        intent.putExtra(CreatePostActivity.EXTRA_DESCRIPTION, description);
        startActivity(intent);
    }
}
