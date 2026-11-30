package com.example.pocketpcworkshop.domain.game;

import java.util.Objects;

/** Image-stage token. The key locates a photo; it is never used as a model prediction. */
public final class MarketImage {
    private final String requestId, key;
    public MarketImage(String requestId, String key) {
        this.requestId = Objects.requireNonNull(requestId); this.key = Objects.requireNonNull(key);
    }
    public String getRequestId() { return requestId; }
    public String getKey() { return key; }
}
