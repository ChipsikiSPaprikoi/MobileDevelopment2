package com.example.pocketpcworkshop.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.app.AppContainer;
import com.example.pocketpcworkshop.app.PocketPcApplication;
import com.example.pocketpcworkshop.databinding.FragmentAuthBinding;
import com.example.pocketpcworkshop.ui.common.BaseScreenFragment;

public class AuthFragment extends BaseScreenFragment {
    private FragmentAuthBinding binding;
    private AuthViewModel model;
    public AuthFragment() { super(R.layout.fragment_auth); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentAuthBinding.bind(view);
        AppContainer container = ((PocketPcApplication) requireActivity().getApplication()).getContainer();
        model = new ViewModelProvider(this, new AuthViewModelFactory(container.getRegisterUserUseCase(),
                container.getSignInUseCase())).get(AuthViewModel.class);
        configureForm(Boolean.TRUE.equals(model.isRegistration().getValue()));
        renderState(model.getState().getValue());
        model.isRegistration().observe(getViewLifecycleOwner(), register -> configureForm(Boolean.TRUE.equals(register)));
        model.getState().observe(getViewLifecycleOwner(), this::renderState);
        binding.switchAuth.setOnClickListener(v -> model.switchMode());
        binding.submitAuth.setOnClickListener(v -> submit());
        binding.passwordInput.setOnEditorActionListener((v, action, event) -> {
            if (action == EditorInfo.IME_ACTION_DONE) { submit(); return true; }
            return false;
        });
        binding.repeatPasswordInput.setOnEditorActionListener((v, action, event) -> {
            if (action == EditorInfo.IME_ACTION_DONE) { submit(); return true; }
            return false;
        });
    }
    private void submit() {
        InputMethodManager keyboard = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (keyboard != null) keyboard.hideSoftInputFromWindow(binding.getRoot().getWindowToken(), 0);
        model.submit(binding.usernameInput.getText().toString(), binding.emailInput.getText().toString(),
                binding.passwordInput.getText().toString(), binding.repeatPasswordInput.getText().toString());
    }
    private void configureForm(boolean register) {
        bindHeader(binding.screenHeader, register ? R.string.registration : R.string.login_header);
        binding.authTitle.setText(register ? R.string.create_account : R.string.sign_in_to_account);
        binding.authDescription.setText(register ? R.string.registration_description : R.string.login_description);
        binding.submitAuth.setText(register ? R.string.register : R.string.login);
        binding.switchAuth.setText(register ? R.string.already_registered : R.string.create_account);
        binding.usernameGroup.setVisibility(register ? View.VISIBLE : View.GONE);
        android.view.ViewGroup.MarginLayoutParams emailLabel = (android.view.ViewGroup.MarginLayoutParams) binding.emailLabel.getLayoutParams();
        emailLabel.topMargin = Math.round((register ? 16 : 42) * getResources().getDisplayMetrics().density);
        binding.emailLabel.setLayoutParams(emailLabel);
        binding.repeatPasswordGroup.setVisibility(register ? View.VISIBLE : View.GONE);
        binding.passwordInput.setImeOptions(register ? EditorInfo.IME_ACTION_NEXT : EditorInfo.IME_ACTION_DONE);
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            binding.passwordInput.setAutofillHints(register ? "newPassword" : "password");
        }
    }
    private void renderState(AuthUiState state) {
        binding.authError.setVisibility(state.getError() == null ? View.GONE : View.VISIBLE);
        if (state.getError() != null) binding.authError.setText(AuthErrorMessages.message(state.getError()));
        binding.authProgress.setVisibility(state.isBusy() ? View.VISIBLE : View.GONE);
        binding.submitAuth.setEnabled(!state.isBusy());
        binding.switchAuth.setEnabled(!state.isBusy());
        binding.usernameInput.setEnabled(!state.isBusy());
        binding.emailInput.setEnabled(!state.isBusy());
        binding.passwordInput.setEnabled(!state.isBusy());
        binding.repeatPasswordInput.setEnabled(!state.isBusy());
    }
    @Override public void onDestroyView() {
        binding = null;
        model = null;
        super.onDestroyView();
    }
}
