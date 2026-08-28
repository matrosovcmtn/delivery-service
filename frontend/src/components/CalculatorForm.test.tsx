import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { CalculatorForm } from './CalculatorForm'
import type { QuoteFormValue } from './CalculatorForm'
import type { PricingOptions } from '../api/client'

const CITIES = [
  { id: 1, name: 'Белград', latitude: 44.7866, longitude: 20.4489 },
  { id: 2, name: 'Нови-Сад', latitude: 45.2671, longitude: 19.8335 },
]

const OPTIONS: PricingOptions = {
  ratePerHourMinor: 200000,
  minimumHours: 2,
  currency: 'RSD',
  urgencyOptions: [
    { code: 'STANDARD', label: 'Обычная · 1–2 дня' },
    { code: 'SAME_DAY', label: 'Срочная · сегодня' },
  ],
}

const SAME_CITY: QuoteFormValue = {
  originCityId: 1,
  destinationCityId: 1,
  estimatedHours: 2,
  urgencyCode: 'STANDARD',
}

const INTERCITY: QuoteFormValue = { ...SAME_CITY, destinationCityId: 2 }

function renderForm(value: QuoteFormValue, onChange = vi.fn()) {
  render(<CalculatorForm cities={CITIES} options={OPTIONS} value={value} onChange={onChange} />)
  return onChange
}

describe('CalculatorForm', () => {
  it('offers every servable city in both selects', () => {
    renderForm(SAME_CITY)

    for (const select of [screen.getByLabelText('Откуда'), screen.getByLabelText('Куда')]) {
      expect(select).toContainHTML('Белград')
      expect(select).toContainHTML('Нови-Сад')
    }
  })

  it('shows the hours stepper for a same-city route, with the rate and minimum', () => {
    renderForm(SAME_CITY)

    expect(screen.getByText('2 ч')).toBeInTheDocument()
    expect(screen.getByText(/2 000 RSD в час, минимум 2 ч/)).toBeInTheDocument()
  })

  it('hides the hours stepper for an intercity route', () => {
    renderForm(INTERCITY)

    expect(screen.queryByText('2 ч')).not.toBeInTheDocument()
    expect(screen.getByText(/цена фиксированная/)).toBeInTheDocument()
  })

  it('increases and decreases the hours', async () => {
    const onChange = renderForm({ ...SAME_CITY, estimatedHours: 3 })

    await userEvent.click(screen.getByRole('button', { name: 'Больше на час' }))
    expect(onChange).toHaveBeenCalledWith({ ...SAME_CITY, estimatedHours: 4 })

    await userEvent.click(screen.getByRole('button', { name: 'Меньше на час' }))
    expect(onChange).toHaveBeenCalledWith({ ...SAME_CITY, estimatedHours: 2 })
  })

  it('never lets the hours fall below the minimum', async () => {
    const onChange = renderForm(SAME_CITY)

    const decrease = screen.getByRole('button', { name: 'Меньше на час' })
    expect(decrease).toBeDisabled()

    await userEvent.click(decrease)
    expect(onChange).not.toHaveBeenCalled()
  })

  it('offers the urgency options the API returned', async () => {
    const onChange = renderForm(SAME_CITY)

    expect(screen.getByRole('button', { name: 'Обычная · 1–2 дня' })).toHaveAttribute(
      'aria-pressed',
      'true',
    )

    await userEvent.click(screen.getByRole('button', { name: 'Срочная · сегодня' }))
    expect(onChange).toHaveBeenCalledWith({ ...SAME_CITY, urgencyCode: 'SAME_DAY' })
  })

  it('reports a destination change', async () => {
    const onChange = renderForm(SAME_CITY)

    await userEvent.selectOptions(screen.getByLabelText('Куда'), '2')

    expect(onChange).toHaveBeenCalledWith({ ...SAME_CITY, destinationCityId: 2 })
  })
})
