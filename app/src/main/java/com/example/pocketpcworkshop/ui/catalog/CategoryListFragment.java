package com.example.pocketpcworkshop.ui.catalog;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.FragmentCategoriesBinding;
import com.example.pocketpcworkshop.ui.catalog.adapter.CategoryAdapter;

public class CategoryListFragment extends BaseCatalogFragment {
    private FragmentCategoriesBinding binding;
    public CategoryListFragment() { super(R.layout.fragment_categories); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentCategoriesBinding.bind(view);
        bindCatalogStatus(view);
        bindHeader(binding.screenHeader, R.string.catalog);
        binding.catalogRows.setLayoutManager(new LinearLayoutManager(requireContext()));
        model.getCategories().observe(getViewLifecycleOwner(), categories -> binding.catalogRows.setAdapter(
                new CategoryAdapter(categories, category -> navigator().openCategory(category))));
        model.loadCategories();
    }

    @Override public void onDestroyView() {
        binding.catalogRows.setAdapter(null);
        binding = null;
        super.onDestroyView();
    }
}
