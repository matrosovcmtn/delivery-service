import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { QuoteBreakdown } from './QuoteBreakdown'
import type { QuoteResponse } from '../api/client'

const INTERCITY: QuoteResponse = {
  originCity: 'Белград',
  destinationCity: 'Нови-Сад',
  estimatedHours: null,
  distanceKm: 94,
  urgencyCode: 'SAME_DAY',
  currency: 'RSD',
  breakdown: [
    { label: 'Межгородская подача', amountMinor: 550000 },
    { label: 'Срочность', amountMinor: 50000 },
  ],
  totalAmountMinor: 600000,
}

const HOURLY: QuoteResponse = {
  originCity: 'Белград',
  destinationCity: 'Белград',
  estimatedHours: 3,
  distanceKm: null,
  urgencyCode: 'STANDARD',
  currency: 'RSD',
  breakdown: [{ label: 'Работа курьера', amountMinor: 600000 }],
  totalAmountMinor: 600000,
}

describe('QuoteBreakdown', () => {
  it('shows the intercity route with its distance and every line', () => {
    render(<QuoteBreakdown quote={INTERCITY} />)

    expect(screen.getByText('Белград → Нови-Сад, ~94 км')).toBeInTheDocument()
    expect(screen.getByText('Межгородская подача')).toBeInTheDocument()
    expect(screen.getByText('5 500 RSD')).toBeInTheDocument()
    expect(screen.getByText('500 RSD')).toBeInTheDocument()
  })

  it('labels an in-city route without a distance', () => {
    render(<QuoteBreakdown quote={HOURLY} />)

    expect(screen.getByText('Белград (по городу)')).toBeInTheDocument()
    expect(screen.getByText('Работа курьера')).toBeInTheDocument()
    expect(screen.getByText('6 000 RSD')).toBeInTheDocument()
  })
})
