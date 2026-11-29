package com.example.pocketpcworkshop.domain.orders;

import com.example.pocketpcworkshop.domain.assembly.*;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.usecase.orders.CheckOrderUseCase;
import com.example.pocketpcworkshop.testing.BuildTestParts;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class OrderRulesTest {
    private PcBuild build(String owner) { return new PcBuild("pc",owner,1,1,Rank.B,BuildTestParts.owned(BuildTestParts.compatible())); }
    private CustomerOrder order(OrderRequirements req) { return new CustomerOrder("order","a",1,req,60,null); }
    @Test public void fivePercentIsRoundedOnceAndBudgetIncludesMarkup() {
        assertEquals(105,SalePrice.forMarketValue(100));assertEquals(9,SalePrice.forMarketValue(9));assertEquals(11,SalePrice.forMarketValue(10));assertEquals(12,SalePrice.forMarketValue(11));
        PcBuild build=build("a");long price=SalePrice.forMarketValue(build.getMarketValue());
        assertTrue(new CheckOrderUseCase().execute(order(new OrderRequirements(Rank.C,price,null,null,null,Collections.emptyMap())),build).isEmpty());
        List<OrderIssue> fail=new CheckOrderUseCase().execute(order(new OrderRequirements(Rank.C,price-1,null,null,null,Collections.emptyMap())),build);
        assertEquals(OrderIssue.Code.BUDGET,fail.get(0).getCode());
    }
    @Test public void allOptionalRequirementsAreCheckedAndHigherBuildRankIsAllowed() {
        PcBuild build=build("a");
        assertTrue(new CheckOrderUseCase().execute(order(new OrderRequirements(Rank.C,null,16,500,OrderRequirements.StorageKind.SSD,Collections.emptyMap())),build).isEmpty());
        List<OrderIssue> issues=new CheckOrderUseCase().execute(order(new OrderRequirements(Rank.A,1L,128,2000,OrderRequirements.StorageKind.HDD,Collections.emptyMap())),build);
        assertEquals(5,issues.size());
        assertEquals(OrderIssue.Code.RANK,issues.get(0).getCode());
    }
    @Test public void aDifferentAccountCannotSubmitTheBuild() {
        List<OrderIssue> issues=new CheckOrderUseCase().execute(order(new OrderRequirements(Rank.C,null,null,null,null,Collections.emptyMap())),build("b"));
        assertEquals(OrderIssue.Code.UNAVAILABLE,issues.get(0).getCode());
    }
}
