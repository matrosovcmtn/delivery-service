import { describe, expect, it } from 'vitest'
import { buildOrderText, formatRsd } from './format'
import type { QuoteResponse } from './api/client'

describe('formatRsd', () => {
  it('converts minor units to grouped major units', () => {
    expect(formatRsd(460000)).toBe('4\u00A0600\u00A0RSD')
    expect(formatRsd(390000)).toBe('3\u00A0900\u00A0RSD')
    expect(formatRsd(123456789)).toBe('1\u00A0234\u00A0567\u00A0RSD')
  })

  it('handles zero and negative rounding amounts', () => {
    expect(formatRsd(0)).toBe('0\u00A0RSD')
    expect(formatRsd(-2200)).toBe('−22\u00A0RSD')
  })
})

describe('buildOrderText', () => {
  const quote: QuoteResponse = {
    originCity: 'Белград',
    destinationCity: 'Нови-Сад',
    distanceKm: 94,
    loadSizeCode: 'HEAVY',
    urgencyCode: 'SAME_DAY',
    currency: 'RSD',
    breakdown: [],
    totalAmountMinor: 460000,
  }

  it('renders the request the courier reads', () => {
    const text = buildOrderText(quote)

    expect(text).toContain('Откуда: Белград')
    expect(text).toContain('Куда: Нови-Сад')
    expect(text).toContain('Объём: Много вещей')
    expect(text).toContain('Срочность: Срочная · сегодня')
    expect(text).toContain('4\u00A0600\u00A0RSD')
  })

  it('marks same-city delivery explicitly', () => {
    const text = buildOrderText({ ...quote, destinationCity: 'Белград', distanceKm: undefined })

    expect(text).toContain('Куда: Белград (по городу)')
  })
})
