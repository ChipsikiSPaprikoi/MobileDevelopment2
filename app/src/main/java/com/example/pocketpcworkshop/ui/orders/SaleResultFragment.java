package com.example.pocketpcworkshop.ui.orders;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.*;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.FragmentSaleResultBinding;
import com.example.pocketpcworkshop.domain.orders.*;
import com.example.pocketpcworkshop.domain.progression.PlayerProgress;
import com.example.pocketpcworkshop.ui.game.*;
public final class SaleResultFragment extends BaseGameFragment {
    private FragmentSaleResultBinding binding;
    public SaleResultFragment() { super(R.layout.fragment_sale_result); }
    @Override public void onViewCreated(@NonNull View view,@Nullable Bundle saved) {
        binding=FragmentSaleResultBinding.bind(view);bindHeader(binding.screenHeader,R.string.sale_complete);
        binding.saleProfile.setOnClickListener(v->navigator().openProfile());binding.saleOrders.setOnClickListener(v->navigator().goBack());
        game.getState().observe(getViewLifecycleOwner(),state->{
            CustomerOrder order=state.player==null?null:state.player.findOrder(requireArguments().getString("order_id"));
            boolean found=order!=null && order.isCompleted();
            binding.saleContent.setVisibility(found?View.VISIBLE:View.GONE);binding.saleMissing.setVisibility(!found && !state.loading?View.VISIBLE:View.GONE);
            if(!found)return;
            OrderReceipt receipt=order.getReceipt();
            binding.saleHistory.setText(getString(R.string.sale_saved_history,order.getNumber()));
            binding.saleCoins.setText(getString(R.string.sale_coins,GamePresentation.coins(receipt.getCoins())));
            binding.saleExp.setText(getString(R.string.order_experience,GamePresentation.coins(receipt.getExperience())));
            PlayerProgress before=new PlayerProgress(receipt.getExperienceBefore()),after=new PlayerProgress(Math.addExact(receipt.getExperienceBefore(),receipt.getExperience()));
            boolean levelUp=after.getLevel()>before.getLevel();binding.saleLevelUp.setVisibility(levelUp?View.VISIBLE:View.GONE);
            String message=getString(R.string.sale_level_up,after.getLevel());
            if(after.getUnlockedRank()!=before.getUnlockedRank())message+="\n"+getString(R.string.sale_unlock_rank,after.getUnlockedRank().getLabel());
            binding.saleLevelUp.setText(message);
        });
    }
    @Override public void onDestroyView() { binding=null;super.onDestroyView(); }
}
