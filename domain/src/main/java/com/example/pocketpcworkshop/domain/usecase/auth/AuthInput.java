package com.example.pocketpcworkshop.domain.usecase.auth;

final class AuthInput {
    private AuthInput() { }
    static String trimmed(String value) { return value == null ? "" : value.trim(); }
    static boolean validEmail(String email) { return email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"); }
    static boolean validLogin(String login) {
        return !login.isEmpty() && login.codePointCount(0, login.length()) <= 32
                && login.codePoints().noneMatch(Character::isISOControl);
    }
}
