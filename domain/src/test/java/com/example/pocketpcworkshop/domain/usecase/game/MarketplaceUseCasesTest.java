package com.example.pocketpcworkshop.domain.usecase.game;

import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.repository.GameRepository;
import com.example.pocketpcworkshop.testing.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class MarketplaceUseCasesTest {
    private final FakeAuthRepository auth = new FakeAuthRepository();
    private final GameTestCatalog catalog = new GameTestCatalog();
    @Test public void offersStayWithinTenPercentHaveUniqueIdsAndAvoidImmediateRepeat() {
        auth.setUser(new AuthUser("a", "A", "a@example.com"));
        GenerateMarketOfferUseCase useCase = new GenerateMarketOfferUseCase(auth, catalog, new Random(42),new com.example.pocketpcworkshop.testing.ImmediateComponentRecognizer());
        String previous = null;
        Set<String> ids = new HashSet<>();
        boolean cheaper = false, dearer = false;
        for (int i = 0; i < 500; i++) {
            MarketOffer offer = ImmediateComponentRecognizer.offer(useCase,"a", previous,com.example.pocketpcworkshop.domain.model.Rank.C);
            long market = offer.getComponent().getMarketPrice();
            assertTrue(offer.getPrice() >= market * 0.9 && offer.getPrice() <= market * 1.1);
            assertNotEquals(market, offer.getPrice());
            assertNotEquals(previous, offer.getComponent().getId());
            assertEquals("a", offer.getOwnerId()); assertTrue(ids.add(offer.getId()));
            cheaper |= offer.getPrice() < market; dearer |= offer.getPrice() > market;
            previous = offer.getComponent().getId();
        }
        assertTrue(cheaper && dearer);
    }
    @Test public void signedOutAndReplacedSessionsCannotGenerateLoadOrBuyForOldOwner() {
        final int[] calls = {0};
        GameRepository game = new GameRepository() {
            public void sellBuild(com.example.pocketpcworkshop.domain.orders.SaleCommand command,GameCallback callback) { throw new UnsupportedOperationException("Sale is outside this test"); }
        public void load(String id, GameCallback callback) { calls[0]++; }
            public void saveBuild(com.example.pocketpcworkshop.domain.assembly.BuildToSave build, GameCallback callback) { throw new UnsupportedOperationException("Not used in marketplace tests"); }
            public void purchase(MarketOffer offer, GameCallback callback) { calls[0]++; }
        };
        List<GameError> errors = new ArrayList<>();
        GameCallback result = new GameCallback() {
            public void onSuccess(PlayerSnapshot player) { fail("Unexpected success"); }
            public void onFailure(GameError error) { errors.add(error); }
        };
        MarketOffer old = new MarketOffer("offer", "a", catalog.cheap, 900);
        new BuyComponentUseCase(auth, game).execute(old, result);
        auth.setUser(new AuthUser("b", "B", "b@example.com"));
        new BuyComponentUseCase(auth, game).execute(old, result);
        new LoadPlayerUseCase(auth, game).execute("a", result);
        assertNull(new GenerateMarketOfferUseCase(auth, catalog, new Random(),new com.example.pocketpcworkshop.testing.ImmediateComponentRecognizer()).selectImage("a", null,com.example.pocketpcworkshop.domain.model.Rank.C));
        assertEquals(0, calls[0]); assertEquals(3, errors.size());
        for (GameError error : errors) assertEquals(GameError.SIGN_IN_REQUIRED, error);
    }
}
