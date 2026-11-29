package com.example.pocketpcworkshop.ui.session;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.ViewModelStore;
import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.usecase.auth.*;
import com.example.pocketpcworkshop.testing.FakeAuthRepository;
import org.junit.Rule;
import org.junit.Test;
import static org.junit.Assert.*;

public class SessionViewModelTest {
    @Rule public InstantTaskExecutorRule executor = new InstantTaskExecutorRule();
    @Test public void restoresExistingSessionAndReleasesObserverWhenCleared() {
        FakeAuthRepository repository = new FakeAuthRepository();
        AuthUser original = new AuthUser("one", "Первый", "one@example.com");
        repository.setUser(original);
        SessionViewModel model = model(repository);
        assertSame(original, model.getUser().getValue());
        ViewModelStore store = new ViewModelStore();
        store.put("session", model);
        store.clear();
        assertEquals(0, repository.observerCount());
        repository.setUser(new AuthUser("two", "Второй", "two@example.com"));
        assertSame(original, model.getUser().getValue());
    }
    @Test public void logoutClearsDisplayedUserAndTheRepositorySession() {
        FakeAuthRepository repository = new FakeAuthRepository();
        repository.setUser(new AuthUser("one", "Первый", "one@example.com"));
        SessionViewModel model = model(repository);
        model.signOut();
        assertNull(model.getUser().getValue());
        assertNull(repository.getCurrentUser());
        assertEquals(1, repository.signOutCalls);
    }
    private static SessionViewModel model(FakeAuthRepository repository) {
        return new SessionViewModel(new GetCurrentUserUseCase(repository), new ObserveSessionUseCase(repository), new SignOutUseCase(repository));
    }
}
