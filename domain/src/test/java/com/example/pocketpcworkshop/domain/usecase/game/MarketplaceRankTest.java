package com.example.pocketpcworkshop.domain.usecase.game;

import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import com.example.pocketpcworkshop.testing.FakeAuthRepository;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class MarketplaceRankTest {
    @Test public void eachUnlockedRankCanReceiveLowerRanksButNeverHigherOnes() {
        List<Component> parts=new ArrayList<>();for(Rank rank:Rank.values())parts.add(new Component(rank.name(),ComponentCategory.CPU,rank.name(),"","",rank,1000L,Collections.emptyList(),Collections.emptyList()));
        CatalogRepository catalog=new CatalogRepository() {
            public List<ComponentCategory> getCategories() { return Collections.singletonList(ComponentCategory.CPU); }
            public List<Component> getComponents(ComponentCategory category) { return parts; }
            public Component findComponent(String id) { return parts.stream().filter(p->p.getId().equals(id)).findFirst().orElse(null); }
        };
        FakeAuthRepository auth=new FakeAuthRepository();auth.setUser(new AuthUser("a","A","a@example.com"));
        GenerateMarketOfferUseCase generate=new GenerateMarketOfferUseCase(auth,catalog,new Random(42),new com.example.pocketpcworkshop.testing.ImmediateComponentRecognizer());
        for(Rank maximum:Rank.values()) {
            Set<Rank> seen=EnumSet.noneOf(Rank.class);
            for(int i=0;i<300;i++) { Rank rank=com.example.pocketpcworkshop.testing.ImmediateComponentRecognizer.offer(generate,"a",null,maximum).getComponent().getRank();assertTrue(rank.ordinal()<=maximum.ordinal());seen.add(rank); }
            assertEquals(maximum.ordinal()+1,seen.size());
        }
    }
}
