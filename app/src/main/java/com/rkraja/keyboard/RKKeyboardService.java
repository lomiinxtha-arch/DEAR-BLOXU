package com.rkraja.keyboard;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    int bg = Color.rgb(5, 9, 18);
    int cyan = Color.rgb(0, 225, 255);
    int white = Color.WHITE;

    LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        createHome();
    }

    GradientDrawable shape(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(22);
        d.setStroke(2, stroke);
        return d;
    }

    TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    void addButton(String label, Runnable action) {
        TextView b = text(label, 16, cyan);
        b.setPadding(18, 20, 18, 20);
        b.setBackground(shape(Color.rgb(15, 25, 42), cyan));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 12, 0, 12);

        root.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    void createHome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(25, 30, 25, 30);
        root.setBackgroundColor(bg);

        TextView logo = text("DEAR BLOXU", 32, cyan);
        root.addView(logo);

        TextView subtitle = text(
            "NEON DARK KEYBOARD", 13, white);
        subtitle.setPadding(0, 8, 0, 35);
        root.addView(subtitle);

        addButton("ENABLE KEYBOARD", () ->
            startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        );

        addButton("SELECT KEYBOARD", () -> {
            InputMethodManager imm =
                (InputMethodManager) getSystemService(
                    Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });

        addButton("KEYBOARD SETTINGS", () ->
            startActivity(new Intent(
                Settings.ACTION_INPUT_METHOD_SETTINGS))
        );

        TextView footer = text(
            "POWERED BY DEAR BLOXU", 12, cyan);
        footer.setPadding(0, 35, 0, 0);
        root.addView(footer);

        setContentView(root);
    }
}
