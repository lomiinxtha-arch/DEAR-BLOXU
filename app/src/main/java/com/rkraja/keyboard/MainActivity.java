
package com.rkraja.keyboard;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;

public class MainActivity extends AppCompatActivity {

    private LinearLayout root;
    private EditText textInput;
    private EditText loopInput;
    private EditText delayInput;

    private int BG = Color.rgb(5, 9, 18);
    private int CYAN = Color.rgb(0, 225, 255);
    private int WHITE = Color.WHITE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showHome();
    }

    private GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(18);
        d.setStroke(2, CYAN);
        return d;
    }

    private TextView label(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(WHITE);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(10, 15, 10, 15);
        return t;
    }

    private void button(String value, Runnable action) {
        TextView b = label(value, 16);
        b.setTextColor(CYAN);
        b.setBackground(shape(Color.rgb(15, 25, 42)));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 7, 0, 7);

        root.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    private EditText field(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(WHITE);
        e.setHintTextColor(Color.GRAY);
        e.setPadding(15, 12, 15, 12);
        e.setBackground(shape(Color.rgb(15, 25, 42)));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 8, 0, 8);

        root.addView(e, p);
        return e;
    }

    private void setup(String title) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 20, 22, 20);
        root.setBackgroundColor(BG);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);

        root.addView(label(title, 27));
    }

    private void showHome() {
        setup("DEAR BLOXU");
        root.addView(label("NEON DARK KEYBOARD", 14));

        button("ENABLE KEYBOARD", () ->
            startActivity(new Intent(
                Settings.ACTION_INPUT_METHOD_SETTINGS)));

        button("SELECT KEYBOARD", () -> {
            InputMethodManager imm =
                (InputMethodManager) getSystemService(
                    Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });

        button("AUTO TYPE SETTINGS", this::showAutoType);

        root.addView(label("POWERED BY DEAR BLOXU", 12));
    }

    private void showAutoType() {
        setup("AUTO TYPE");

        textInput = field("Enter your text here");

        loopInput = field("Loop count (1-100)");
        loopInput.setInputType(2);
        loopInput.setText("1");

        delayInput = field("Delay between characters (ms)");
        delayInput.setInputType(2);
        delayInput.setText("300");

        button("SAVE TEXT", () -> {
            String text = textInput.getText().toString();

            if (text.trim().isEmpty()) {
                Toast.makeText(this, "Enter text first",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            getSharedPreferences("BLOXU_AUTO", MODE_PRIVATE)
                .edit()
                .putString("text", text)
                .putInt("loop", getLoop())
                .putLong("delay", getDelay())
                .apply();

            Toast.makeText(this,
                "Text saved. Select DEAR BLOXU keyboard.",
                Toast.LENGTH_LONG).show();
        });

        button("OPEN KEYBOARD", () -> {
            InputMethodManager imm =
                (InputMethodManager) getSystemService(
                    Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });

        button("BACK", this::showHome);
    }

    private int getLoop() {
        try {
            return Math.max(1, Math.min(100,
                Integer.parseInt(loopInput.getText().toString())));
        } catch (Exception e) {
            return 1;
        }
    }

    private long getDelay() {
        try {
            return Math.max(100, Math.min(5000,
                Long.parseLong(delayInput.getText().toString())));
        } catch (Exception e) {
            return 300;
        }
    }
}
