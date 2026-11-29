package com.example.pocketpcworkshop.ui.game;

import androidx.lifecycle.*;
import com.example.pocketpcworkshop.domain.auth.*;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.usecase.auth.ObserveSessionUseCase;
import com.example.pocketpcworkshop.domain.usecase.game.*;
import java.util.Objects;
import java.util.concurrent.Executor;

/** Activity-scoped owner of gameplay state. All mutations run on the main executor. */
public final class PlayerGameViewModel extends ViewModel {
    private final LoadPlayerUseCase load;
    private final BuyComponentUseCase buy;
    private final GenerateMarketOfferUseCase generate;
    private final Executor main;
    private final SessionSubscription subscription;
    private final MutableLiveData<PlayerGameState> state = new MutableLiveData<>();
    private String ownerId;
    private PlayerSnapshot player;
    private MarketOffer offer;
    private boolean loading, buying, purchased, closed;
    private GameError error;
    private int generation;

    public PlayerGameViewModel(ObserveSessionUseCase observe, LoadPlayerUseCase load,
            BuyComponentUseCase buy, GenerateMarketOfferUseCase generate, Executor main) {
        this.load = load; this.buy = buy; this.generate = generate; this.main = main;
        publish();
        subscription = observe.execute(user -> main.execute(() -> changeUser(user)));
    }
    public LiveData<PlayerGameState> getState() { return state; }
    private void changeUser(AuthUser user) {
        if (closed) return;
        String nextId = user == null ? null : user.getId();
        if (Objects.equals(ownerId, nextId)) return;
        generation++;
        ownerId = nextId; player = null; offer = null;
        buying = false; purchased = false; error = null; loading = false;
        publish(); // Never display the previous account while loading its replacement.
        if (ownerId != null) reload();
    }
    public void reload() {
        if (closed || ownerId == null || loading || buying) return;
        loading = true; error = null; publish();
        load.execute(ownerId, callback(false));
    }
    public void nextOffer() {
        if (closed || loading || buying || ownerId == null) return;
        if (player == null) { reload(); return; }
        String previous = offer == null ? null : offer.getComponent().getId();
        offer = generate.execute(ownerId, previous);
        purchased = false; error = offer == null ? GameError.EMPTY_CATALOG : null;
        publish();
    }
    public void buyOffer() {
        if (closed || loading || buying || purchased || offer == null || player == null) return;
        buying = true; error = null; publish();
        buy.execute(offer, callback(true));
    }
    private GameCallback callback(boolean purchase) {
        int requestGeneration = generation;
        String requestOwner = ownerId;
        return new GameCallback() {
            @Override public void onSuccess(PlayerSnapshot snapshot) {
                main.execute(() -> {
                    if (!accepts(requestGeneration, requestOwner) || !requestOwner.equals(snapshot.getOwnerId())) return;
                    player = snapshot; loading = false; buying = false; error = null;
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
    private void publish() { state.setValue(new PlayerGameState(ownerId, player, offer, loading, buying, purchased, error)); }
    @Override protected void onCleared() { closed = true; generation++; subscription.close(); }
}
