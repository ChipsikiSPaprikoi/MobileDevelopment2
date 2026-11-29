package com.example.pocketpcworkshop.domain.usecase.game;

import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.repository.*;
public final class LoadPlayerUseCase {
    private final AuthRepository auth;
    private final GameRepository game;
    public LoadPlayerUseCase(AuthRepository auth, GameRepository game) { this.auth = auth; this.game = game; }
    public void execute(String expectedOwnerId, GameCallback callback) {
        AuthUser user = auth.getCurrentUser();
        if (user == null || !user.getId().equals(expectedOwnerId)) callback.onFailure(GameError.SIGN_IN_REQUIRED);
        else game.load(user.getId(), callback);
    }
}
