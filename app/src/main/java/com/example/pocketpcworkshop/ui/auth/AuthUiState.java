package com.example.pocketpcworkshop.ui.auth;

import com.example.pocketpcworkshop.domain.auth.AuthError;
public final class AuthUiState {
    private final boolean busy;
    private final AuthError error;
    public AuthUiState(boolean busy, AuthError error) { this.busy = busy; this.error = error; }
    public boolean isBusy() { return busy; }
    public AuthError getError() { return error; }
}
