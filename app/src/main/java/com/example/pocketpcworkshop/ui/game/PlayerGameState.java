package com.example.pocketpcworkshop.ui.game;

import com.example.pocketpcworkshop.domain.game.*;
public final class PlayerGameState {
    public final String ownerId;
    public final PlayerSnapshot player;
    public final MarketOffer offer;
    public final boolean loading, buying, purchased;
    public final GameError error;
    PlayerGameState(String ownerId, PlayerSnapshot player, MarketOffer offer,
                    boolean loading, boolean buying, boolean purchased, GameError error) {
        this.ownerId = ownerId; this.player = player; this.offer = offer;
        this.loading = loading; this.buying = buying; this.purchased = purchased; this.error = error;
    }
}
