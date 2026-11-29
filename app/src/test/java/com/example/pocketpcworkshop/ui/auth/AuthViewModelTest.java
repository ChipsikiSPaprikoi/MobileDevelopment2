package com.example.pocketpcworkshop.ui.auth;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;
import com.example.pocketpcworkshop.ui.navigation.NavigationArguments;
import org.junit.Rule;
import org.junit.Test;
import java.util.Collections;
import static org.junit.Assert.*;

public class AuthViewModelTest {
    @Rule public InstantTaskExecutorRule executor = new InstantTaskExecutorRule();

    @Test public void switchingUpdatesSavedModeInsteadOfChangingNavigationArguments() {
        SavedStateHandle state = new SavedStateHandle(Collections.singletonMap(NavigationArguments.REGISTER, true));
        AuthViewModel model = new AuthViewModel(state);
        assertEquals(Boolean.TRUE, model.isRegistration().getValue());
        model.switchMode();
        assertEquals(Boolean.FALSE, state.get(NavigationArguments.REGISTER));
        AuthViewModel restored = new AuthViewModel(new SavedStateHandle(Collections.singletonMap(
                NavigationArguments.REGISTER, state.get(NavigationArguments.REGISTER))));
        assertEquals(Boolean.FALSE, restored.isRegistration().getValue());
    }

    @Test public void formsKeepIndependentDisplayModes() {
        AuthViewModel login = new AuthViewModel(new SavedStateHandle());
        AuthViewModel registration = new AuthViewModel(new SavedStateHandle(
                Collections.singletonMap(NavigationArguments.REGISTER, true)));
        registration.switchMode();
        registration.switchMode();
        assertEquals(Boolean.FALSE, login.isRegistration().getValue());
        assertEquals(Boolean.TRUE, registration.isRegistration().getValue());
    }
}
