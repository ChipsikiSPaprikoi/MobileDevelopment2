package com.example.pocketpcworkshop.domain.usecase.game;

import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.game.MarketOffer;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.repository.*;
import java.util.*;
public final class GenerateMarketOfferUseCase {
    private final AuthRepository auth;
    private final CatalogRepository catalog;
    private final Random random;
    public GenerateMarketOfferUseCase(AuthRepository auth, CatalogRepository catalog, Random random) {
        this.auth = auth; this.catalog = catalog; this.random = random;
    }
    /** Uniform component choice, excluding the previous one when alternatives exist. */
    public MarketOffer execute(String expectedOwnerId, String previousComponentId, Rank maximumRank) {
        AuthUser user = auth.getCurrentUser();
        if (user == null || !user.getId().equals(expectedOwnerId)) return null;
        List<Component> choices = new ArrayList<>();
        for (ComponentCategory category : catalog.getCategories()) {
            for (Component component : catalog.getComponents(category)) {
                if (component.getMarketPrice() != null && component.getMarketPrice() > 0 && component.getRank().ordinal() <= maximumRank.ordinal()) choices.add(component);
            }
        }
        if (choices.size() > 1) choices.removeIf(c -> c.getId().equals(previousComponentId));
        if (choices.isEmpty()) return null;
        Component component = choices.get(random.nextInt(choices.size()));
        int roll = random.nextInt(20);
        int percent = roll < 10 ? roll - 10 : roll - 9; // -10..-1, +1..+10
        long marketPrice = component.getMarketPrice();
        long difference = Math.max(1L, Math.round(marketPrice * Math.abs(percent) / 100.0));
        long price = percent < 0 ? Math.max(1L, marketPrice - difference) : Math.addExact(marketPrice, difference);
        return new MarketOffer(UUID.randomUUID().toString(), user.getId(), component, price);
    }
}
