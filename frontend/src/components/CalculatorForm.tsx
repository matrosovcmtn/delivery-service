import type { City } from '../api/client'
import { strings } from '../strings'

export interface QuoteFormValue {
  originCityId: number
  destinationCityId: number
  originDistrictId: number | null
  destinationDistrictId: number | null
  loadSizeCode: 'SMALL' | 'MEDIUM' | 'LARGE' | 'XLARGE'
  crewCode: 'ONE' | 'TWO'
  accessCode: 'ELEVATOR' | 'STAIRS'
  urgencyCode: 'STANDARD' | 'SAME_DAY'
}

interface Props {
  cities: City[]
  value: QuoteFormValue
  onChange: (value: QuoteFormValue) => void
}

const LOAD_SIZES = ['SMALL', 'MEDIUM', 'LARGE', 'XLARGE'] as const
const CREWS = ['ONE', 'TWO'] as const
const ACCESSES = ['ELEVATOR', 'STAIRS'] as const
const URGENCIES = ['STANDARD', 'SAME_DAY'] as const

export function CalculatorForm({ cities, value, onChange }: Props) {
  const originCity = cities.find((c) => c.id === value.originCityId)
  const destinationCity = cities.find((c) => c.id === value.destinationCityId)

  function selectCity(side: 'origin' | 'destination', cityId: number) {
    // Districts belong to a city — dropping the stale one keeps the request valid.
    onChange(
      side === 'origin'
        ? { ...value, originCityId: cityId, originDistrictId: null }
        : { ...value, destinationCityId: cityId, destinationDistrictId: null },
    )
  }

  return (
    <div className="ticket-body">
      <div className="field-row">
        <div className="field">
          <label htmlFor="origin">{strings.fromLabel}</label>
          <select
            id="origin"
            value={value.originCityId}
            onChange={(e) => selectCity('origin', Number(e.target.value))}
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
            onChange={(e) => selectCity('destination', Number(e.target.value))}
          >
            {cities.map((city) => (
              <option key={city.id} value={city.id}>
                {city.name}
              </option>
            ))}
          </select>
        </div>
      </div>

      {(originCity?.districts?.length || destinationCity?.districts?.length) && (
        <div className="field-row">
          {originCity?.districts?.length ? (
            <div className="field">
              <label htmlFor="origin-district">{strings.fromDistrictLabel}</label>
              <select
                id="origin-district"
                value={value.originDistrictId ?? ''}
                onChange={(e) =>
                  onChange({
                    ...value,
                    originDistrictId: e.target.value === '' ? null : Number(e.target.value),
                  })
                }
              >
                <option value="">{strings.districtAny}</option>
                {originCity.districts.map((district) => (
                  <option key={district.id} value={district.id}>
                    {district.name}
                  </option>
                ))}
              </select>
            </div>
          ) : null}
          {destinationCity?.districts?.length ? (
            <div className="field">
              <label htmlFor="destination-district">{strings.toDistrictLabel}</label>
              <select
                id="destination-district"
                value={value.destinationDistrictId ?? ''}
                onChange={(e) =>
                  onChange({
                    ...value,
                    destinationDistrictId: e.target.value === '' ? null : Number(e.target.value),
                  })
                }
              >
                <option value="">{strings.districtAny}</option>
                {destinationCity.districts.map((district) => (
                  <option key={district.id} value={district.id}>
                    {district.name}
                  </option>
                ))}
              </select>
            </div>
          ) : null}
        </div>
      )}

      <div className="field">
        <label id="load-size-label">{strings.loadSizeLabel}</label>
        <div className="cards" role="group" aria-labelledby="load-size-label">
          {LOAD_SIZES.map((code) => (
            <button
              key={code}
              type="button"
              className="card-option"
              aria-pressed={value.loadSizeCode === code}
              onClick={() => onChange({ ...value, loadSizeCode: code })}
            >
              <span className="card-title">{strings.loadSizes[code].label}</span>
              <span className="card-hint">{strings.loadSizes[code].hint}</span>
            </button>
          ))}
        </div>
      </div>

      <div className="field-row">
        <div className="field">
          <label id="crew-label">{strings.crewLabel}</label>
          <div className="segmented" role="group" aria-labelledby="crew-label">
            {CREWS.map((code) => (
              <button
                key={code}
                type="button"
                aria-pressed={value.crewCode === code}
                onClick={() => onChange({ ...value, crewCode: code })}
              >
                {strings.crews[code]}
              </button>
            ))}
          </div>
        </div>
        <div className="field">
          <label id="access-label">{strings.accessLabel}</label>
          <div className="segmented" role="group" aria-labelledby="access-label">
            {ACCESSES.map((code) => (
              <button
                key={code}
                type="button"
                aria-pressed={value.accessCode === code}
                onClick={() => onChange({ ...value, accessCode: code })}
              >
                {strings.accesses[code]}
              </button>
            ))}
          </div>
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
