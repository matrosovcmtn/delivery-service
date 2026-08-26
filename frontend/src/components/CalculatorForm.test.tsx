import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { CalculatorForm } from './CalculatorForm'
import type { QuoteFormValue } from './CalculatorForm'

const CITIES = [
  { id: 1, name: 'Белград', latitude: 44.7866, longitude: 20.4489 },
  { id: 2, name: 'Нови-Сад', latitude: 45.2671, longitude: 19.8335 },
]

const VALUE: QuoteFormValue = {
  originCityId: 1,
  destinationCityId: 2,
  loadSizeCode: 'LIGHT',
  urgencyCode: 'STANDARD',
}

describe('CalculatorForm', () => {
  it('offers every servable city in both selects', () => {
    render(<CalculatorForm cities={CITIES} value={VALUE} onChange={() => {}} />)

    const origin = screen.getByLabelText('Откуда')
    const destination = screen.getByLabelText('Куда')
    for (const select of [origin, destination]) {
      expect(select).toContainHTML('Белград')
      expect(select).toContainHTML('Нови-Сад')
    }
  })

  it('reports a destination change', async () => {
    const onChange = vi.fn()
    render(<CalculatorForm cities={CITIES} value={VALUE} onChange={onChange} />)

    await userEvent.selectOptions(screen.getByLabelText('Куда'), '1')

    expect(onChange).toHaveBeenCalledWith({ ...VALUE, destinationCityId: 1 })
  })

  it('reports load size and urgency toggles and marks the active one', async () => {
    const onChange = vi.fn()
    render(<CalculatorForm cities={CITIES} value={VALUE} onChange={onChange} />)

    expect(screen.getByRole('button', { name: 'Мало вещей' })).toHaveAttribute('aria-pressed', 'true')

    await userEvent.click(screen.getByRole('button', { name: 'Много вещей' }))
    expect(onChange).toHaveBeenCalledWith({ ...VALUE, loadSizeCode: 'HEAVY' })

    await userEvent.click(screen.getByRole('button', { name: 'Срочная · сегодня' }))
    expect(onChange).toHaveBeenCalledWith({ ...VALUE, urgencyCode: 'SAME_DAY' })
  })
})
