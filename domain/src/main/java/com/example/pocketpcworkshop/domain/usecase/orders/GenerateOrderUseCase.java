package com.example.pocketpcworkshop.domain.usecase.orders;

import com.example.pocketpcworkshop.domain.orders.*;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.hardware.*;
import com.example.pocketpcworkshop.domain.progression.*;
import java.util.*;
public final class GenerateOrderUseCase {
    private final Map<Rank,OrderTemplate> templates = new EnumMap<>(Rank.class);
    private final Random random;
    public GenerateOrderUseCase(List<OrderTemplate> templates, Random random) {
        for (OrderTemplate template:templates) this.templates.put(template.getRank(),template);
        for (Rank rank:Rank.values()) if (!this.templates.containsKey(rank)) throw new IllegalArgumentException("Missing order template: "+rank);
        this.random = random;
    }
    /** Client budget based on a feasible reference PC and a 20% allowance. */
    public long budgetForRank(Rank rank) {
        long price = SalePrice.forMarketValue(templates.get(rank).getMarketValue());
        return ((price + price / 5 + 999) / 1000) * 1000;
    }
    public CustomerOrder execute(String ownerId, long number, PlayerProgress progress, List<CustomerOrder> active) {
        Rank maximum = progress.getUnlockedRank();
        boolean needsCurrent = active.stream().noneMatch(o -> !o.isCompleted() && o.getRequirements().getMinimumRank() == maximum);
        Rank rank = needsCurrent ? maximum : Rank.values()[random.nextInt(maximum.ordinal()+1)];
        OrderTemplate template = templates.get(rank);
        Long budget = null; Integer ram = null, storage = null; OrderRequirements.StorageKind kind = null;
        Map<ComponentCategory,Component> requested = new EnumMap<>(ComponentCategory.class);
        int variant = (int)((number-1)%5);
        if (variant==1 || variant==3) ram=(int)template.getParts().get(ComponentCategory.RAM).getHardware().number(Metric.RAM_GB);
        if (variant==2) {
            storage=(int)template.getParts().get(ComponentCategory.STORAGE).getHardware().number(Metric.STORAGE_GB);
            kind=OrderRequirements.StorageKind.SSD;
        }
        if (variant==3) {
            ComponentCategory slot=random.nextBoolean()?ComponentCategory.CPU:ComponentCategory.GPU;
            requested.put(slot,template.getParts().get(slot));
        }
        if (variant==4) {
            budget=budgetForRank(rank);
        }
        OrderRequirements requirements = new OrderRequirements(rank,budget,ram,storage,kind,requested);
        return new CustomerOrder(UUID.randomUUID().toString(),ownerId,number,requirements,
                ProgressionRules.experienceReward(requirements),null);
    }
}
