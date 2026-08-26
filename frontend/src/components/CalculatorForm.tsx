import type { City } from '../api/client'
import { strings } from '../strings'

export interface QuoteFormValue {
  originCityId: number
  destinationCityId: number
  loadSizeCode: 'LIGHT' | 'HEAVY'
  urgencyCode: 'STANDARD' | 'SAME_DAY'
}

interface Props {
  cities: City[]
  value: QuoteFormValue
  onChange: (value: QuoteFormValue) => void
}

const LOAD_SIZES = ['LIGHT', 'HEAVY'] as const
const URGENCIES = ['STANDARD', 'SAME_DAY'] as const

export function CalculatorForm({ cities, value, onChange }: Props) {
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

      <div className="field">
        <label id="load-size-label">{strings.loadSizeLabel}</label>
        <div className="segmented" role="group" aria-labelledby="load-size-label">
          {LOAD_SIZES.map((code) => (
            <button
              key={code}
              type="button"
              aria-pressed={value.loadSizeCode === code}
              onClick={() => onChange({ ...value, loadSizeCode: code })}
            >
              {strings.loadSizes[code]}
            </button>
          ))}
        </div>
      </div>

      <div className="field">
        <label id="urgency-label">{strings.urgencyLabel}</label>
        <div className="segmented" role="group" aria-labelledby="urgency-label">
          {URGENCIES.map((code) => (
            <button
              key={code}
              type="button"
              aria-pressed={value.urgencyCode === code}
              onClick={() => onChange({ ...value, urgencyCode: code })}
            >
              {strings.urgencies[code]}
            </button>
          ))}
        </div>
      </div>
    </div>
  )
}
