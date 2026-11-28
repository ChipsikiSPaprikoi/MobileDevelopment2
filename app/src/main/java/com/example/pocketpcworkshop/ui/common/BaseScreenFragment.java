package com.example.pocketpcworkshop.ui.common;

import androidx.annotation.LayoutRes;
import androidx.fragment.app.Fragment;
import com.example.pocketpcworkshop.databinding.ViewScreenHeaderBinding;
import com.example.pocketpcworkshop.ui.navigation.NavigationHost;
import com.example.pocketpcworkshop.ui.navigation.Navigator;

public abstract class BaseScreenFragment extends Fragment {
    protected BaseScreenFragment(@LayoutRes int layout) { super(layout); }

    protected final Navigator navigator() {
        return ((NavigationHost) requireActivity()).getNavigator();
    }

    protected final void bindHeader(ViewScreenHeaderBinding header, int title) {
        header.screenTitle.setText(title);
        header.navigateBack.setOnClickListener(v -> navigator().goBack());
    }
}
