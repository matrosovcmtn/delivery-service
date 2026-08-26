import { useState } from 'react'
import type { QuoteResponse } from '../api/client'
import { TELEGRAM_USERNAME } from '../config'
import { buildOrderText } from '../format'
import { strings } from '../strings'

interface Props {
  quote: QuoteResponse
}

/**
 * Client-side deep link only (see SPEC scope): the quote is prefilled as
 * message text, nothing is sent to our backend.
 */
export function TelegramCtaButton({ quote }: Props) {
  const [copyLabel, setCopyLabel] = useState(strings.ctaCopy)
  const orderText = buildOrderText(quote)
  const href = `https://t.me/${TELEGRAM_USERNAME}?text=${encodeURIComponent(orderText)}`

  async function copy() {
    try {
      await navigator.clipboard.writeText(orderText)
      setCopyLabel(strings.ctaCopied)
    } catch {
      setCopyLabel(strings.ctaCopyFailed)
    }
    setTimeout(() => setCopyLabel(strings.ctaCopy), 1600)
  }

  return (
    <div className="cta">
      <a className="button" href={href} target="_blank" rel="noopener noreferrer">
        {strings.ctaOrder}
      </a>
      <button className="copy-btn" type="button" onClick={copy}>
        {copyLabel}
      </button>
    </div>
  )
}
