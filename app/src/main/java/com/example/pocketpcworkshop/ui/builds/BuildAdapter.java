package com.example.pocketpcworkshop.ui.builds;

import android.view.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.ItemComponentBinding;
import com.example.pocketpcworkshop.domain.assembly.PcBuild;
import com.example.pocketpcworkshop.domain.hardware.Metric;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.ui.assembly.AssemblyPresentation;
import java.util.function.Consumer;
public final class BuildAdapter extends ListAdapter<PcBuild, BuildAdapter.Holder> {
    private final Consumer<String> onClick;
    public BuildAdapter(Consumer<String> onClick) {
        super(new DiffUtil.ItemCallback<PcBuild>() {
            @Override public boolean areItemsTheSame(@NonNull PcBuild a, @NonNull PcBuild b) { return a.getOwnerId().equals(b.getOwnerId()) && a.getId().equals(b.getId()); }
            @Override public boolean areContentsTheSame(@NonNull PcBuild a, @NonNull PcBuild b) { return areItemsTheSame(a,b); }
        });
        this.onClick = onClick;
        setStateRestorationPolicy(StateRestorationPolicy.PREVENT_WHEN_EMPTY);
    }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Holder(ItemComponentBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
    }
    @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
        PcBuild build = getItem(position); ItemComponentBinding row = holder.binding;
        row.itemImage.setImageResource(R.drawable.component_case);
        row.itemTitle.setText(AssemblyPresentation.buildName(row.getRoot().getContext(),build));
        String cpu = build.getParts().get(ComponentCategory.CPU).getComponent().getName();
        long ram = (long) build.getParts().get(ComponentCategory.RAM).getComponent().getHardware().number(Metric.RAM_GB);
        row.itemSubtitle.setText(row.getRoot().getContext().getString(R.string.build_subtitle,cpu,ram));
        row.itemSubtitle.setVisibility(View.VISIBLE); row.itemRank.setVisibility(View.VISIBLE);
        row.itemRank.setText(build.getRank().getLabel()); row.itemChevron.setVisibility(View.GONE);
        row.getRoot().setOnClickListener(v -> onClick.accept(build.getId()));
    }
    static final class Holder extends RecyclerView.ViewHolder {
        final ItemComponentBinding binding;
        Holder(ItemComponentBinding binding) { super(binding.getRoot()); this.binding = binding; }
    }
}
