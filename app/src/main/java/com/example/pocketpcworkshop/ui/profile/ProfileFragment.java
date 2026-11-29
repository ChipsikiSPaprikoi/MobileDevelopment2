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

public class ProfileFragment extends BaseScreenFragment {
    private FragmentProfileBinding binding;
    public ProfileFragment() { super(R.layout.fragment_profile); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.bind(view);
        bindHeader(binding.screenHeader, R.string.progress_and_account);
        SessionViewModel session = new ViewModelProvider(requireActivity(),
                ((PocketPcApplication) requireActivity().getApplication()).getContainer().getSessionViewModelFactory())
                .get(SessionViewModel.class);
        binding.profileCatalog.setOnClickListener(v -> navigator().openCatalog());
        binding.signOut.setOnClickListener(v -> session.signOut());
    }
    @Override public void onDestroyView() { binding = null; super.onDestroyView(); }
}
