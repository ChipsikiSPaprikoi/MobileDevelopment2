package com.example.pocketpcworkshop.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.example.pocketpcworkshop.ui.navigation.NavigationArguments;

/** Stores only the existing login/registration display mode, not authentication logic. */
public final class AuthViewModel extends ViewModel {
    private final SavedStateHandle state;
    private final LiveData<Boolean> registration;

    public AuthViewModel(SavedStateHandle state) {
        this.state = state;
        registration = state.getLiveData(NavigationArguments.REGISTER, false);
    }

    public LiveData<Boolean> isRegistration() { return registration; }

    public void switchMode() {
        state.set(NavigationArguments.REGISTER, !Boolean.TRUE.equals(registration.getValue()));
    }
}
