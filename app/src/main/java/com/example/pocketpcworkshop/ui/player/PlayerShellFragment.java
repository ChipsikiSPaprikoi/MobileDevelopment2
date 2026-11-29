package com.example.pocketpcworkshop.ui.player;

import android.os.Bundle;
import android.view.View;
import android.content.res.ColorStateList;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.core.view.ViewCompat;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.FragmentPlayerShellBinding;
import com.google.android.material.shape.ShapeAppearanceModel;

public class PlayerShellFragment extends Fragment {
    private FragmentPlayerShellBinding binding;
    public PlayerShellFragment() { super(R.layout.fragment_player_shell); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentPlayerShellBinding.bind(view);
        // MainActivity already handles system bars. Material must not add the bottom inset again.
        ViewCompat.setOnApplyWindowInsetsListener(binding.playerNavigationBar, (bar, insets) -> insets);
        binding.playerNavigationBar.setPadding(0, 0, 0, 0);
        binding.playerNavigationBar.setElevation(0);
        NavHostFragment host = (NavHostFragment) getChildFragmentManager().findFragmentById(R.id.player_section_container);
        float density = getResources().getDisplayMetrics().density;
        binding.playerNavigationBar.setItemActiveIndicatorEnabled(true);
        binding.playerNavigationBar.setItemActiveIndicatorWidth(Math.round(44 * density));
        binding.playerNavigationBar.setItemActiveIndicatorHeight(Math.round(24 * density));
        binding.playerNavigationBar.setItemActiveIndicatorColor(ColorStateList.valueOf(requireContext().getColor(R.color.workshop_rank_background)));
        binding.playerNavigationBar.setItemActiveIndicatorShapeAppearance(ShapeAppearanceModel.builder().setAllCornerSizes(12 * density).build());
        NavigationUI.setupWithNavController(binding.playerNavigationBar, host.getNavController());
    }
    @Override public void onDestroyView() {
        binding.playerNavigationBar.setOnItemSelectedListener(null);
        binding = null;
        super.onDestroyView();
    }
}
