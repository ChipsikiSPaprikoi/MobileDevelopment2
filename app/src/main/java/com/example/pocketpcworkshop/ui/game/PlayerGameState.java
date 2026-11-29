package com.example.pocketpcworkshop.ui.game;

import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.assembly.BuildCheck;
import java.util.*;
public final class PlayerGameState {
    public final String ownerId;
    public final PlayerSnapshot player;
    public final MarketOffer offer;
    public final boolean loading, buying, purchased;
    public final GameError error;
    public final Map<ComponentCategory, OwnedComponent> selected;
    public final BuildCheck buildCheck;
    public final boolean saving;
    public final GameError assemblyError;
    public final String savedBuildId;
    PlayerGameState(String ownerId, PlayerSnapshot player, MarketOffer offer,
                    boolean loading, boolean buying, boolean purchased, GameError error,
                    Map<ComponentCategory, OwnedComponent> selected, BuildCheck buildCheck,
                    boolean saving, GameError assemblyError, String savedBuildId) {
        this.selected = Collections.unmodifiableMap(new EnumMap<>(selected));
        this.buildCheck = buildCheck; this.saving = saving; this.assemblyError = assemblyError; this.savedBuildId = savedBuildId;
        this.ownerId = ownerId; this.player = player; this.offer = offer;
        this.loading = loading; this.buying = buying; this.purchased = purchased; this.error = error;
    }
}
