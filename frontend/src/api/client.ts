import createClient from 'openapi-fetch'
import type { components, paths } from './schema'

// Same-origin base URL: the dev server proxies /api to the backend (see
// vite.config.ts), nginx does the same in the Docker image. The origin is
// spelled out because Node's Request (used by the test runner) rejects
// relative URLs; fetch is resolved lazily so tests can stub the global.
export const api = createClient<paths>({
  baseUrl: globalThis.location.origin,
  fetch: (request) => globalThis.fetch(request),
})

export type City = components['schemas']['CityResponse']
export type QuoteRequest = components['schemas']['QuoteRequest']
export type QuoteResponse = components['schemas']['QuoteResponse']
export type QuoteLine = components['schemas']['QuoteLineResponse']
export type PricingOptions = components['schemas']['PricingOptionsResponse']
/** Urgency codes the API accepts; the labels come from /pricing-options at runtime. */
export type UrgencyCode = NonNullable<QuoteRequest['urgencyCode']>
