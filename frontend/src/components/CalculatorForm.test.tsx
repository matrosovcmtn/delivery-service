import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { CalculatorForm } from './CalculatorForm'
import type { QuoteFormValue } from './CalculatorForm'

const CITIES = [
  {
    id: 1,
    name: 'Белград',
    latitude: 44.7866,
    longitude: 20.4489,
    districts: [
      { id: 1, name: 'Врачар', surchargeAmountMinor: 0 },
      { id: 2, name: 'Гроцка', surchargeAmountMinor: 110000 },
    ],
  },
  { id: 2, name: 'Нови-Сад', latitude: 45.2671, longitude: 19.8335, districts: [] },
]

const VALUE: QuoteFormValue = {
  originCityId: 1,
  destinationCityId: 1,
  originDistrictId: null,
  destinationDistrictId: null,
  loadSizeCode: 'SMALL',
  crewCode: 'ONE',
  accessCode: 'ELEVATOR',
  urgencyCode: 'STANDARD',
}

describe('CalculatorForm', () => {
  it('offers every servable city in both selects', () => {
    render(<CalculatorForm cities={CITIES} value={VALUE} onChange={() => {}} />)

    for (const select of [screen.getByLabelText('Откуда'), screen.getByLabelText('Куда')]) {
      expect(select).toContainHTML('Белград')
      expect(select).toContainHTML('Нови-Сад')
    }
  })

  it('offers the districts of the selected city', async () => {
    const onChange = vi.fn()
    render(<CalculatorForm cities={CITIES} value={VALUE} onChange={onChange} />)

    const districtSelect = screen.getByLabelText('Район отправления')
    expect(districtSelect).toContainHTML('Врачар')
    expect(districtSelect).toContainHTML('Гроцка')

    await userEvent.selectOptions(districtSelect, '2')
    expect(onChange).toHaveBeenCalledWith({ ...VALUE, originDistrictId: 2 })
  })

  it('hides the district select for a city without districts', () => {
    render(
      <CalculatorForm
        cities={CITIES}
        value={{ ...VALUE, originCityId: 2, destinationCityId: 2 }}
        onChange={() => {}}
      />,
    )

    expect(screen.queryByLabelText('Район отправления')).not.toBeInTheDocument()
  })

  it('clears a stale district when the city changes', async () => {
    const onChange = vi.fn()
    render(
      <CalculatorForm
        cities={CITIES}
        value={{ ...VALUE, originDistrictId: 2 }}
        onChange={onChange}
      />,
    )

    await userEvent.selectOptions(screen.getByLabelText('Откуда'), '2')

    expect(onChange).toHaveBeenCalledWith({
      ...VALUE,
      originCityId: 2,
      originDistrictId: null,
    })
  })

  it('shows load categories with their kg and dimension ranges', () => {
    render(<CalculatorForm cities={CITIES} value={VALUE} onChange={() => {}} />)

    expect(screen.getByText('до 10 кг · до 40×30×20 см')).toBeInTheDocument()
    expect(screen.getByText('10–50 кг · до 80×60×50 см')).toBeInTheDocument()
    expect(screen.getByText('более 150 кг')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /Небольшая посылка/ })).toHaveAttribute(
      'aria-pressed',
      'true',
    )
  })

  it('reports load size, crew, access and urgency changes', async () => {
    const onChange = vi.fn()
    render(<CalculatorForm cities={CITIES} value={VALUE} onChange={onChange} />)

    await userEvent.click(screen.getByRole('button', { name: /Крупный груз/ }))
    expect(onChange).toHaveBeenCalledWith({ ...VALUE, loadSizeCode: 'LARGE' })

    await userEvent.click(screen.getByRole('button', { name: 'Водитель + грузчик' }))
    expect(onChange).toHaveBeenCalledWith({ ...VALUE, crewCode: 'TWO' })

    await userEvent.click(screen.getByRole('button', { name: 'Пешком выше 1-го' }))
    expect(onChange).toHaveBeenCalledWith({ ...VALUE, accessCode: 'STAIRS' })

    await userEvent.click(screen.getByRole('button', { name: 'Срочная · сегодня' }))
    expect(onChange).toHaveBeenCalledWith({ ...VALUE, urgencyCode: 'SAME_DAY' })
  })
})
