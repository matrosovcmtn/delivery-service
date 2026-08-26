import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { QuoteBreakdown } from './QuoteBreakdown'
import type { QuoteResponse } from '../api/client'

const INTERCITY: QuoteResponse = {
  originCity: 'Белград',
  destinationCity: 'Нови-Сад',
  distanceKm: 94,
  loadSizeCode: 'HEAVY',
  urgencyCode: 'SAME_DAY',
  currency: 'RSD',
  breakdown: [
    { label: 'База (маршрут)', amountMinor: 276800 },
    { label: 'За объём груза', amountMinor: 30000 },
    { label: 'Округление', amountMinor: -200 },
  ],
  totalAmountMinor: 460000,
}

describe('QuoteBreakdown', () => {
  it('shows the route with distance and every line with its amount', () => {
    render(<QuoteBreakdown quote={INTERCITY} />)

    expect(screen.getByText('Белград → Нови-Сад, ~94 км')).toBeInTheDocument()
    expect(screen.getByText('База (маршрут)')).toBeInTheDocument()
    expect(screen.getByText('2 768 RSD')).toBeInTheDocument()
    expect(screen.getByText('−2 RSD')).toBeInTheDocument()
  })

  it('labels same-city routes without a distance', () => {
    render(
      <QuoteBreakdown
        quote={{ ...INTERCITY, destinationCity: 'Белград', distanceKm: undefined, breakdown: [] }}
      />,
    )

    expect(screen.getByText('Белград (по городу)')).toBeInTheDocument()
  })
})
