package com.example.pocketpcworkshop.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.example.pocketpcworkshop.domain.auth.AuthCallback;
import com.example.pocketpcworkshop.domain.auth.AuthError;
import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.usecase.auth.RegisterUserUseCase;
import com.example.pocketpcworkshop.domain.usecase.auth.SignInUseCase;
import com.example.pocketpcworkshop.ui.navigation.NavigationArguments;

public final class AuthViewModel extends ViewModel {
    private final SavedStateHandle savedState;
    private final LiveData<Boolean> registration;
    private final MutableLiveData<AuthUiState> state = new MutableLiveData<>(new AuthUiState(false, null));
    private final RegisterUserUseCase registerUser;
    private final SignInUseCase signIn;
    private boolean cleared;

    public AuthViewModel(SavedStateHandle savedState, RegisterUserUseCase registerUser, SignInUseCase signIn) {
        this.savedState = savedState;
        this.registerUser = registerUser;
        this.signIn = signIn;
        registration = savedState.getLiveData(NavigationArguments.REGISTER, false);
    }
    public LiveData<Boolean> isRegistration() { return registration; }
    public LiveData<AuthUiState> getState() { return state; }
    public void switchMode() {
        if (state.getValue().isBusy()) return;
        savedState.set(NavigationArguments.REGISTER, !Boolean.TRUE.equals(registration.getValue()));
        state.setValue(new AuthUiState(false, null));
    }
    public void submit(String login, String email, String password, String repeatedPassword) {
        if (state.getValue().isBusy()) return;
        state.setValue(new AuthUiState(true, null));
        AuthCallback callback = new AuthCallback() {
            @Override public void onSuccess(AuthUser user) {
                if (!cleared) state.postValue(new AuthUiState(false, null));
            }
            @Override public void onFailure(AuthError error) {
                if (!cleared) state.postValue(new AuthUiState(false, error));
            }
        };
        if (Boolean.TRUE.equals(registration.getValue())) registerUser.execute(login, email, password, repeatedPassword, callback);
        else signIn.execute(email, password, callback);
    }
    @Override protected void onCleared() { cleared = true; }
}
