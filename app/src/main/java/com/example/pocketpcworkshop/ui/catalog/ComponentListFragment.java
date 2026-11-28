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

public class ComponentListFragment extends BaseCatalogFragment {
    private static final String ARG_CATEGORY = "category";
    private FragmentComponentsBinding binding;
    public ComponentListFragment() { super(R.layout.fragment_components); }

    public static ComponentListFragment create(ComponentCategory category) {
        ComponentListFragment fragment = new ComponentListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CATEGORY, category.name());
        fragment.setArguments(args);
        return fragment;
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentComponentsBinding.bind(view);
        ComponentCategory category = ComponentCategory.valueOf(requireArguments().getString(ARG_CATEGORY));
        bindHeader(binding.screenHeader, CatalogResources.categoryName(category));
        binding.catalogRows.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.catalogRows.setAdapter(new ComponentAdapter(model.getComponents(category), id -> navigator().openComponent(id)));
    }

    @Override public void onDestroyView() {
        binding.catalogRows.setAdapter(null);
        binding = null;
        super.onDestroyView();
    }
}
