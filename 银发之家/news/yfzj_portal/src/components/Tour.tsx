import { useEffect, useRef, useState } from 'react'
import { CalendarDays, MapPin, Phone, CircleCheck } from 'lucide-react'
import { tour, brand } from '../content'
import { Reveal, storage, TOUR_KEY } from './shared'

type Draft = {
  name: string
  email: string
  phone: string
  forWhom: string
  careType: string
  date: string
  slot: string
  notes: string
}

const empty: Draft = {
  name: '',
  email: '',
  phone: '',
  forWhom: tour.fields.forWhom.options[0],
  careType: tour.fields.careType.options[0],
  date: '',
  slot: '',
  notes: '',
}

type Errors = Partial<Record<keyof Draft, string>>

function todayISO() {
  const d = new Date()
  const m = `${d.getMonth() + 1}`.padStart(2, '0')
  const day = `${d.getDate()}`.padStart(2, '0')
  return `${d.getFullYear()}-${m}-${day}`
}

function validate(d: Draft): Errors {
  const e: Errors = {}
  if (!d.name.trim()) e.name = tour.errors.name
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(d.email.trim())) e.email = tour.errors.email
  if (!d.date) e.date = tour.errors.date
  else if (d.date < todayISO()) e.date = tour.errors.datePast
  if (!d.slot) e.slot = tour.errors.slot
  return e
}

export function TourSection() {
  const [draft, setDraft] = useState<Draft>(empty)
  const [errors, setErrors] = useState<Errors>({})
  const [touched, setTouched] = useState<Partial<Record<keyof Draft, boolean>>>({})
  const [saved, setSaved] = useState<Draft | null>(null)
  const [persisted, setPersisted] = useState(true)
  const confirmRef = useRef<HTMLHeadingElement | null>(null)
  const summaryRef = useRef<HTMLDivElement | null>(null)

  // 载入本设备已保存的预约
  useEffect(() => {
    const raw = storage.get(TOUR_KEY)
    if (!raw) return
    try {
      const parsed = JSON.parse(raw) as Draft
      if (parsed && typeof parsed.name === 'string') {
        setSaved(parsed)
        setDraft(parsed)
      }
    } catch {
      storage.remove(TOUR_KEY)
    }
  }, [])

  useEffect(() => {
    if (saved) confirmRef.current?.focus()
  }, [saved])

  const set = (key: keyof Draft, value: string) => {
    const next = { ...draft, [key]: value }
    setDraft(next)
    if (touched[key] || errors[key]) setErrors(validate(next))
  }

  const blur = (key: keyof Draft) => {
    setTouched((t) => ({ ...t, [key]: true }))
    setErrors(validate(draft))
  }

  const onSubmit = (e: React.FormEvent) => {
    e.preventDefault()
    const found = validate(draft)
    setErrors(found)
    setTouched({ name: true, email: true, date: true, slot: true })
    if (Object.keys(found).length > 0) {
      window.setTimeout(() => summaryRef.current?.focus(), 20)
      return
    }
    const ok = storage.set(TOUR_KEY, JSON.stringify(draft))
    setPersisted(ok)
    setSaved(draft)
  }

  const reset = () => {
    storage.remove(TOUR_KEY)
    setSaved(null)
    setDraft(empty)
    setErrors({})
    setTouched({})
  }

  const errorList = Object.entries(errors).filter(([, v]) => Boolean(v))
  const invalid = (k: keyof Draft) => (touched[k] && errors[k] ? true : undefined)

  return (
    <section id="tour" className="on-dark section-pad bg-evergreen">
      <div className="shell">
        <Reveal>
          <div className="rounded-panel bg-paper p-6 text-evergreen md:p-10">
            <p className="eyebrow m-0">{tour.eyebrow}</p>
            <h2 className="h2">{tour.title}</h2>
            <p className="lede measure mt-5 mb-0 text-pine">{tour.body}</p>

            <div className="mt-9 grid gap-8 lg:grid-cols-12 lg:gap-10">
              {/* 到访信息：移动端先排 */}
              <aside className="order-1 lg:order-2 lg:col-span-5">
                <div className="rounded-card border border-linen bg-ivory p-6">
                  <h3 className="m-0 font-bold" style={{ fontSize: 'var(--fs-body)' }}>
                    {tour.visitInfo.title}
                  </h3>
                  <ul className="m-0 mt-4 list-none p-0">
                    {tour.visitInfo.rows.map((row) => (
                      <li key={row.label} className="border-b border-linen py-3 last:border-b-0">
                        <span
                          className="block font-bold text-pine"
                          style={{ fontSize: 'var(--fs-secondary)' }}
                        >
                          {row.label}
                        </span>
                        <span className="mt-1 block" style={{ fontSize: 'var(--fs-body)' }}>
                          {row.value}
                        </span>
                      </li>
                    ))}
                  </ul>
                  <a
                    href={brand.phoneHref}
                    className="tap mt-4 inline-flex items-center gap-2 font-bold text-clay underline underline-offset-4"
                    style={{ fontSize: 'var(--fs-control)' }}
                  >
                    <Phone size={20} aria-hidden="true" />
                    {brand.phone}
                  </a>
                </div>
              </aside>

              <div className="order-2 lg:order-1 lg:col-span-7">
                {saved ? (
                  <div className="fade-in rounded-card border border-linen bg-ivory p-6">
                    <p className="m-0 flex items-center gap-2 font-bold text-evergreen">
                      <CircleCheck size={24} aria-hidden="true" className="text-clay" />
                      <span>
                        <span ref={confirmRef} tabIndex={-1} style={{ fontSize: 'var(--fs-body)' }}>
                          {tour.confirmTitle}
                        </span>
                      </span>
                    </p>
                    <p className="m-0 mt-3" style={{ fontSize: 'var(--fs-body)', lineHeight: 1.6 }}>
                      {persisted ? tour.confirmBody : tour.storageUnavailable}{' '}
                      {tour.confirmTemplate(saved.date, saved.slot)}
                    </p>
                    <dl className="m-0 mt-4 grid gap-2" style={{ fontSize: 'var(--fs-secondary)' }}>
                      <div className="flex gap-2">
                        <dt className="font-bold text-pine">姓名：</dt>
                        <dd className="m-0">{saved.name}</dd>
                      </div>
                      <div className="flex gap-2">
                        <dt className="font-bold text-pine">为谁了解：</dt>
                        <dd className="m-0">{saved.forWhom}</dd>
                      </div>
                      <div className="flex gap-2">
                        <dt className="font-bold text-pine">意向照护：</dt>
                        <dd className="m-0">{saved.careType}</dd>
                      </div>
                    </dl>
                    <button type="button" className="btn-secondary mt-6" onClick={reset}>
                      {tour.resetLabel}
                    </button>
                  </div>
                ) : (
                  <form onSubmit={onSubmit} noValidate>
                    {errorList.length > 0 && (
                      <div
                        ref={summaryRef}
                        tabIndex={-1}
                        role="alert"
                        aria-live="assertive"
                        className="mb-5 rounded-card border border-clay bg-ivory p-4"
                      >
                        <p className="m-0 font-bold text-clay" style={{ fontSize: 'var(--fs-secondary)' }}>
                          {tour.errorSummaryTitle}
                        </p>
                        <ul className="m-0 mt-2 pl-5" style={{ fontSize: 'var(--fs-secondary)' }}>
                          {errorList.map(([k, v]) => (
                            <li key={k} className="text-clay">
                              {v}
                            </li>
                          ))}
                        </ul>
                      </div>
                    )}

                    <div className="grid gap-5 sm:grid-cols-2">
                      <div>
                        <label className="field-label" htmlFor="tour-name">
                          {tour.fields.name.label}
                          <span className="text-clay"> *</span>
                        </label>
                        <input
                          id="tour-name"
                          className="field"
                          type="text"
                          autoComplete={tour.fields.name.autocomplete}
                          required
                          value={draft.name}
                          aria-invalid={invalid('name')}
                          aria-describedby={errors.name && touched.name ? 'err-name' : undefined}
                          onChange={(e) => set('name', e.target.value)}
                          onBlur={() => blur('name')}
                        />
                        {touched.name && errors.name && (
                          <span className="field-error" id="err-name">
                            {errors.name}
                          </span>
                        )}
                      </div>

                      <div>
                        <label className="field-label" htmlFor="tour-email">
                          {tour.fields.email.label}
                          <span className="text-clay"> *</span>
                        </label>
                        <input
                          id="tour-email"
                          className="field"
                          type="email"
                          autoComplete={tour.fields.email.autocomplete}
                          required
                          value={draft.email}
                          aria-invalid={invalid('email')}
                          aria-describedby={errors.email && touched.email ? 'err-email' : undefined}
                          onChange={(e) => set('email', e.target.value)}
                          onBlur={() => blur('email')}
                        />
                        {touched.email && errors.email && (
                          <span className="field-error" id="err-email">
                            {errors.email}
                          </span>
                        )}
                      </div>

                      <div>
                        <label className="field-label" htmlFor="tour-phone">
                          {tour.fields.phone.label}
                        </label>
                        <input
                          id="tour-phone"
                          className="field"
                          type="tel"
                          autoComplete={tour.fields.phone.autocomplete}
                          value={draft.phone}
                          onChange={(e) => set('phone', e.target.value)}
                        />
                      </div>

                      <div>
                        <label className="field-label" htmlFor="tour-date">
                          {tour.fields.date.label}
                          <span className="text-clay"> *</span>
                        </label>
                        <input
                          id="tour-date"
                          className="field"
                          type="date"
                          required
                          min={todayISO()}
                          value={draft.date}
                          aria-invalid={invalid('date')}
                          aria-describedby={errors.date && touched.date ? 'err-date' : undefined}
                          onChange={(e) => set('date', e.target.value)}
                          onBlur={() => blur('date')}
                        />
                        {touched.date && errors.date && (
                          <span className="field-error" id="err-date">
                            {errors.date}
                          </span>
                        )}
                      </div>

                      <div>
                        <label className="field-label" htmlFor="tour-for">
                          {tour.fields.forWhom.label}
                        </label>
                        <select
                          id="tour-for"
                          className="field"
                          value={draft.forWhom}
                          onChange={(e) => set('forWhom', e.target.value)}
                        >
                          {tour.fields.forWhom.options.map((o) => (
                            <option key={o} value={o}>
                              {o}
                            </option>
                          ))}
                        </select>
                      </div>

                      <div>
                        <label className="field-label" htmlFor="tour-care">
                          {tour.fields.careType.label}
                        </label>
                        <select
                          id="tour-care"
                          className="field"
                          value={draft.careType}
                          onChange={(e) => set('careType', e.target.value)}
                        >
                          {tour.fields.careType.options.map((o) => (
                            <option key={o} value={o}>
                              {o}
                            </option>
                          ))}
                        </select>
                      </div>
                    </div>

                    <fieldset className="m-0 mt-5 border-0 p-0">
                      <legend className="field-label">
                        {tour.fields.slot.label}
                        <span className="text-clay"> *</span>
                      </legend>
                      <div className="grid gap-3 sm:grid-cols-3">
                        {tour.slots.map((s) => (
                          <label
                            key={s}
                            className={`flex cursor-pointer items-center justify-center gap-2 rounded-full border px-4 text-center font-bold transition-colors duration-200 ${
                              draft.slot === s
                                ? 'border-evergreen bg-evergreen text-paper'
                                : 'border-linen bg-paper text-evergreen hover:bg-sage'
                            }`}
                            style={{ minHeight: 52, fontSize: 'var(--fs-control)' }}
                          >
                            <input
                              type="radio"
                              name="tour-slot"
                              value={s}
                              checked={draft.slot === s}
                              onChange={() => {
                                set('slot', s)
                                setTouched((t) => ({ ...t, slot: true }))
                                setErrors(validate({ ...draft, slot: s }))
                              }}
                              className="size-4 accent-[#183C34]"
                            />
                            <CalendarDays size={18} aria-hidden="true" />
                            {s}
                          </label>
                        ))}
                      </div>
                      {touched.slot && errors.slot && (
                        <span className="field-error">{errors.slot}</span>
                      )}
                    </fieldset>

                    <div className="mt-5">
                      <label className="field-label" htmlFor="tour-notes">
                        {tour.fields.notes.label}
                      </label>
                      <textarea
                        id="tour-notes"
                        className="field"
                        rows={4}
                        value={draft.notes}
                        onChange={(e) => set('notes', e.target.value)}
                      />
                    </div>

                    <button type="submit" className="btn-primary mt-6 w-full sm:w-auto">
                      {tour.submitLabel}
                    </button>
                    <p className="secondary measure mt-4 mb-0 flex items-start gap-2">
                      <MapPin size={18} aria-hidden="true" className="mt-1 shrink-0" />
                      {brand.address}
                    </p>
                  </form>
                )}
              </div>
            </div>
          </div>
        </Reveal>
      </div>
    </section>
  )
}