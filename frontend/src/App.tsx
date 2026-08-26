import { useEffect, useState } from 'react'
import { api } from './api/client'
import type { City, QuoteResponse } from './api/client'
import { CalculatorForm } from './components/CalculatorForm'
import type { QuoteFormValue } from './components/CalculatorForm'
import { QuoteBreakdown } from './components/QuoteBreakdown'
import { TelegramCtaButton } from './components/TelegramCtaButton'
import { ThemeToggle } from './components/ThemeToggle'
import { formatRsd } from './format'
import { strings } from './strings'

type QuoteState =
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'ready'; quote: QuoteResponse }

export default function App() {
  const [cities, setCities] = useState<City[] | null>(null)
  const [citiesFailed, setCitiesFailed] = useState(false)
  const [form, setForm] = useState<QuoteFormValue | null>(null)
  const [quote, setQuote] = useState<QuoteState>({ status: 'loading' })

  useEffect(() => {
    api
      .GET('/api/v1/cities')
      .then(({ data }) => {
        if (!data || data.length === 0) {
          setCitiesFailed(true)
          return
        }
        setCities(data)
        setForm({
          originCityId: data[0].id!,
          destinationCityId: data[0].id!,
          originDistrictId: null,
          destinationDistrictId: null,
          loadSizeCode: 'SMALL',
          crewCode: 'ONE',
          accessCode: 'ELEVATOR',
          urgencyCode: 'STANDARD',
        })
      })
      .catch(() => setCitiesFailed(true))
  }, [])

  useEffect(() => {
    if (!form) return
    const controller = new AbortController()
    // Synchronizing with the server is exactly what this effect is for; the
    // synchronous reset just marks the in-flight state.
    // eslint-disable-next-line react/set-state-in-effect
    setQuote({ status: 'loading' })
    api
      .POST('/api/v1/quotes', {
        body: {
          ...form,
          originDistrictId: form.originDistrictId ?? undefined,
          destinationDistrictId: form.destinationDistrictId ?? undefined,
        },
        signal: controller.signal,
      })
      .then(({ data, error }) => {
        if (data) {
          setQuote({ status: 'ready', quote: data })
        } else {
          setQuote({ status: 'error', message: error?.detail ?? strings.quoteError })
        }
      })
      .catch(() => {
        if (!controller.signal.aborted) {
          setQuote({ status: 'error', message: strings.quoteError })
        }
      })
    return () => controller.abort()
  }, [form])

  return (
    <div className="wrap">
      <header className="hero">
        <div className="hero-top">
          <div className="route" aria-hidden="true">
            <svg viewBox="0 0 300 22" preserveAspectRatio="none">
              <circle className="route-dot" cx="8" cy="11" r="5" />
              <line className="route-line" x1="18" y1="11" x2="282" y2="11" />
              <circle className="route-dot end" cx="292" cy="11" r="5" />
            </svg>
          </div>
          <ThemeToggle />
        </div>
        <h1 className="display">
          {strings.title.split('\n').map((part, i) => (
            <span key={part}>
              {i > 0 && <br />}
              {part}
            </span>
          ))}
        </h1>
        <p className="lede">{strings.lede}</p>
        <p className="trust eyebrow">{strings.trust}</p>
      </header>

      <div className="ticket">
        {cities && form ? (
          <CalculatorForm cities={cities} value={form} onChange={setForm} />
        ) : (
          <div className="ticket-body">
            <p className="status-note" role={citiesFailed ? 'alert' : 'status'}>
              {citiesFailed ? strings.citiesLoadError : '…'}
            </p>
          </div>
        )}

        <div className="tear" />

        <div className="result">
          <div className="result-top">
            <span className="result-label">{strings.resultLabel}</span>
            {/* <output> announces the recalculated price to screen readers. */}
            <output className="price mono" aria-label={strings.resultLabel}>
              {quote.status === 'ready' ? formatRsd(quote.quote.totalAmountMinor ?? 0) : '—'}
            </output>
          </div>

          {quote.status === 'error' && (
            <p className="status-note" role="alert">
              {quote.message}
            </p>
          )}
          {quote.status === 'ready' && <QuoteBreakdown quote={quote.quote} />}

          <p className="disclaimer">{strings.disclaimer}</p>

          {quote.status === 'ready' && <TelegramCtaButton quote={quote.quote} />}
        </div>
      </div>

      <footer>
        <p className="foot-note">{strings.footNote}</p>
      </footer>
    </div>
  )
}
