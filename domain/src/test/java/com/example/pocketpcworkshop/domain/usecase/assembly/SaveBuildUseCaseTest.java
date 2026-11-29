package com.example.pocketpcworkshop.domain.usecase.assembly;

import com.example.pocketpcworkshop.domain.assembly.*;
import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.repository.GameRepository;
import com.example.pocketpcworkshop.testing.*;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
public class SaveBuildUseCaseTest {
    @Test public void checksOwnerAvailabilityAndCompatibilityBeforeStorage() {
        FakeAuthRepository auth=new FakeAuthRepository();
        final int[] writes={0};
        GameRepository repository=new GameRepository() {
            public void sellBuild(com.example.pocketpcworkshop.domain.orders.SaleCommand command,GameCallback callback) { throw new UnsupportedOperationException("Sale is outside this test"); }
        public void load(String uid,GameCallback callback) { fail(); }
            public void purchase(MarketOffer offer,GameCallback callback) { fail(); }
            public void saveBuild(BuildToSave build,GameCallback callback) { writes[0]++; }
        };
        SaveBuildUseCase save=new SaveBuildUseCase(auth,repository,new CheckBuildUseCase());
        Map<ComponentCategory,OwnedComponent> selected=BuildTestParts.owned(BuildTestParts.compatible());
        PlayerSnapshot player=new PlayerSnapshot("a",100000,new ArrayList<>(selected.values()));
        List<GameError> errors=new ArrayList<>();
        GameCallback callback=new GameCallback() { public void onSuccess(PlayerSnapshot s) { fail(); } public void onFailure(GameError error) { errors.add(error); } };
        save.execute(player,"build",selected,callback); assertEquals(GameError.SIGN_IN_REQUIRED,errors.get(0));
        auth.setUser(new AuthUser("b","B","b@example.com")); save.execute(player,"build",selected,callback); assertEquals(0,writes[0]);
        auth.setUser(new AuthUser("a","A","a@example.com"));
        save.execute(new PlayerSnapshot("a",100000,Collections.emptyList()),"build",selected,callback);
        assertEquals(GameError.COMPONENT_UNAVAILABLE,errors.get(2));
        Map<ComponentCategory,OwnedComponent> incomplete=new EnumMap<>(selected); incomplete.remove(ComponentCategory.CPU);
        save.execute(player,"build",incomplete,callback); assertEquals(GameError.INCOMPATIBLE_BUILD,errors.get(3));
        save.execute(player,"build",selected,callback); assertEquals(1,writes[0]);
    }
}
