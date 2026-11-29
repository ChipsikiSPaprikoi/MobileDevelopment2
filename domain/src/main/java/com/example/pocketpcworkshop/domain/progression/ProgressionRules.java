package com.example.pocketpcworkshop.domain.progression;

import com.example.pocketpcworkshop.domain.model.Rank;
import com.example.pocketpcworkshop.domain.orders.OrderRequirements;
/** Shared progression configuration. Experience is cumulative and never reset when a level is gained. */
public final class ProgressionRules {
    public static final long EXPERIENCE_PER_LEVEL = 100L;
    public static final int ACTIVE_ORDER_COUNT = 3;
    public static final int EXPERIENCE_BONUS_PERCENT_PER_MODIFIER = 50;
    private ProgressionRules() { }
    public static Rank rankForLevel(int level) {
        if (level < 1) throw new IllegalArgumentException("Level must be positive");
        return level >= 30 ? Rank.S_PLUS : level >= 20 ? Rank.S : level >= 10 ? Rank.A : level >= 5 ? Rank.B : Rank.C;
    }
    public static long experienceReward(Rank rank) { return 60L << rank.ordinal(); }
    /** Bonuses add a percentage of the base reward, without compounding. */
    public static long experienceReward(OrderRequirements requirements) {
        long base = experienceReward(requirements.getMinimumRank());
        long bonusPerModifier = Math.multiplyExact(base, EXPERIENCE_BONUS_PERCENT_PER_MODIFIER) / 100;
        return Math.addExact(base, Math.multiplyExact(bonusPerModifier, requirements.getModifierCount()));
    }
    public static long experienceForLevel(int level) {
        if (level < 1) throw new IllegalArgumentException("Level must be positive");
        return Math.multiplyExact((long) level * (level - 1) / 2, EXPERIENCE_PER_LEVEL);
    }
}
