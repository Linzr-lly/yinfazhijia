import { Printer } from 'lucide-react'
import { dining } from '../content'
import { Reveal, useTabKeys } from './shared'

export function Dining({
  active,
  onChange,
}: {
  active: number
  onChange: (i: number) => void
}) {
  const { refs, onKeyDown } = useTabKeys(dining.meals.length, active, onChange)

  const printMenu = () => {
    document.body.setAttribute('data-print-mode', 'menu')
    window.print()
    window.setTimeout(() => document.body.removeAttribute('data-print-mode'), 300)
  }

  return (
    <section id="dining" className="section-pad bg-paper">
      <div className="shell">
        <div className="grid gap-10 lg:grid-cols-2 lg:gap-14">
          <Reveal className="order-2 lg:order-1">
            <figure className="m-0">
              <div className="photo-frame">
                <img
                  src={dining.image}
                  alt={dining.imageAlt}
                  loading="lazy"
                  width={1200}
                  height={900}
                />
              </div>
              <figcaption className="caption-bar">{dining.imageCaption}</figcaption>
            </figure>
          </Reveal>

          <div className="order-1 lg:order-2">
            <Reveal>
              <p className="eyebrow m-0">{dining.eyebrow}</p>
              <h2 className="h2">{dining.title}</h2>
              <p className="lede measure mt-5 mb-0 text-pine">{dining.body}</p>
            </Reveal>

            <Reveal delay={0.06}>
              <div
                role="tablist"
                aria-label="餐次"
                className="mt-7 flex flex-wrap gap-2"
              >
                {dining.meals.map((m, i) => (
                  <button
                    key={m.key}
                    ref={(el) => {
                      refs.current[i] = el
                    }}
                    role="tab"
                    id={`meal-tab-${m.key}`}
                    aria-selected={active === i}
                    aria-controls={`meal-panel-${m.key}`}
                    tabIndex={active === i ? 0 : -1}
                    className="pill"
                    data-active={active === i}
                    onClick={() => onChange(i)}
                    onKeyDown={(e) => onKeyDown(e, i)}
                    style={{ minHeight: 48, paddingInline: 24 }}
                  >
                    {m.tab}
                  </button>
                ))}
              </div>
            </Reveal>

            <div className="mt-4">
              {dining.meals.map((m, i) => (
                <div
                  key={m.key}
                  role="tabpanel"
                  id={`meal-panel-${m.key}`}
                  aria-labelledby={`meal-tab-${m.key}`}
                  hidden={active !== i}
                  tabIndex={0}
                  className={active === i ? 'fade-in' : undefined}
                >
                  <ul className="m-0 list-none rounded-panel border border-linen bg-paper p-0">
                    {m.dishes.map((dish) => (
                      <li
                        key={dish.name}
                        className="flex flex-wrap items-center gap-3 border-b border-linen px-6 py-5 last:border-b-0"
                      >
                        <span className="font-bold" style={{ fontSize: 'var(--fs-dish)' }}>
                          {dish.name}
                        </span>
                        {dish.tag && (
                          <span
                            className="rounded-full bg-sage px-3 py-1 font-bold text-evergreen"
                            style={{ fontSize: 'var(--fs-secondary)' }}
                          >
                            {dish.tag}
                          </span>
                        )}
                      </li>
                    ))}
                  </ul>
                </div>
              ))}
            </div>

            <Reveal delay={0.1}>
              <button type="button" className="btn-secondary no-print mt-5 w-full sm:w-auto" onClick={printMenu}>
                <Printer size={20} aria-hidden="true" />
                {dining.printLabel}
              </button>
              <p className="secondary measure mt-4 mb-0">{dining.note}</p>
            </Reveal>
          </div>
        </div>
      </div>

    </section>
  )
}