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
    .replace(/\B(?=(\d{3})+(?!\d))/g, ' ')
  return `${sign}${grouped} RSD`
}

/** "Белград, Врачар" / "Белград" when no district was picked. */
function place(city: string | undefined, district: string | null | undefined): string {
  return district ? `${city}, ${district}` : `${city}`
}

/** The prefilled Telegram message: the request the courier actually reads. */
export function buildOrderText(quote: QuoteResponse): string {
  const t = strings.orderText
  const from = place(quote.originCity, quote.originDistrict)
  const sameCity = quote.originCity === quote.destinationCity && quote.distanceKm == null
  const toCity = place(quote.destinationCity, quote.destinationDistrict)
  const to = sameCity && !quote.destinationDistrict ? `${toCity} ${strings.sameCitySuffix}` : toCity
  const load = strings.loadSizes[quote.loadSizeCode ?? '']

  return [
    t.greeting,
    `${t.from}: ${from}`,
    `${t.to}: ${to}`,
    `${t.loadSize}: ${load ? `${load.label} (${load.hint})` : quote.loadSizeCode}`,
    `${t.crew}: ${strings.crews[quote.crewCode ?? ''] ?? quote.crewCode}`,
    `${t.access}: ${strings.accesses[quote.accessCode ?? ''] ?? quote.accessCode}`,
    `${t.urgency}: ${strings.urgencies[quote.urgencyCode ?? ''] ?? quote.urgencyCode}`,
    `${t.estimate}: ${formatRsd(quote.totalAmountMinor ?? 0)} — ${t.askExact}`,
  ].join('\n')
}
