import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { QuoteBreakdown } from './QuoteBreakdown'
import type { QuoteResponse } from '../api/client'

const INTERCITY: QuoteResponse = {
  originCity: 'Белград',
  destinationCity: 'Нови-Сад',
  originDistrict: null,
  destinationDistrict: null,
  distanceKm: 94,
  loadSizeCode: 'MEDIUM',
  crewCode: 'ONE',
  accessCode: 'ELEVATOR',
  urgencyCode: 'STANDARD',
  currency: 'RSD',
  breakdown: [
    { label: 'База (маршрут)', amountMinor: 479000 },
    { label: 'За объём груза', amountMinor: 30000 },
    { label: 'Округление', amountMinor: -1000 },
  ],
  totalAmountMinor: 508000,
}

describe('QuoteBreakdown', () => {
  it('shows the route with distance and every line with its amount', () => {
    render(<QuoteBreakdown quote={INTERCITY} />)

    expect(screen.getByText('Белград → Нови-Сад, ~94 км')).toBeInTheDocument()
    expect(screen.getByText('База (маршрут)')).toBeInTheDocument()
    expect(screen.getByText('4 790 RSD')).toBeInTheDocument()
    expect(screen.getByText('−10 RSD')).toBeInTheDocument()
  })

  it('names both districts on a same-city route', () => {
    render(
      <QuoteBreakdown
        quote={{
          ...INTERCITY,
          destinationCity: 'Белград',
          originDistrict: 'Врачар',
          destinationDistrict: 'Гроцка',
          distanceKm: undefined,
          breakdown: [{ label: 'Надбавка за район', amountMinor: 110000 }],
        }}
      />,
    )

    expect(screen.getByText('Белград · Врачар → Белград · Гроцка')).toBeInTheDocument()
    expect(screen.getByText('1 100 RSD')).toBeInTheDocument()
  })

  it('labels same-city routes without districts', () => {
    render(
      <QuoteBreakdown
        quote={{ ...INTERCITY, destinationCity: 'Белград', distanceKm: undefined, breakdown: [] }}
      />,
    )

    expect(screen.getByText('Белград (по городу)')).toBeInTheDocument()
  })
})
