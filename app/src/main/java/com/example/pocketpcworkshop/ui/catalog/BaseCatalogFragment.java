package com.example.pocketpcworkshop.ui.catalog;

import android.os.Bundle;
import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import com.example.pocketpcworkshop.app.PocketPcApplication;
import com.example.pocketpcworkshop.ui.common.BaseScreenFragment;

public abstract class BaseCatalogFragment extends BaseScreenFragment {
    protected CatalogViewModel model;
    protected BaseCatalogFragment(@LayoutRes int layout) { super(layout); }

    @Override public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PocketPcApplication application = (PocketPcApplication) requireActivity().getApplication();
        model = new ViewModelProvider(requireActivity(), new CatalogViewModelFactory(
                application.getContainer().getCatalogRepository())).get(CatalogViewModel.class);
    }
}
