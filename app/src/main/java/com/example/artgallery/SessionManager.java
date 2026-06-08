package com.example.artgallery;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "artgallery_session";
    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void saveSession(int userId, String name, String email) {
        editor.putBoolean("isLoggedIn", true);
        editor.putInt("userId", userId);
        editor.putString("userName", name);
        editor.putString("userEmail", email);
        editor.apply();
    }

    public void clearSession() {
        editor.clear();
        editor.apply();
    }

    public boolean isLoggedIn() { return prefs.getBoolean("isLoggedIn", false); }
    public int getUserId()      { return prefs.getInt("userId", -1); }
    public String getUserName() { return prefs.getString("userName", ""); }
    public String getUserEmail(){ return prefs.getString("userEmail", ""); }
}