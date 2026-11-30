package com.example.pocketpcworkshop.ui.orders;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.*;
import com.example.pocketpcworkshop.domain.assembly.*;
import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.orders.*;
import com.example.pocketpcworkshop.domain.progression.PlayerProgress;
import com.example.pocketpcworkshop.domain.repository.GameRepository;
import com.example.pocketpcworkshop.domain.usecase.assembly.*;
import com.example.pocketpcworkshop.domain.usecase.auth.ObserveSessionUseCase;
import com.example.pocketpcworkshop.domain.usecase.game.*;
import com.example.pocketpcworkshop.domain.usecase.orders.*;
import com.example.pocketpcworkshop.ui.game.*;
import com.example.pocketpcworkshop.testing.*;
import java.util.*;
import org.junit.*;
import static org.junit.Assert.*;
public class OrderFlowViewModelTest {
    @Rule public InstantTaskExecutorRule main=new InstantTaskExecutorRule();
    private final FakeAuthRepository auth=new FakeAuthRepository();private final Pending repository=new Pending();
    private final Map<ComponentCategory,OwnedComponent> parts=BuildTestParts.owned(BuildTestParts.compatible());
    private final CustomerOrder order=new CustomerOrder("order","a",1,new OrderRequirements(Rank.C,null,null,null,null,Collections.emptyMap()),60,null);
    private final PcBuild pc=new PcBuild("pc","a",1,1,Rank.B,parts);
    private PlayerSnapshot player(String owner,boolean saved) { return new PlayerSnapshot(owner,100000,saved?Collections.emptyList():new ArrayList<>(parts.values()),saved?Collections.singletonList(pc):Collections.emptyList(),new PlayerProgress(0),"a".equals(owner)?Collections.singletonList(order):Collections.emptyList()); }
    private void user(String owner) { auth.setUser(new AuthUser(owner,owner,owner+"@example.com")); }
    private PlayerGameViewModel model(SavedStateHandle handle) {
        CheckBuildUseCase check=new CheckBuildUseCase();
        return new PlayerGameViewModel(new ObserveSessionUseCase(auth),new LoadPlayerUseCase(auth,repository),new BuyComponentUseCase(auth,repository),new GenerateMarketOfferUseCase(auth,new GameTestCatalog(),new Random(1),new com.example.pocketpcworkshop.testing.ImmediateComponentRecognizer()),new SaveBuildUseCase(auth,repository,check),check,new SellBuildUseCase(auth,repository,new CheckOrderUseCase()),Runnable::run,handle);
    }
    @Test public void selectionCanBeRemovedRestoresAfterRecreationAndCannotLeakAcrossAccounts() {
        user("a");SavedStateHandle saved=new SavedStateHandle();PlayerGameViewModel vm=model(saved);repository.loads.get(0).onSuccess(player("a",true));
        assertTrue(vm.chooseOrderBuild("order","pc"));assertEquals("pc",vm.getState().getValue().orders.selections.get("order"));
        assertTrue(vm.chooseOrderBuild("order",null));assertTrue(vm.getState().getValue().orders.selections.isEmpty());
        vm.chooseOrderBuild("order","pc");ViewModelStore store=new ViewModelStore();store.put("vm",vm);store.clear();
        PlayerGameViewModel restored=model(saved);repository.loads.get(1).onSuccess(player("a",true));assertEquals("pc",restored.getState().getValue().orders.selections.get("order"));
        user("b");repository.loads.get(2).onSuccess(player("b",false));assertTrue(restored.getState().getValue().orders.selections.isEmpty());assertFalse(restored.chooseOrderBuild("order","pc"));
    }
    @Test public void saleBlocksConcurrentActionsAndIgnoresLatePreviousAccountResult() {
        user("a");PlayerGameViewModel vm=model(new SavedStateHandle());repository.loads.get(0).onSuccess(player("a",true));vm.chooseOrderBuild("order","pc");
        vm.sellOrder("order");vm.sellOrder("order");vm.reload();vm.buyOffer();assertEquals(1,repository.sales.size());assertEquals(1,repository.loads.size());assertTrue(vm.getState().getValue().orders.selling);
        assertFalse(vm.chooseOrderBuild("order",null));user("b");repository.sales.get(0).onSuccess(player("a",true));
        assertNull(vm.getState().getValue().player);assertNull(vm.getState().getValue().orders.completedOrderId);assertFalse(vm.getState().getValue().orders.selling);
    }
    @Test public void saveForOrderAutomaticallySelectsItsNewBuildAndRetainsTheNavigationTarget() {
        user("a");PlayerGameViewModel vm=model(new SavedStateHandle());repository.loads.get(0).onSuccess(player("a",false));parts.forEach((slot,item)->assertTrue(vm.select(slot,item.getInstanceId())));
        vm.finishBuild("order");BuildToSave recipe=repository.recipe;assertNotNull(recipe);
        PcBuild built=new PcBuild(recipe.getId(),"a",1,1,recipe.getRank(),recipe.getParts());
        repository.save.onSuccess(new PlayerSnapshot("a",100000,Collections.emptyList(),Collections.singletonList(built),new PlayerProgress(0),Collections.singletonList(order)));
        assertEquals(built.getId(),vm.getState().getValue().orders.selections.get("order"));assertEquals("order",vm.getState().getValue().savedForOrderId);
        vm.consumeSavedBuild(built.getId());assertNull(vm.getState().getValue().savedBuildId);assertEquals(built.getId(),vm.getState().getValue().orders.selections.get("order"));
    }
    @Test public void saleFailureKeepsTheBuildSelectionAndAllowsRetry() {
        user("a");PlayerGameViewModel vm=model(new SavedStateHandle());repository.loads.get(0).onSuccess(player("a",true));vm.chooseOrderBuild("order","pc");vm.sellOrder("order");
        repository.sales.get(0).onFailure(GameError.STORAGE);assertEquals("pc",vm.getState().getValue().orders.selections.get("order"));assertFalse(vm.getState().getValue().orders.selling);
        vm.sellOrder("order");assertEquals(2,repository.sales.size());
    }
    private static class Pending implements GameRepository {
        final List<GameCallback> loads=new ArrayList<>(),sales=new ArrayList<>();BuildToSave recipe;GameCallback save;
        public void load(String id,GameCallback callback) { loads.add(callback); }
        public void purchase(MarketOffer offer,GameCallback callback) { fail("Concurrent purchase must be blocked"); }
        public void saveBuild(BuildToSave recipe,GameCallback callback) { this.recipe=recipe;save=callback; }
        public void sellBuild(SaleCommand command,GameCallback callback) { sales.add(callback); }
    }
}
