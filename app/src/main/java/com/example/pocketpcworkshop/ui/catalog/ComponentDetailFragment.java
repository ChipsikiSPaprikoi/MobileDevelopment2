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
import java.util.List;

public class ComponentDetailFragment extends BaseCatalogFragment {
    private static final String ARG_COMPONENT_ID = "component_id";
    private FragmentComponentDetailBinding binding;
    public ComponentDetailFragment() { super(R.layout.fragment_component_detail); }

    public static ComponentDetailFragment create(String componentId) {
        ComponentDetailFragment fragment = new ComponentDetailFragment();
        Bundle args = new Bundle();
        args.putString(ARG_COMPONENT_ID, componentId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentComponentDetailBinding.bind(view);
        bindHeader(binding.screenHeader, R.string.component);
        Component component = model.findComponent(requireArguments().getString(ARG_COMPONENT_ID));
        if (component == null) {
            binding.componentContent.setVisibility(View.GONE);
            binding.componentNotFound.setVisibility(View.VISIBLE);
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
        for (ComponentAttribute attribute : attributes) {
            ItemComponentAttributeBinding row = ItemComponentAttributeBinding.inflate(getLayoutInflater(), parent, false);
            row.attributeName.setText(CatalogResources.attributeName(attribute.getType()));
            row.attributeValue.setText(attribute.getValue());
            parent.addView(row.getRoot());
        }
    }

    @Override public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
