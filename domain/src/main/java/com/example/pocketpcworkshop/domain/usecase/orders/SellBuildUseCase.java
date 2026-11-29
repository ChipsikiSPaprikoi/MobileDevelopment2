package com.example.pocketpcworkshop.domain.usecase.orders;

import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.assembly.PcBuild;
import com.example.pocketpcworkshop.domain.game.*;
import com.example.pocketpcworkshop.domain.orders.*;
import com.example.pocketpcworkshop.domain.repository.*;
public final class SellBuildUseCase {
    private final AuthRepository auth;
    private final GameRepository game;
    private final CheckOrderUseCase check;
    public SellBuildUseCase(AuthRepository auth,GameRepository game,CheckOrderUseCase check) { this.auth=auth;this.game=game;this.check=check; }
    public void execute(PlayerSnapshot player,String orderId,String buildId,GameCallback callback) {
        AuthUser user=auth.getCurrentUser();
        if (user==null || player==null || !user.getId().equals(player.getOwnerId())) { callback.onFailure(GameError.SIGN_IN_REQUIRED); return; }
        CustomerOrder order=player.findOrder(orderId);
        if (order==null) { callback.onFailure(GameError.ORDER_UNAVAILABLE); return; }
        if (order.isCompleted()) {
            if (order.getReceipt().getBuildId().equals(buildId)) game.sellBuild(new SaleCommand(user.getId(),orderId,buildId),callback);
            else callback.onFailure(GameError.ORDER_COMPLETED);
            return;
        }
        if (!player.getProgress().allows(order.getRequirements().getMinimumRank())) { callback.onFailure(GameError.RANK_LOCKED); return; }
        PcBuild build=player.findBuild(buildId);
        if (build==null) { callback.onFailure(GameError.BUILD_UNAVAILABLE); return; }
        if (!check.execute(order,build).isEmpty()) { callback.onFailure(GameError.ORDER_REQUIREMENTS); return; }
        game.sellBuild(new SaleCommand(user.getId(),orderId,buildId),callback);
    }
}
