import type { QuoteResponse } from '../api/client'
import { formatRsd } from '../format'
import { strings } from '../strings'

interface Props {
  quote: QuoteResponse
}

function place(city: string | undefined, district: string | null | undefined): string {
  return district ? `${city} · ${district}` : `${city}`
}

export function QuoteBreakdown({ quote }: Props) {
  const from = place(quote.originCity, quote.originDistrict)
  const to = place(quote.destinationCity, quote.destinationDistrict)
  const sameCity = quote.distanceKm == null
  const route =
    sameCity && from === to
      ? `${from} ${strings.sameCitySuffix}`
      : sameCity
        ? `${from} → ${to}`
        : `${from} → ${to}, ~${quote.distanceKm} ${strings.kmSuffix}`

  return (
    <div className="breakdown mono">
      <div className="breakdown-row breakdown-route">
        <span>{route}</span>
        <span />
      </div>
      {(quote.breakdown ?? []).map((line) => (
        <div className="breakdown-row" key={line.label}>
          <span>{line.label}</span>
          <span>{formatRsd(line.amountMinor ?? 0)}</span>
        </div>
      ))}
    </div>
  )
}
