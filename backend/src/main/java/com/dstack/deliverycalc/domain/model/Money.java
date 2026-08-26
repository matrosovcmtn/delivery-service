package com.dstack.deliverycalc.domain.model;

/**
 * An amount of money in minor units (e.g. para, 1/100 RSD). Integer minor
 * units keep money math exact; formatting into major units is a presentation
 * concern.
 */
public record Money(long amountMinor, String currency) {

    public Money {
        if (currency == null || !currency.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("currency must be a 3-letter ISO code, got: " + currency);
        }
    }

    public boolean isNegative() {
        return amountMinor < 0;
    }
}
