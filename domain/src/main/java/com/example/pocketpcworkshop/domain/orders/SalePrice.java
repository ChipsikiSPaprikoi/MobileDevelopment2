package com.example.pocketpcworkshop.domain.orders;

/** Integer coin arithmetic: market value + 5%, rounded to the nearest coin (half up). */
public final class SalePrice {
    private SalePrice() { }
    public static long forMarketValue(long marketValue) {
        if (marketValue <= 0) throw new IllegalArgumentException("Market value must be positive");
        long markup = marketValue / 20 + (marketValue % 20 >= 10 ? 1 : 0);
        return Math.addExact(marketValue, markup);
    }
}
