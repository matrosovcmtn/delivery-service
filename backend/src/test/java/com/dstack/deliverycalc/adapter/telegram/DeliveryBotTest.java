package com.dstack.deliverycalc.adapter.telegram;

import static org.assertj.core.api.Assertions.assertThat;

import com.dstack.deliverycalc.domain.model.City;
import com.dstack.deliverycalc.domain.model.Money;
import com.dstack.deliverycalc.domain.model.Quote;
import com.dstack.deliverycalc.domain.model.QuoteLine;
import com.dstack.deliverycalc.domain.model.QuoteLineType;
import com.dstack.deliverycalc.domain.model.UrgencyOption;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

/**
 * The adapter's own responsibilities: turning collected taps into the command
 * the use case expects, and rendering the quote. Pricing itself is covered by
 * PriceCalculatorTest and QuoteServiceTest — it is not retested through the bot.
 */
class DeliveryBotTest {

    private static final City BELGRADE = new City(1, "Белград", 44.7866, 20.4489, true);
    private static final City NOVI_SAD = new City(2, "Нови-Сад", 45.2671, 19.8335, true);

    @Test
    void sendsTheHoursOfASameCityDraft() {
        var draft = new BotConversations.Draft(1, 1, OptionalInt.of(3), java.time.Instant.now());

        var command = DeliveryBot.toCommand(draft, "STANDARD");

        assertThat(command.originCityId()).isEqualTo(1);
        assertThat(command.destinationCityId()).isEqualTo(1);
        assertThat(command.estimatedHours()).hasValue(3);
        assertThat(command.urgencyCode()).isEqualTo("STANDARD");
    }

    @Test
    void omitsHoursForAnIntercityDraftEvenIfSomehowSet() {
        var draft = new BotConversations.Draft(1, 2, OptionalInt.of(5), java.time.Instant.now());

        assertThat(DeliveryBot.toCommand(draft, "SAME_DAY").estimatedHours()).isEmpty();
    }

    @Test
    void rendersAnHourlyQuoteWithItsBreakdownAndTotal() {
        String text = BotMessages.renderQuote(hourlyQuote());

        assertThat(text).contains("Белград (по городу)");
        assertThat(text).contains("Работа курьера — 6\u00A0000\u00A0RSD");
        assertThat(text).contains("Итого: 6\u00A0000\u00A0RSD");
    }

    @Test
    void rendersAnIntercityQuoteWithItsInformationalDistance() {
        String text = BotMessages.renderQuote(intercityQuote());

        assertThat(text).contains("Белград → Нови-Сад, ~94 км");
        assertThat(text).contains("Межгородская подача — 5\u00A0500\u00A0RSD");
        assertThat(text).contains("Срочность — 500\u00A0RSD");
        assertThat(text).contains("Итого: 6\u00A0000\u00A0RSD");
    }

    @Test
    void buildsACourierDeepLinkCarryingTheQuote() {
        String url = BotMessages.courierDeepLink("matrosovcmtn", hourlyQuote());

        assertThat(url).startsWith("https://t.me/matrosovcmtn?text=");
        String request = URLDecoder.decode(url.substring(url.indexOf("?text=") + 6), StandardCharsets.UTF_8);
        assertThat(request).contains("Здравствуйте! Хочу заказать доставку.");
        assertThat(request).contains("Маршрут: Белград (по городу)");
        assertThat(request).contains("Часов работы: 3");
        assertThat(request).contains("6\u00A0000\u00A0RSD");
    }

    @Test
    void omitsHoursFromTheDeepLinkOfAnIntercityQuote() {
        String url = BotMessages.courierDeepLink("matrosovcmtn", intercityQuote());
        String request = URLDecoder.decode(url.substring(url.indexOf("?text=") + 6), StandardCharsets.UTF_8);

        assertThat(request).doesNotContain("Часов работы");
        assertThat(request).contains("Маршрут: Белград → Нови-Сад");
    }

    @Test
    void offersOneButtonPerRouteForTwoCities() {
        var keyboard = BotKeyboards.routes(List.of(BELGRADE, NOVI_SAD));

        var labels = keyboard.getKeyboard().stream()
                .flatMap(row -> row.stream())
                .map(button -> button.getText())
                .toList();
        assertThat(labels).containsExactly(
                "Белград (по городу)",
                "Нови-Сад (по городу)",
                "Белград → Нови-Сад",
                "Нови-Сад → Белград");
    }

    @Test
    void offersHoursStartingAtTheConfiguredMinimum() {
        var labels = BotKeyboards.hours(2).getKeyboard().getFirst().stream()
                .map(button -> button.getText())
                .toList();

        assertThat(labels).containsExactly("2 ч", "3 ч", "4 ч", "5 ч+");
        assertThat(BotKeyboards.hours(3).getKeyboard().getFirst().getFirst().getText()).isEqualTo("3 ч");
    }

    @Test
    void theResultKeyboardLinksToTheCourierAndOffersARestart() {
        var keyboard = BotKeyboards.result("matrosovcmtn", hourlyQuote());

        var courier = keyboard.getKeyboard().getFirst().getFirst();
        assertThat(courier.getText()).isEqualTo("Написать курьеру");
        assertThat(courier.getUrl()).startsWith("https://t.me/matrosovcmtn?text=");
        // A URL button the user taps — the bot never messages the courier
        assertThat(courier.getCallbackData()).isNull();
        assertThat(keyboard.getKeyboard().get(1).getFirst().getCallbackData())
                .isEqualTo(BotCallback.START_QUOTE);
    }

    @Test
    void formatsMoneyLikeTheWebsite() {
        assertThat(BotMessages.formatRsd(400000)).isEqualTo("4\u00A0000\u00A0RSD");
        assertThat(BotMessages.formatRsd(550000)).isEqualTo("5\u00A0500\u00A0RSD");
        assertThat(BotMessages.formatRsd(-2200)).isEqualTo("−22\u00A0RSD");
    }

    private static Quote hourlyQuote() {
        return new Quote(BELGRADE, BELGRADE, OptionalInt.of(3), Optional.empty(), standard(),
                List.of(new QuoteLine(QuoteLineType.HOURLY_WORK, rsd(600000))), rsd(600000));
    }

    private static Quote intercityQuote() {
        return new Quote(BELGRADE, NOVI_SAD, OptionalInt.empty(), Optional.of(94L),
                new UrgencyOption(2, "SAME_DAY", "Срочная · сегодня", Optional.empty(), Optional.of(rsd(50000))),
                List.of(new QuoteLine(QuoteLineType.ROUTE_FEE, rsd(550000)),
                        new QuoteLine(QuoteLineType.URGENCY, rsd(50000))),
                rsd(600000));
    }

    private static UrgencyOption standard() {
        return new UrgencyOption(1, "STANDARD", "Обычная · 1–2 дня", Optional.empty(), Optional.empty());
    }

    private static Money rsd(long amountMinor) {
        return new Money(amountMinor, "RSD");
    }
}
