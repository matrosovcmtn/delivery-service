import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { TelegramCtaButton } from './TelegramCtaButton'
import type { QuoteResponse } from '../api/client'

const QUOTE: QuoteResponse = {
  originCity: 'Белград',
  destinationCity: 'Белград',
  originDistrict: 'Врачар',
  destinationDistrict: null,
  loadSizeCode: 'SMALL',
  crewCode: 'ONE',
  accessCode: 'ELEVATOR',
  urgencyCode: 'STANDARD',
  currency: 'RSD',
  breakdown: [],
  totalAmountMinor: 390000,
}

describe('TelegramCtaButton', () => {
  it('deep-links to the courier with the quote prefilled', () => {
    render(<TelegramCtaButton quote={QUOTE} />)

    const link = screen.getByRole('link', { name: 'Заказать в Telegram →' })
    const href = link.getAttribute('href')!
    expect(href.startsWith('https://t.me/matrosovcmtn?text=')).toBe(true)

    const text = decodeURIComponent(href.split('?text=')[1])
    expect(text).toContain('Здравствуйте! Хочу заказать доставку.')
    expect(text).toContain('Откуда: Белград, Врачар')
    expect(text).toContain('3 900 RSD')
  })

  it('opens in a new tab safely', () => {
    render(<TelegramCtaButton quote={QUOTE} />)

    const link = screen.getByRole('link', { name: 'Заказать в Telegram →' })
    expect(link).toHaveAttribute('target', '_blank')
    expect(link.getAttribute('rel')).toContain('noopener')
  })
})
