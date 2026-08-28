import type { City, PricingOptions, UrgencyCode } from '../api/client'
import { strings } from '../strings'
import { HoursStepper } from './HoursStepper'

export interface QuoteFormValue {
  originCityId: number
  destinationCityId: number
  estimatedHours: number
  urgencyCode: UrgencyCode
}

interface Props {
  cities: City[]
  options: PricingOptions
  value: QuoteFormValue
  onChange: (value: QuoteFormValue) => void
}

export function CalculatorForm({ cities, options, value, onChange }: Props) {
  const sameCity = value.originCityId === value.destinationCityId

  return (
    <div className="ticket-body">
      <div className="field-row">
        <div className="field">
          <label htmlFor="origin">{strings.fromLabel}</label>
          <select
            id="origin"
            value={value.originCityId}
            onChange={(e) => onChange({ ...value, originCityId: Number(e.target.value) })}
          >
            {cities.map((city) => (
              <option key={city.id} value={city.id}>
                {city.name}
              </option>
            ))}
          </select>
        </div>
        <div className="field">
          <label htmlFor="destination">{strings.toLabel}</label>
          <select
            id="destination"
            value={value.destinationCityId}
            onChange={(e) => onChange({ ...value, destinationCityId: Number(e.target.value) })}
          >
            {cities.map((city) => (
              <option key={city.id} value={city.id}>
                {city.name}
              </option>
            ))}
          </select>
        </div>
      </div>

      {sameCity ? (
        <HoursStepper
          hours={value.estimatedHours}
          minimumHours={options.minimumHours!}
          ratePerHourMinor={options.ratePerHourMinor!}
          onChange={(hours) => onChange({ ...value, estimatedHours: hours })}
        />
      ) : (
        <p className="field-hint">{strings.intercityNote}</p>
      )}

      <div className="field">
        <label id="urgency-label">{strings.urgencyLabel}</label>
        <div className="segmented" role="group" aria-labelledby="urgency-label">
          {(options.urgencyOptions ?? []).map((option) => (
            <button
              key={option.code}
              type="button"
              aria-pressed={value.urgencyCode === option.code}
              onClick={() => onChange({ ...value, urgencyCode: option.code as UrgencyCode })}
            >
              {strings.urgencies[option.code!] ?? option.label}
            </button>
          ))}
        </div>
      </div>
    </div>
  )
}
