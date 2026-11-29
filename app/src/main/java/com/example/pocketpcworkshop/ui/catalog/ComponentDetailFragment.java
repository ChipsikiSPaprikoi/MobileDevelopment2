package com.example.pocketpcworkshop.ui.catalog;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.FragmentComponentDetailBinding;
import com.example.pocketpcworkshop.databinding.ItemComponentAttributeBinding;
import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.model.ComponentAttribute;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.ui.navigation.NavigationArguments;
import java.util.List;

public class ComponentDetailFragment extends BaseCatalogFragment {
    private FragmentComponentDetailBinding binding;
    private Component renderedComponent;
    private boolean componentRendered;
    public ComponentDetailFragment() { super(R.layout.fragment_component_detail); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentComponentDetailBinding.bind(view);
        bindHeader(binding.screenHeader, R.string.component);
        model.loadComponent(requireArguments().getString(NavigationArguments.COMPONENT_ID));
        // Build rows before Android restores the NestedScrollView's saved position.
        renderComponent(model.getComponent().getValue());
        model.getComponent().observe(getViewLifecycleOwner(), this::renderComponent);
    }

    private void renderComponent(@Nullable Component component) {
        if (componentRendered && renderedComponent == component) return;
        renderedComponent = component;
        componentRendered = true;
        binding.componentContent.setVisibility(component == null ? View.GONE : View.VISIBLE);
        binding.componentNotFound.setVisibility(component == null ? View.VISIBLE : View.GONE);
        if (component == null) {
            return;
        }
        binding.componentName.setText(component.getName());
        binding.componentRank.setText(component.getRank().getLabel());
        binding.componentDescription.setText(getString(R.string.catalog_summary,
                getString(CatalogResources.categoryName(component.getCategory())), component.getManufacturer()));
        binding.componentPrice.setText(CatalogResources.price(requireContext(), component.getMarketPrice()));
        boolean cpu = component.getCategory() == ComponentCategory.CPU;
        binding.cpuIllustration.setVisibility(cpu ? View.VISIBLE : View.GONE);
        binding.componentIllustration.setVisibility(cpu ? View.GONE : View.VISIBLE);
        binding.componentIllustration.setClipToOutline(true);
        binding.componentIllustration.setImageResource(CatalogResources.categoryImage(component.getCategory()));
        binding.specificationsTitle.setVisibility(component.getSpecifications().isEmpty() ? View.GONE : View.VISIBLE);
        binding.compatibilityTitle.setVisibility(component.getCompatibility().isEmpty() ? View.GONE : View.VISIBLE);
        bindAttributes(binding.specificationsRows, component.getSpecifications());
        bindAttributes(binding.compatibilityRows, component.getCompatibility());
    }

    private void bindAttributes(LinearLayout parent, List<ComponentAttribute> attributes) {
        parent.removeAllViews();
        for (ComponentAttribute attribute : attributes) {
            ItemComponentAttributeBinding row = ItemComponentAttributeBinding.inflate(getLayoutInflater(), parent, false);
            row.attributeName.setText(CatalogResources.attributeName(attribute.getType()));
            row.attributeValue.setText(attribute.getValue());
            parent.addView(row.getRoot());
        }
    }

    @Override public void onDestroyView() {
        renderedComponent = null;
        componentRendered = false;
        binding = null;
        super.onDestroyView();
    }
}
