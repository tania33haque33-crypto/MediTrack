package com.example.meditrack;

import android.content.Context;
import android.content.SharedPreferences;

public class CurrentUser {
    private static CurrentUser instance;
    private String userId;
    private String name;
    private String email;

    private CurrentUser() {}

    public static synchronized CurrentUser getInstance() {
        if (instance == null) {
            instance = new CurrentUser();
        }
        return instance;
    }


    public void initFromPrefs(Context context) {
        if (userId == null) {
            SharedPreferences prefs = context.getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE);
            String id = prefs.getString("USER_ID", null);
            String n = prefs.getString("USERNAME", null);
            String e = prefs.getString("EMAIL", null);
            if (id != null) {
                setUser(id, n, e);
            }
        }
    }

    public void setUser(String userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;


        if (MyApp.getContext() != null) {
            SharedPreferences prefs = MyApp.getContext().getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE);
            prefs.edit()
                    .putString("USER_ID", userId)
                    .putString("USERNAME", name)
                    .putString("EMAIL", email)
                    .apply();
        }
    }

    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    public void clear() {
        userId = null;
        name = null;
        email = null;

        if (MyApp.getContext() != null) {
            SharedPreferences prefs = MyApp.getContext().getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE);
            prefs.edit().clear().apply();
        }
    }
}
