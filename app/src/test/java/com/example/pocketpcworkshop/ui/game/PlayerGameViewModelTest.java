package com.example.pocketpcworkshop.ui.game;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.ViewModelStore;
import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.repository.GameRepository;
import com.example.pocketpcworkshop.domain.usecase.auth.ObserveSessionUseCase;
import com.example.pocketpcworkshop.domain.usecase.game.*;
import com.example.pocketpcworkshop.testing.*;
import java.util.*;
import org.junit.*;
import static org.junit.Assert.*;
public class PlayerGameViewModelTest {
    @Rule public InstantTaskExecutorRule main = new InstantTaskExecutorRule();
    private final FakeAuthRepository auth = new FakeAuthRepository();
    private final PendingGame game = new PendingGame();
    private PlayerGameViewModel model() {
        return new PlayerGameViewModel(new ObserveSessionUseCase(auth), new LoadPlayerUseCase(auth, game),
                new BuyComponentUseCase(auth, game), new GenerateMarketOfferUseCase(auth, new GameTestCatalog(), new Random(4)),
                new com.example.pocketpcworkshop.domain.usecase.assembly.SaveBuildUseCase(auth, game, new com.example.pocketpcworkshop.domain.usecase.assembly.CheckBuildUseCase()),
                new com.example.pocketpcworkshop.domain.usecase.assembly.CheckBuildUseCase(), new com.example.pocketpcworkshop.domain.usecase.orders.SellBuildUseCase(auth,game,new com.example.pocketpcworkshop.domain.usecase.orders.CheckOrderUseCase()), Runnable::run, new androidx.lifecycle.SavedStateHandle());
    }
    @Test public void delayedPreviousAccountLoadAndPurchaseNeverReplaceCurrentAccount() {
        auth.setUser(user("a"));
        PlayerGameViewModel vm = model();
        GameCallback oldLoad = game.loads.get(0);
        auth.setUser(user("b"));
        assertNull(vm.getState().getValue().player);
        oldLoad.onSuccess(snapshot("a", 1));
        assertNull(vm.getState().getValue().player);
        game.loads.get(1).onSuccess(snapshot("b", 100000));
        vm.buyOffer(); vm.buyOffer();
        assertEquals(1, game.buys.size());
        vm.nextOffer(); assertTrue(vm.getState().getValue().buying);
        auth.setUser(user("a"));
        game.buys.get(0).onSuccess(snapshot("b", 90000));
        assertNull(vm.getState().getValue().player);
        game.loads.get(2).onSuccess(snapshot("a", 100000));
        assertEquals("a", vm.getState().getValue().player.getOwnerId());
        assertEquals(100000, vm.getState().getValue().player.getBalance());
    }
    @Test public void purchaseFailureKeepsBalanceOfferAndInventoryAndAllowsRetry() {
        auth.setUser(user("a")); PlayerGameViewModel vm = model();
        game.loads.get(0).onSuccess(snapshot("a", 100000));
        MarketOffer offer = vm.getState().getValue().offer;
        vm.buyOffer(); game.buys.get(0).onFailure(GameError.NOT_ENOUGH_COINS);
        PlayerGameState state = vm.getState().getValue();
        assertSame(offer, state.offer); assertFalse(state.buying); assertFalse(state.purchased);
        assertEquals(100000, state.player.getBalance()); assertTrue(state.player.getInventory().isEmpty());
        vm.buyOffer(); assertEquals(2, game.buys.size());
    }
    @Test public void successPreventsDoubleBuyAndNextOfferResetsReceiptWithoutChangingBalance() {
        auth.setUser(user("a")); PlayerGameViewModel vm = model();
        game.loads.get(0).onSuccess(snapshot("a", 100000));
        MarketOffer original = vm.getState().getValue().offer;
        vm.buyOffer(); game.buys.get(0).onSuccess(snapshot("a", 100000-original.getPrice()));
        assertTrue(vm.getState().getValue().purchased);
        vm.buyOffer(); assertEquals(1, game.buys.size());
        vm.nextOffer(); assertFalse(vm.getState().getValue().purchased);
        assertNotEquals(original.getId(), vm.getState().getValue().offer.getId());
        assertEquals(100000-original.getPrice(), vm.getState().getValue().player.getBalance());
    }
    @Test public void logoutAndClearingReleaseSessionAndIgnoreAllPendingCallbacks() {
        auth.setUser(user("a")); PlayerGameViewModel vm = model();
        auth.setUser(null); game.loads.get(0).onSuccess(snapshot("a", 9));
        assertNull(vm.getState().getValue().player); assertNull(vm.getState().getValue().offer);
        auth.setUser(user("b")); ViewModelStore store = new ViewModelStore(); store.put("game", vm); store.clear();
        assertEquals(0, auth.observerCount());
        game.loads.get(1).onSuccess(snapshot("b", 5)); assertNull(vm.getState().getValue().player);
    }
    private static AuthUser user(String uid) { return new AuthUser(uid, uid, uid+"@example.com"); }
    private static PlayerSnapshot snapshot(String uid, long coins) { return new PlayerSnapshot(uid, coins, Collections.emptyList()); }
    private static class PendingGame implements GameRepository {
        final List<GameCallback> loads = new ArrayList<>(), buys = new ArrayList<>();
        public void sellBuild(com.example.pocketpcworkshop.domain.orders.SaleCommand command,GameCallback callback) { throw new UnsupportedOperationException("Sale is outside this test"); }
        public void load(String uid, GameCallback callback) { loads.add(callback); }
        public void saveBuild(com.example.pocketpcworkshop.domain.assembly.BuildToSave build, GameCallback callback) { throw new UnsupportedOperationException("Not used in marketplace tests"); }
            public void purchase(MarketOffer offer, GameCallback callback) { buys.add(callback); }
    }
}
