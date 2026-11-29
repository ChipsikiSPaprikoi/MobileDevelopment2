package com.example.pocketpcworkshop.ui.catalog;

import android.os.Bundle;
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
                container.getComponentUseCase())).get(CatalogViewModel.class);
    }
}
