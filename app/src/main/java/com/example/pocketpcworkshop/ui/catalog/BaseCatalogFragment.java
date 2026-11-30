package com.example.pocketpcworkshop.ui.catalog;

import android.os.Bundle;
import android.view.View;
import androidx.core.content.ContextCompat;
import com.example.pocketpcworkshop.R;
import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import com.example.pocketpcworkshop.app.AppContainer;
import com.example.pocketpcworkshop.app.PocketPcApplication;
import com.example.pocketpcworkshop.ui.common.BaseScreenFragment;

public abstract class BaseCatalogFragment extends BaseScreenFragment {
    protected CatalogViewModel model;
    protected BaseCatalogFragment(@LayoutRes int layout) { super(layout); }

    @Override public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PocketPcApplication application = (PocketPcApplication) requireActivity().getApplication();
        AppContainer container = application.getContainer();
        model = new ViewModelProvider(this, new CatalogViewModelFactory(
                container.getCatalogCategoriesUseCase(), container.getCategoryComponentsUseCase(),
                container.getComponentUseCase(), container.getLoadCatalogUseCase(),
                ContextCompat.getMainExecutor(requireContext()))).get(CatalogViewModel.class);
    }
    protected void bindCatalogStatus(View root) {
        View progress = root.findViewById(R.id.catalog_progress);
        View error = root.findViewById(R.id.catalog_error);
        View retry = root.findViewById(R.id.catalog_retry);
        retry.setOnClickListener(v -> model.retry());
        model.getLoading().observe(getViewLifecycleOwner(), loading -> progress.setVisibility(
                Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));
        model.getError().observe(getViewLifecycleOwner(), failed -> {
            int visibility = Boolean.TRUE.equals(failed) ? View.VISIBLE : View.GONE;
            error.setVisibility(visibility); retry.setVisibility(visibility);
        });
    }
}
