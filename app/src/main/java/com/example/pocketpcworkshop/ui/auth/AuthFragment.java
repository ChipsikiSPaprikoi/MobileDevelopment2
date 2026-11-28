package com.example.pocketpcworkshop.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.FragmentAuthBinding;
import com.example.pocketpcworkshop.ui.common.BaseScreenFragment;

/** Forms only: authentication is outside the current implementation stage. */
public class AuthFragment extends BaseScreenFragment {
    private static final String ARG_REGISTER = "register";
    private FragmentAuthBinding binding;
    public AuthFragment() { super(R.layout.fragment_auth); }

    public static AuthFragment create(boolean register) {
        AuthFragment fragment = new AuthFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_REGISTER, register);
        fragment.setArguments(args);
        return fragment;
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentAuthBinding.bind(view);
        configureForm();
        binding.switchAuth.setOnClickListener(v -> {
            requireArguments().putBoolean(ARG_REGISTER, !requireArguments().getBoolean(ARG_REGISTER));
            configureForm();
        });
        binding.submitAuth.setOnClickListener(v -> Toast.makeText(requireContext(),
                R.string.auth_preview_notice, Toast.LENGTH_SHORT).show());
    }

    private void configureForm() {
        boolean register = requireArguments().getBoolean(ARG_REGISTER);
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
