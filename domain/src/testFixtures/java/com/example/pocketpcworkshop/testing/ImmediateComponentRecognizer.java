package com.example.pocketpcworkshop.testing;

import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.repository.ComponentRecognizer;

/** Test fixture only; production always runs the packaged TensorFlow Lite model. */
public final class ImmediateComponentRecognizer implements ComponentRecognizer {
    @Override public void recognize(MarketImage image, Callback callback) {
        callback.onRecognized(new ComponentRecognition(image.getKey(),1f,1f));
    }
    public static MarketOffer offer(com.example.pocketpcworkshop.domain.usecase.game.GenerateMarketOfferUseCase generator,
                                    String ownerId,String previous,com.example.pocketpcworkshop.domain.model.Rank rank) {
        MarketImage image = generator.selectImage(ownerId,previous,rank);
        if (image == null) return null;
        MarketOffer[] result = {null};
        generator.recognize(ownerId,image,rank,new MarketOfferCallback() {
            @Override public void onSuccess(MarketOffer offer) { result[0] = offer; }
            @Override public void onFailure(GameError error) { throw new AssertionError(error); }
        });
        return result[0];
    }
}
