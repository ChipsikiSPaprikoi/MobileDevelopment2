package com.example.pocketpcworkshop.data.orders;

import com.example.pocketpcworkshop.data.catalog.*;
import com.example.pocketpcworkshop.domain.assembly.PcBuild;
import com.example.pocketpcworkshop.domain.game.OwnedComponent;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.orders.*;
import com.example.pocketpcworkshop.domain.progression.*;
import com.example.pocketpcworkshop.domain.usecase.orders.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class CatalogOrdersTest {
    private LocalCatalogRepository catalog() throws Exception {
        try(InputStream input=getClass().getClassLoader().getResourceAsStream("catalog/components.json")) {
            assertNotNull(input);return new LocalCatalogRepository(new CatalogJsonReader().read(new InputStreamReader(input,StandardCharsets.UTF_8)));
        }
    }
    @Test public void everyGeneratedOrderCanBeFulfilledUsingOnlyUnlockedCatalogParts() throws Exception {
        List<OrderTemplate> templates=CatalogOrderTemplates.create(catalog());
        GenerateOrderUseCase generate=new GenerateOrderUseCase(templates,new Random(7));
        for(int level:new int[]{1,5,10,20,30}) {
            PlayerProgress progress=new PlayerProgress(ProgressionRules.experienceForLevel(level));
            List<CustomerOrder> pool=new ArrayList<>();
            for(int n=1;n<=100;n++) {
                CustomerOrder order=generate.execute("a",n,progress,pool);
                Rank rank=order.getRequirements().getMinimumRank();assertTrue(progress.allows(rank));
                int[] modifiers = {0,1,2,2,1};
                long base = ProgressionRules.experienceReward(rank);
                assertEquals(base + base / 2 * modifiers[(n-1)%5],order.getExperienceReward());
                OrderTemplate ref=templates.get(rank.ordinal());Map<ComponentCategory,OwnedComponent> parts=new EnumMap<>(ComponentCategory.class);
                ref.getParts().forEach((slot,part)->{assertTrue(progress.allows(part.getRank()));parts.put(slot,new OwnedComponent(slot.name(),part,part.getMarketPrice(),1));});
                PcBuild pc=new PcBuild("pc","a",1,1,rank,parts);
                assertTrue("Order "+n+" "+rank,new CheckOrderUseCase().execute(order,pc).isEmpty());
                pool.add(order);if(pool.size()>2)pool.remove(0);
            }
        }
    }
    @Test public void firstReplacementAfterRankUnlockIncludesTheNewRank() throws Exception {
        GenerateOrderUseCase generate=new GenerateOrderUseCase(CatalogOrderTemplates.create(catalog()),new Random(1));
        CustomerOrder old=generate.execute("a",1,new PlayerProgress(0),Collections.emptyList());
        CustomerOrder next=generate.execute("a",4,new PlayerProgress(1000),Collections.singletonList(old));
        assertEquals(Rank.B,next.getRequirements().getMinimumRank());
    }
}
