package com.dstack.deliverycalc.domain;

import com.dstack.deliverycalc.domain.model.Money;
import com.dstack.deliverycalc.domain.model.Quote;
import com.dstack.deliverycalc.domain.model.QuoteLine;
import com.dstack.deliverycalc.domain.model.QuoteLineType;
import com.dstack.deliverycalc.domain.model.UrgencyOption;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * The pricing algorithm (SPEC §3): one of two mutually exclusive bases —
 * hours × rate for in-city work, or the fixed tariff for an intercity pair —
 * then urgency, rounding to the configured unit, and a defensive
 * minimum-order clamp. Every step that changes the price contributes an
 * explicit breakdown line, so the breakdown always sums to the total.
 * Distance never enters the price.
 */
public final class PriceCalculator {

    public Quote calculate(PricingInput input) {
        String currency = input.config().roundingUnit().currency();

        List<QuoteLine> lines = new ArrayList<>();
        long subtotal;
        if (input.isHourly()) {
            Money work = input.hourlyRate().totalFor(input.estimatedHours());
            requireCurrency(work, currency, "hourly rate");
            lines.add(new QuoteLine(QuoteLineType.HOURLY_WORK, work));
            subtotal = work.amountMinor();
        } else {
            Money fee = input.routeTariff().fee();
            requireCurrency(fee, currency, "route tariff");
            lines.add(new QuoteLine(QuoteLineType.ROUTE_FEE, fee));
            subtotal = fee.amountMinor();
        }

        input.urgency().flatSurcharge().ifPresent(s -> requireCurrency(s, currency, "urgency flat surcharge"));
        long urgencyAmount = urgencyAmount(subtotal, input.urgency());
        if (urgencyAmount != 0) {
            lines.add(new QuoteLine(QuoteLineType.URGENCY, new Money(urgencyAmount, currency)));
            subtotal += urgencyAmount;
        }

        long unit = input.config().roundingUnit().amountMinor();
        long rounded = Math.floorDiv(subtotal + unit / 2, unit) * unit;
        if (rounded != subtotal) {
            lines.add(new QuoteLine(QuoteLineType.ROUNDING, new Money(rounded - subtotal, currency)));
        }

        long total = rounded;
        long minimum = input.config().minimumOrder().amountMinor();
        if (total < minimum) {
            lines.add(new QuoteLine(QuoteLineType.MINIMUM_ORDER, new Money(minimum - total, currency)));
            total = minimum;
        }

        return new Quote(input.origin(), input.destination(),
                input.isHourly() ? OptionalInt.of(input.estimatedHours()) : OptionalInt.empty(),
                input.isHourly() ? Optional.empty() : Optional.of(input.distanceKm()),
                input.urgency(), lines, new Money(total, currency));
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
