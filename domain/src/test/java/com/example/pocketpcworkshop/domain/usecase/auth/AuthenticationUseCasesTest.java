package com.example.pocketpcworkshop.domain.usecase.auth;

import com.example.pocketpcworkshop.domain.auth.*;
import com.example.pocketpcworkshop.testing.FakeAuthRepository;
import org.junit.Test;
import static org.junit.Assert.*;

public class AuthenticationUseCasesTest {
    private final FakeAuthRepository repository = new FakeAuthRepository();
    private final Result result = new Result();

    @Test public void registrationTrimsIdentityAndPreservesPasswordExactly() {
        new RegisterUserUseCase(repository).execute("  Сборщик  ", "  new@example.com  ", " pass word ", " pass word ", result);
        assertNull(result.error);
        assertEquals("Сборщик", result.user.getLogin());
        assertEquals("new@example.com", repository.lastEmail);
        assertEquals(" pass word ", repository.lastPassword);
    }
    @Test public void invalidRegistrationNeverCallsTheBackend() {
        RegisterUserUseCase register = new RegisterUserUseCase(repository);
        register.execute(" ", "new@example.com", "secure123", "secure123", result);
        assertEquals(AuthError.INVALID_LOGIN, result.error);
        register.execute("Name", "bad address", "secure123", "secure123", result);
        assertEquals(AuthError.INVALID_EMAIL, result.error);
        register.execute("Name", "new@example.com", "123", "123", result);
        assertEquals(AuthError.WEAK_PASSWORD, result.error);
        register.execute("Name", "new@example.com", "secure123", "different", result);
        assertEquals(AuthError.PASSWORDS_DIFFER, result.error);
        assertEquals(0, repository.registerCalls);
    }
    @Test public void invalidSignInNeverCallsTheBackend() {
        SignInUseCase signIn = new SignInUseCase(repository);
        signIn.execute("bad", "secure123", result);
        assertEquals(AuthError.INVALID_EMAIL, result.error);
        signIn.execute("test@example.com", "", result);
        assertEquals(AuthError.EMPTY_PASSWORD, result.error);
        assertEquals(0, repository.signInCalls);
    }
    @Test public void signInUsesEmailAndKeepsTheDisplayLogin() {
        new SignInUseCase(repository).execute(" test@example.com ", "secure123", result);
        assertNull(result.error);
        assertEquals("Assembler", result.user.getLogin());
        assertEquals("test@example.com", repository.lastEmail);
    }
    @Test public void backendErrorsArePassedBackWithoutCreatingASession() {
        repository.nextError = AuthError.EMAIL_IN_USE;
        new RegisterUserUseCase(repository).execute("Name", "new@example.com", "secure123", "secure123", result);
        assertEquals(AuthError.EMAIL_IN_USE, result.error);
        assertNull(repository.getCurrentUser());
    }
    @Test public void signOutClearsTheSessionAndNotifiesObservers() {
        AuthUser[] observed = new AuthUser[1];
        SessionSubscription subscription = new ObserveSessionUseCase(repository).execute(user -> observed[0] = user);
        new SignInUseCase(repository).execute("test@example.com", "secure123", result);
        assertNotNull(observed[0]);
        new SignOutUseCase(repository).execute();
        assertNull(observed[0]);
        assertNull(new GetCurrentUserUseCase(repository).execute());
        subscription.close();
        assertEquals(0, repository.observerCount());
    }
    private static final class Result implements AuthCallback {
        AuthUser user; AuthError error;
        @Override public void onSuccess(AuthUser user) { this.user = user; error = null; }
        @Override public void onFailure(AuthError error) { this.error = error; user = null; }
    }
}
