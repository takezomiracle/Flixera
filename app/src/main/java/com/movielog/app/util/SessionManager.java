package com.movielog.app.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "movielog_prefs";
    private static final String KEY_USER_ID = "user_id";
    private final SharedPreferences pref;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public int getUserId() {
        // This pulls the ID you saved in LoginActivity
        return pref.getInt(KEY_USER_ID, -1);
    }
}