package com.example.studyplanner.utils;

import android.app.Activity;
import android.graphics.Color;
import android.view.Window;

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class SystemBars {

    /**
     * Makes system bars transparent and lays the app out edge-to-edge.
     * Must be called AFTER setContentView(), when the DecorView exists.
     */
    public static void apply(Activity activity, boolean darkIcons) {
        Window window = activity.getWindow();
        WindowCompat.setDecorFitsSystemWindows(window, false);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);

        // The insets controller is only reachable once the DecorView is installed.
        if (window.getDecorView() != null) {
            WindowInsetsControllerCompat controller =
                    WindowCompat.getInsetsController(window, window.getDecorView());
            controller.setAppearanceLightStatusBars(darkIcons);
        }
    }
}
