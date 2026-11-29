package com.example.pocketpcworkshop.domain.repository;

import com.example.pocketpcworkshop.domain.game.*;
/** Asynchronous persistent account storage. Callbacks may run on a worker thread. */
public interface GameRepository {
    long STARTING_BALANCE = 300_000L;
    void load(String ownerId, GameCallback callback);
    /** Atomic and idempotent by (ownerId, offerId), including across process restarts. */
    void purchase(MarketOffer offer, GameCallback callback);
    void saveBuild(com.example.pocketpcworkshop.domain.assembly.BuildToSave build, GameCallback callback);
    void sellBuild(com.example.pocketpcworkshop.domain.orders.SaleCommand sale, GameCallback callback);
}
