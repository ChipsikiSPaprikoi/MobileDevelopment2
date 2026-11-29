package com.example.pocketpcworkshop.ui.game;

import android.os.Bundle;
import androidx.annotation.*;
import androidx.lifecycle.ViewModelProvider;
import com.example.pocketpcworkshop.app.PocketPcApplication;
import com.example.pocketpcworkshop.ui.common.BaseScreenFragment;
public abstract class BaseGameFragment extends BaseScreenFragment {
    protected PlayerGameViewModel game;
    protected BaseGameFragment(@LayoutRes int layout) { super(layout); }
    @Override public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        game = new ViewModelProvider(requireActivity(), ((PocketPcApplication) requireActivity().getApplication())
                .getContainer().getPlayerGameViewModelFactory()).get(PlayerGameViewModel.class);
    }
}
