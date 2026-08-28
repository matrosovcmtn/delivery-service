import type { QuoteResponse } from './api/client'
import { strings } from './strings'

/**
 * Formats an amount in minor units (para, 1/100 RSD) for display:
 * 460000 → "4 600 RSD". Grouping is done by hand (non-breaking spaces) so the
 * output doesn't depend on the runtime's ICU data.
 */
export function formatRsd(amountMinor: number): string {
  const major = Math.trunc(amountMinor / 100)
  const sign = major < 0 ? '−' : ''
  const grouped = Math.abs(major)
    .toString()
    .replace(/\B(?=(\d{3})+(?!\d))/g, ' ')
  return `${sign}${grouped} RSD`
}

/** The prefilled Telegram message: the request the courier actually reads. */
export function buildOrderText(quote: QuoteResponse): string {
  const t = strings.orderText
  const sameCity = quote.originCity === quote.destinationCity
  const lines = [
    t.greeting,
    `${t.from}: ${quote.originCity}`,
    `${t.to}: ${sameCity ? `${quote.destinationCity} ${strings.sameCitySuffix}` : quote.destinationCity}`,
  ]
  if (quote.estimatedHours != null) {
    lines.push(`${t.hours}: ${quote.estimatedHours}`)
  }
  lines.push(
    `${t.urgency}: ${strings.urgencies[quote.urgencyCode ?? ''] ?? quote.urgencyCode}`,
    `${t.estimate}: ${formatRsd(quote.totalAmountMinor ?? 0)} — ${t.askExact}`,
  )
  return lines.join('\n')
}
