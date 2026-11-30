package com.example.pocketpcworkshop.domain.usecase.game;

import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.repository.*;
import java.util.*;

/** The offer and its price are created only after image inference succeeds. */
public final class GenerateMarketOfferUseCase {
    public static final float MIN_CONFIDENCE = 0.80f, MIN_MARGIN = 0.15f;
    private final AuthRepository auth;
    private final CatalogRepository catalog;
    private final Random random;
    private final ComponentRecognizer recognizer;
    public GenerateMarketOfferUseCase(AuthRepository auth, CatalogRepository catalog,
                                      Random random, ComponentRecognizer recognizer) {
        this.auth = auth; this.catalog = catalog; this.random = random; this.recognizer = recognizer;
    }
    public MarketImage selectImage(String ownerId, String previousKey, Rank maximumRank) {
        if (!signedIn(ownerId)) return null;
        List<String> keys = new ArrayList<>();
        for (ComponentCategory category : catalog.getCategories()) {
            for (Component component : catalog.getComponents(category)) {
                if (component.getMarketPrice() != null && component.getMarketPrice() > 0
                        && component.getRank().ordinal() <= maximumRank.ordinal()) keys.add(component.getId());
            }
        }
        if (keys.size() > 1) keys.removeIf(id -> id.equals(previousKey));
        if (keys.isEmpty()) return null;
        return new MarketImage(UUID.randomUUID().toString(), keys.get(random.nextInt(keys.size())));
    }
    public void recognize(String ownerId, MarketImage image, Rank maximumRank, MarketOfferCallback callback) {
        if (!signedIn(ownerId)) { callback.onFailure(GameError.SIGN_IN_REQUIRED); return; }
        Component source = catalog.findComponent(image.getKey());
        if (source == null) { callback.onFailure(GameError.COMPONENT_UNAVAILABLE); return; }
        if (source.getRank().ordinal() > maximumRank.ordinal()) { callback.onFailure(GameError.RANK_LOCKED); return; }
        recognizer.recognize(image, new ComponentRecognizer.Callback() {
            @Override public void onRecognized(ComponentRecognition result) {
                if (!signedIn(ownerId)) { callback.onFailure(GameError.SIGN_IN_REQUIRED); return; }
                if (result == null || !Float.isFinite(result.confidence) || !Float.isFinite(result.margin)
                        || result.confidence < MIN_CONFIDENCE || result.margin < MIN_MARGIN) {
                    callback.onFailure(GameError.RECOGNITION_UNCERTAIN); return;
                }
                Component recognized = catalog.findComponent(result.componentId);
                if (recognized == null) { callback.onFailure(GameError.RECOGNITION_UNCERTAIN); return; }
                // Never mask a higher-rank prediction by choosing a lower-scoring label.
                if (recognized.getRank().ordinal() > maximumRank.ordinal()) { callback.onFailure(GameError.RANK_LOCKED); return; }
                // These are catalog-owned photos. Reject an incorrect SKU instead of silently buying a different item.
                if (!recognized.getId().equals(image.getKey())) { callback.onFailure(GameError.RECOGNITION_UNCERTAIN); return; }
                if (recognized.getMarketPrice() == null || recognized.getMarketPrice() <= 0) {
                    callback.onFailure(GameError.COMPONENT_UNAVAILABLE); return;
                }
                int roll = random.nextInt(20);
                int percent = roll < 10 ? roll - 10 : roll - 9;
                long market = recognized.getMarketPrice();
                long difference = Math.max(1L, Math.round(market * Math.abs(percent) / 100.0));
                long price = percent < 0 ? Math.max(1L, market-difference) : Math.addExact(market,difference);
                callback.onSuccess(new MarketOffer(image.getRequestId(),ownerId,recognized,price));
            }
            @Override public void onFailure() { callback.onFailure(GameError.RECOGNITION_UNAVAILABLE); }
        });
    }
    private boolean signedIn(String ownerId) {
        AuthUser user = auth.getCurrentUser();
        return user != null && user.getId().equals(ownerId);
    }
}
