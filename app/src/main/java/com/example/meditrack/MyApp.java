package com.example.meditrack;

import android.app.Application;
import android.content.Context;
import com.google.firebase.FirebaseApp;

public class MyApp extends Application {

    private static Context appContext;

    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseApp.initializeApp(this);
        appContext = getApplicationContext();
    }

    public static Context getContext() {
        return appContext;
    }
}
