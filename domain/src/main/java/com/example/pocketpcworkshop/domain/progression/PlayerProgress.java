package com.example.pocketpcworkshop.domain.progression;

import com.example.pocketpcworkshop.domain.model.Rank;
/** Immutable projection of one persisted cumulative EXP counter. */
public final class PlayerProgress {
    private final long totalExperience, experienceInLevel, experienceToNextLevel;
    private final int level;
    public PlayerProgress(long totalExperience) {
        if (totalExperience < 0) throw new IllegalArgumentException("Negative experience");
        this.totalExperience = totalExperience;
        int low = 1, high = Integer.MAX_VALUE;
        long units = totalExperience / ProgressionRules.EXPERIENCE_PER_LEVEL;
        while (low < high) {
            int candidate = low + (int) (((long) high - low + 1) / 2);
            long triangular = (long) candidate * (candidate - 1) / 2;
            if (triangular <= units) low = candidate; else high = candidate - 1;
        }
        level = low;
        experienceInLevel = totalExperience - ProgressionRules.experienceForLevel(level);
        experienceToNextLevel = Math.multiplyExact(ProgressionRules.EXPERIENCE_PER_LEVEL, level);
    }
    public long getTotalExperience() { return totalExperience; }
    public int getLevel() { return level; }
    public long getExperienceInLevel() { return experienceInLevel; }
    public long getExperienceToNextLevel() { return experienceToNextLevel; }
    public Rank getUnlockedRank() { return ProgressionRules.rankForLevel(level); }
    public Rank getNextLevelUnlock() {
        Rank next = ProgressionRules.rankForLevel(level + 1);
        return next == getUnlockedRank() ? null : next;
    }
    public boolean allows(Rank rank) { return rank.ordinal() <= getUnlockedRank().ordinal(); }
}
