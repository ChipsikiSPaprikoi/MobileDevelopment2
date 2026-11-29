package com.example.pocketpcworkshop.ui.orders;

import androidx.lifecycle.SavedStateHandle;
import com.example.pocketpcworkshop.domain.game.PlayerSnapshot;
import com.example.pocketpcworkshop.domain.orders.CustomerOrder;
import java.util.*;
/** UID-bound restoration of choices, without reserving or transferring a PC. */
public final class OrderSelections {
    private final SavedStateHandle saved;
    private final Map<String,String> choices=new HashMap<>();
    private String owner;
    public OrderSelections(SavedStateHandle saved) { this.saved=saved; }
    public void changeUser(String uid) {
        choices.clear(); owner=uid;
        if (uid!=null && uid.equals(saved.get("orders_owner"))) {
            ArrayList<String> restored=saved.get("orders_choices");
            if (restored!=null) for (String entry:restored) {
                int split=entry.indexOf(':');
                if (split>0) choices.put(entry.substring(0,split),entry.substring(split+1));
            }
        }
        persist();
    }
    public void choose(String orderId,String buildId) {
        if (buildId==null) choices.remove(orderId); else choices.put(orderId,buildId);
        persist();
    }
    public Map<String,String> snapshot() { return new HashMap<>(choices); }
    public void reconcile(PlayerSnapshot player) {
        choices.entrySet().removeIf(entry -> {
            CustomerOrder order=player.findOrder(entry.getKey());
            return order==null || order.isCompleted() || player.findBuild(entry.getValue())==null;
        });
        persist();
    }
    private void persist() {
        ArrayList<String> values=new ArrayList<>();choices.forEach((order,build)->values.add(order+":"+build));
        saved.set("orders_owner",owner);saved.set("orders_choices",values);
    }
}
