package com.rkraja.keyboard;

import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.inputmethod.InputConnection;

public class RKKeyboardService extends InputMethodService {
    @Override
    public View onCreateInputView() {
        return new RKKeyboardView(this);
    }

    public void typeText(String text) {
        InputConnection connection = getCurrentInputConnection();
        if (connection != null) {
            connection.commitText(text, 1);
        }
    }
}
