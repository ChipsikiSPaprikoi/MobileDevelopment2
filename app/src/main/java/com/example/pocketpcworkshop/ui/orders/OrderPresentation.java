package com.example.pocketpcworkshop.ui.orders;

import android.content.Context;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.databinding.ItemComponentAttributeBinding;
import com.example.pocketpcworkshop.domain.orders.*;
import com.example.pocketpcworkshop.ui.assembly.AssemblyPresentation;
import com.example.pocketpcworkshop.ui.game.GamePresentation;
import java.util.*;
public final class OrderPresentation {
    private OrderPresentation() { }
    public static String name(Context context,CustomerOrder order) { return context.getString(R.string.order_name,order.getNumber()); }
    public static String summary(Context context,CustomerOrder order) {
        OrderRequirements req=order.getRequirements();
        List<String> parts=new ArrayList<>();parts.add(context.getString(R.string.order_rank_min,req.getMinimumRank().getLabel()));
        if (req.getMinimumRamGb()!=null) parts.add(context.getString(R.string.order_gb_min,req.getMinimumRamGb())+" RAM");
        if (req.getMinimumStorageGb()!=null) parts.add((req.getStorageKind()==null?"SSD/HDD":req.getStorageKind().name())+" · "+context.getString(R.string.order_gb_min,req.getMinimumStorageGb()));
        if (req.getBudget()!=null) parts.add(context.getString(R.string.order_budget_value,GamePresentation.coins(req.getBudget())));
        req.getComponents().forEach((slot,component)->parts.add(component.getName()));
        return String.join(" · ",parts);
    }
    public static void rows(LinearLayout parent,CustomerOrder order) {
        parent.removeAllViews();Context c=parent.getContext();OrderRequirements req=order.getRequirements();
        row(parent,c.getString(R.string.order_rank_label),c.getString(R.string.order_rank_value,req.getMinimumRank().getLabel()));
        if(req.getMinimumRamGb()!=null) row(parent,c.getString(R.string.order_ram_label),c.getString(R.string.order_gb_min,req.getMinimumRamGb()));
        if(req.getMinimumStorageGb()!=null || req.getStorageKind()!=null) row(parent,c.getString(R.string.order_storage_label),
                (req.getStorageKind()==null?"SSD/HDD":req.getStorageKind().name())+(req.getMinimumStorageGb()==null?"":" · "+c.getString(R.string.order_gb_min,req.getMinimumStorageGb())));
        if(req.getBudget()!=null) row(parent,c.getString(R.string.order_budget_label),c.getString(R.string.order_budget_value,GamePresentation.coins(req.getBudget())));
        req.getComponents().forEach((slot,component)->row(parent,c.getString(AssemblyPresentation.slotName(slot)),component.getName()));
    }
    public static void row(LinearLayout parent,String name,String value) {
        ItemComponentAttributeBinding row=ItemComponentAttributeBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false);
        row.attributeName.setText(name);row.attributeValue.setText(value);parent.addView(row.getRoot());
    }
    public static String issues(Context context,List<OrderIssue> issues) {
        List<String> messages=new ArrayList<>();
        for(OrderIssue issue:issues) {
            List<String> v=issue.getValues();
            switch(issue.getCode()) {
                case RANK: messages.add(context.getString(R.string.order_issue_rank,v.get(0),v.get(1)));break;
                case BUDGET: messages.add(context.getString(R.string.order_issue_budget,GamePresentation.coins(Long.parseLong(v.get(1))),GamePresentation.coins(Long.parseLong(v.get(0)))));break;
                case RAM: messages.add(context.getString(R.string.order_issue_ram,v.get(0),v.get(1)));break;
                case STORAGE_CAPACITY: messages.add(context.getString(R.string.order_issue_storage,v.get(0),v.get(1)));break;
                case STORAGE_KIND: messages.add(context.getString(R.string.order_issue_storage_kind,v.get(0)));break;
                case COMPONENT: messages.add(context.getString(R.string.order_issue_component,v.get(0),v.get(1)));break;
                case LOCKED: messages.add(context.getString(R.string.order_locked));break;
                default: messages.add(context.getString(R.string.order_build_unavailable));
            }
        }
        return String.join("\n",messages);
    }
}
