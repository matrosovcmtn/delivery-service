// All user-facing copy lives here (Russian-only for the MVP) so adding a
// language later touches one module, not the components.
export const strings = {
  title: 'Доставка по Сербии,\nбез переписки',
  lede: 'Укажи города, объём и срочность — калькулятор сразу покажет ориентировочную цену. Дальше одна кнопка отправляет готовую заявку курьеру в Telegram.',
  trust: 'для русскоязычных в Сербии · курьер на связи в Telegram',
  fromLabel: 'Откуда',
  toLabel: 'Куда',
  loadSizeLabel: 'Объём груза',
  urgencyLabel: 'Срочность',
  loadSizes: {
    LIGHT: 'Мало вещей',
    HEAVY: 'Много вещей',
  } as Record<string, string>,
  urgencies: {
    STANDARD: 'Обычная · 1–2 дня',
    SAME_DAY: 'Срочная · сегодня',
  } as Record<string, string>,
  resultLabel: 'Ориентировочная цена',
  sameCitySuffix: '(по городу)',
  kmSuffix: 'км',
  disclaimer:
    'Расчёт приблизительный — точную цену подтверждает курьер в переписке, она может отличаться из-за габаритов груза или условий доступа к адресу.',
  ctaOrder: 'Заказать в Telegram →',
  ctaCopy: 'Скопировать заявку',
  ctaCopied: 'Скопировано',
  ctaCopyFailed: 'Не удалось скопировать',
  citiesLoadError: 'Не удалось загрузить список городов. Обнови страницу или попробуй позже.',
  quoteError: 'Не удалось рассчитать цену. Попробуй ещё раз.',
  footNote: 'Цены — ориентир, курьер подтверждает точную стоимость лично.',
  orderText: {
    greeting: 'Здравствуйте! Хочу заказать доставку.',
    from: 'Откуда',
    to: 'Куда',
    loadSize: 'Объём',
    urgency: 'Срочность',
    estimate: 'Ориентировочно по калькулятору',
    askExact: 'подскажите точную цену',
  },
}
