package com.example.pocketpcworkshop.domain.auth;

import java.util.Objects;

/** Public account information only; passwords and Firebase types never enter screen state. */
public final class AuthUser {
    private final String id;
    private final String login;
    private final String email;
    public AuthUser(String id, String login, String email) {
        this.id = Objects.requireNonNull(id);
        this.login = Objects.requireNonNull(login);
        this.email = Objects.requireNonNull(email);
    }
    public String getId() { return id; }
    public String getLogin() { return login; }
    public String getEmail() { return email; }
}
