package com.example.pocketpcworkshop.data.game;

import com.example.pocketpcworkshop.domain.assembly.PcBuild;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.orders.*;
import com.example.pocketpcworkshop.domain.progression.*;
import com.example.pocketpcworkshop.domain.usecase.orders.*;
import java.util.*;
import com.example.pocketpcworkshop.data.catalog.CatalogPriceBook;
import com.example.pocketpcworkshop.domain.model.Rank;
/** Runs only inside the repository's database transaction. */
final class OrderStore {
    private final PlayerDao dao;
    private final PlayerSnapshotMapper mapper;
    private final GenerateOrderUseCase generate;
    OrderStore(PlayerDao dao,PlayerSnapshotMapper mapper,GenerateOrderUseCase generate) { this.dao=dao;this.mapper=mapper;this.generate=generate; }
    void ensurePool(String ownerId) {
        PlayerDao.Snapshot raw=dao.load(ownerId);
        if (raw.player.priceBookVersion != CatalogPriceBook.VERSION) {
            for (CustomerOrderEntity row : raw.orders) {
                if (row.completedAt == 0 && row.budget != null) {
                    row.budget = generate.budgetForRank(Rank.valueOf(row.requiredRank));
                    dao.updateOrder(row);
                }
            }
            dao.updatePriceBookVersion(ownerId, CatalogPriceBook.VERSION);
            raw = dao.load(ownerId);
        }
        List<CustomerOrder> active=new ArrayList<>();
        for(CustomerOrder order:mapper.mapOrders(raw)) if(!order.isCompleted()) active.add(order);
        // Update already-issued active orders without changing past payouts or player EXP.
        Map<String,Long> rewards = new HashMap<>();
        for (CustomerOrder order : active) rewards.put(order.getId(), order.getExperienceReward());
        for (CustomerOrderEntity row : raw.orders) {
            Long reward = rewards.get(row.orderId);
            if (reward != null && row.experienceReward != reward) {
                row.experienceReward = reward;
                dao.updateOrder(row);
            }
        }
        PlayerProgress progress=new PlayerProgress(raw.player.experience);
        while(active.size()<ProgressionRules.ACTIVE_ORDER_COUNT) {
            CustomerOrder order=generate.execute(ownerId,dao.nextOrderNumber(ownerId),progress,active);
            OrderRequirements req=order.getRequirements();
            CustomerOrderEntity row=new CustomerOrderEntity(ownerId,order.getId(),order.getNumber(),req.getMinimumRank().name(),order.getExperienceReward());
            row.budget=req.getBudget();row.minimumRamGb=req.getMinimumRamGb();row.minimumStorageGb=req.getMinimumStorageGb();
            row.storageKind=req.getStorageKind()==null?null:req.getStorageKind().name();
            dao.insertOrder(row);
            req.getComponents().forEach((slot,part) -> dao.insertOrderPart(new OrderPartEntity(ownerId,order.getId(),slot.name(),part.getId())));
            active.add(order);
        }
    }
    PlayerDao.Snapshot sell(SaleCommand command) {
        ensurePool(command.getOwnerId());
        PlayerDao.Snapshot raw=dao.load(command.getOwnerId());
        PlayerSnapshot player=mapper.map(raw);
        CustomerOrder order=player.findOrder(command.getOrderId());
        if(order==null) throw new GameRuleException(GameError.ORDER_UNAVAILABLE);
        if(order.isCompleted()) {
            if(order.getReceipt().getBuildId().equals(command.getBuildId())) return raw;
            throw new GameRuleException(GameError.ORDER_COMPLETED);
        }
        if(!player.getProgress().allows(order.getRequirements().getMinimumRank())) throw new GameRuleException(GameError.RANK_LOCKED);
        PcBuild build=player.findBuild(command.getBuildId());
        if(build==null) throw new GameRuleException(GameError.BUILD_UNAVAILABLE);
        if(!new CheckOrderUseCase().execute(order,build).isEmpty()) throw new GameRuleException(GameError.ORDER_REQUIREMENTS);
        long market=build.getMarketValue(),coins=SalePrice.forMarketValue(market);
        long balance=Math.addExact(player.getBalance(),coins),experience=Math.addExact(player.getProgress().getTotalExperience(),order.getExperienceReward());
        CustomerOrderEntity record=null;
        for(CustomerOrderEntity row:raw.orders) if(row.orderId.equals(order.getId())) { record=row;break; }
        if(record==null) throw new GameRuleException(GameError.ORDER_UNAVAILABLE);
        record.experienceReward = order.getExperienceReward();
        record.soldBuildId=build.getId();record.soldBuildNumber=build.getNumber();record.soldBuildRank=build.getRank().name();
        record.marketValue=market;record.coins=coins;record.experienceBefore=player.getProgress().getTotalExperience();record.completedAt=System.currentTimeMillis();
        if(dao.markBuildSold(player.getOwnerId(),build.getId(),order.getId())!=1) throw new GameRuleException(GameError.BUILD_UNAVAILABLE);
        dao.updateOrder(record);
        if(dao.updateProgress(player.getOwnerId(),balance,experience)!=1) throw new GameRuleException(GameError.STORAGE);
        return dao.load(player.getOwnerId());
    }
}
