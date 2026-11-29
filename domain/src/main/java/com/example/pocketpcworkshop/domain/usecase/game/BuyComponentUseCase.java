package com.example.pocketpcworkshop.domain.usecase.game;

import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.repository.*;
public final class BuyComponentUseCase {
    private final AuthRepository auth;
    private final GameRepository game;
    public BuyComponentUseCase(AuthRepository auth, GameRepository game) { this.auth = auth; this.game = game; }
    public void execute(MarketOffer offer, GameCallback callback) {
        AuthUser user = auth.getCurrentUser();
        if (user == null || !user.getId().equals(offer.getOwnerId())) callback.onFailure(GameError.SIGN_IN_REQUIRED);
        else game.purchase(offer, callback);
    }
}
