package com.sportmatch.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.sportmatch.app.data.BookingStore;
import com.sportmatch.app.data.BookingTime;
import com.sportmatch.app.data.CurrentUser;
import com.sportmatch.app.data.SampleData;
import com.sportmatch.app.model.Booking;
import com.sportmatch.app.model.Court;
import com.sportmatch.app.model.Venue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Hiển thị đúng các lịch đã lưu của người dùng demo. */
public class MyBookingsActivity extends AppCompatActivity {
    private final List<Booking> upcoming = new ArrayList<>();
    private final List<Booking> ongoing = new ArrayList<>();
    private final List<Booking> past = new ArrayList<>();
    private TextView upcomingTab;
    private TextView ongoingTab;
    private TextView pastTab;
    private LinearLayout emptyLayout;
    private BookingAdapter adapter;
    private int selectedTab = BookingTime.UPCOMING;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);
        UiInsets.apply(this, R.id.my_bookings_root);
        ((ImageButton) findViewById(R.id.btn_back)).setOnClickListener(v -> finish());
        upcomingTab = findViewById(R.id.tab_upcoming);
        ongoingTab = findViewById(R.id.tab_ongoing);
        pastTab = findViewById(R.id.tab_past);
        emptyLayout = findViewById(R.id.layout_empty_bookings);

        RecyclerView list = findViewById(R.id.rv_bookings);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BookingAdapter();
        list.setAdapter(adapter);
        upcomingTab.setOnClickListener(v -> showTab(BookingTime.UPCOMING));
        ongoingTab.setOnClickListener(v -> showTab(BookingTime.ONGOING));
        pastTab.setOnClickListener(v -> showTab(BookingTime.ENDED));

        MaterialButton explore = findViewById(R.id.btn_explore_venues);
        explore.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
        if (savedInstanceState != null) {
            selectedTab = savedInstanceState.getInt("booking_tab", BookingTime.UPCOMING);
        }
        showTab(selectedTab);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookings();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putInt("booking_tab", selectedTab);
        super.onSaveInstanceState(outState);
    }

    private void loadBookings() {
        upcoming.clear();
        ongoing.clear();
        past.clear();
        BookingStore store = new BookingStore(this);

        // Lấy ID/Email của tài khoản đang đăng nhập hiện tại
        String currentUserId = CurrentUser.getId(this);

        for (Booking booking : store.getBookingsForUser(currentUserId)) {
            if (Booking.CANCELLED.equals(booking.getStatus())) {
                past.add(booking);
                continue;
            }
            int phase = BookingTime.getPhase(booking.getPlayDate(), booking.getStartHour());
            if (phase == BookingTime.ENDED) {
                past.add(booking);
            } else if (phase == BookingTime.ONGOING) {
                ongoing.add(booking);
            } else {
                upcoming.add(booking);
            }
        }
        // Ngày yyyy-MM-dd sắp theo chữ cũng là thứ tự thời gian.
        Collections.sort(upcoming, (a, b) -> bookingKey(a).compareTo(bookingKey(b)));
        Collections.sort(ongoing, (a, b) -> bookingKey(a).compareTo(bookingKey(b)));
        Collections.sort(past, (a, b) -> bookingKey(b).compareTo(bookingKey(a)));
        showTab(selectedTab);
    }

    private String bookingKey(Booking booking) {
        return booking.getPlayDate() + String.format(Locale.US, "%02d", booking.getStartHour());
    }

    private void showTab(int tab) {
        selectedTab = tab;
        updateTabStyle(upcomingTab, tab == BookingTime.UPCOMING);
        updateTabStyle(ongoingTab, tab == BookingTime.ONGOING);
        updateTabStyle(pastTab, tab == BookingTime.ENDED);
        List<Booking> visibleBookings = upcoming;
        int emptyTitle = R.string.empty_bookings_upcoming;
        if (tab == BookingTime.ONGOING) {
            visibleBookings = ongoing;
            emptyTitle = R.string.empty_bookings_ongoing;
        } else if (tab == BookingTime.ENDED) {
            visibleBookings = past;
            emptyTitle = R.string.empty_bookings_ended;
        }
        ((TextView) findViewById(R.id.tv_empty_booking_title)).setText(emptyTitle);
        ((TextView) findViewById(R.id.tv_empty_booking_hint))
                .setText(R.string.empty_bookings_phase_hint);
        if (adapter != null) {
            adapter.setBookings(visibleBookings);
            emptyLayout.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
        }
    }

    private void updateTabStyle(TextView tab, boolean selected) {
        tab.setSelected(selected);
        tab.setBackgroundResource(selected
                ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected);
        tab.setTextColor(ContextCompat.getColor(this, selected
                ? R.color.white : R.color.sportmatch_text_secondary));
    }

    private class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.Holder> {
        private final List<Booking> items = new ArrayList<>();

        void setBookings(List<Booking> bookings) {
            items.clear();
            items.addAll(bookings);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View row = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_booking, parent, false);
            return new Holder(row);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            Booking booking = items.get(position);
            Court court = SampleData.getCourtById(booking.getCourtId());
            Venue venue = court == null ? null : SampleData.getVenueById(court.getVenueId());
            boolean cancelled = Booking.CANCELLED.equals(booking.getStatus());
            int phase = BookingTime.getPhase(booking.getPlayDate(), booking.getStartHour());
            boolean ended = phase == BookingTime.ENDED;

            holder.venue.setText(venue == null ? "Thông tin sân không còn khả dụng" : venue.getName());
            holder.court.setText(court == null ? "Không tìm thấy sân con" : court.getName());
            holder.address.setText(venue == null ? "" : venue.getAddress());
            holder.dateTime.setText(BookingTime.displaySlot(booking.getStartHour())
                    + " | " + BookingTime.displayDate(booking.getPlayDate()));
            holder.code.setText("Mã: " + booking.getId());
            holder.price.setText(BookingTime.displayPrice(booking.getTotalPrice()));
            String method = getString(Booking.PAY_AT_VENUE.equals(booking.getPaymentMethod())
                    ? R.string.payment_at_venue : R.string.payment_not_selected);
            String paymentState = getString(Booking.UNPAID.equals(booking.getPaymentStatus())
                    ? R.string.payment_unpaid : R.string.payment_unknown);
            holder.payment.setText(getString(R.string.payment_summary, method, paymentState));
            if (cancelled) {
                holder.status.setText(R.string.booking_status_cancelled);
                holder.status.setBackgroundResource(R.drawable.bg_status_cancelled);
                holder.status.setTextColor(ContextCompat.getColor(
                        MyBookingsActivity.this, R.color.sportmatch_error));
            } else {
                holder.status.setText(ended ? R.string.booking_status_completed
                        : phase == BookingTime.ONGOING ? R.string.booking_status_ongoing
                        : R.string.booking_status_upcoming);
                holder.status.setBackgroundResource(ended ? R.drawable.bg_status_completed
                        : phase == BookingTime.ONGOING ? R.drawable.bg_status_ongoing
                        : R.drawable.bg_status_confirmed);
                holder.status.setTextColor(ContextCompat.getColor(MyBookingsActivity.this,
                        ended ? R.color.sportmatch_text_secondary
                        : phase == BookingTime.ONGOING ? R.color.sportmatch_badge_pending_text
                        : R.color.sportmatch_accent_dark));
            }
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(MyBookingsActivity.this, BookingDetailActivity.class);
                intent.putExtra("BOOKING_ID", booking.getId());
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class Holder extends RecyclerView.ViewHolder {
            TextView venue, court, dateTime, address, code, price, status, payment;

            Holder(View row) {
                super(row);
                venue = row.findViewById(R.id.tv_booking_item_venue_name);
                court = row.findViewById(R.id.tv_booking_item_court);
                dateTime = row.findViewById(R.id.tv_booking_item_datetime);
                address = row.findViewById(R.id.tv_booking_item_address);
                code = row.findViewById(R.id.tv_booking_item_code);
                price = row.findViewById(R.id.tv_booking_item_price);
                status = row.findViewById(R.id.tv_booking_item_status);
                payment = row.findViewById(R.id.tv_booking_item_payment);
            }
        }
    }
}
