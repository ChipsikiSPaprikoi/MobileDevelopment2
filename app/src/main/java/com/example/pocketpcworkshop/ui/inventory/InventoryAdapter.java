package com.example.pocketpcworkshop.ui.inventory;

import android.view.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.ItemComponentBinding;
import com.example.pocketpcworkshop.domain.game.OwnedComponent;
import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.ui.catalog.CatalogResources;
import java.util.function.Consumer;
public final class InventoryAdapter extends ListAdapter<OwnedComponent, InventoryAdapter.Holder> {
    private final Consumer<String> onClick;
    public InventoryAdapter(Consumer<String> onClick) {
        super(new DiffUtil.ItemCallback<OwnedComponent>() {
            @Override public boolean areItemsTheSame(@NonNull OwnedComponent a, @NonNull OwnedComponent b) { return a.getInstanceId().equals(b.getInstanceId()); }
            @Override public boolean areContentsTheSame(@NonNull OwnedComponent a, @NonNull OwnedComponent b) {
                // The packaged catalog is immutable for the lifetime of this adapter.
                return a.getComponent().getId().equals(b.getComponent().getId());
            }
        });
        this.onClick = onClick;
        setStateRestorationPolicy(StateRestorationPolicy.PREVENT_WHEN_EMPTY);
    }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Holder(ItemComponentBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }
    @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
        Component item = getItem(position).getComponent();
        ItemComponentBinding row = holder.binding;
        row.itemTitle.setText(item.getName());
        row.itemSubtitle.setText(row.getRoot().getContext().getString(R.string.catalog_summary, item.getManufacturer(), item.getSummary()));
        row.itemSubtitle.setVisibility(View.VISIBLE);
        row.itemRank.setText(item.getRank().getLabel()); row.itemRank.setVisibility(View.VISIBLE);
        row.itemImage.setImageResource(CatalogResources.categoryImage(item.getCategory()));
        row.itemChevron.setVisibility(View.GONE);
        row.getRoot().setOnClickListener(v -> onClick.accept(item.getId()));
    }
    static final class Holder extends RecyclerView.ViewHolder {
        final ItemComponentBinding binding;
        Holder(ItemComponentBinding binding) { super(binding.getRoot()); this.binding = binding; }
    }
}
