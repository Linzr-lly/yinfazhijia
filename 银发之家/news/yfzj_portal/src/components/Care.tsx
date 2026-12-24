import { useState } from 'react'
import { Compass } from 'lucide-react'
import { care } from '../content'
import { Reveal, scrollToId, useTabKeys } from './shared'

export function CareSection() {
  const [active, setActive] = useState(0)
  const { refs, onKeyDown } = useTabKeys(care.levels.length, active, setActive)
  const level = care.levels[active]

  return (
    <section id="care" className="section-pad bg-paper">
      <div className="shell">
        <Reveal>
          <p className="eyebrow m-0">{care.eyebrow}</p>
          <h2 className="h2">{care.title}</h2>
          <p className="lede measure mt-5 mb-0 text-pine">{care.intro}</p>
        </Reveal>

        <Reveal delay={0.06}>
          <div
            role="tablist"
            aria-label="照护等级"
            className="mt-8 flex flex-col gap-2 md:flex-row md:gap-0 md:overflow-hidden md:rounded-card md:border md:border-linen"
          >
            {care.levels.map((lv, i) => (
              <button
                key={lv.key}
                ref={(el) => {
                  refs.current[i] = el
                }}
                role="tab"
                id={`care-tab-${lv.key}`}
                aria-selected={active === i}
                aria-controls={`care-panel-${lv.key}`}
                tabIndex={active === i ? 0 : -1}
                onClick={() => setActive(i)}
                onKeyDown={(e) => onKeyDown(e, i)}
                className={`flex-1 border border-linen px-5 font-bold transition-colors duration-200 md:border-0 md:border-r md:last:border-r-0 rounded-card md:rounded-none ${
                  active === i
                    ? 'bg-evergreen text-paper'
                    : 'bg-paper text-evergreen hover:bg-sage'
                }`}
                style={{ minHeight: 48, fontSize: 'var(--fs-control)' }}
              >
                {lv.tab}
              </button>
            ))}
          </div>
        </Reveal>

        <div className="mt-5">
          {care.levels.map((lv, i) => (
            <div
              key={lv.key}
              role="tabpanel"
              id={`care-panel-${lv.key}`}
              aria-labelledby={`care-tab-${lv.key}`}
              hidden={active !== i}
              tabIndex={0}
              className={active === i ? 'fade-in' : undefined}
            >
              <div className="grid gap-6 rounded-panel bg-sage p-6 md:p-8 lg:grid-cols-12 lg:gap-10">
                <div className="lg:col-span-7">
                  <h3
                    className="font-display m-0"
                    style={{ fontSize: 'clamp(22px, 2.4vw, 30px)', lineHeight: 1.2 }}
                  >
                    {lv.heading}
                  </h3>
                  <p className="measure mt-4 mb-0" style={{ fontSize: 'var(--fs-body)' }}>
                    {lv.body}
                  </p>
                </div>
                <div className="lg:col-span-5">
                  <div className="rounded-card border border-linen bg-paper p-5">
                    <p className="m-0 flex items-center gap-2 font-bold text-pine" style={{ fontSize: 'var(--fs-secondary)' }}>
                      <Compass size={20} aria-hidden="true" />
                      适合人群
                    </p>
                    <p className="m-0 mt-2" style={{ fontSize: 'var(--fs-body)', lineHeight: 1.6 }}>
                      {lv.fitFor}
                    </p>
                  </div>
                </div>
              </div>
            </div>
          ))}
        </div>

        <Reveal delay={0.06}>
          <p className="secondary mt-8 mb-2 md:hidden">{care.table.scrollHint}</p>
          <div className="table-scroll mt-2">
            <table className="compare-table">
              <caption className="sr-only">三类照护方案服务项目对比</caption>
              <thead>
                <tr>
                  <th scope="col">服务项目</th>
                  {care.table.columns.map((c) => (
                    <th key={c} scope="col">
                      {c}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {care.table.rows.map((row) => (
                  <tr key={row.label}>
                    <th scope="row">{row.label}</th>
                    {row.values.map((v, i) => (
                      <td key={`${row.label}-${i}`}>{v}</td>
                    ))}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Reveal>

        <Reveal delay={0.1}>
          <a
            href="#tour"
            className="btn-primary mt-8"
            onClick={(e) => {
              e.preventDefault()
              scrollToId('tour')
            }}
          >
            {care.cta}
          </a>
        </Reveal>
      </div>
      <span className="sr-only" aria-live="polite">
        当前查看：{level.tab}
      </span>
    </section>
  )
}