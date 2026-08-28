import { formatRsd } from '../format'
import { strings } from '../strings'

interface Props {
  hours: number
  minimumHours: number
  ratePerHourMinor: number
  onChange: (hours: number) => void
}

/** Hours of courier time — the only in-city price input (SPEC §3). */
export function HoursStepper({ hours, minimumHours, ratePerHourMinor, onChange }: Props) {
  return (
    <div className="field">
      <label id="hours-label">{strings.hoursLabel}</label>
      <div className="stepper" role="group" aria-labelledby="hours-label">
        <button
          type="button"
          onClick={() => onChange(hours - 1)}
          disabled={hours <= minimumHours}
          aria-label={strings.hoursDecrease}
        >
          −
        </button>
        <output className="stepper-value mono" aria-live="polite">
          {hours} {strings.hoursUnit}
        </output>
        <button type="button" onClick={() => onChange(hours + 1)} aria-label={strings.hoursIncrease}>
          +
        </button>
      </div>
      <p className="field-hint">{strings.hoursHint(formatRsd(ratePerHourMinor), minimumHours)}</p>
    </div>
  )
}
