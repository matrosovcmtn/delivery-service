import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from './App'

const CITIES = [
  { id: 1, name: 'Белград', latitude: 44.7866, longitude: 20.4489 },
  { id: 2, name: 'Нови-Сад', latitude: 45.2671, longitude: 19.8335 },
]

const OPTIONS = {
  ratePerHourMinor: 200000,
  minimumHours: 2,
  currency: 'RSD',
  urgencyOptions: [
    { code: 'STANDARD', label: 'Обычная · 1–2 дня' },
    { code: 'SAME_DAY', label: 'Срочная · сегодня' },
  ],
}

const HOURLY_QUOTE = {
  originCity: 'Белград',
  destinationCity: 'Белград',
  estimatedHours: 2,
  distanceKm: null,
  urgencyCode: 'STANDARD',
  currency: 'RSD',
  breakdown: [{ label: 'Работа курьера', amountMinor: 400000 }],
  totalAmountMinor: 400000,
}

type QuoteBody = {
  originCityId?: number
  destinationCityId?: number
  estimatedHours?: number
  urgencyCode?: string
}

function stubFetch(onQuote: (body: QuoteBody) => Response) {
  vi.stubGlobal(
    'fetch',
    vi.fn(async (input: Request | RequestInfo | URL, init?: RequestInit) => {
      const request = input instanceof Request ? input : new Request(input, init)
      const url = new URL(request.url, 'http://localhost').pathname
      if (url === '/api/v1/cities') {
        return jsonResponse(200, CITIES)
      }
      if (url === '/api/v1/pricing-options') {
        return jsonResponse(200, OPTIONS)
      }
      if (url === '/api/v1/quotes') {
        return onQuote(await request.json())
      }
      throw new Error('unexpected request: ' + url)
    }),
  )
}

function jsonResponse(status: number, body: unknown, contentType = 'application/json') {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': contentType },
  })
}

afterEach(() => vi.unstubAllGlobals())

describe('App', () => {
  it('quotes the default in-city route at the minimum hours', async () => {
    let lastBody: QuoteBody = {}
    stubFetch((body) => {
      lastBody = body
      return jsonResponse(200, HOURLY_QUOTE)
    })

    render(<App />)

    // \s matches the non-breaking space the formatter groups digits with
    await waitFor(() =>
      expect(screen.getByLabelText('Ориентировочная цена')).toHaveTextContent(/^4\s000\sRSD$/),
    )
    expect(lastBody.estimatedHours).toBe(2)
    expect(screen.getByText('Работа курьера')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Заказать в Telegram →' })).toBeInTheDocument()
  })

  it('re-quotes with more hours when the stepper is used', async () => {
    let lastBody: QuoteBody = {}
    stubFetch((body) => {
      lastBody = body
      return jsonResponse(200, HOURLY_QUOTE)
    })

    render(<App />)
    await waitFor(() => expect(lastBody.estimatedHours).toBe(2))

    await userEvent.click(screen.getByRole('button', { name: 'Больше на час' }))

    await waitFor(() => expect(lastBody.estimatedHours).toBe(3))
  })

  it('omits the hours once the route becomes intercity', async () => {
    let lastBody: QuoteBody = {}
    stubFetch((body) => {
      lastBody = body
      return jsonResponse(200, {
        ...HOURLY_QUOTE,
        destinationCity: 'Нови-Сад',
        estimatedHours: null,
        distanceKm: 94,
      })
    })

    render(<App />)
    await waitFor(() => expect(lastBody.estimatedHours).toBe(2))

    await userEvent.selectOptions(screen.getByLabelText('Куда'), '2')

    await waitFor(() => {
      expect(lastBody.destinationCityId).toBe(2)
      expect(lastBody.estimatedHours).toBeUndefined()
    })
  })

  it('shows the API problem detail when the quote is rejected', async () => {
    stubFetch(() =>
      jsonResponse(
        422,
        { title: 'Validation failed', status: 422, detail: 'estimatedHours must be at least 2' },
        'application/problem+json',
      ),
    )

    render(<App />)

    expect(await screen.findByRole('alert')).toHaveTextContent('estimatedHours must be at least 2')
  })

  it('shows an error when the reference data cannot be loaded', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => {
        throw new TypeError('network down')
      }),
    )

    render(<App />)

    expect(await screen.findByRole('alert')).toHaveTextContent('Не удалось загрузить список городов')
  })
})
