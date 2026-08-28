import type { QuoteResponse } from '../api/client'
import { formatRsd } from '../format'
import { strings } from '../strings'

interface Props {
  quote: QuoteResponse
}

export function QuoteBreakdown({ quote }: Props) {
  const route =
    quote.distanceKm == null
      ? `${quote.originCity} ${strings.sameCitySuffix}`
      : `${quote.originCity} → ${quote.destinationCity}, ~${quote.distanceKm} ${strings.kmSuffix}`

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
