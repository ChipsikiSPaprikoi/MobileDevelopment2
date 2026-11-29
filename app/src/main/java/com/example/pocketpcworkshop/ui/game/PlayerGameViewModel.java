package com.example.pocketpcworkshop.ui.game;

import androidx.lifecycle.*;
import com.example.pocketpcworkshop.domain.auth.*;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.usecase.auth.ObserveSessionUseCase;
import com.example.pocketpcworkshop.domain.usecase.game.*;
import java.util.*;
import com.example.pocketpcworkshop.domain.assembly.*;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.usecase.assembly.*;
import java.util.concurrent.Executor;

/** Activity-scoped owner of gameplay state. All mutations run on the main executor. */
public final class PlayerGameViewModel extends ViewModel {
    private final LoadPlayerUseCase load;
    private final BuyComponentUseCase buy;
    private final GenerateMarketOfferUseCase generate;
    private final Executor main;
    private final SaveBuildUseCase saveBuild;
    private final CheckBuildUseCase checkBuild;
    private final SavedStateHandle savedState;
    private final EnumMap<ComponentCategory, String> draft = new EnumMap<>(ComponentCategory.class);
    private String draftId = UUID.randomUUID().toString();
    private boolean saving;
    private GameError assemblyError;
    private String savedBuildId;
    private final SessionSubscription subscription;
    private final MutableLiveData<PlayerGameState> state = new MutableLiveData<>();
    private String ownerId;
    private PlayerSnapshot player;
    private MarketOffer offer;
    private boolean loading, buying, purchased, closed;
    private GameError error;
    private int generation;

    public PlayerGameViewModel(ObserveSessionUseCase observe, LoadPlayerUseCase load,
            BuyComponentUseCase buy, GenerateMarketOfferUseCase generate, SaveBuildUseCase saveBuild,
            CheckBuildUseCase checkBuild, Executor main, SavedStateHandle savedState) {
        this.load = load; this.buy = buy; this.generate = generate; this.main = main;
        this.saveBuild = saveBuild; this.checkBuild = checkBuild; this.savedState = savedState;
        publish();
        subscription = observe.execute(user -> main.execute(() -> changeUser(user)));
    }
    public LiveData<PlayerGameState> getState() { return state; }
    private void changeUser(AuthUser user) {
        if (closed) return;
        String nextId = user == null ? null : user.getId();
        if (Objects.equals(ownerId, nextId)) {
            if (nextId == null) savedState.set("draft_owner", null);
            return;
        }
        generation++;
        draft.clear(); saving = false; assemblyError = null; savedBuildId = null;
        if (nextId != null && nextId.equals(savedState.get("draft_owner"))) {
            ArrayList<String> restored = savedState.get("draft_parts");
            if (restored != null) for (String entry : restored) {
                int separator = entry.indexOf(':');
                if (separator > 0) try { draft.put(ComponentCategory.valueOf(entry.substring(0, separator)), entry.substring(separator + 1)); }
                catch (IllegalArgumentException ignored) { /* Ignore obsolete category names. */ }
            }
            String restoredId = savedState.get("draft_id");
            draftId = restoredId == null ? UUID.randomUUID().toString() : restoredId;
        } else draftId = UUID.randomUUID().toString();
        ownerId = nextId; player = null; offer = null;
        if (ownerId == null) savedState.set("draft_owner", null);
        buying = false; purchased = false; error = null; loading = false;
        publish(); // Never display the previous account while loading its replacement.
        if (ownerId != null) reload();
    }
    public void reload() {
        if (closed || ownerId == null || loading || buying || saving) return;
        loading = true; error = null; publish();
        load.execute(ownerId, callback(false));
    }
    public void nextOffer() {
        if (closed || loading || buying || saving || ownerId == null) return;
        if (player == null) { reload(); return; }
        String previous = offer == null ? null : offer.getComponent().getId();
        offer = generate.execute(ownerId, previous);
        purchased = false; error = offer == null ? GameError.EMPTY_CATALOG : null;
        publish();
    }
    public void buyOffer() {
        if (closed || loading || buying || saving || purchased || offer == null || player == null) return;
        buying = true; error = null; publish();
        buy.execute(offer, callback(true));
    }
    public List<OwnedComponent> choices(ComponentCategory slot) {
        List<OwnedComponent> choices = new ArrayList<>();
        if (player != null) for (OwnedComponent item : player.getInventory()) {
            if (item.getComponent().getCategory() == slot) choices.add(item);
        }
        return Collections.unmodifiableList(choices);
    }
    public boolean select(ComponentCategory slot, String instanceId) {
        if (closed || loading || saving || ownerId == null) return false;
        for (OwnedComponent item : choices(slot)) {
            if (item.getInstanceId().equals(instanceId)) {
                draft.put(slot, instanceId); assemblyError = null; savedBuildId = null; publish(); return true;
            }
        }
        assemblyError = GameError.COMPONENT_UNAVAILABLE; publish(); return false;
    }
    public void finishBuild() {
        if (closed || player == null || loading || buying || saving || !checkBuild.execute(componentSelection()).isCompatible()) return;
        saving = true; assemblyError = null; publish();
        int requestGeneration = generation;
        String requestOwner = ownerId, requestId = draftId;
        saveBuild.execute(player, requestId, selection(), new GameCallback() {
            @Override public void onSuccess(PlayerSnapshot snapshot) {
                main.execute(() -> {
                    if (!accepts(requestGeneration, requestOwner) || !requestOwner.equals(snapshot.getOwnerId())) return;
                    player = snapshot; saving = false; draft.clear(); draftId = UUID.randomUUID().toString();
                    savedBuildId = requestId; publish();
                });
            }
            @Override public void onFailure(GameError failure) {
                main.execute(() -> {
                    if (!accepts(requestGeneration, requestOwner)) return;
                    saving = false; assemblyError = failure;
                    publish();
                    if (failure == GameError.COMPONENT_UNAVAILABLE) reload();
                });
            }
        });
    }
    public void consumeSavedBuild(String id) {
        if (Objects.equals(savedBuildId, id)) { savedBuildId = null; publish(); }
    }
    private Map<ComponentCategory, OwnedComponent> selection() {
        Map<ComponentCategory, OwnedComponent> result = new EnumMap<>(ComponentCategory.class);
        if (player != null) for (OwnedComponent item : player.getInventory()) {
            ComponentCategory slot = item.getComponent().getCategory();
            if (item.getInstanceId().equals(draft.get(slot))) result.put(slot, item);
        }
        return result;
    }
    private Map<ComponentCategory, Component> componentSelection() {
        Map<ComponentCategory, Component> result = new EnumMap<>(ComponentCategory.class);
        selection().forEach((slot, item) -> result.put(slot, item.getComponent()));
        return result;
    }
    private GameCallback callback(boolean purchase) {
        int requestGeneration = generation;
        String requestOwner = ownerId;
        return new GameCallback() {
            @Override public void onSuccess(PlayerSnapshot snapshot) {
                main.execute(() -> {
                    if (!accepts(requestGeneration, requestOwner) || !requestOwner.equals(snapshot.getOwnerId())) return;
                    player = snapshot;
                    Set<String> free = new HashSet<>();
                    for (OwnedComponent item : player.getInventory()) free.add(item.getInstanceId());
                    draft.values().removeIf(id -> !free.contains(id));
                    loading = false; buying = false; error = null;
                    if (purchase) purchased = true;
                    if (offer == null) offer = generate.execute(ownerId, null);
                    if (offer == null) error = GameError.EMPTY_CATALOG;
                    publish();
                });
            }
            @Override public void onFailure(GameError failure) {
                main.execute(() -> {
                    if (!accepts(requestGeneration, requestOwner)) return;
                    loading = false; buying = false; error = failure; publish();
                });
            }
        };
    }
    private boolean accepts(int requestGeneration, String requestOwner) {
        return !closed && generation == requestGeneration && Objects.equals(ownerId, requestOwner);
    }
    private void publish() {
        // Preserve restored instance IDs until the initial snapshot arrives.
        if (ownerId != null || savedState.get("draft_owner") == null) {
            ArrayList<String> parts = new ArrayList<>();
            draft.forEach((slot, id) -> parts.add(slot.name() + ":" + id));
            savedState.set("draft_owner", ownerId); savedState.set("draft_parts", parts); savedState.set("draft_id", draftId);
        }
        state.setValue(new PlayerGameState(ownerId, player, offer, loading, buying, purchased, error,
                selection(), checkBuild.execute(componentSelection()), saving, assemblyError, savedBuildId));
    }
    @Override protected void onCleared() { closed = true; generation++; subscription.close(); }
}
