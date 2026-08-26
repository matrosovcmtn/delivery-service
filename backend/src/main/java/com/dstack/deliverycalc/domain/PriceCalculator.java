package com.dstack.deliverycalc.domain;

import com.dstack.deliverycalc.domain.model.City;
import com.dstack.deliverycalc.domain.model.LoadSizeOption;
import com.dstack.deliverycalc.domain.model.Money;
import com.dstack.deliverycalc.domain.model.PricingConfig;
import com.dstack.deliverycalc.domain.model.Quote;
import com.dstack.deliverycalc.domain.model.QuoteLine;
import com.dstack.deliverycalc.domain.model.QuoteLineType;
import com.dstack.deliverycalc.domain.model.RouteTariff;
import com.dstack.deliverycalc.domain.model.UrgencyOption;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The pricing algorithm (SPEC §3): route price (specific tariff, or the
 * generic distance formula when none exists), load-size surcharge, urgency,
 * rounding to the configured unit, then the minimum-order clamp. Every step
 * that changes the price contributes an explicit breakdown line, so the
 * breakdown always sums to the total.
 */
public final class PriceCalculator {

    public Quote calculate(City origin,
                           City destination,
                           Optional<RouteTariff> routeTariff,
                           long distanceKm,
                           LoadSizeOption loadSize,
                           UrgencyOption urgency,
                           PricingConfig config) {
        if (distanceKm < 0) {
            throw new IllegalArgumentException("distanceKm must not be negative, got: " + distanceKm);
        }
        String currency = config.genericBaseFee().currency();
        routeTariff.ifPresent(t -> requireCurrency(t.baseFee(), currency, "route tariff"));
        requireCurrency(loadSize.surcharge(), currency, "load size surcharge");
        urgency.flatSurcharge().ifPresent(s -> requireCurrency(s, currency, "urgency flat surcharge"));

        long base = routeTariff
                .map(t -> t.baseFee().amountMinor()
                        + t.perKmRate().map(rate -> rate.amountMinor() * distanceKm).orElse(0L))
                .orElseGet(() -> config.genericBaseFee().amountMinor()
                        + config.genericPerKmRate().amountMinor() * distanceKm);

        List<QuoteLine> lines = new ArrayList<>();
        lines.add(new QuoteLine(QuoteLineType.ROUTE_BASE, new Money(base, currency)));
        lines.add(new QuoteLine(QuoteLineType.LOAD_SIZE, loadSize.surcharge()));

        long subtotal = base + loadSize.surcharge().amountMinor();

        long urgencyAmount = urgencyAmount(subtotal, urgency);
        if (urgencyAmount != 0) {
            lines.add(new QuoteLine(QuoteLineType.URGENCY, new Money(urgencyAmount, currency)));
            subtotal += urgencyAmount;
        }

        long unit = config.roundingUnit().amountMinor();
        long rounded = Math.floorDiv(subtotal + unit / 2, unit) * unit;
        if (rounded != subtotal) {
            lines.add(new QuoteLine(QuoteLineType.ROUNDING, new Money(rounded - subtotal, currency)));
        }

        long total = rounded;
        long minimum = config.minimumOrder().amountMinor();
        if (total < minimum) {
            lines.add(new QuoteLine(QuoteLineType.MINIMUM_ORDER, new Money(minimum - total, currency)));
            total = minimum;
        }

        Optional<Long> shownDistanceKm = origin.id() == destination.id()
                ? Optional.empty()
                : Optional.of(distanceKm);
        return new Quote(origin, destination, shownDistanceKm, loadSize, urgency, lines, new Money(total, currency));
    }

    private long urgencyAmount(long subtotal, UrgencyOption urgency) {
        long amount = 0;
        if (urgency.multiplier().isPresent()) {
            long multiplied = BigDecimal.valueOf(subtotal)
                    .multiply(urgency.multiplier().get())
                    .setScale(0, RoundingMode.HALF_UP)
                    .longValueExact();
            amount += multiplied - subtotal;
        }
        amount += urgency.flatSurcharge().map(Money::amountMinor).orElse(0L);
        return amount;
    }

    private static void requireCurrency(Money amount, String currency, String what) {
        if (!amount.currency().equals(currency)) {
            throw new IllegalArgumentException(
                    "%s currency %s does not match pricing config currency %s"
                            .formatted(what, amount.currency(), currency));
        }
    }
}
