package com.dstack.deliverycalc.domain;

import com.dstack.deliverycalc.domain.model.District;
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

/**
 * The pricing algorithm (SPEC §3): route price (specific tariff, or the
 * generic distance formula when none exists), district remoteness surcharge
 * (max of the selected endpoints), load-size, crew and access surcharges,
 * urgency, rounding to the configured unit, then the minimum-order clamp.
 * Every step that changes the price contributes an explicit breakdown line,
 * so the breakdown always sums to the total.
 */
public final class PriceCalculator {

    public Quote calculate(PricingInput input) {
        String currency = input.config().genericBaseFee().currency();
        input.routeTariff().ifPresent(t -> requireCurrency(t.baseFee(), currency, "route tariff"));
        input.originDistrict().ifPresent(d -> requireCurrency(d.surcharge(), currency, "origin district"));
        input.destinationDistrict()
                .ifPresent(d -> requireCurrency(d.surcharge(), currency, "destination district"));
        requireCurrency(input.loadSize().surcharge(), currency, "load size surcharge");
        requireCurrency(input.crew().surcharge(), currency, "crew surcharge");
        requireCurrency(input.access().surcharge(), currency, "access surcharge");
        input.urgency().flatSurcharge().ifPresent(s -> requireCurrency(s, currency, "urgency flat surcharge"));

        long base = input.routeTariff()
                .map(t -> t.baseFee().amountMinor()
                        + t.perKmRate().map(rate -> rate.amountMinor() * input.distanceKm()).orElse(0L))
                .orElseGet(() -> input.config().genericBaseFee().amountMinor()
                        + input.config().genericPerKmRate().amountMinor() * input.distanceKm());

        List<QuoteLine> lines = new ArrayList<>();
        lines.add(new QuoteLine(QuoteLineType.ROUTE_BASE, new Money(base, currency)));
        long subtotal = base;

        long districtSurcharge = Math.max(
                input.originDistrict().map(District::surcharge).map(Money::amountMinor).orElse(0L),
                input.destinationDistrict().map(District::surcharge).map(Money::amountMinor).orElse(0L));
        if (districtSurcharge != 0) {
            lines.add(new QuoteLine(QuoteLineType.DISTRICT, new Money(districtSurcharge, currency)));
            subtotal += districtSurcharge;
        }

        lines.add(new QuoteLine(QuoteLineType.LOAD_SIZE, input.loadSize().surcharge()));
        subtotal += input.loadSize().surcharge().amountMinor();

        long crewSurcharge = input.crew().surcharge().amountMinor();
        if (crewSurcharge != 0) {
            lines.add(new QuoteLine(QuoteLineType.CREW, new Money(crewSurcharge, currency)));
            subtotal += crewSurcharge;
        }

        long accessSurcharge = input.access().surcharge().amountMinor();
        if (accessSurcharge != 0) {
            lines.add(new QuoteLine(QuoteLineType.ACCESS, new Money(accessSurcharge, currency)));
            subtotal += accessSurcharge;
        }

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

        Optional<Long> shownDistanceKm = input.origin().id() == input.destination().id()
                ? Optional.empty()
                : Optional.of(input.distanceKm());
        return new Quote(input.origin(), input.destination(),
                input.originDistrict(), input.destinationDistrict(), shownDistanceKm,
                input.loadSize(), input.crew(), input.access(), input.urgency(),
                lines, new Money(total, currency));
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
