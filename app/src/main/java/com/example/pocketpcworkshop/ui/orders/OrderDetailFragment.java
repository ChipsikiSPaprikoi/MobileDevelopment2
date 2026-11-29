package com.example.pocketpcworkshop.ui.orders;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.*;
import androidx.core.content.ContextCompat;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.FragmentOrderDetailBinding;
import com.example.pocketpcworkshop.domain.assembly.PcBuild;
import com.example.pocketpcworkshop.domain.game.GameError;
import com.example.pocketpcworkshop.domain.orders.*;
import com.example.pocketpcworkshop.domain.usecase.orders.CheckOrderUseCase;
import com.example.pocketpcworkshop.ui.assembly.AssemblyPresentation;
import com.example.pocketpcworkshop.ui.game.*;
import java.util.*;
public final class OrderDetailFragment extends BaseGameFragment {
    private FragmentOrderDetailBinding binding;private final CheckOrderUseCase check=new CheckOrderUseCase();
    public OrderDetailFragment() { super(R.layout.fragment_order_detail); }
    private String orderId() { return requireArguments().getString("order_id"); }
    @Override public void onViewCreated(@NonNull View view,@Nullable Bundle saved) {
        binding=FragmentOrderDetailBinding.bind(view);binding.screenHeader.navigateBack.setOnClickListener(v->navigator().goBack());
        binding.orderBuildField.setOnClickListener(v->navigator().openBuildPicker(orderId()));
        binding.orderRemoveBuild.setOnClickListener(v->game.chooseOrderBuild(orderId(),null));
        binding.orderAssemble.setOnClickListener(v->navigator().openOrderAssembly(orderId()));
        binding.orderSell.setOnClickListener(v->game.sellOrder(orderId()));binding.orderRetry.setOnClickListener(v->game.reload());
        game.getState().observe(getViewLifecycleOwner(),this::render);
    }
    private void render(PlayerGameState state) {
        if(state==null)return;
        CustomerOrder order=state.player==null?null:state.player.findOrder(orderId());
        binding.screenHeader.screenTitle.setText(order==null?getString(R.string.orders):OrderPresentation.name(requireContext(),order));
        binding.orderProgress.setVisibility(state.loading?View.VISIBLE:View.GONE);
        binding.orderMissing.setVisibility(state.player!=null && order==null?View.VISIBLE:View.GONE);
        binding.orderContent.setVisibility(order==null?View.GONE:View.VISIBLE);
        boolean active=order!=null && !order.isCompleted();
        boolean busy=state.loading||state.buying||state.saving||state.orders.selling;
        boolean unlocked=order!=null && state.player.getProgress().allows(order.getRequirements().getMinimumRank());
        binding.orderAssemble.setVisibility(active?View.VISIBLE:View.GONE);binding.orderSell.setVisibility(active?View.VISIBLE:View.GONE);
        binding.orderAssemble.setEnabled(active && unlocked && !busy);binding.orderBuildField.setEnabled(active && unlocked && !busy);
        binding.orderRemoveBuild.setEnabled(!busy);
        binding.orderSell.setText(state.orders.selling?R.string.order_selling:R.string.order_sell);
        GameError error=state.orders.error!=null?state.orders.error:state.player==null?state.error:null;
        binding.orderError.setVisibility(error!=null?View.VISIBLE:View.GONE);if(error!=null)binding.orderError.setText(GamePresentation.error(error));
        binding.orderRetry.setVisibility(state.player==null && error!=null?View.VISIBLE:View.GONE);
        setSellEnabled(false);
        if(order==null)return;
        OrderPresentation.rows(binding.orderRequirementRows,order);
        PcBuild selected=state.player.findBuild(state.orders.selections.get(orderId()));
        Long payout=null;
        if(order.isCompleted())payout=order.getReceipt().getCoins();
        else if(selected!=null)payout=SalePrice.forMarketValue(selected.getMarketValue());
        binding.orderRewardCoins.setText(payout==null?getString(R.string.order_reward_formula):getString(R.string.price_coins,GamePresentation.coins(payout)));
        binding.orderRewardExp.setText(getString(R.string.order_experience,GamePresentation.coins(order.getExperienceReward())));
        if(order.isCompleted()) {
            binding.orderBuildName.setText(getString(R.string.order_completed_build,getString(R.string.build_number,String.format(java.util.Locale.getDefault(),"%02d",order.getReceipt().getBuildNumber())),order.getReceipt().getBuildRank().getLabel()));
            binding.orderBuildSubtitle.setText(R.string.order_already_completed);binding.orderRemoveBuild.setVisibility(View.GONE);binding.orderValidation.setVisibility(View.GONE);
        } else {
            binding.orderBuildName.setText(selected==null?getString(R.string.order_choose_build):AssemblyPresentation.buildName(requireContext(),selected));
            binding.orderBuildSubtitle.setText(selected==null?getString(R.string.order_choose_hint):getString(R.string.order_build_summary,selected.getRank().getLabel(),GamePresentation.coins(selected.getMarketValue())));
            binding.orderRemoveBuild.setVisibility(selected==null?View.GONE:View.VISIBLE);
            List<OrderIssue> issues=selected==null?new ArrayList<>():new ArrayList<>(check.execute(order,selected));
            if(!unlocked)issues.add(new OrderIssue(OrderIssue.Code.LOCKED));
            boolean valid=selected!=null && issues.isEmpty();
            binding.orderValidation.setVisibility(selected!=null || !unlocked?View.VISIBLE:View.GONE);
            binding.orderValidation.setBackgroundResource(valid?R.drawable.background_offer_card:R.drawable.background_assembly_error);
            binding.orderValidationTitle.setText(valid?R.string.order_valid:R.string.order_invalid);
            binding.orderValidationTitle.setTextColor(ContextCompat.getColor(requireContext(),valid?R.color.workshop_accent:R.color.workshop_error));
            binding.orderValidationMessage.setText(valid?getString(R.string.order_build_summary,selected.getRank().getLabel(),GamePresentation.coins(payout)):OrderPresentation.issues(requireContext(),issues));
            setSellEnabled(valid && !busy);
        }
        if(isResumed() && orderId().equals(state.savedForOrderId) && state.savedBuildId!=null) game.consumeSavedBuild(state.savedBuildId);
        if(isResumed() && orderId().equals(state.orders.completedOrderId)) {
            game.consumeSale(orderId());navigator().openSaleResult(orderId());
        }
    }
    private void setSellEnabled(boolean enabled) {
        binding.orderSell.setEnabled(enabled);
        binding.orderSell.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(requireContext(),enabled?R.color.workshop_accent:R.color.workshop_surface)));
        binding.orderSell.setTextColor(ContextCompat.getColor(requireContext(),enabled?R.color.workshop_on_accent:R.color.workshop_hint));
    }
    @Override public void onResume() { super.onResume();if(binding!=null)render(game.getState().getValue()); }
    @Override public void onDestroyView() { binding=null;super.onDestroyView(); }
}
