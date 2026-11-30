package com.example.pocketpcworkshop.ui.game;

import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.assembly.BuildCheck;
import java.util.*;
public final class PlayerGameState {
    public final String ownerId;
    public final PlayerSnapshot player;
    public final MarketOffer offer;
    public final MarketImage marketImage;
    public final boolean recognizing;
    public final boolean loading, buying, purchased;
    public final GameError error;
    public final Map<ComponentCategory, OwnedComponent> selected;
    public final BuildCheck buildCheck;
    public final boolean saving;
    public final GameError assemblyError;
    public final String savedBuildId, savedForOrderId;
    public final com.example.pocketpcworkshop.ui.orders.OrderFlowState orders;
    PlayerGameState(String ownerId, PlayerSnapshot player, MarketOffer offer, MarketImage marketImage, boolean recognizing,
                    boolean loading, boolean buying, boolean purchased, GameError error,
                    Map<ComponentCategory, OwnedComponent> selected, BuildCheck buildCheck,
                    boolean saving, GameError assemblyError, String savedBuildId, String savedForOrderId, com.example.pocketpcworkshop.ui.orders.OrderFlowState orders) {
        this.marketImage=marketImage; this.recognizing=recognizing;
        this.orders=orders;this.savedForOrderId=savedForOrderId;
        this.selected = Collections.unmodifiableMap(new EnumMap<>(selected));
        this.buildCheck = buildCheck; this.saving = saving; this.assemblyError = assemblyError; this.savedBuildId = savedBuildId;
        this.ownerId = ownerId; this.player = player; this.offer = offer;
        this.loading = loading; this.buying = buying; this.purchased = purchased; this.error = error;
    }
}
