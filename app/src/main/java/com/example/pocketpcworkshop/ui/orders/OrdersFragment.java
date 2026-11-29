package com.example.pocketpcworkshop.ui.orders;

import android.os.Bundle;
import android.view.View;
import android.content.res.ColorStateList;
import androidx.annotation.*;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.FragmentOrdersBinding;
import com.example.pocketpcworkshop.domain.orders.CustomerOrder;
import com.example.pocketpcworkshop.ui.game.*;
import java.util.*;
public final class OrdersFragment extends BaseGameFragment {
    private FragmentOrdersBinding binding;private OrderAdapter adapter;private boolean completed;
    public OrdersFragment() { super(R.layout.fragment_orders); }
    @Override public void onCreate(@Nullable Bundle saved) { super.onCreate(saved);completed=saved!=null && saved.getBoolean("completed_tab"); }
    @Override public void onViewCreated(@NonNull View view,@Nullable Bundle saved) {
        binding=FragmentOrdersBinding.bind(view);adapter=new OrderAdapter(id->navigator().openOrder(id));
        binding.ordersList.setLayoutManager(new LinearLayoutManager(requireContext()));binding.ordersList.setAdapter(adapter);
        binding.ordersAvailable.setOnClickListener(v->{completed=false;render(game.getState().getValue());});
        binding.ordersCompleted.setOnClickListener(v->{completed=true;render(game.getState().getValue());});
        binding.ordersRetry.setOnClickListener(v->game.reload());
        game.getState().observe(getViewLifecycleOwner(),this::render);
    }
    private void render(PlayerGameState state) {
        if(state==null)return;
        com.google.android.material.button.MaterialButton[] tabs={binding.ordersAvailable,binding.ordersCompleted};
        for(int i=0;i<tabs.length;i++) {
            boolean selected=completed==(i==1);tabs[i].setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(),selected?R.color.workshop_rank_background:R.color.workshop_surface)));
            tabs[i].setTextColor(ContextCompat.getColor(requireContext(),selected?R.color.workshop_accent:R.color.workshop_secondary));tabs[i].setSelected(selected);
        }
        List<CustomerOrder> items=new ArrayList<>();
        if(state.player!=null) for(CustomerOrder order:state.player.getOrders()) if(order.isCompleted()==completed && (completed || state.player.getProgress().allows(order.getRequirements().getMinimumRank()))) items.add(order);
        if(completed) items.sort(Comparator.comparingLong((CustomerOrder o)->o.getReceipt().getCompletedAt()).reversed());
        adapter.submitList(items);binding.ordersEmpty.setVisibility(state.player!=null && items.isEmpty()?View.VISIBLE:View.GONE);
        binding.ordersProgress.setVisibility(state.loading?View.VISIBLE:View.GONE);
        binding.ordersError.setVisibility(state.error!=null && state.player==null?View.VISIBLE:View.GONE);
        binding.ordersRetry.setVisibility(binding.ordersError.getVisibility());
        if(state.error!=null)binding.ordersError.setText(GamePresentation.error(state.error));
    }
    @Override public void onSaveInstanceState(@NonNull Bundle out) { super.onSaveInstanceState(out);out.putBoolean("completed_tab",completed); }
    @Override public void onDestroyView() { binding.ordersList.setAdapter(null);adapter=null;binding=null;super.onDestroyView(); }
}
