package com.example.pocketpcworkshop.ui.main;

import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.app.PocketPcApplication;
import com.example.pocketpcworkshop.databinding.ActivityMainBinding;
import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.ui.navigation.NavigationComponentNavigator;
import com.example.pocketpcworkshop.ui.navigation.NavigationHost;
import com.example.pocketpcworkshop.ui.navigation.Navigator;
import com.example.pocketpcworkshop.ui.session.SessionViewModel;
import java.util.Locale;
import com.example.pocketpcworkshop.ui.game.*;

public class MainActivity extends AppCompatActivity implements NavigationHost {
    private Navigator navigator;
    private NavController controller;
    private SessionViewModel session;
    private PlayerGameViewModel game;
    private ActivityMainBinding binding;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightNavigationBars(false);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets keyboard = insets.getInsets(WindowInsetsCompat.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, keyboard.bottom));
            return insets;
        });
        NavHostFragment host = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.screen_container);
        controller = host.getNavController();
        navigator = new NavigationComponentNavigator(controller, getOnBackPressedDispatcher());
        session = new ViewModelProvider(this, ((PocketPcApplication) getApplication()).getContainer()
                .getSessionViewModelFactory()).get(SessionViewModel.class);
        game = new ViewModelProvider(this, ((PocketPcApplication) getApplication()).getContainer()
                .getPlayerGameViewModelFactory()).get(PlayerGameViewModel.class);
        game.getState().observe(this, state -> renderPlayerHeader(session.getUser().getValue()));
        binding.playerHeader.getRoot().setOnClickListener(v -> navigator.openProfile());
        controller.addOnDestinationChangedListener((nav, destination, args) -> {
            renderPlayerHeader(session.getUser().getValue());
            binding.getRoot().post(this::synchronizeSession);
        });
        session.getUser().observe(this, user -> {
            renderPlayerHeader(user);
            binding.getRoot().post(this::synchronizeSession);
        });
    }

    private void renderPlayerHeader(AuthUser user) {
        int destination = controller.getCurrentDestination() == null ? 0 : controller.getCurrentDestination().getId();
        boolean visible = user != null && (destination == R.id.player_shell_fragment || destination == R.id.profile_fragment || destination == R.id.component_picker_fragment || destination == R.id.build_detail_fragment
                || destination == R.id.order_detail_fragment || destination == R.id.build_picker_fragment
                || destination == R.id.order_assembly_fragment || destination == R.id.sale_result_fragment);
        binding.playerHeaderContainer.setVisibility(visible ? View.VISIBLE : View.GONE);
        if (user == null) return;
        PlayerGameState state = game == null ? null : game.getState().getValue();
        String coins = state != null && state.player != null && user.getId().equals(state.ownerId)
                ? GamePresentation.coins(state.player.getBalance()) : getString(R.string.value_unknown);
        binding.playerHeader.playerLevel.setText(state!=null && state.player!=null && user.getId().equals(state.ownerId)
                ?getString(R.string.game_header_level,state.player.getProgress().getLevel()):getString(R.string.value_unknown));
        binding.playerHeader.playerCoins.setText(getString(R.string.game_header_coins, coins));
        String login = user.getLogin().isEmpty() ? getString(R.string.player_name_fallback) : user.getLogin();
        binding.playerHeader.playerLogin.setText(login);
        binding.playerHeader.playerInitial.setText(login.substring(0, login.offsetByCodePoints(0, 1)).toUpperCase(Locale.getDefault()));
        binding.playerHeader.getRoot().setContentDescription(getString(R.string.player_profile_description, login));
    }

    private boolean hasPlayerBackStack() {
        for (int id : new int[]{R.id.player_shell_fragment, R.id.profile_fragment, R.id.component_picker_fragment, R.id.build_detail_fragment,
                R.id.order_detail_fragment, R.id.build_picker_fragment, R.id.order_assembly_fragment, R.id.sale_result_fragment}) {
            try { controller.getBackStackEntry(id); return true; }
            catch (IllegalArgumentException absent) { /* Guest-only back stack. */ }
        }
        return false;
    }

    private void synchronizeSession() {
        if (isFinishing() || isDestroyed() || getSupportFragmentManager().isStateSaved()) return;
        int current = controller.getCurrentDestination() == null ? 0 : controller.getCurrentDestination().getId();
        if (session.getUser().getValue() != null) {
            if (current == R.id.welcome_fragment || current == R.id.auth_fragment) navigator.openPlayer();
        } else if (hasPlayerBackStack()) navigator.requireSignIn();
    }

    @Override protected void onResume() {
        super.onResume();
        if (binding != null && session != null) binding.getRoot().post(this::synchronizeSession);
    }
    @Override public Navigator getNavigator() { return navigator; }
}
