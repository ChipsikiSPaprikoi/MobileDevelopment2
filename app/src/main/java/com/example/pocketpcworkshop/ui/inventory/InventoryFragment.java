package com.example.pocketpcworkshop.ui.inventory;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.*;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.FragmentInventoryBinding;
import com.example.pocketpcworkshop.ui.game.BaseGameFragment;
import com.example.pocketpcworkshop.ui.common.adapter.OwnedComponentAdapter;
public final class InventoryFragment extends BaseGameFragment {
    private FragmentInventoryBinding binding;
    public InventoryFragment() { super(R.layout.fragment_inventory); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentInventoryBinding.bind(view);
        OwnedComponentAdapter adapter = new OwnedComponentAdapter(item -> navigator().openComponent(item.getComponent().getId()));
        binding.inventoryList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.inventoryList.setAdapter(adapter);
        binding.inventoryRetry.setOnClickListener(v -> game.reload());
        game.getState().observe(getViewLifecycleOwner(), state -> {
            boolean loaded = state.player != null;
            // Clear the old account synchronously before ListAdapter starts its background diff.
            if (!loaded) adapter.submitList(null);
            else adapter.submitList(state.player.getInventory());
            binding.inventoryProgress.setVisibility(state.loading ? View.VISIBLE : View.GONE);
            binding.inventoryEmpty.setVisibility(loaded && state.player.getInventory().isEmpty() ? View.VISIBLE : View.GONE);
            binding.inventoryError.setVisibility(!loaded && state.error != null ? View.VISIBLE : View.GONE);
            if (!loaded && state.error != null) binding.inventoryError.setText(com.example.pocketpcworkshop.ui.game.GamePresentation.error(state.error));
            binding.inventoryRetry.setVisibility(!loaded && state.error != null ? View.VISIBLE : View.GONE);
        });
    }
    @Override public void onDestroyView() { binding.inventoryList.setAdapter(null); binding = null; super.onDestroyView(); }
}
