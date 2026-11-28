package com.example.pocketpcworkshop.ui.catalog.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.pocketpcworkshop.databinding.ItemCatalogBinding;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.ui.catalog.CatalogResources;
import java.util.List;

public final class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.Holder> {
    public interface Listener { void onCategoryClicked(ComponentCategory category); }
    private final List<ComponentCategory> items;
    private final Listener listener;

    public CategoryAdapter(List<ComponentCategory> items, Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemCatalogBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
        ComponentCategory item = items.get(position);
        holder.binding.itemTitle.setText(CatalogResources.categoryName(item));
        holder.binding.itemImage.setImageResource(CatalogResources.categoryImage(item));
        holder.binding.getRoot().setOnClickListener(v -> listener.onCategoryClicked(item));
    }

    @Override public int getItemCount() { return items.size(); }

    static final class Holder extends RecyclerView.ViewHolder {
        final ItemCatalogBinding binding;
        Holder(ItemCatalogBinding binding) { super(binding.getRoot()); this.binding = binding; }
    }
}
