import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from './App'

const CITIES = [
  { id: 1, name: 'Белград', latitude: 44.7866, longitude: 20.4489 },
  { id: 2, name: 'Нови-Сад', latitude: 45.2671, longitude: 19.8335 },
]

const QUOTE = {
  originCity: 'Белград',
  destinationCity: 'Нови-Сад',
  distanceKm: 94,
  loadSizeCode: 'LIGHT',
  urgencyCode: 'STANDARD',
  currency: 'RSD',
  breakdown: [
    { label: 'База (маршрут)', amountMinor: 276800 },
    { label: 'За объём груза', amountMinor: 0 },
    { label: 'Минимальная стоимость заказа', amountMinor: 113200 },
  ],
  totalAmountMinor: 390000,
}

function stubFetch(onQuote: (body: unknown) => Response) {
  vi.stubGlobal(
    'fetch',
    vi.fn(async (input: Request | RequestInfo | URL, init?: RequestInit) => {
      const request = input instanceof Request ? input : new Request(input, init)
      const url = new URL(request.url, 'http://localhost').pathname
      if (url === '/api/v1/cities') {
        return jsonResponse(200, CITIES)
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
  it('loads cities, quotes the default route and offers the Telegram CTA', async () => {
    stubFetch(() => jsonResponse(200, QUOTE))

    render(<App />)

    expect(await screen.findByText('3 900 RSD')).toBeInTheDocument()
    expect(screen.getByText('База (маршрут)')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Заказать в Telegram →' })).toBeInTheDocument()
  })

  it('re-quotes when the form changes', async () => {
    let lastBody: { loadSizeCode?: string } = {}
    stubFetch((body) => {
      lastBody = body as typeof lastBody
      return jsonResponse(200, QUOTE)
    })

    render(<App />)
    await screen.findByText('3 900 RSD')

    await userEvent.click(screen.getByRole('button', { name: 'Много вещей' }))

    await waitFor(() => expect(lastBody.loadSizeCode).toBe('HEAVY'))
  })

  it('shows the API problem detail when the quote is rejected', async () => {
    stubFetch(() =>
      jsonResponse(
        422,
        { title: 'Validation failed', status: 422, detail: 'destinationCityId must reference an active city' },
        'application/problem+json',
      ),
    )

    render(<App />)

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'destinationCityId must reference an active city',
    )
  })

  it('shows an error when the city list cannot be loaded', async () => {
    vi.stubGlobal('fetch', vi.fn(async () => {
      throw new TypeError('network down')
    }))

    render(<App />)

    expect(await screen.findByRole('alert')).toHaveTextContent('Не удалось загрузить список городов')
  })
})
