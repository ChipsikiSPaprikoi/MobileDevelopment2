package com.example.pocketpcworkshop.ui.auth;

import androidx.annotation.NonNull;
import androidx.lifecycle.SavedStateHandleSupport;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.viewmodel.CreationExtras;
import com.example.pocketpcworkshop.domain.usecase.auth.RegisterUserUseCase;
import com.example.pocketpcworkshop.domain.usecase.auth.SignInUseCase;

public final class AuthViewModelFactory implements ViewModelProvider.Factory {
    private final RegisterUserUseCase registerUser;
    private final SignInUseCase signIn;
    public AuthViewModelFactory(RegisterUserUseCase registerUser, SignInUseCase signIn) {
        this.registerUser = registerUser; this.signIn = signIn;
    }
    @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> modelClass, @NonNull CreationExtras extras) {
        if (modelClass == AuthViewModel.class) return modelClass.cast(new AuthViewModel(
                SavedStateHandleSupport.createSavedStateHandle(extras), registerUser, signIn));
        throw new IllegalArgumentException("Unsupported ViewModel: " + modelClass.getName());
    }
}
