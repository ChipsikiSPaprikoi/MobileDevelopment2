package com.example.pocketpcworkshop.ui.assembly;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.*;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.FragmentComponentPickerBinding;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.ui.game.*;
import com.example.pocketpcworkshop.ui.common.adapter.OwnedComponentAdapter;
import com.example.pocketpcworkshop.ui.navigation.NavigationArguments;
public final class ComponentPickerFragment extends BaseGameFragment {
    private FragmentComponentPickerBinding binding;
    public ComponentPickerFragment() { super(R.layout.fragment_component_picker); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentComponentPickerBinding.bind(view);
        ComponentCategory slot = ComponentCategory.valueOf(requireArguments().getString(NavigationArguments.CATEGORY));
        bindHeader(binding.screenHeader, AssemblyPresentation.pickerTitle(slot));
        OwnedComponentAdapter adapter = new OwnedComponentAdapter(item -> {
            if (game.select(slot, item.getInstanceId())) navigator().goBack();
        });
        binding.pickerList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.pickerList.setAdapter(adapter);
        game.getState().observe(getViewLifecycleOwner(), state -> {
            if (state.player == null) adapter.submitList(null); else adapter.submitList(game.choices(slot));
            binding.pickerProgress.setVisibility(state.loading ? View.VISIBLE : View.GONE);
            binding.pickerEmpty.setVisibility(state.player != null && game.choices(slot).isEmpty() ? View.VISIBLE : View.GONE);
            binding.pickerError.setVisibility(state.assemblyError != null ? View.VISIBLE : View.GONE);
            if (state.assemblyError != null) binding.pickerError.setText(GamePresentation.error(state.assemblyError));
        });
    }
    @Override public void onDestroyView() { binding.pickerList.setAdapter(null); binding = null; super.onDestroyView(); }
}
