import { useState } from 'react'
import { Plus } from 'lucide-react'
import { testimonials, faq } from '../content'
import { Reveal, useMeasuredHeight } from './shared'

export function Testimonials() {
  return (
    <section className="section-pad bg-ivory">
      <div className="shell">
        <Reveal>
          <p className="eyebrow m-0">{testimonials.eyebrow}</p>
          <h2 className="h2">{testimonials.title}</h2>
        </Reveal>
        <ul className="m-0 mt-10 grid list-none gap-6 p-0 lg:grid-cols-3">
          {testimonials.quotes.map((q, i) => (
            <Reveal as="li" key={q.author} delay={i * 0.06}>
              <figure className="m-0 h-full rounded-card border border-linen bg-paper p-7">
                <blockquote
                  className="font-display m-0"
                  style={{ fontSize: 'var(--fs-quote)', lineHeight: 1.4, fontWeight: 500 }}
                >
                  「{q.text}」
                </blockquote>
                <figcaption className="mt-5 text-pine" style={{ fontSize: 'var(--fs-secondary)' }}>
                  —— {q.author}，{q.role}
                </figcaption>
              </figure>
            </Reveal>
          ))}
        </ul>
        <Reveal delay={0.2}>
          <p className="secondary mt-6 mb-0">{testimonials.note}</p>
        </Reveal>
      </div>
    </section>
  )
}

function FaqRow({
  item,
  index,
  open,
  onToggle,
}: {
  item: { q: string; a: string }
  index: number
  open: boolean
  onToggle: () => void
}) {
  const { innerRef, height } = useMeasuredHeight(open)
  return (
    <li className="border-b border-linen">
      <h3 className="m-0">
        <button
          type="button"
          className="faq-trigger flex w-full items-center justify-between gap-4 bg-transparent py-4 text-left"
          style={{ minHeight: 52, fontSize: 'var(--fs-body)', fontWeight: 700 }}
          aria-expanded={open}
          aria-controls={`faq-answer-${index}`}
          id={`faq-trigger-${index}`}
          onClick={onToggle}
        >
          <span className="text-evergreen">{item.q}</span>
          <Plus size={22} aria-hidden="true" className="faq-icon shrink-0 text-clay" />
        </button>
      </h3>
      <div
        id={`faq-answer-${index}`}
        role="region"
        aria-labelledby={`faq-trigger-${index}`}
        className="faq-answer"
        style={{ height: open ? height : 0, opacity: open ? 1 : 0, visibility: open ? 'visible' : 'hidden' }}
      >
        <div ref={innerRef}>
          <p className="measure">{item.a}</p>
        </div>
      </div>
    </li>
  )
}

export function Faq() {
  const [openIndex, setOpenIndex] = useState<number | null>(0)
  return (
    <section id="faq" className="section-pad bg-paper">
      <div className="shell grid gap-10 lg:grid-cols-12 lg:gap-14">
        <div className="lg:col-span-4">
          <Reveal>
            <p className="eyebrow m-0">{faq.eyebrow}</p>
            <h2 className="h2">{faq.title}</h2>
          </Reveal>
        </div>
        <div className="lg:col-span-8">
          <Reveal delay={0.06}>
            <ul className="m-0 list-none border-t border-linen p-0">
              {faq.items.map((item, i) => (
                <FaqRow
                  key={item.q}
                  item={item}
                  index={i}
                  open={openIndex === i}
                  onToggle={() => setOpenIndex((cur) => (cur === i ? null : i))}
                />
              ))}
            </ul>
          </Reveal>
        </div>
      </div>
    </section>
  )
}