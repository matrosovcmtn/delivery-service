package com.dstack.deliverycalc.adapter.telegram;

import com.dstack.deliverycalc.domain.model.Quote;
import com.dstack.deliverycalc.domain.model.QuoteLineType;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Russian copy and quote rendering for the bot. The website maps a
 * {@link Quote} to JSON; this maps the same quote to message text, so
 * neither channel constrains the other's presentation.
 */
final class BotMessages {

    /** Non-breaking space: money never wraps mid-amount, same as on the website. */
    private static final String NBSP = "\u00A0";

    static final String GREETING = """
            Привет! Это калькулятор доставки по Сербии.

            Внутри города курьер работает по часам, между городами — фиксированная подача. \
            Посчитаем за три нажатия, писать ничего не нужно.""";

    static final String CHOOSE_ROUTE = "Куда везём?";
    static final String CHOOSE_HOURS = "На сколько часов нужен курьер?";
    static final String CHOOSE_URGENCY = "Когда нужна доставка?";
    static final String SESSION_EXPIRED = "Кажется, расчёт устарел. Начнём заново?";
    static final String CALCULATION_FAILED = "Не получилось посчитать. Попробуем заново?";
    static final String START_BUTTON = "Рассчитать доставку";
    static final String RESTART_BUTTON = "Посчитать ещё раз";
    static final String COURIER_BUTTON = "Написать курьеру";
    static final String SAME_CITY_SUFFIX = "(по городу)";

    private BotMessages() {
    }

    /** The quote as the client sees it: route line, breakdown, total. */
    static String renderQuote(Quote quote) {
        StringBuilder text = new StringBuilder();
        text.append("*").append(routeLine(quote)).append("*\n\n");
        for (var line : quote.breakdown()) {
            text.append(labelOf(line.type()))
                    .append(" — ")
                    .append(formatRsd(line.amount().amountMinor()))
                    .append('\n');
        }
        text.append("\n*Итого: ").append(formatRsd(quote.total().amountMinor())).append("*");
        text.append("\n\n_Расчёт приблизительный — точную цену курьер подтверждает в переписке._");
        return text.toString();
    }

    /** The prefilled request the courier reads, same shape as the website's CTA. */
    static String courierDeepLink(String username, Quote quote) {
        StringBuilder request = new StringBuilder("Здравствуйте! Хочу заказать доставку.\n");
        request.append("Маршрут: ").append(routeLine(quote)).append('\n');
        quote.estimatedHours().ifPresent(hours -> request.append("Часов работы: ").append(hours).append('\n'));
        request.append("Срочность: ").append(quote.urgency().label()).append('\n');
        request.append("Ориентировочно по калькулятору: ")
                .append(formatRsd(quote.total().amountMinor()))
                .append(" — подскажите точную цену");
        return "https://t.me/%s?text=%s".formatted(
                username, URLEncoder.encode(request.toString(), StandardCharsets.UTF_8));
    }

    static String routeLine(Quote quote) {
        if (quote.isSameCity()) {
            return "%s %s".formatted(quote.origin().name(), SAME_CITY_SUFFIX);
        }
        return quote.distanceKm()
                .map(km -> "%s → %s, ~%d км".formatted(quote.origin().name(), quote.destination().name(), km))
                .orElseGet(() -> "%s → %s".formatted(quote.origin().name(), quote.destination().name()));
    }

    static String sameCityRouteLabel(String cityName) {
        return "%s %s".formatted(cityName, SAME_CITY_SUFFIX);
    }

    static String intercityRouteLabel(String originName, String destinationName) {
        return "%s → %s".formatted(originName, destinationName);
    }

    static String hoursLabel(int hours) {
        return hours + " ч";
    }

    static String openEndedHoursLabel(int hours) {
        return hours + " ч+";
    }

    /** 400000 → "4 000 RSD"; grouping uses non-breaking spaces, like the website. */
    static String formatRsd(long amountMinor) {
        long major = amountMinor / 100;
        String grouped = Long.toString(Math.abs(major)).replaceAll("\\B(?=(\\d{3})+(?!\\d))", NBSP);
        return (major < 0 ? "−" : "") + grouped + NBSP + "RSD";
    }

    private static String labelOf(QuoteLineType type) {
        return switch (type) {
            case HOURLY_WORK -> "Работа курьера";
            case ROUTE_FEE -> "Межгородская подача";
            case URGENCY -> "Срочность";
            case ROUNDING -> "Округление";
            case MINIMUM_ORDER -> "Минимальная стоимость заказа";
        };
    }
}
