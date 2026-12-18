package com.example.studyplanner;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.studyplanner.utils.SystemBars;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        SystemBars.apply(this, true);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();
            BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
            NavigationUI.setupWithNavController(bottomNavigationView, navController);
        }

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditTaskActivity.class)));

        applyBottomBarInsets();
    }

    /**
     * Edge-to-edge mode draws behind the system gesture bar, so the bottom
     * navigation bar and FAB must be lifted by the bottom system-bar inset,
     * and fragment content must stop above the nav bar.
     */
    private void applyBottomBarInsets() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        View navHost = findViewById(R.id.nav_host_fragment);

        ViewCompat.setOnApplyWindowInsetsListener(bottomNavigationView, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.MarginLayoutParams navLp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            navLp.bottomMargin = bars.bottom;
            v.setLayoutParams(navLp);

            int contentBottom = v.getHeight() + bars.bottom;
            ViewGroup.MarginLayoutParams hostLp = (ViewGroup.MarginLayoutParams) navHost.getLayoutParams();
            hostLp.bottomMargin = contentBottom;
            navHost.setLayoutParams(hostLp);

            ViewGroup.MarginLayoutParams fabLp = (ViewGroup.MarginLayoutParams)
                    findViewById(R.id.fab).getLayoutParams();
            fabLp.bottomMargin = getResources().getDimensionPixelSize(R.dimen.fab_bottom_margin)
                    + bars.bottom;
            findViewById(R.id.fab).setLayoutParams(fabLp);
            return insets;
        });

        // Fallback for the very first layout pass, before insets are dispatched.
        bottomNavigationView.post(() -> {
            ViewGroup.MarginLayoutParams hostLp = (ViewGroup.MarginLayoutParams) navHost.getLayoutParams();
            hostLp.bottomMargin = bottomNavigationView.getHeight();
            navHost.setLayoutParams(hostLp);
        });
    }
}
