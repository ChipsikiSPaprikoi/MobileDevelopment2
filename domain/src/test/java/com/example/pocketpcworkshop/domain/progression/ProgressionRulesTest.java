package com.example.pocketpcworkshop.domain.progression;

import com.example.pocketpcworkshop.domain.model.Rank;
import org.junit.Test;
import com.example.pocketpcworkshop.domain.orders.OrderRequirements;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.testing.BuildTestParts;
import java.util.*;
import static org.junit.Assert.*;
public class ProgressionRulesTest {
    @Test public void exactLevelBoundariesUseCumulativeCostsAndUnlockOnlySpecifiedRanks() {
        for(int level=1;level<=50;level++) {
            long threshold=ProgressionRules.experienceForLevel(level);
            PlayerProgress at=new PlayerProgress(threshold);
            assertEquals(level,at.getLevel());assertEquals(0,at.getExperienceInLevel());assertEquals(100L*level,at.getExperienceToNextLevel());
            if(level>1)assertEquals(level-1,new PlayerProgress(threshold-1).getLevel());
            Rank expected=level>=30?Rank.S_PLUS:level>=20?Rank.S:level>=10?Rank.A:level>=5?Rank.B:Rank.C;
            assertEquals(expected,at.getUnlockedRank());
            boolean grants=level==4||level==9||level==19||level==29;
            assertEquals(grants,at.getNextLevelUnlock()!=null);
            for(Rank rank:Rank.values())assertEquals(rank.ordinal()<=expected.ordinal(),at.allows(rank));
        }
    }
    @Test public void largeExperienceDoesNotOverflowAndRejectsNegativeTotals() {
        PlayerProgress progress=new PlayerProgress(Long.MAX_VALUE);
        assertTrue(progress.getLevel()>30);assertTrue(progress.getExperienceInLevel()>=0);
        assertTrue(progress.getExperienceInLevel()<progress.getExperienceToNextLevel());
        assertThrows(IllegalArgumentException.class,()->new PlayerProgress(-1));
    }
@Test public void optionalRequirementsAddHalfTheBaseWithoutCompounding() {
    OrderRequirements plain = new OrderRequirements(Rank.C,null,null,null,null,Collections.emptyMap());
    OrderRequirements one = new OrderRequirements(Rank.C,null,8,null,null,Collections.emptyMap());
    OrderRequirements two = new OrderRequirements(Rank.C,50000L,8,null,null,Collections.emptyMap());
    OrderRequirements three = new OrderRequirements(Rank.C,50000L,8,240,null,Collections.emptyMap());
    assertEquals(60,ProgressionRules.experienceReward(plain));
    assertEquals(90,ProgressionRules.experienceReward(one));
    assertEquals(120,ProgressionRules.experienceReward(two));
    assertEquals(150,ProgressionRules.experienceReward(three));
    assertEquals(0,plain.getModifierCount());
    assertEquals(3,three.getModifierCount());
}
@Test public void storageTypeCapacityAndEachRequestedModelAreSeparateModifiersForEveryRank() {
    Map<ComponentCategory,Component> requested = new EnumMap<>(ComponentCategory.class);
    Map<ComponentCategory,Component> reference = BuildTestParts.compatible();
    requested.put(ComponentCategory.CPU,reference.get(ComponentCategory.CPU));
    requested.put(ComponentCategory.GPU,reference.get(ComponentCategory.GPU));
    long[] expected = {240,480,960,1920,3840};
    for (Rank rank : Rank.values()) {
        OrderRequirements all = new OrderRequirements(rank,50000L,8,240,OrderRequirements.StorageKind.SSD,requested);
        assertEquals(6,all.getModifierCount());
        assertEquals(expected[rank.ordinal()],ProgressionRules.experienceReward(all));
    }
}
@Test public void rewardsMatchApprovedScale() {
        long[] rewards={60,120,240,480,960};for(Rank rank:Rank.values())assertEquals(rewards[rank.ordinal()],ProgressionRules.experienceReward(rank));
    }
}
