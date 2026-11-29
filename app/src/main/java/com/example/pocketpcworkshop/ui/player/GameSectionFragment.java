package com.example.pocketpcworkshop.ui.player;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.FragmentGameSectionBinding;

/** Only the section heading is present at this stage. */
public class GameSectionFragment extends Fragment {
    private FragmentGameSectionBinding binding;
    public GameSectionFragment() { super(R.layout.fragment_game_section); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentGameSectionBinding.bind(view);
        binding.sectionTitle.setText(requireArguments().getInt("section_title"));
    }
    @Override public void onDestroyView() { binding = null; super.onDestroyView(); }
}
