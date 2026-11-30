package com.example.pocketpcworkshop.ui.catalog;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.FragmentComponentsBinding;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.ui.catalog.adapter.ComponentAdapter;
import com.example.pocketpcworkshop.ui.navigation.NavigationArguments;

public class ComponentListFragment extends BaseCatalogFragment {
    private FragmentComponentsBinding binding;
    public ComponentListFragment() { super(R.layout.fragment_components); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentComponentsBinding.bind(view);
        bindCatalogStatus(view);
        ComponentCategory category = ComponentCategory.valueOf(requireArguments().getString(NavigationArguments.CATEGORY));
        bindHeader(binding.screenHeader, CatalogResources.categoryName(category));
        binding.catalogRows.setLayoutManager(new LinearLayoutManager(requireContext()));
        model.getComponents().observe(getViewLifecycleOwner(), components -> binding.catalogRows.setAdapter(
                new ComponentAdapter(components, id -> navigator().openComponent(id))));
        model.loadComponents(category);
    }

    @Override public void onDestroyView() {
        binding.catalogRows.setAdapter(null);
        binding = null;
        super.onDestroyView();
    }
}
