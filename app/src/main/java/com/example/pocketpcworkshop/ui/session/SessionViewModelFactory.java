package com.example.pocketpcworkshop.ui.session;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.example.pocketpcworkshop.domain.usecase.auth.GetCurrentUserUseCase;
import com.example.pocketpcworkshop.domain.usecase.auth.ObserveSessionUseCase;
import com.example.pocketpcworkshop.domain.usecase.auth.SignOutUseCase;

public final class SessionViewModelFactory implements ViewModelProvider.Factory {
    private final GetCurrentUserUseCase currentUser;
    private final ObserveSessionUseCase observe;
    private final SignOutUseCase signOut;
    public SessionViewModelFactory(GetCurrentUserUseCase currentUser, ObserveSessionUseCase observe, SignOutUseCase signOut) {
        this.currentUser = currentUser; this.observe = observe; this.signOut = signOut;
    }
    @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass == SessionViewModel.class) return modelClass.cast(new SessionViewModel(currentUser, observe, signOut));
        throw new IllegalArgumentException("Unsupported ViewModel: " + modelClass.getName());
    }
}
