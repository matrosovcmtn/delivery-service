import { describe, expect, it } from 'vitest'
import { buildOrderText, formatRsd } from './format'
import type { QuoteResponse } from './api/client'

describe('formatRsd', () => {
  it('converts minor units to grouped major units', () => {
    expect(formatRsd(460000)).toBe('4 600 RSD')
    expect(formatRsd(390000)).toBe('3 900 RSD')
    expect(formatRsd(123456789)).toBe('1 234 567 RSD')
  })

  it('handles zero and negative rounding amounts', () => {
    expect(formatRsd(0)).toBe('0 RSD')
    expect(formatRsd(-2200)).toBe('−22 RSD')
  })
})

describe('buildOrderText', () => {
  const quote: QuoteResponse = {
    originCity: 'Белград',
    destinationCity: 'Нови-Сад',
    originDistrict: null,
    destinationDistrict: null,
    distanceKm: 94,
    loadSizeCode: 'LARGE',
    crewCode: 'TWO',
    accessCode: 'STAIRS',
    urgencyCode: 'SAME_DAY',
    currency: 'RSD',
    breakdown: [],
    totalAmountMinor: 460000,
  }

  it('renders the request the courier reads', () => {
    const text = buildOrderText(quote)

    expect(text).toContain('Откуда: Белград')
    expect(text).toContain('Куда: Нови-Сад')
    expect(text).toContain('Груз: Крупный груз (50–150 кг · мебель, техника)')
    expect(text).toContain('Грузчики: Водитель + грузчик')
    expect(text).toContain('Подъём: Пешком выше 1-го')
    expect(text).toContain('Срочность: Срочная · сегодня')
    expect(text).toContain('4 600 RSD')
  })

  it('names the districts when they are picked', () => {
    const text = buildOrderText({
      ...quote,
      destinationCity: 'Белград',
      originDistrict: 'Врачар',
      destinationDistrict: 'Гроцка',
      distanceKm: undefined,
    })

    expect(text).toContain('Откуда: Белград, Врачар')
    expect(text).toContain('Куда: Белград, Гроцка')
  })

  it('marks same-city delivery explicitly when no district is picked', () => {
    const text = buildOrderText({ ...quote, destinationCity: 'Белград', distanceKm: undefined })

    expect(text).toContain('Куда: Белград (по городу)')
  })
})
