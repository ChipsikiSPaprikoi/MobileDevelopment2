package com.example.pocketpcworkshop.ui.orders;

import com.example.pocketpcworkshop.domain.game.GameError;
import java.util.*;
/** Immutable UI selection state; owned builds remain in the repository until sale. */
public final class OrderFlowState {
    public final Map<String,String> selections;
    public final boolean selling;
    public final GameError error;
    public final String completedOrderId;
    public OrderFlowState(Map<String,String> selections,boolean selling,GameError error,String completedOrderId) {
        this.selections=Collections.unmodifiableMap(new HashMap<>(selections));
        this.selling=selling;this.error=error;this.completedOrderId=completedOrderId;
    }
}
