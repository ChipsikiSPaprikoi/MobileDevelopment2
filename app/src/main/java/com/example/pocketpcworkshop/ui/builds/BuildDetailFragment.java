package com.example.pocketpcworkshop.ui.builds;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.*;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.*;
import com.example.pocketpcworkshop.domain.assembly.PcBuild;
import com.example.pocketpcworkshop.domain.game.OwnedComponent;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.ui.assembly.AssemblyPresentation;
import com.example.pocketpcworkshop.ui.game.*;
public final class BuildDetailFragment extends BaseGameFragment {
    private FragmentBuildDetailBinding binding;
    private PcBuild rendered;
    public BuildDetailFragment() { super(R.layout.fragment_build_detail); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentBuildDetailBinding.bind(view);
        binding.screenHeader.navigateBack.setOnClickListener(v -> navigator().goBack());
        render(game.getState().getValue());
        game.getState().observe(getViewLifecycleOwner(), this::render);
        binding.buildDetailRetry.setOnClickListener(v -> game.reload());
    }
    private void render(PlayerGameState state) {
        if (state == null) return;
        PcBuild build = null;
        if (state.player != null) for (PcBuild candidate : state.player.getBuilds()) {
            if (candidate.getId().equals(requireArguments().getString("build_id"))) { build = candidate; break; }
        }
        binding.buildDetailProgress.setVisibility(state.loading ? View.VISIBLE : View.GONE);
        binding.buildDetailMissing.setVisibility(state.player != null && build == null ? View.VISIBLE : View.GONE);
        binding.buildDetailContent.setVisibility(build == null ? View.GONE : View.VISIBLE);
        binding.buildDetailError.setVisibility(state.player == null && state.error != null ? View.VISIBLE : View.GONE);
        if (state.error != null) binding.buildDetailError.setText(GamePresentation.error(state.error));
        binding.buildDetailRetry.setVisibility(state.player == null && state.error != null ? View.VISIBLE : View.GONE);
        binding.screenHeader.screenTitle.setText(build == null ? getString(R.string.build_detail_title) : AssemblyPresentation.buildName(requireContext(), build));
        if (rendered == build) return;
        rendered = build; binding.buildDetailRows.removeAllViews();
        if (build == null) return;
        binding.buildDetailRank.setText(build.getRank().getLabel());
        binding.buildDetailValue.setText(getString(R.string.price_coins,GamePresentation.coins(build.getMarketValue())));
        binding.buildDetailValue.setContentDescription(getString(R.string.build_market_value,GamePresentation.coins(build.getMarketValue())));
        for (ComponentCategory slot : ComponentCategory.values()) {
            OwnedComponent item = build.getParts().get(slot);
            ItemComponentAttributeBinding row = ItemComponentAttributeBinding.inflate(getLayoutInflater(),binding.buildDetailRows,false);
            row.attributeName.setText(AssemblyPresentation.detailLabel(slot));
            ((android.widget.LinearLayout.LayoutParams) row.attributeName.getLayoutParams()).weight = 0.28f;
            ((android.widget.LinearLayout.LayoutParams) row.attributeValue.getLayoutParams()).weight = 0.72f;
            row.attributeValue.setText(item.getComponent().getName());
            row.getRoot().setOnClickListener(v -> navigator().openComponent(item.getComponent().getId()));
            row.getRoot().setContentDescription(getString(R.string.assembly_slot_description,getString(AssemblyPresentation.slotName(slot)),item.getComponent().getName()));
            row.getRoot().setBackgroundResource(R.drawable.background_build_detail_row);
            row.getRoot().setFocusable(true);
            binding.buildDetailRows.addView(row.getRoot());
        }
    }
    @Override public void onDestroyView() { rendered = null; binding = null; super.onDestroyView(); }
}
