package com.example.pocketpcworkshop.domain.orders;

import com.example.pocketpcworkshop.domain.model.Rank;
public final class OrderReceipt {
    private final String buildId;
    private final long buildNumber, marketValue, coins, experience, experienceBefore, completedAt;
    private final Rank buildRank;
    public OrderReceipt(String buildId, long buildNumber, Rank buildRank, long marketValue, long coins,
                        long experience, long experienceBefore, long completedAt) {
        this.buildId = buildId; this.buildNumber = buildNumber; this.buildRank = buildRank; this.marketValue = marketValue;
        this.coins = coins; this.experience = experience; this.experienceBefore = experienceBefore; this.completedAt = completedAt;
    }
    public String getBuildId() { return buildId; }
    public long getBuildNumber() { return buildNumber; }
    public Rank getBuildRank() { return buildRank; }
    public long getMarketValue() { return marketValue; }
    public long getCoins() { return coins; }
    public long getExperience() { return experience; }
    public long getExperienceBefore() { return experienceBefore; }
    public long getCompletedAt() { return completedAt; }
}
