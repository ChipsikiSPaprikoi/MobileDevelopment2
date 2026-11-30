package com.example.pocketpcworkshop.ui.market;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.*;
import androidx.core.view.ViewCompat;
import java.util.Objects;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.FragmentMarketplaceBinding;
import com.example.pocketpcworkshop.domain.game.MarketOffer;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.ui.catalog.CatalogResources;
import com.example.pocketpcworkshop.ui.catalog.ComponentImages;
import com.example.pocketpcworkshop.ui.game.*;

public final class MarketplaceFragment extends BaseGameFragment {
    private FragmentMarketplaceBinding binding;
    private String shownOfferId;
    private String shownOwnerId;
    private com.example.pocketpcworkshop.domain.game.GameError shownError;
    public MarketplaceFragment() { super(R.layout.fragment_marketplace); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentMarketplaceBinding.bind(view);
        binding.marketSwipe.bind(binding.marketScroll, binding.offerContent, new OfferSwipeLayout.Listener() {
            @Override public void onNextOffer() { game.nextOffer(); }
            @Override public void onTransitionChanged() {
                if (binding != null) render(game.getState().getValue());
            }
        });
        ViewCompat.addAccessibilityAction(binding.marketSwipe, getString(R.string.game_next_offer),
                (target, arguments) -> binding != null && binding.marketSwipe.showNextOffer());
        binding.buyComponent.setOnClickListener(v -> game.buyOffer());
        binding.marketRetry.setOnClickListener(v -> game.retryMarket());
        render(game.getState().getValue());
        game.getState().observe(getViewLifecycleOwner(), this::render);
    }
    private void render(PlayerGameState state) {
        if (state == null) return;
        if (!Objects.equals(shownOwnerId, state.ownerId)) {
            binding.marketSwipe.cancelTransition();
            shownOwnerId = state.ownerId;
        }
        binding.marketSwipe.setSwipeEnabled(state.marketImage != null && state.ownerId != null && !state.loading && (!state.recognizing || binding.marketSwipe.isTransitioning()) && !state.buying && !(state.saving || state.orders.selling));
        binding.marketProgress.setVisibility(state.loading ? View.VISIBLE : View.GONE);
        binding.marketError.setVisibility(state.error == null ? View.GONE : View.VISIBLE);
        if (state.error != null) binding.marketError.setText(GamePresentation.error(state.error));
        if (state.error != null && state.error != shownError) binding.marketScroll.post(() -> {
            if (binding != null) binding.marketScroll.smoothScrollTo(0, 0);
        });
        shownError = state.error;
        binding.marketRetry.setVisibility(state.error != null && (state.player == null || state.offer == null) && !state.recognizing ? View.VISIBLE : View.GONE);
        binding.recognitionStatus.setVisibility(state.recognizing ? View.VISIBLE : View.GONE);
        binding.marketSwipeHint.setVisibility(state.recognizing ? View.GONE : View.VISIBLE);
        MarketOffer offer = state.offer;
        binding.offerDetails.setVisibility(offer != null && !state.recognizing ? View.VISIBLE : View.GONE);
        binding.offerContent.setVisibility(state.marketImage == null ? View.GONE : View.VISIBLE);
        if (state.marketImage == null) { shownOfferId = null; return; }
        if (!state.marketImage.getRequestId().equals(shownOfferId)) {
            if (shownOfferId != null) binding.marketScroll.scrollTo(0, 0);
            shownOfferId = state.marketImage.getRequestId();
            binding.marketIllustration.setImageResource(ComponentImages.photo(state.marketImage.getKey()));
        }
        if (offer == null) return;
        Component component = offer.getComponent();
        binding.offerName.setText(component.getName());
        binding.offerRank.setText(component.getRank().getLabel());
        binding.offerDescription.setText(getString(R.string.catalog_summary,
                getString(CatalogResources.categoryName(component.getCategory())), component.getManufacturer()));
        binding.marketPrice.setText(CatalogResources.price(requireContext(), component.getMarketPrice()));
        binding.offerPrice.setText(CatalogResources.price(requireContext(), offer.getPrice()));
        binding.buyComponent.setText(state.buying ? getString(R.string.game_buying) : getString(R.string.game_buy_for, GamePresentation.coins(offer.getPrice())));
        binding.buyComponent.setEnabled(!state.buying && !state.loading && !(state.saving || state.orders.selling) && !binding.marketSwipe.isTransitioning());
        binding.buyComponent.setVisibility(state.purchased ? View.GONE : View.VISIBLE);
        binding.purchaseSuccess.setVisibility(state.purchased ? View.VISIBLE : View.GONE);
        binding.purchaseDescription.setText(getString(R.string.game_purchase_description, component.getName()));
    }
    @Override public void onDestroyView() {
        binding.marketSwipe.cancelTransition();
        binding = null; shownOfferId = null; shownOwnerId = null; shownError = null;
        super.onDestroyView();
    }
}
