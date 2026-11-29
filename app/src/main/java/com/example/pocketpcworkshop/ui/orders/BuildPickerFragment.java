package com.example.pocketpcworkshop.ui.orders;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.*;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.FragmentBuildPickerBinding;
import com.example.pocketpcworkshop.ui.builds.BuildAdapter;
import com.example.pocketpcworkshop.ui.game.*;
import java.util.Collections;
public final class BuildPickerFragment extends BaseGameFragment {
    private FragmentBuildPickerBinding binding;
    public BuildPickerFragment() { super(R.layout.fragment_build_picker); }
    @Override public void onViewCreated(@NonNull View view,@Nullable Bundle saved) {
        binding=FragmentBuildPickerBinding.bind(view);bindHeader(binding.screenHeader,R.string.order_choose_build);
        BuildAdapter adapter=new BuildAdapter(id->{String orderId=requireArguments().getString("order_id");if(game.chooseOrderBuild(orderId,id))navigator().returnToOrder(orderId);});
        binding.buildPickerList.setLayoutManager(new LinearLayoutManager(requireContext()));binding.buildPickerList.setAdapter(adapter);
        game.getState().observe(getViewLifecycleOwner(),state->{
            adapter.submitList(state.player==null?Collections.emptyList():state.player.getBuilds());
            binding.buildPickerEmpty.setVisibility(state.player!=null && state.player.getBuilds().isEmpty()?View.VISIBLE:View.GONE);
        });
    }
    @Override public void onDestroyView() { binding.buildPickerList.setAdapter(null);binding=null;super.onDestroyView(); }
}
