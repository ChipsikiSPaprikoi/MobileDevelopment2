package com.example.pocketpcworkshop.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.FragmentAuthBinding;
import com.example.pocketpcworkshop.ui.common.BaseScreenFragment;

/** Forms only: authentication is outside the current implementation stage. */
public class AuthFragment extends BaseScreenFragment {
    private FragmentAuthBinding binding;
    public AuthFragment() { super(R.layout.fragment_auth); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentAuthBinding.bind(view);
        AuthViewModel model = new ViewModelProvider(this).get(AuthViewModel.class);
        configureForm(Boolean.TRUE.equals(model.isRegistration().getValue()));
        model.isRegistration().observe(getViewLifecycleOwner(), register -> configureForm(Boolean.TRUE.equals(register)));
        binding.switchAuth.setOnClickListener(v -> model.switchMode());
        binding.submitAuth.setOnClickListener(v -> Toast.makeText(requireContext(),
                R.string.auth_preview_notice, Toast.LENGTH_SHORT).show());
    }

    private void configureForm(boolean register) {
        bindHeader(binding.screenHeader, register ? R.string.registration : R.string.login_header);
        binding.authTitle.setText(register ? R.string.create_account : R.string.sign_in_to_account);
        binding.authDescription.setText(register ? R.string.registration_description : R.string.login_description);
        binding.submitAuth.setText(register ? R.string.register : R.string.login);
        binding.switchAuth.setText(register ? R.string.already_registered : R.string.create_account);
        binding.repeatPasswordGroup.setVisibility(register ? View.VISIBLE : View.GONE);
        binding.passwordInput.setImeOptions(register ? EditorInfo.IME_ACTION_NEXT : EditorInfo.IME_ACTION_DONE);
    }

    @Override public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
