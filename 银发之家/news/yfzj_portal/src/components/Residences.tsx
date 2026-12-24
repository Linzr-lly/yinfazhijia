import { ChevronRight, Printer } from 'lucide-react'
import { residences, type Residence } from '../content'
import { Reveal } from './shared'

/** 原创代码绘制平面图：暖纸白底 + 常青深绿线条，选中分区填鼠尾草浅绿 */
export function FloorPlan({ plan }: { plan: Residence['plan'] }) {
  return (
    <svg
      viewBox="0 0 400 300"
      role="img"
      aria-labelledby="plan-title plan-desc"
      className="w-full"
      style={{ maxHeight: 420 }}
    >
      <title id="plan-title">{plan.title}</title>
      <desc id="plan-desc">{plan.description}</desc>
      <rect x="0" y="0" width="400" height="300" fill="#FFFDF8" />

      {/* 外墙 */}
      <rect
        x="40"
        y="40"
        width="320"
        height="220"
        fill="none"
        stroke="#183C34"
        strokeWidth="3.5"
      />

      {plan.zones.map((z) => (
        <g key={z.label}>
          <rect
            x={z.x}
            y={z.y}
            width={z.w}
            height={z.h}
            fill={z.highlight ? '#DEE7D9' : 'none'}
            stroke="#183C34"
            strokeWidth="1.8"
          />
          <text
            x={z.x + z.w / 2}
            y={z.sub ? z.y + z.h - 28 : z.y + z.h - 14}
            textAnchor="middle"
            dominantBaseline="middle"
            fill="#183C34"
            fontSize="10.5"
            fontFamily="'Atkinson Hyperlegible','Noto Sans SC Subset',sans-serif"
            fontWeight="700"
          >
            {z.label}
          </text>
          {z.sub && (
            <text
              x={z.x + z.w / 2}
              y={z.y + z.h - 14}
              textAnchor="middle"
              dominantBaseline="middle"
              fill="#52665D"
              fontSize="9"
              fontFamily="'Atkinson Hyperlegible','Noto Sans SC Subset',sans-serif"
            >
              {z.sub}
            </text>
          )}
        </g>
      ))}

      {/* 门与开启弧线 */}
      {plan.doors.map((d, i) => {
        const r = 22
        if (d.dir === 'right') {
          return (
            <g key={`door-${i}`} stroke="#183C34" strokeWidth="1.6" fill="none">
              <line x1={d.x} y1={d.y} x2={d.x} y2={d.y - r} stroke="#FFFDF8" strokeWidth="3.6" />
              <line x1={d.x} y1={d.y} x2={d.x + r} y2={d.y} />
              <path d={`M ${d.x + r} ${d.y} A ${r} ${r} 0 0 0 ${d.x} ${d.y - r}`} strokeDasharray="3 3" />
            </g>
          )
        }
        if (d.dir === 'left') {
          return (
            <g key={`door-${i}`} stroke="#183C34" strokeWidth="1.6" fill="none">
              <line x1={d.x} y1={d.y} x2={d.x} y2={d.y - r} stroke="#FFFDF8" strokeWidth="3.6" />
              <line x1={d.x} y1={d.y} x2={d.x - r} y2={d.y} />
              <path d={`M ${d.x - r} ${d.y} A ${r} ${r} 0 0 1 ${d.x} ${d.y - r}`} strokeDasharray="3 3" />
            </g>
          )
        }
        return (
          <g key={`door-${i}`} stroke="#183C34" strokeWidth="1.6" fill="none">
            <line x1={d.x} y1={d.y} x2={d.x + r} y2={d.y} stroke="#FFFDF8" strokeWidth="3.6" />
            <line x1={d.x} y1={d.y} x2={d.x} y2={d.y - r} />
            <path d={`M ${d.x} ${d.y - r} A ${r} ${r} 0 0 1 ${d.x + r} ${d.y}`} strokeDasharray="3 3" />
          </g>
        )
      })}

      {/* 洁具与家具 */}
      {plan.fixtures.map((f, i) => {
        const key = `${f.kind}-${i}`
        if (f.kind === 'bed')
          return (
            <g key={key} stroke="#183C34" strokeWidth="1.4" fill="none">
              <rect x={f.x} y={f.y} width="46" height="54" rx="3" />
              <rect x={f.x + 4} y={f.y + 4} width="38" height="14" rx="2" fill="#DEE7D9" />
            </g>
          )
        if (f.kind === 'sofa')
          return (
            <g key={key} stroke="#183C34" strokeWidth="1.4" fill="none">
              <rect x={f.x} y={f.y} width="52" height="24" rx="4" />
              <line x1={f.x + 6} y1={f.y + 7} x2={f.x + 46} y2={f.y + 7} />
            </g>
          )
        if (f.kind === 'bath')
          return (
            <g key={key} stroke="#183C34" strokeWidth="1.4" fill="none">
              <rect x={f.x} y={f.y} width="34" height="34" rx="3" />
              <line x1={f.x} y1={f.y} x2={f.x + 34} y2={f.y + 34} strokeDasharray="2 3" />
              <circle cx={f.x + 17} cy={f.y + 17} r="3" fill="#E6B65C" stroke="none" />
            </g>
          )
        if (f.kind === 'sink')
          return (
            <g key={key} stroke="#183C34" strokeWidth="1.4" fill="none">
              <rect x={f.x} y={f.y} width="34" height="16" rx="2" />
              <circle cx={f.x + 17} cy={f.y + 8} r="4" />
            </g>
          )
        if (f.kind === 'counter')
          return (
            <g key={key} stroke="#183C34" strokeWidth="1.4" fill="none">
              <rect x={f.x} y={f.y} width="40" height="14" rx="2" />
            </g>
          )
        return (
          <g key={key} stroke="#183C34" strokeWidth="1.4" fill="none">
            <rect x={f.x} y={f.y} width="34" height="18" rx="2" />
            <line x1={f.x + 17} y1={f.y} x2={f.x + 17} y2={f.y + 18} />
          </g>
        )
      })}

      {/* 尺寸标注 */}
      <g stroke="#52665D" strokeWidth="1" fill="none">
        <line x1="40" y1="276" x2="360" y2="276" />
        <line x1="40" y1="272" x2="40" y2="280" />
        <line x1="360" y1="272" x2="360" y2="280" />
      </g>
      <text
        x="200"
        y="292"
        textAnchor="middle"
        fill="#52665D"
        fontSize="9.5"
        fontFamily="'Atkinson Hyperlegible','Noto Sans SC Subset',sans-serif"
      >
        示意图，非施工图
      </text>
    </svg>
  )
}

export function Residences({
  active,
  onChange,
}: {
  active: number
  onChange: (i: number) => void
}) {
  const item = residences.items[active]

  const printPlan = () => {
    document.body.setAttribute('data-print-mode', 'plan')
    window.print()
    window.setTimeout(() => document.body.removeAttribute('data-print-mode'), 300)
  }

  return (
    <section id="residences" className="section-pad bg-ivory">
      <div className="shell">
        <div className="grid gap-10 lg:grid-cols-12 lg:gap-14">
          <Reveal className="lg:col-span-5">
            <figure className="m-0">
              <div className="photo-frame">
                <img
                  src={residences.image}
                  alt={residences.imageAlt}
                  loading="lazy"
                  width={1200}
                  height={900}
                />
              </div>
            </figure>
          </Reveal>
          <div className="lg:col-span-7">
            <Reveal>
              <p className="eyebrow m-0">{residences.eyebrow}</p>
              <h2 className="h2">{residences.title}</h2>
              <p className="lede measure mt-5 mb-0 text-pine">{residences.intro}</p>
            </Reveal>
          </div>
        </div>

        <div className="mt-12 grid gap-6 lg:grid-cols-12 lg:gap-10">
          <div className="lg:col-span-4">
            <ul
              className="m-0 flex list-none flex-col gap-3 p-0"
              aria-label={residences.zonesTitle}
            >
              {residences.items.map((r, i) => (
                <li key={r.key}>
                  <button
                    type="button"
                    aria-pressed={active === i}
                    onClick={() => onChange(i)}
                    className={`flex w-full items-center justify-between gap-3 rounded-card p-5 text-left transition-colors duration-200 ${
                      active === i
                        ? 'border-2 border-evergreen bg-sage'
                        : 'border border-linen bg-paper hover:bg-sage/50'
                    }`}
                    style={{ minHeight: 88 }}
                  >
                    <span>
                      <span className="block font-bold" style={{ fontSize: 'var(--fs-body)' }}>
                        {r.name}
                      </span>
                      <span
                        className="mt-1 block text-pine"
                        style={{ fontSize: 'var(--fs-secondary)' }}
                      >
                        {r.area} · {residences.priceLabel} {r.price} {residences.fromLabel}
                      </span>
                    </span>
                    <ChevronRight size={22} aria-hidden="true" className="shrink-0" />
                  </button>
                </li>
              ))}
            </ul>
          </div>

          <div className="lg:col-span-8">
            <div key={item.key} className="fade-in rounded-panel border border-linen bg-paper p-6 md:p-8">
              <div className="flex flex-wrap items-baseline justify-between gap-3">
                <h3 className="font-display m-0" style={{ fontSize: 'clamp(22px, 2.2vw, 28px)' }}>
                  {item.name}
                </h3>
                <p className="m-0 font-bold text-pine" style={{ fontSize: 'var(--fs-secondary)' }}>
                  {residences.areaLabel} {item.area} · {residences.priceLabel} {item.price}{' '}
                  {residences.fromLabel}
                </p>
              </div>

              <div className="mt-5 rounded-card border border-linen bg-paper p-3">
                <FloorPlan plan={item.plan} />
              </div>

              <h4 className="m-0 mt-6 font-bold" style={{ fontSize: 'var(--fs-secondary)' }}>
                {residences.zonesTitle}
              </h4>
              <ul className="m-0 mt-3 grid list-none gap-2 p-0 sm:grid-cols-2">
                {item.rooms.map((room) => (
                  <li
                    key={room.label}
                    className="flex items-baseline justify-between gap-3 border-b border-linen pb-2"
                    style={{ fontSize: 'var(--fs-body)' }}
                  >
                    <span>{room.label}</span>
                    {room.size && <span className="text-pine">{room.size}</span>}
                  </li>
                ))}
              </ul>

              <button type="button" className="btn-secondary no-print mt-6 w-full sm:w-auto" onClick={printPlan}>
                <Printer size={20} aria-hidden="true" />
                {residences.printLabel}
              </button>
              <p className="secondary measure mt-4 mb-0">{residences.note}</p>
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}