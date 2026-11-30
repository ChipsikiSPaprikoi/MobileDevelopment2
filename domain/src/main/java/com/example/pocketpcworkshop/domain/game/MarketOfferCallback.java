package com.example.pocketpcworkshop.domain.game;

public interface MarketOfferCallback {
    void onSuccess(MarketOffer offer);
    void onFailure(GameError error);
}
