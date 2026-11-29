package com.example.pocketpcworkshop.ui.main;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.fragment.NavHostFragment;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.ActivityMainBinding;
import com.example.pocketpcworkshop.ui.navigation.NavigationComponentNavigator;
import com.example.pocketpcworkshop.ui.navigation.NavigationHost;
import com.example.pocketpcworkshop.ui.navigation.Navigator;

public class MainActivity extends AppCompatActivity implements NavigationHost {
    private Navigator navigator;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightNavigationBars(false);
        ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets keyboard = insets.getInsets(WindowInsetsCompat.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, keyboard.bottom));
            return insets;
        });
        NavHostFragment host = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.screen_container);
        navigator = new NavigationComponentNavigator(host.getNavController(), getOnBackPressedDispatcher());
    }

    @Override public Navigator getNavigator() { return navigator; }
}
