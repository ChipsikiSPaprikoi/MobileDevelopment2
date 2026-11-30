package com.example.pocketpcworkshop.domain.game;

public final class ComponentRecognition {
    public final String componentId;
    public final float confidence, margin;
    public ComponentRecognition(String componentId, float confidence, float margin) {
        this.componentId = componentId; this.confidence = confidence; this.margin = margin;
    }
}
