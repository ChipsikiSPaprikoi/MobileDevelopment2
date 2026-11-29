package com.example.pocketpcworkshop.domain.game;

public interface GameCallback {
    void onSuccess(PlayerSnapshot snapshot);
    void onFailure(GameError error);
}
