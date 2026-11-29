package com.example.pocketpcworkshop.ui.assembly;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.*;
import com.example.pocketpcworkshop.domain.assembly.CompatibilityIssue;
import com.example.pocketpcworkshop.domain.game.OwnedComponent;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.ui.catalog.CatalogResources;
import com.example.pocketpcworkshop.ui.game.*;
import java.util.*;

public final class AssemblyFragment extends BaseGameFragment {
    private FragmentAssemblyBinding binding;
    private String orderId() { return getArguments()==null?null:getArguments().getString("order_id"); }
    private final Map<ComponentCategory, ItemAssemblySlotBinding> slots = new EnumMap<>(ComponentCategory.class);
    public AssemblyFragment() { super(R.layout.fragment_assembly); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentAssemblyBinding.bind(view);
        if(orderId()!=null) {
            binding.sectionTitle.setVisibility(View.GONE);binding.orderAssemblyHeader.getRoot().setVisibility(View.VISIBLE);
            binding.orderAssemblyHeader.screenTitle.setText(R.string.order_saved_assembly);
            binding.orderAssemblyHeader.navigateBack.setOnClickListener(v->navigator().goBack());
        }
        for (ComponentCategory category : ComponentCategory.values()) {
            ItemAssemblySlotBinding row = ItemAssemblySlotBinding.inflate(getLayoutInflater(), binding.assemblySlots, false);
            row.getRoot().setId(AssemblyPresentation.slotId(category));
            row.slotLabel.setText(AssemblyPresentation.slotName(category));
            row.slotImage.setImageResource(CatalogResources.categoryImage(category));
            row.slotImage.setBackgroundResource(R.drawable.background_component_image);
            row.slotImage.setClipToOutline(true);
            row.getRoot().setOnClickListener(v -> navigator().openComponentPicker(category));
            binding.assemblySlots.addView(row.getRoot()); slots.put(category, row);
        }
        binding.finishAssembly.setOnClickListener(v -> {
            PlayerGameState state = game.getState().getValue();
            if (state == null || state.saving) return;
            if (state.buildCheck.isCompatible()) game.finishBuild(orderId());
            else if (!state.buildCheck.getIssues().isEmpty()) navigator().openComponentPicker(state.buildCheck.getIssues().get(0).getReplacement());
        });
        binding.assemblyRetry.setOnClickListener(v -> game.reload());
        render(game.getState().getValue());
        game.getState().observe(getViewLifecycleOwner(), this::render);
    }
    private void render(PlayerGameState state) {
        if (state == null) return;
        if(orderId()!=null && state.player!=null) {
            com.example.pocketpcworkshop.domain.orders.CustomerOrder order=state.player.findOrder(orderId());
            binding.orderAssemblyContext.setVisibility(View.VISIBLE);
            binding.orderAssemblyContext.setText(order==null?getString(R.string.order_missing):getString(R.string.order_assembly_context,order.getNumber(),order.getRequirements().getMinimumRank().getLabel()));
        }
        Set<ComponentCategory> invalid = EnumSet.noneOf(ComponentCategory.class);
        for (CompatibilityIssue issue : state.buildCheck.getIssues()) invalid.add(issue.getReplacement());
        slots.forEach((category, row) -> {
            OwnedComponent item = state.selected.get(category);
            row.slotName.setText(item == null ? getString(R.string.assembly_choose_inventory) : item.getComponent().getName());
            row.slotChevron.setText(item == null ? "+" : getString(R.string.chevron));
            row.getRoot().setEnabled(state.player != null && !state.loading && !state.saving);
            row.getRoot().setBackgroundResource(invalid.contains(category) ? R.drawable.background_assembly_error : R.drawable.background_catalog_row);
            row.slotLabel.setTextColor(color(invalid.contains(category) ? R.color.workshop_error : R.color.workshop_secondary));
            row.getRoot().setContentDescription(getString(R.string.assembly_slot_description, getString(AssemblyPresentation.slotName(category)), row.slotName.getText()));
        });
        binding.assemblyCount.setText(getString(R.string.assembly_count, state.buildCheck.getSelectedCount()));
        binding.assemblyProgress.setVisibility(state.loading ? View.VISIBLE : View.GONE);
        binding.assemblyHint.setVisibility(state.buildCheck.isComplete() ? View.GONE : View.VISIBLE);
        binding.assemblyStatus.setVisibility(state.buildCheck.isComplete() ? View.VISIBLE : View.GONE);
        boolean valid = state.buildCheck.isCompatible(), complete = state.buildCheck.isComplete();
        if (complete) {
            binding.assemblyStatus.setBackgroundResource(valid ? R.drawable.background_offer_card : R.drawable.background_assembly_error);
            binding.assemblyStatusTitle.setTextColor(color(valid ? R.color.workshop_accent : R.color.workshop_error));
            binding.assemblyStatusTitle.setText(valid ? R.string.assembly_compatible : AssemblyPresentation.issueTitle(state.buildCheck.getIssues().get(0)));
            if (valid) binding.assemblyStatusDescription.setText(getString(R.string.assembly_final_rank, state.buildCheck.getRank().getLabel()));
            else {
                binding.assemblyStatusDescription.setText(AssemblyPresentation.issue(requireContext(), state.buildCheck.getIssues().get(0)));
            }
        }
        binding.finishAssembly.setEnabled(complete && !state.saving && !state.loading && !state.buying && !state.orders.selling);
        binding.finishAssembly.setText(state.saving ? R.string.assembly_saving : valid ? R.string.assembly_save : complete
                ? AssemblyPresentation.replacement(state.buildCheck.getIssues().get(0).getReplacement()) : R.string.assembly_finish);
        binding.finishAssembly.setBackgroundTintList(ColorStateList.valueOf(color(valid ? R.color.workshop_accent : complete ? R.color.workshop_error_surface : R.color.workshop_surface)));
        binding.finishAssembly.setTextColor(color(valid ? R.color.workshop_on_accent : complete ? R.color.workshop_error : R.color.workshop_hint));
        com.example.pocketpcworkshop.domain.game.GameError error = state.assemblyError != null ? state.assemblyError : state.player == null ? state.error : null;
        binding.assemblyError.setVisibility(error == null ? View.GONE : View.VISIBLE);
        if (error != null) binding.assemblyError.setText(GamePresentation.error(error));
        binding.assemblyRetry.setVisibility(state.player == null && error != null ? View.VISIBLE : View.GONE);
        if (state.savedBuildId != null && java.util.Objects.equals(orderId(),state.savedForOrderId) && isResumed()) {
            String saved = state.savedBuildId;
            game.consumeSavedBuild(saved);
            if(orderId()==null)navigator().openBuild(saved);else navigator().returnToOrder(orderId());
        }
    }
    @Override public void onResume() { super.onResume(); if (binding != null) render(game.getState().getValue()); }
    private int color(int resource) { return ContextCompat.getColor(requireContext(), resource); }
    @Override public void onDestroyView() { slots.clear(); binding = null; super.onDestroyView(); }
}
