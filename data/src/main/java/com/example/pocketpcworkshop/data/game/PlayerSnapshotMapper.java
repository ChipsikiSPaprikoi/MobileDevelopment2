package com.example.pocketpcworkshop.data.game;

import com.example.pocketpcworkshop.domain.assembly.PcBuild;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.orders.*;
import com.example.pocketpcworkshop.domain.progression.PlayerProgress;
import com.example.pocketpcworkshop.domain.progression.ProgressionRules;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import java.util.*;
final class PlayerSnapshotMapper {
    private final CatalogRepository catalog;
    PlayerSnapshotMapper(CatalogRepository catalog) { this.catalog=catalog; }
    private Component component(String id) {
        Component part=catalog.findComponent(id);
        if(part==null) throw new IllegalStateException("Missing stored catalog component: "+id);
        return part;
    }
    PlayerSnapshot map(PlayerDao.Snapshot stored) {
        List<OwnedComponent> inventory=new ArrayList<>();
        for(InventoryEntity row:stored.inventory) inventory.add(new OwnedComponent(row.offerId,component(row.componentId),row.paidPrice,row.purchasedAt));
        Map<String,Map<ComponentCategory,OwnedComponent>> grouped=new HashMap<>();
        for(StoredBuildPart row:stored.buildParts) grouped.computeIfAbsent(row.buildId,id -> new EnumMap<>(ComponentCategory.class))
                .put(ComponentCategory.valueOf(row.category),new OwnedComponent(row.offerId,component(row.componentId),row.paidPrice,row.purchasedAt));
        List<PcBuild> builds=new ArrayList<>();
        for(SavedBuildEntity row:stored.builds) {
            Map<ComponentCategory,OwnedComponent> parts=grouped.get(row.buildId);
            if(parts==null || parts.size()!=9) throw new IllegalStateException("Incomplete saved build");
            builds.add(new PcBuild(row.buildId,row.ownerId,row.number,row.createdAt,Rank.valueOf(row.rank),parts));
        }
        List<CustomerOrder> orders=mapOrders(stored);
        return new PlayerSnapshot(stored.player.ownerId,stored.player.balance,inventory,builds,new PlayerProgress(stored.player.experience),orders);
    }
    List<CustomerOrder> mapOrders(PlayerDao.Snapshot stored) {
        List<CustomerOrder> orders=new ArrayList<>();
        Map<String,Map<ComponentCategory,Component>> requested=new HashMap<>();
        for(OrderPartEntity part:stored.requiredParts) requested.computeIfAbsent(part.orderId,id -> new EnumMap<>(ComponentCategory.class))
                .put(ComponentCategory.valueOf(part.category),component(part.componentId));
        for(CustomerOrderEntity row:stored.orders) {
            OrderRequirements req=new OrderRequirements(Rank.valueOf(row.requiredRank),row.budget,row.minimumRamGb,row.minimumStorageGb,
                    row.storageKind==null?null:OrderRequirements.StorageKind.valueOf(row.storageKind),requested.getOrDefault(row.orderId,Collections.emptyMap()));
            OrderReceipt receipt=row.completedAt==0?null:new OrderReceipt(Objects.requireNonNull(row.soldBuildId),row.soldBuildNumber,
                    Rank.valueOf(Objects.requireNonNull(row.soldBuildRank)),row.marketValue,row.coins,row.experienceReward,row.experienceBefore,row.completedAt);
            // Active orders follow current rules; completed rewards are immutable history.
            long reward = receipt == null ? ProgressionRules.experienceReward(req) : row.experienceReward;
            orders.add(new CustomerOrder(row.orderId,row.ownerId,row.number,req,reward,receipt));
        }
        return orders;
    }
}
