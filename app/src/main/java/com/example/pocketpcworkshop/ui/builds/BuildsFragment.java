package com.example.pocketpcworkshop.ui.builds;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.*;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.FragmentBuildsBinding;
import com.example.pocketpcworkshop.ui.game.*;
public final class BuildsFragment extends BaseGameFragment {
    private FragmentBuildsBinding binding;
    public BuildsFragment() { super(R.layout.fragment_builds); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentBuildsBinding.bind(view);
        BuildAdapter adapter = new BuildAdapter(id -> navigator().openBuild(id));
        binding.buildsList.setLayoutManager(new LinearLayoutManager(requireContext())); binding.buildsList.setAdapter(adapter);
        binding.buildsRetry.setOnClickListener(v -> game.reload());
        game.getState().observe(getViewLifecycleOwner(), state -> {
            if (state.player == null) adapter.submitList(null); else adapter.submitList(state.player.getBuilds());
            binding.buildsProgress.setVisibility(state.loading ? View.VISIBLE : View.GONE);
            binding.buildsEmpty.setVisibility(state.player != null && state.player.getBuilds().isEmpty() ? View.VISIBLE : View.GONE);
            binding.buildsError.setVisibility(state.player == null && state.error != null ? View.VISIBLE : View.GONE);
            if (state.error != null) binding.buildsError.setText(GamePresentation.error(state.error));
            binding.buildsRetry.setVisibility(state.player == null && state.error != null ? View.VISIBLE : View.GONE);
        });
    }
    @Override public void onDestroyView() { binding.buildsList.setAdapter(null); binding = null; super.onDestroyView(); }
}
