package com.rkraja.keyboard;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;

public class RKKeyboardView extends LinearLayout {
    private static final int BG = Color.rgb(5, 9, 18);
    private static final int KEY = Color.rgb(15, 25, 42);
    private static final int KEY_PRESSED = Color.rgb(0, 67, 91);
    private static final int CYAN = Color.rgb(0, 225, 255);
    private static final int TEXT = Color.rgb(220, 250, 255);

    public RKKeyboardView(Context context) {
        super(context);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setPadding(dp(5), dp(8), dp(5), dp(8));
        setBackgroundColor(BG);

        addRow(context, new String[]{"Q","W","E","R","T","Y","U","I","O","P"});
        addRow(context, new String[]{"A","S","D","F","G","H","J","K","L"});
        addRow(context, new String[]{"Z","X","C","V","B","N","M"});

        Button space = makeKey(context, "SPACE");
        space.setTextSize(14);
        space.setOnClickListener(v -> ((RKKeyboardService) getContext()).typeText(" "));
        LayoutParams spaceParams = new LayoutParams(LayoutParams.MATCH_PARENT, dp(48));
        spaceParams.setMargins(dp(3), dp(4), dp(3), dp(2));
        addView(space, spaceParams);
    }

    private void addRow(Context context, String[] keys) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        LayoutParams rowParams = new LayoutParams(LayoutParams.MATCH_PARENT, dp(48));
        rowParams.setMargins(0, dp(3), 0, dp(3));
        addView(row, rowParams);

        for (String key : keys) {
            Button button = makeKey(context, key);
            button.setOnClickListener(v -> ((RKKeyboardService) getContext()).typeText(key));
            LayoutParams keyParams = new LayoutParams(0, LayoutParams.MATCH_PARENT, 1f);
            keyParams.setMargins(dp(2), 0, dp(2), 0);
            row.addView(button, keyParams);
        }
    }

    private Button makeKey(Context context, String label) {
        Button button = new Button(context);
        button.setText(label);
        button.setTextColor(TEXT);
        button.setTextSize(16);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);
        button.setIncludeFontPadding(false);
        button.setPadding(dp(2), 0, dp(2), 0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setBackground(createKeySelector());
        button.setElevation(dp(3));
        return button;
    }

    private StateListDrawable createKeySelector() {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, keyShape(KEY_PRESSED, CYAN, dp(2)));
        states.addState(new int[]{}, keyShape(KEY, Color.rgb(0, 145, 190), dp(1)));
        return states;
    }

    private GradientDrawable keyShape(int fill, int stroke, int strokeWidth) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setColor(fill);
        shape.setCornerRadius(dp(9));
        shape.setStroke(strokeWidth, stroke);
        return shape;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
