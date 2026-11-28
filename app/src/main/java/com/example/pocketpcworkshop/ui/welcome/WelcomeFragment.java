package com.example.pocketpcworkshop.ui.welcome;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.FragmentWelcomeBinding;
import com.example.pocketpcworkshop.ui.common.BaseScreenFragment;

public class WelcomeFragment extends BaseScreenFragment {
    private FragmentWelcomeBinding binding;
    public WelcomeFragment() { super(R.layout.fragment_welcome); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentWelcomeBinding.bind(view);
        binding.openCatalog.setOnClickListener(v -> navigator().openCatalog());
        binding.openLogin.setOnClickListener(v -> navigator().openAuth(false));
        binding.openRegistration.setOnClickListener(v -> navigator().openAuth(true));
    }

    @Override public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
