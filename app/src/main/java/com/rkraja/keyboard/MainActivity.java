package com.rkraja.keyboard;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;
import android.speech.tts.TextToSpeech;

import java.security.MessageDigest;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private final int BG = Color.rgb(5, 9, 18);
    private final int CYAN = Color.rgb(0, 225, 255);
    private final int WHITE = Color.WHITE;

    private LinearLayout root;
    private SharedPreferences prefs;
    private TextToSpeech tts;

    private boolean voiceReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("DEAR_BLOXU", MODE_PRIVATE);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US);
                voiceReady = true;

                if (prefs.getBoolean("voice", true)) {
                    welcomeVoice();
                }
            }
        });

        showHome();
    }

    private GradientDrawable shape(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(20);
        d.setStroke(2, stroke);
        return d;
    }

    private TextView label(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(WHITE);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(8, 12, 8, 12);
        return t;
    }

    private EditText field(String hint, boolean password) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setTextColor(WHITE);
        e.setHintTextColor(Color.GRAY);
        e.setPadding(16, 12, 16, 12);
        e.setBackground(shape(Color.rgb(15, 25, 42), CYAN));

        if (password) {
            e.setInputType(129);
        }

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 8, 0, 8);
        root.addView(e, p);

        return e;
    }

    private void button(String title, Runnable action) {
        TextView b = label(title, 16);
        b.setTextColor(CYAN);
        b.setBackground(shape(Color.rgb(15, 25, 42), CYAN));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 8, 0, 8);

        root.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    private void setup(String title) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(BG);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);

        root.addView(label(title, 27));
    }

    private void welcomeVoice() {
        if (tts != null && voiceReady) {
            tts.speak(
                "Welcome to Bloxu Services!",
                TextToSpeech.QUEUE_FLUSH,
                null,
                "bloxu_welcome"
            );
        }
    }

    private String hash(String value) {
        try {
            MessageDigest md =
                MessageDigest.getInstance("SHA-256");

            byte[] bytes = md.digest(value.getBytes("UTF-8"));
            StringBuilder result = new StringBuilder();

            for (byte b : bytes) {
                result.append(String.format("%02x", b & 0xff));
            }

            return result.toString();

        } catch (Exception e) {
            return "";
        }
    }

    private void showHome() {
        setup("DEAR BLOXU");

        root.addView(label("NEON DARK KEYBOARD", 14));

        button("ENABLE KEYBOARD", () ->
            Toast.makeText(this,
                "Open Android Keyboard Settings",
                Toast.LENGTH_SHORT).show()
        );

        button("ADMIN PANEL", () -> {
            if (prefs.getBoolean("admin_setup", false)) {
                showAdminLogin();
            } else {
                showAdminSetup();
            }
        });

        Switch voice = new Switch(this);
        voice.setText("WELCOME VOICE");
        voice.setTextColor(WHITE);
        voice.setChecked(prefs.getBoolean("voice", true));

        root.addView(voice);

        voice.setOnCheckedChangeListener((v, checked) -> {
            prefs.edit().putBoolean("voice", checked).apply();

            if (checked) {
                welcomeVoice();
            } else if (tts != null) {
                tts.stop();
            }
        });

        root.addView(label("POWERED BY DEAR BLOXU", 12));
    }

    private void showAdminSetup() {
        setup("ADMIN SETUP");

        EditText id = field("Create Admin ID", false);
        EditText pass = field("Create Admin Password", true);
        EditText confirm = field("Confirm Password", true);

        button("CREATE ADMIN", () -> {
            String adminId = id.getText().toString().trim();
            String password = pass.getText().toString();
            String repeat = confirm.getText().toString();

            if (adminId.isEmpty() || password.length() < 8) {
                Toast.makeText(this,
                    "Enter ID and password (8+ characters)",
                    Toast.LENGTH_LONG).show();
                return;
            }

            if (!password.equals(repeat)) {
                Toast.makeText(this,
                    "Passwords do not match",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            prefs.edit()
                .putString("admin_id", adminId)
                .putString("admin_hash", hash(password))
                .putBoolean("admin_setup", true)
                .apply();

            Toast.makeText(this,
                "Admin created successfully",
                Toast.LENGTH_SHORT).show();

            showAdminLogin();
        });

        button("BACK", this::showHome);
    }

    private void showAdminLogin() {
        setup("ADMIN LOGIN");

        EditText id = field("Admin ID", false);
        EditText pass = field("Admin Password", true);

        button("LOGIN", () -> {
            String savedId = prefs.getString("admin_id", "");
            String savedHash = prefs.getString("admin_hash", "");

            if (id.getText().toString().trim().equals(savedId)
                    && hash(pass.getText().toString()).equals(savedHash)) {
                showDashboard();
            } else {
                Toast.makeText(this,
                    "Incorrect Admin ID or Password",
                    Toast.LENGTH_SHORT).show();
            }
        });

        button("BACK", this::showHome);
    }

    private void showDashboard() {
        setup("ADMIN DASHBOARD");

        root.addView(label("WELCOME ADMIN", 19));

        button("HOME", this::showHome);

        button("CHANGE ADMIN ID / PASSWORD", this::showAdminSetup);

        button("WELCOME VOICE SETTINGS", this::showHome);

        button("LOGOUT", this::showHome);
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
