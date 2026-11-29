package com.example.pocketpcworkshop.ui.orders;

import android.view.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.ItemOrderBinding;
import com.example.pocketpcworkshop.domain.orders.CustomerOrder;
import com.example.pocketpcworkshop.ui.game.GamePresentation;
import java.util.function.Consumer;
public final class OrderAdapter extends ListAdapter<CustomerOrder,OrderAdapter.Holder> {
    private final Consumer<String> click;
    public OrderAdapter(Consumer<String> click) {
        super(new DiffUtil.ItemCallback<CustomerOrder>() {
            @Override public boolean areItemsTheSame(@NonNull CustomerOrder a,@NonNull CustomerOrder b) { return a.getOwnerId().equals(b.getOwnerId()) && a.getId().equals(b.getId()); }
            @Override public boolean areContentsTheSame(@NonNull CustomerOrder a,@NonNull CustomerOrder b) { return areItemsTheSame(a,b) && a.isCompleted()==b.isCompleted(); }
        });this.click=click;setStateRestorationPolicy(StateRestorationPolicy.PREVENT_WHEN_EMPTY);
    }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent,int type) { return new Holder(ItemOrderBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false)); }
    @Override public void onBindViewHolder(@NonNull Holder holder,int position) {
        CustomerOrder order=getItem(position);ItemOrderBinding b=holder.binding;android.content.Context c=b.getRoot().getContext();
        b.orderTitle.setText(OrderPresentation.name(c,order));b.orderIndicator.setText(order.isCompleted()?"✓":c.getString(R.string.chevron));
        b.orderSubtitle.setText(order.isCompleted()?c.getString(R.string.order_history_summary,GamePresentation.coins(order.getReceipt().getCoins()),GamePresentation.coins(order.getExperienceReward())):
                c.getString(R.string.order_active_summary,OrderPresentation.summary(c,order),GamePresentation.coins(order.getExperienceReward())));
        b.getRoot().setOnClickListener(v->click.accept(order.getId()));
    }
    static final class Holder extends RecyclerView.ViewHolder { final ItemOrderBinding binding;Holder(ItemOrderBinding b) { super(b.getRoot());binding=b; } }
}
