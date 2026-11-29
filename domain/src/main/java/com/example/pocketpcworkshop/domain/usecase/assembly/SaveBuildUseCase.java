package com.example.pocketpcworkshop.domain.usecase.assembly;

import com.example.pocketpcworkshop.domain.assembly.*;
import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.repository.*;
import java.util.*;
public final class SaveBuildUseCase {
    private final AuthRepository auth;
    private final GameRepository game;
    private final CheckBuildUseCase check;
    public SaveBuildUseCase(AuthRepository auth, GameRepository game, CheckBuildUseCase check) { this.auth = auth; this.game = game; this.check = check; }
    public void execute(PlayerSnapshot player, String id, Map<ComponentCategory, OwnedComponent> selected, GameCallback callback) {
        AuthUser user = auth.getCurrentUser();
        if (user == null || player == null || !user.getId().equals(player.getOwnerId())) { callback.onFailure(GameError.SIGN_IN_REQUIRED); return; }
        Map<String, OwnedComponent> free = new HashMap<>();
        for (OwnedComponent owned : player.getInventory()) free.put(owned.getInstanceId(), owned);
        Map<ComponentCategory, OwnedComponent> authoritative = new EnumMap<>(ComponentCategory.class);
        for (Map.Entry<ComponentCategory, OwnedComponent> entry : selected.entrySet()) {
            OwnedComponent owned = free.get(entry.getValue().getInstanceId());
            if (owned == null || !owned.getComponent().getId().equals(entry.getValue().getComponent().getId())) {
                callback.onFailure(GameError.COMPONENT_UNAVAILABLE); return;
            }
            authoritative.put(entry.getKey(), owned);
        }
        try { game.saveBuild(BuildToSave.create(id, user.getId(), authoritative, check), callback); }
        catch (IllegalArgumentException error) { callback.onFailure(GameError.INCOMPATIBLE_BUILD); }
    }
}
