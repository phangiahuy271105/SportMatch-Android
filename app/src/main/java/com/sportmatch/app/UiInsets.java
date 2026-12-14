package com.sportmatch.app;

import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Áp dụng Edge-to-Edge và chừa khoảng trống thanh trạng thái, thanh điều hướng, bàn phím. */
final class UiInsets {
    private UiInsets() { }

    static void apply(AppCompatActivity activity, int rootViewId) {
        EdgeToEdge.enable(activity);
        View root = activity.findViewById(rootViewId);
        if (root == null) return;
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }
}
