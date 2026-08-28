// All user-facing copy lives here (Russian-only for the MVP) so adding a
// language later touches one module, not the components.
export const strings = {
  title: 'Доставка по Сербии,\nбез переписки',
  lede: 'Внутри города курьер работает по часам, между городами — фиксированная подача. Выбери маршрут, и калькулятор сразу покажет цену. Дальше одна кнопка отправляет готовую заявку курьеру в Telegram.',
  trust: 'для русскоязычных в Сербии · курьер на связи в Telegram',
  fromLabel: 'Откуда',
  toLabel: 'Куда',
  hoursLabel: 'Сколько часов нужен курьер',
  hoursUnit: 'ч',
  hoursHint: (rate: string, minimum: number) =>
    `${rate} в час, минимум ${minimum} ч`,
  hoursDecrease: 'Меньше на час',
  hoursIncrease: 'Больше на час',
  intercityNote: 'Между городами цена фиксированная — часы указывать не нужно.',
  urgencyLabel: 'Срочность',
  urgencies: {
    STANDARD: 'Обычная · 1–2 дня',
    SAME_DAY: 'Срочная · сегодня',
  } as Record<string, string>,
  themeToggleToDark: 'Тёмная тема',
  themeToggleToLight: 'Светлая тема',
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
    hours: 'Часов работы',
    urgency: 'Срочность',
    estimate: 'Ориентировочно по калькулятору',
    askExact: 'подскажите точную цену',
  },
}
