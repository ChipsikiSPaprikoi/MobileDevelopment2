package com.example.pocketpcworkshop.domain.usecase.game;

import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.repository.*;
import com.example.pocketpcworkshop.testing.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class MarketRecognitionTest {
    private final FakeAuthRepository auth = new FakeAuthRepository();
    private final GameTestCatalog catalog = new GameTestCatalog();
    private final PendingRecognizer recognizer = new PendingRecognizer();
    private GenerateMarketOfferUseCase generator() {
        auth.setUser(new AuthUser("a","A","a@example.com"));
        return new GenerateMarketOfferUseCase(auth,catalog,new Random(7),recognizer);
    }
    private static final class PendingRecognizer implements ComponentRecognizer {
        Callback pending;
        @Override public void recognize(MarketImage image,Callback callback) { pending=callback; }
    }
    private static final class Result implements MarketOfferCallback {
        MarketOffer offer; GameError error;
        @Override public void onSuccess(MarketOffer value) { offer=value; }
        @Override public void onFailure(GameError value) { error=value; }
    }
    @Test public void pictureHasNoOfferUntilInferenceFinishesAndPriceUsesRecognizedCatalogEntry() {
        GenerateMarketOfferUseCase generator=generator();
        MarketImage image=generator.selectImage("a",null,Rank.C); Result result=new Result();
        generator.recognize("a",image,Rank.C,result);
        assertNull(result.offer); assertNull(result.error);
        recognizer.pending.onRecognized(new ComponentRecognition(image.getKey(),.99f,.98f));
        assertNotNull(result.offer); assertEquals(image.getRequestId(),result.offer.getId());
        assertSame(catalog.findComponent(image.getKey()),result.offer.getComponent());
        assertTrue(result.offer.getPrice()>0);
    }
    @Test public void uncertainUnknownAndWrongSkuResultsCannotCreateOffers() {
        GenerateMarketOfferUseCase generator=generator();
        for(ComponentRecognition prediction:Arrays.asList(
                new ComponentRecognition("cheap",.49f,.3f),new ComponentRecognition("cheap",.7f,.01f),
                new ComponentRecognition("cheap",Float.NaN,1),new ComponentRecognition("missing",1,1),
                new ComponentRecognition("expensive",1,1))) {
            Result result=new Result();generator.recognize("a",new MarketImage("id","cheap"),Rank.C,result);
            recognizer.pending.onRecognized(prediction);
            assertNull(result.offer);assertEquals(GameError.RECOGNITION_UNCERTAIN,result.error);
        }
    }
    @Test public void modelFailureAndPreviousAccountResultNeverBecomePurchasable() {
        GenerateMarketOfferUseCase generator=generator(); Result failure=new Result();
        generator.recognize("a",new MarketImage("id","cheap"),Rank.C,failure);
        recognizer.pending.onFailure();assertEquals(GameError.RECOGNITION_UNAVAILABLE,failure.error);
        Result stale=new Result();generator.recognize("a",new MarketImage("id","cheap"),Rank.C,stale);
        auth.setUser(new AuthUser("b","B","b@example.com"));
        recognizer.pending.onRecognized(new ComponentRecognition("cheap",1,1));
        assertNull(stale.offer);assertEquals(GameError.SIGN_IN_REQUIRED,stale.error);
    }
    @Test public void highRankPredictionIsRejectedEvenWithPerfectConfidence() {
        Component low=new Component("low",ComponentCategory.CPU,"Low","","",Rank.B,1000L,Collections.emptyList(),Collections.emptyList());
        Component high=new Component("high",ComponentCategory.CPU,"High","","",Rank.S_PLUS,100000L,Collections.emptyList(),Collections.emptyList());
        CatalogRepository ranked=new CatalogRepository() {
            public List<ComponentCategory> getCategories(){return Collections.singletonList(ComponentCategory.CPU);}
            public List<Component> getComponents(ComponentCategory category){return Arrays.asList(low,high);}
            public Component findComponent(String id){return "low".equals(id)?low:"high".equals(id)?high:null;}
        };
        generator();GenerateMarketOfferUseCase generator=new GenerateMarketOfferUseCase(auth,ranked,new Random(4),recognizer);
        for(int i=0;i<100;i++)assertEquals("low",generator.selectImage("a",null,Rank.B).getKey());
        Result result=new Result();generator.recognize("a",new MarketImage("id","low"),Rank.B,result);
        recognizer.pending.onRecognized(new ComponentRecognition("high",1,1));
        assertNull(result.offer);assertEquals(GameError.RANK_LOCKED,result.error);
        recognizer.pending=null;result=new Result();generator.recognize("a",new MarketImage("id","high"),Rank.B,result);
        assertNull(recognizer.pending);assertEquals(GameError.RANK_LOCKED,result.error);
    }
}
