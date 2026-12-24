import { Utensils, Sparkles, Clock3, Check } from 'lucide-react'
import { assurances, welcome } from '../content'
import { Reveal } from './shared'

const icons = {
  utensils: Utensils,
  sparkles: Sparkles,
  clock: Clock3,
} as const

export function AssuranceBand() {
  return (
    <section className="on-dark bg-evergreen" aria-label="日常保障">
      <div className="shell" style={{ paddingBlock: 28 }}>
        <Reveal>
          <ul className="m-0 grid list-none gap-4 p-0 md:grid-cols-3 md:gap-0">
            {assurances.map((item, i) => {
              const Icon = icons[item.icon]
              return (
                <li
                  key={item.title}
                  className={`flex items-start gap-4 text-paper md:px-8 ${
                    i > 0 ? 'md:border-l md:border-paper/25' : 'md:pl-0'
                  }`}
                >
                  <Icon size={26} aria-hidden="true" className="mt-1 shrink-0 text-honey" />
                  <div>
                    <p className="m-0 font-bold" style={{ fontSize: 'var(--fs-body)' }}>
                      {item.title}
                    </p>
                    <p
                      className="m-0 mt-1 text-sage"
                      style={{ fontSize: 'var(--fs-secondary)', lineHeight: 1.55 }}
                    >
                      {item.body}
                    </p>
                  </div>
                </li>
              )
            })}
          </ul>
        </Reveal>
      </div>
    </section>
  )
}

export function Welcome() {
  return (
    <section id="about" className="section-pad bg-ivory">
      <div className="shell grid gap-10 lg:grid-cols-12 lg:gap-14">
        <div className="lg:col-span-5">
          <div className="lg:sticky lg:top-[104px]">
            <Reveal>
              <p className="eyebrow m-0">{welcome.eyebrow}</p>
              <h2 className="h2">{welcome.title}</h2>
              <p className="lede measure mt-5 mb-0 text-pine">{welcome.body}</p>
            </Reveal>
          </div>
        </div>

        <div className="lg:col-span-7">
          <ul className="m-0 flex list-none flex-col gap-4 p-0">
            {welcome.guides.map((text, i) => (
              <Reveal as="li" key={text} delay={i * 0.06}>
                <div className="flex items-start gap-4 rounded-card border border-linen bg-paper p-6">
                  <span className="grid size-11 shrink-0 place-items-center rounded-[12px] bg-sage">
                    <Check size={22} aria-hidden="true" className="text-evergreen" />
                  </span>
                  <p className="m-0" style={{ fontSize: 'var(--fs-body)', lineHeight: 1.6 }}>
                    {text}
                  </p>
                </div>
              </Reveal>
            ))}
          </ul>
          <Reveal delay={0.2}>
            <p
              className="measure mt-6 mb-0 border-l-2 border-clay pl-4 text-pine"
              style={{ fontSize: 'var(--fs-secondary)', lineHeight: 1.6 }}
            >
              {welcome.note}
            </p>
          </Reveal>
        </div>
      </div>
    </section>
  )
}