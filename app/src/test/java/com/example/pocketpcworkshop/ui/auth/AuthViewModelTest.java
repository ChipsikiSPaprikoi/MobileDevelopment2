package com.example.pocketpcworkshop.ui.auth;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;
import com.example.pocketpcworkshop.ui.navigation.NavigationArguments;
import com.example.pocketpcworkshop.domain.auth.AuthError;
import com.example.pocketpcworkshop.domain.usecase.auth.RegisterUserUseCase;
import com.example.pocketpcworkshop.domain.usecase.auth.SignInUseCase;
import com.example.pocketpcworkshop.testing.FakeAuthRepository;
import org.junit.Rule;
import org.junit.Test;
import java.util.Collections;
import static org.junit.Assert.*;

public class AuthViewModelTest {
    @Rule public InstantTaskExecutorRule executor = new InstantTaskExecutorRule();

    @Test public void switchingUpdatesSavedModeInsteadOfChangingNavigationArguments() {
        SavedStateHandle state = new SavedStateHandle(Collections.singletonMap(NavigationArguments.REGISTER, true));
        AuthViewModel model = model(state);
        assertEquals(Boolean.TRUE, model.isRegistration().getValue());
        model.switchMode();
        assertEquals(Boolean.FALSE, state.get(NavigationArguments.REGISTER));
        AuthViewModel restored = model(new SavedStateHandle(Collections.singletonMap(
                NavigationArguments.REGISTER, state.get(NavigationArguments.REGISTER))));
        assertEquals(Boolean.FALSE, restored.isRegistration().getValue());
    }

    @Test public void formsKeepIndependentDisplayModes() {
        AuthViewModel login = model(new SavedStateHandle());
        AuthViewModel registration = model(new SavedStateHandle(
                Collections.singletonMap(NavigationArguments.REGISTER, true)));
        registration.switchMode();
        registration.switchMode();
        assertEquals(Boolean.FALSE, login.isRegistration().getValue());
        assertEquals(Boolean.TRUE, registration.isRegistration().getValue());
    }
    @Test public void pendingRequestSurvivesModeChangesAndRejectsDuplicateSubmits() {
        FakeAuthRepository repository = new FakeAuthRepository();
        repository.defer = true;
        AuthViewModel model = new AuthViewModel(new SavedStateHandle(), new RegisterUserUseCase(repository), new SignInUseCase(repository));
        model.submit("", "test@example.com", "secure123", "");
        model.submit("", "test@example.com", "secure123", "");
        model.switchMode();
        assertEquals(Boolean.FALSE, model.isRegistration().getValue());
        assertEquals(1, repository.signInCalls);
        assertTrue(model.getState().getValue().isBusy());
        repository.nextError = AuthError.NETWORK;
        repository.completePending();
        assertFalse(model.getState().getValue().isBusy());
        assertEquals(AuthError.NETWORK, model.getState().getValue().getError());
        model.switchMode();
        assertNull(model.getState().getValue().getError());
    }
    private static AuthViewModel model(SavedStateHandle state) {
        FakeAuthRepository repository = new FakeAuthRepository();
        return new AuthViewModel(state, new RegisterUserUseCase(repository), new SignInUseCase(repository));
    }
}
