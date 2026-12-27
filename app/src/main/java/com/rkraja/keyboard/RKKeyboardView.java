package com.rkraja.keyboard;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

public class RKKeyboardView extends LinearLayout {

    private final RKKeyboardService service;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private static final int BG = Color.rgb(5, 9, 18);
    private static final int KEY = Color.rgb(15, 25, 42);
    private static final int CYAN = Color.rgb(0, 225, 255);
    private static final int WHITE = Color.rgb(220, 250, 255);

    private boolean shifted = true;
    private boolean symbols = false;
    private boolean running = false;
    private boolean paused = false;
    private boolean longPressed = false;

    private String autoText = "";
    private int position = 0;
    private long delay = 300;

    private final Runnable longPressTask = () -> {
        longPressed = true;
        startAutoType();
    };

    private final Runnable typeTask = new Runnable() {
        @Override
        public void run() {
            if (!running || paused) return;

            if (position >= autoText.length()) {
                running = false;
                Toast.makeText(getContext(),
                    "Auto Type Finished",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            service.typeText(
                String.valueOf(autoText.charAt(position))
            );

            position++;
            handler.postDelayed(this, delay);
        }
    };

    public RKKeyboardView(Context context) {
        super(context);
        service = (RKKeyboardService) context;

        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setPadding(dp(5), dp(8), dp(5), dp(8));
        setBackgroundColor(BG);

        buildKeyboard();
    }

    private void buildKeyboard() {
        removeAllViews();

        String[][] rows;

        if (!symbols) {
            rows = new String[][] {
                {"q","w","e","r","t","y","u","i","o","p"},
                {"a","s","d","f","g","h","j","k","l"},
                {"SHIFT","z","x","c","v","b","n","m","DEL"},
                {"?123","SPACE","ENTER"}
            };
        } else {
            rows = new String[][] {
                {"1","2","3","4","5","6","7","8","9","0"},
                {"@","#","$","%","&","-","+","(",")"},
                {"*","\"","'",":",";","!","?","DEL"},
                {"ABC","SPACE","ENTER"}
            };
        }

        for (String[] row : rows) {
            addRow(row);
        }
    }

    private void addRow(String[] keys) {
        LinearLayout row = new LinearLayout(getContext());
        row.setGravity(Gravity.CENTER);
        row.setOrientation(HORIZONTAL);

        LayoutParams rp = new LayoutParams(
            LayoutParams.MATCH_PARENT, dp(48));
        rp.setMargins(0, dp(3), 0, dp(3));
        addView(row, rp);

        for (String key : keys) {
            String label = key;

            if (key.length() == 1 &&
                Character.isLetter(key.charAt(0))) {
                label = shifted
                    ? key.toUpperCase()
                    : key.toLowerCase();
            }

            Button button = makeKey(label);

            float weight = key.equals("SPACE") ? 4f :
                (key.equals("SHIFT") || key.equals("DEL")
                || key.equals("ENTER") || key.equals("?123")
                || key.equals("ABC") ? 1.5f : 1f);

            LayoutParams kp = new LayoutParams(
                0, LayoutParams.MATCH_PARENT, weight);
            kp.setMargins(dp(2), 0, dp(2), 0);
            row.addView(button, kp);

            if (key.equals("SPACE")) {
                button.setOnTouchListener((v, event) -> {
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        longPressed = false;
                        handler.postDelayed(longPressTask, 500);
                        return true;
                    }

                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        handler.removeCallbacks(longPressTask);

                        if (!longPressed) {
                            pauseOrResume();
                        }

                        return true;
                    }

                    if (event.getAction() == MotionEvent.ACTION_CANCEL) {
                        handler.removeCallbacks(longPressTask);
                        return true;
                    }

                    return true;
                });
            } else {
                button.setOnClickListener(v -> handleKey(key));
            }
        }
    }

    private void handleKey(String key) {
        switch (key) {
            case "SHIFT":
                shifted = !shifted;
                buildKeyboard();
                break;

            case "DEL":
                service.deleteOne();
                break;

            case "ENTER":
                service.pressEnter();
                break;

            case "?123":
                symbols = true;
                buildKeyboard();
                break;

            case "ABC":
                symbols = false;
                buildKeyboard();
                break;

            default:
                String value = key;

                if (!symbols && shifted) {
                    value = key.toUpperCase();
                    shifted = false;
                    buildKeyboard();
                }

                service.typeText(value);
                break;
        }
    }

    private void startAutoType() {
        if (autoText.isEmpty()) {
            Toast.makeText(getContext(),
                "Set Auto Type text in the app first",
                Toast.LENGTH_SHORT).show();
            return;
        }

        if (!running) {
            position = 0;
            running = true;
            paused = false;
            handler.post(typeTask);
            Toast.makeText(getContext(),
                "Auto Type Started",
                Toast.LENGTH_SHORT).show();
        }
    }

    private void pauseOrResume() {
        if (!running) {
            if (paused) {
                paused = false;
                running = true;
                handler.post(typeTask);
                return;
            }

            service.typeText(" ");
            return;
        }

        paused = true;
        running = false;
        handler.removeCallbacks(typeTask);

        Toast.makeText(getContext(),
            "Auto Type Paused",
            Toast.LENGTH_SHORT).show();
    }

    public void setAutoText(String text) {
        handler.removeCallbacks(typeTask);
        autoText = text == null ? "" : text;
        position = 0;
        running = false;
        paused = false;
    }

    private Button makeKey(String label) {
        Button button = new Button(getContext());
        button.setText(label);
        button.setTextColor(WHITE);
        button.setTextSize(15);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);
        button.setIncludeFontPadding(false);
        button.setPadding(dp(1), 0, dp(1), 0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setBackground(createSelector());
        button.setElevation(dp(3));
        return button;
    }

    private StateListDrawable createSelector() {
        StateListDrawable states = new StateListDrawable();

        states.addState(
            new int[]{android.R.attr.state_pressed},
            keyShape(Color.rgb(0, 67, 91), CYAN, dp(2)));

        states.addState(
            new int[]{},
            keyShape(KEY, Color.rgb(0, 145, 190), dp(1)));

        return states;
    }

    private GradientDrawable keyShape(
        int fill, int stroke, int width) {

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(dp(9));
        shape.setStroke(width, stroke);
        return shape;
    }

    private int dp(float value) {
        return (int) (value *
            getResources().getDisplayMetrics().density + 0.5f);
    }
}
