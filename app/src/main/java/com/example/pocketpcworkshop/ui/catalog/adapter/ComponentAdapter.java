package com.example.pocketpcworkshop.ui.catalog.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.pocketpcworkshop.databinding.ItemComponentBinding;
import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.ui.catalog.CatalogResources;
import java.util.List;

public final class ComponentAdapter extends RecyclerView.Adapter<ComponentAdapter.Holder> {
    public interface Listener { void onComponentClicked(String componentId); }
    private final List<Component> items;
    private final Listener listener;

    public ComponentAdapter(List<Component> items, Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemComponentBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
        Component item = items.get(position);
        ItemComponentBinding row = holder.binding;
        Context context = row.getRoot().getContext();
        row.itemTitle.setText(item.getName());
        row.itemSubtitle.setText(CatalogResources.subtitle(context, item));
        row.itemSubtitle.setVisibility(View.VISIBLE);
        row.itemImage.setImageResource(CatalogResources.categoryImage(item.getCategory()));
        row.itemRank.setText(item.getRank().getLabel());
        row.itemRank.setVisibility(View.VISIBLE);
        row.itemChevron.setVisibility(View.GONE);
        row.getRoot().setOnClickListener(v -> listener.onComponentClicked(item.getId()));
    }

    @Override public int getItemCount() { return items.size(); }

    static final class Holder extends RecyclerView.ViewHolder {
        final ItemComponentBinding binding;
        Holder(ItemComponentBinding binding) { super(binding.getRoot()); this.binding = binding; }
    }
}
