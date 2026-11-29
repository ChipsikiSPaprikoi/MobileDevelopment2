package com.example.pocketpcworkshop.ui.profile;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.app.PocketPcApplication;
import com.example.pocketpcworkshop.databinding.FragmentProfileBinding;
import com.example.pocketpcworkshop.ui.common.BaseScreenFragment;
import com.example.pocketpcworkshop.ui.session.SessionViewModel;
import com.example.pocketpcworkshop.ui.game.*;

public class ProfileFragment extends BaseScreenFragment {
    private FragmentProfileBinding binding;
    public ProfileFragment() { super(R.layout.fragment_profile); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.bind(view);
        bindHeader(binding.screenHeader, R.string.progress_and_account);
        SessionViewModel session = new ViewModelProvider(requireActivity(),
                ((PocketPcApplication) requireActivity().getApplication()).getContainer().getSessionViewModelFactory())
                .get(SessionViewModel.class);
        PlayerGameViewModel game = new ViewModelProvider(requireActivity(),
                ((PocketPcApplication) requireActivity().getApplication()).getContainer().getPlayerGameViewModelFactory())
                .get(PlayerGameViewModel.class);
        game.getState().observe(getViewLifecycleOwner(), state -> {
            binding.profileCoins.setText(state.player==null?getString(R.string.value_unknown):getString(R.string.price_coins,GamePresentation.coins(state.player.getBalance())));
            binding.profileUnlocks.removeAllViews();binding.profileUnlocks.setVisibility(View.GONE);
            if(state.player==null) {
                binding.profileRank.setText(getString(R.string.profile_current_rank,getString(R.string.value_unknown)));
                binding.profileLevel.setText(R.string.value_unknown);binding.profileExperience.setText(R.string.value_unknown);binding.profileProgress.setProgress(0);return;
            }
            com.example.pocketpcworkshop.domain.progression.PlayerProgress progress=state.player.getProgress();
            binding.profileRank.setText(getString(R.string.profile_current_rank,progress.getUnlockedRank().getLabel()));
            binding.profileLevel.setText(String.format(java.util.Locale.getDefault(),"%02d",progress.getLevel()));
            binding.profileExperience.setText(getString(R.string.profile_experience_value,GamePresentation.coins(progress.getExperienceInLevel()),GamePresentation.coins(progress.getExperienceToNextLevel())));
            binding.profileProgress.setMax(10000);binding.profileProgress.setProgress((int)(10000d*progress.getExperienceInLevel()/progress.getExperienceToNextLevel()));
            binding.profileProgress.setContentDescription(binding.profileExperience.getText());
            com.example.pocketpcworkshop.domain.model.Rank unlock=progress.getNextLevelUnlock();
            if(unlock!=null) {
                binding.profileUnlocks.setVisibility(View.VISIBLE);
                com.example.pocketpcworkshop.ui.orders.OrderPresentation.row(binding.profileUnlocks,getString(R.string.profile_unlock_components),getString(R.string.profile_unlock_rank,unlock.getLabel()));
                com.example.pocketpcworkshop.ui.orders.OrderPresentation.row(binding.profileUnlocks,getString(R.string.profile_unlock_orders),getString(R.string.profile_unlock_harder,unlock.getLabel()));
                com.example.pocketpcworkshop.ui.orders.OrderPresentation.row(binding.profileUnlocks,getString(R.string.profile_unlock_builds),getString(R.string.profile_unlock_build_variants));
            }
        });
        binding.profileCatalog.setOnClickListener(v -> navigator().openCatalog());
        binding.signOut.setOnClickListener(v -> session.signOut());
    }
    @Override public void onDestroyView() { binding = null; super.onDestroyView(); }
}
