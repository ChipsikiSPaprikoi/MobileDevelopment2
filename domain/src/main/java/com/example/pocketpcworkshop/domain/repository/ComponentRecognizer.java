package com.example.pocketpcworkshop.domain.repository;

import com.example.pocketpcworkshop.domain.game.ComponentRecognition;
import com.example.pocketpcworkshop.domain.game.MarketImage;

public interface ComponentRecognizer {
    interface Callback {
        void onRecognized(ComponentRecognition result);
        void onFailure();
    }
    /** Implementations feed pixels to a model; callbacks may arrive on a worker thread. */
    void recognize(MarketImage image, Callback callback);
}
