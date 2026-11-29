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
        game.getState().observe(getViewLifecycleOwner(), state -> binding.profileCoins.setText(
                state.player == null ? getString(R.string.value_unknown) : getString(R.string.price_coins, GamePresentation.coins(state.player.getBalance()))));
        binding.profileCatalog.setOnClickListener(v -> navigator().openCatalog());
        binding.signOut.setOnClickListener(v -> session.signOut());
    }
    @Override public void onDestroyView() { binding = null; super.onDestroyView(); }
}
