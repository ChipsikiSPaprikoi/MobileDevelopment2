package com.example.pocketpcworkshop.ui.game;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.*;
import com.example.pocketpcworkshop.domain.assembly.*;
import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.repository.GameRepository;
import com.example.pocketpcworkshop.domain.usecase.assembly.*;
import com.example.pocketpcworkshop.domain.usecase.auth.ObserveSessionUseCase;
import com.example.pocketpcworkshop.domain.usecase.game.*;
import com.example.pocketpcworkshop.testing.*;
import org.junit.*;
import java.util.*;
import static org.junit.Assert.*;
public class AssemblyViewModelTest {
    @Rule public InstantTaskExecutorRule main=new InstantTaskExecutorRule();
    private final FakeAuthRepository auth=new FakeAuthRepository();
    private final Pending repository=new Pending();
    private final Map<ComponentCategory,OwnedComponent> parts=BuildTestParts.owned(BuildTestParts.compatible());
    private PlayerGameViewModel model(SavedStateHandle state) {
        CheckBuildUseCase check=new CheckBuildUseCase();
        return new PlayerGameViewModel(new ObserveSessionUseCase(auth),new LoadPlayerUseCase(auth,repository),new BuyComponentUseCase(auth,repository),
                new GenerateMarketOfferUseCase(auth,new GameTestCatalog(),new Random(3),new com.example.pocketpcworkshop.testing.ImmediateComponentRecognizer()),new SaveBuildUseCase(auth,repository,check),check,new com.example.pocketpcworkshop.domain.usecase.orders.SellBuildUseCase(auth,repository,new com.example.pocketpcworkshop.domain.usecase.orders.CheckOrderUseCase()),Runnable::run,state);
    }
    private void user(String id) { auth.setUser(new AuthUser(id,id,id+"@example.com")); }
    private PlayerSnapshot player(String id) { return new PlayerSnapshot(id,91000,new ArrayList<>(parts.values())); }
    private void chooseAll(PlayerGameViewModel vm) { parts.forEach((slot,item) -> assertTrue(vm.select(slot,item.getInstanceId()))); }
    @Test public void selectsInstancesFiltersChoicesAndSavesOnlyCompleteCompatibleBuildOnce() {
        user("a"); PlayerGameViewModel vm=model(new SavedStateHandle()); repository.loads.get(0).onSuccess(player("a"));
        assertEquals(1,vm.choices(ComponentCategory.CPU).size());
        assertFalse(vm.select(ComponentCategory.RAM,parts.get(ComponentCategory.CPU).getInstanceId()));
        vm.finishBuild(); assertTrue(repository.recipes.isEmpty());
        chooseAll(vm); assertTrue(vm.getState().getValue().buildCheck.isCompatible());
        vm.finishBuild(); vm.finishBuild(); assertEquals(1,repository.recipes.size());
        assertFalse(vm.select(ComponentCategory.CPU,parts.get(ComponentCategory.CPU).getInstanceId()));
        assertTrue(vm.getState().getValue().saving);
        BuildToSave recipe=repository.recipes.get(0);
        PcBuild completed=new PcBuild(recipe.getId(),"a",1,1,recipe.getRank(),recipe.getParts());
        repository.saves.get(0).onSuccess(new PlayerSnapshot("a",91000,Collections.emptyList(),Collections.singletonList(completed)));
        assertTrue(vm.getState().getValue().selected.isEmpty()); assertEquals(1,vm.getState().getValue().player.getBuilds().size());
        assertEquals(recipe.getId(),vm.getState().getValue().savedBuildId); assertEquals(91000,vm.getState().getValue().player.getBalance());
    }
    @Test public void failureKeepsDraftAndRetryUsesSameIdempotencyKey() {
        user("a"); PlayerGameViewModel vm=model(new SavedStateHandle()); repository.loads.get(0).onSuccess(player("a")); chooseAll(vm);
        vm.finishBuild(); repository.saves.get(0).onFailure(GameError.STORAGE);
        assertEquals(9,vm.getState().getValue().selected.size()); assertFalse(vm.getState().getValue().saving);
        vm.finishBuild(); assertEquals(repository.recipes.get(0).getId(),repository.recipes.get(1).getId());
    }
    @Test public void accountSwitchClearsDraftAndIgnoresLateSaveResult() {
        user("a"); PlayerGameViewModel vm=model(new SavedStateHandle()); repository.loads.get(0).onSuccess(player("a")); chooseAll(vm); vm.finishBuild();
        user("b"); assertTrue(vm.getState().getValue().selected.isEmpty());
        repository.saves.get(0).onSuccess(player("a")); assertNull(vm.getState().getValue().player); assertNull(vm.getState().getValue().savedBuildId);
        repository.loads.get(1).onSuccess(new PlayerSnapshot("b",100000,Collections.emptyList()));
        assertEquals("b",vm.getState().getValue().ownerId); assertTrue(vm.getState().getValue().selected.isEmpty());
    }
    @Test public void savedStateRestoresDraftOnlyForSameUidAfterLoadingAvailableInstances() {
        user("a"); SavedStateHandle handle=new SavedStateHandle(); PlayerGameViewModel original=model(handle);
        repository.loads.get(0).onSuccess(player("a")); chooseAll(original);
        ViewModelStore store=new ViewModelStore(); store.put("original",original); store.clear();
        PlayerGameViewModel restored=model(handle); assertTrue(restored.getState().getValue().selected.isEmpty());
        repository.loads.get(1).onSuccess(player("a")); assertEquals(9,restored.getState().getValue().selected.size());
        user("b"); assertTrue(restored.getState().getValue().selected.isEmpty());
        user("a"); repository.loads.get(3).onSuccess(player("a")); assertTrue(restored.getState().getValue().selected.isEmpty());
    }
    private static class Pending implements GameRepository {
        final List<GameCallback> loads=new ArrayList<>(),saves=new ArrayList<>();
        final List<BuildToSave> recipes=new ArrayList<>();
        public void sellBuild(com.example.pocketpcworkshop.domain.orders.SaleCommand command,GameCallback callback) { throw new UnsupportedOperationException("Sale is outside this test"); }
        public void load(String uid,GameCallback callback) { loads.add(callback); }
        public void purchase(MarketOffer offer,GameCallback callback) { fail("Unexpected purchase"); }
        public void saveBuild(BuildToSave recipe,GameCallback callback) { recipes.add(recipe); saves.add(callback); }
    }
}
