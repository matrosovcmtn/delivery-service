import { describe, expect, it } from 'vitest'
import { buildOrderText, formatRsd } from './format'
import type { QuoteResponse } from './api/client'

describe('formatRsd', () => {
  it('converts minor units to grouped major units', () => {
    expect(formatRsd(460000)).toBe('4 600 RSD')
    expect(formatRsd(400000)).toBe('4 000 RSD')
    expect(formatRsd(123456789)).toBe('1 234 567 RSD')
  })

  it('handles zero and negative rounding amounts', () => {
    expect(formatRsd(0)).toBe('0 RSD')
    expect(formatRsd(-2200)).toBe('−22 RSD')
  })
})

describe('buildOrderText', () => {
  const hourly: QuoteResponse = {
    originCity: 'Белград',
    destinationCity: 'Белград',
    estimatedHours: 3,
    distanceKm: null,
    urgencyCode: 'STANDARD',
    currency: 'RSD',
    breakdown: [],
    totalAmountMinor: 600000,
  }

  it('states the hours for an in-city job', () => {
    const text = buildOrderText(hourly)

    expect(text).toContain('Откуда: Белград')
    expect(text).toContain('Куда: Белград (по городу)')
    expect(text).toContain('Часов работы: 3')
    expect(text).toContain('Срочность: Обычная · 1–2 дня')
    expect(text).toContain('6 000 RSD')
  })

  it('omits the hours for an intercity job', () => {
    const text = buildOrderText({
      ...hourly,
      destinationCity: 'Нови-Сад',
      estimatedHours: null,
      distanceKm: 94,
      urgencyCode: 'SAME_DAY',
      totalAmountMinor: 600000,
    })

    expect(text).toContain('Куда: Нови-Сад')
    expect(text).not.toContain('Часов работы')
    expect(text).toContain('Срочность: Срочная · сегодня')
  })
})
