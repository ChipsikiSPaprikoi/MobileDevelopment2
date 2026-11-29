package com.example.pocketpcworkshop.ui.auth;

import androidx.annotation.StringRes;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.domain.auth.AuthError;

public final class AuthErrorMessages {
    private AuthErrorMessages() { }
    @StringRes public static int message(AuthError error) {
        switch (error) {
            case NOT_CONFIGURED: return R.string.auth_not_configured;
            case INVALID_LOGIN: return R.string.auth_invalid_login;
            case INVALID_EMAIL: return R.string.auth_invalid_email;
            case EMPTY_PASSWORD: return R.string.auth_empty_password;
            case WEAK_PASSWORD: return R.string.auth_weak_password;
            case PASSWORDS_DIFFER: return R.string.auth_passwords_differ;
            case EMAIL_IN_USE: return R.string.auth_email_in_use;
            case INVALID_CREDENTIALS: return R.string.auth_invalid_credentials;
            case NETWORK: return R.string.auth_network_error;
            case TOO_MANY_REQUESTS: return R.string.auth_too_many_requests;
            case ACCOUNT_DISABLED: return R.string.auth_account_disabled;
            case PROFILE_UPDATE_FAILED: return R.string.auth_profile_failed;
            default: return R.string.auth_unknown_error;
        }
    }
}
