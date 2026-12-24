import { useCallback, useEffect, useMemo, useState } from 'react'
import { ChevronLeft, ChevronRight, X } from 'lucide-react'
import { dailyLife, a11y, type GalleryItem } from '../content'
import { Reveal, useDialog } from './shared'

export function DailyLife() {
  const [filter, setFilter] = useState('all')
  const [openIndex, setOpenIndex] = useState<number | null>(null)

  const visible = useMemo(
    () =>
      filter === 'all'
        ? dailyLife.items
        : dailyLife.items.filter((it) => it.category === filter),
    [filter],
  )

  const close = useCallback(() => setOpenIndex(null), [])
  const panelRef = useDialog(openIndex !== null, close)

  const step = useCallback(
    (delta: number) => {
      setOpenIndex((cur) => {
        if (cur === null) return cur
        return (cur + delta + visible.length) % visible.length
      })
    },
    [visible.length],
  )

  useEffect(() => {
    if (openIndex === null) return
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'ArrowRight') {
        e.preventDefault()
        step(1)
      } else if (e.key === 'ArrowLeft') {
        e.preventDefault()
        step(-1)
      }
    }
    document.addEventListener('keydown', onKey)
    return () => document.removeEventListener('keydown', onKey)
  }, [openIndex, step])

  const current: GalleryItem | undefined =
    openIndex === null ? undefined : visible[openIndex]

  return (
    <section id="daily-life" className="section-pad bg-ivory">
      <div className="shell">
        <Reveal>
          <p className="eyebrow m-0">{dailyLife.eyebrow}</p>
          <h2 className="h2">{dailyLife.title}</h2>
          <p className="lede measure mt-5 mb-0 text-pine">{dailyLife.intro}</p>
        </Reveal>

        <Reveal delay={0.06}>
          <div
            className="mt-8 flex flex-wrap gap-2"
            role="group"
            aria-label={a11y.galleryFilterLabel}
          >
            {dailyLife.filters.map((f) => (
              <button
                key={f.key}
                type="button"
                className="pill"
                aria-pressed={filter === f.key}
                onClick={() => {
                  setFilter(f.key)
                  setOpenIndex(null)
                }}
              >
                {f.label} {f.count}
              </button>
            ))}
          </div>
        </Reveal>

        <ul
          className="gallery-grid m-0 mt-6 list-none p-0"
          data-filtered={filter !== 'all'}
        >
          {visible.map((item, i) => (
            <li key={item.src} className={`gallery-item fade-in ${item.span}`}>
              <figure className="m-0 flex h-full flex-col">
                <button
                  type="button"
                  className="photo-frame block w-full cursor-zoom-in border-0 p-0"
                  onClick={() => setOpenIndex(i)}
                  aria-label={`${item.caption}：放大查看`}
                >
                  <img src={item.src} alt={item.alt} loading="lazy" width={1200} height={900} />
                </button>
                <figcaption className="caption-bar">{item.caption}</figcaption>
              </figure>
            </li>
          ))}
        </ul>

        <Reveal delay={0.06}>
          <div className="mt-12 rounded-panel border border-linen bg-paper p-6 md:p-8">
            <h3
              className="font-display m-0"
              style={{ fontSize: 'clamp(22px, 2.2vw, 28px)', lineHeight: 1.2 }}
            >
              {dailyLife.scheduleTitle}
            </h3>
            <ul className="m-0 mt-5 list-none p-0">
              {dailyLife.schedule.map((row) => (
                <li
                  key={row.time}
                  className="grid grid-cols-[minmax(96px,140px)_1fr] items-center gap-4 border-b border-linen py-3 last:border-b-0"
                  style={{ fontSize: 'var(--fs-body)' }}
                >
                  <span className="font-bold text-pine">{row.time}</span>
                  <span>{row.activity}</span>
                </li>
              ))}
            </ul>
            <p className="secondary measure mt-5 mb-0">{dailyLife.scheduleNote}</p>
          </div>
        </Reveal>
      </div>

      {current && (
        <div
          className="lightbox-backdrop no-print fade-in"
          role="presentation"
          onClick={(e) => {
            if (e.target === e.currentTarget) close()
          }}
        >
          <div
            ref={panelRef}
            role="dialog"
            aria-modal="true"
            aria-label={`${a11y.lightboxTitle}：${current.caption}`}
            className="lightbox-panel"
          >
            <div className="flex items-center justify-between gap-4">
              <p className="m-0 font-bold" style={{ fontSize: 'var(--fs-secondary)' }}>
                {a11y.lightboxCount((openIndex ?? 0) + 1, visible.length)}
              </p>
              <button type="button" className="pill tap" onClick={close} aria-label={a11y.lightboxClose}>
                <X size={20} aria-hidden="true" />
                <span className="sr-only">{a11y.lightboxClose}</span>
              </button>
            </div>
            <div className="photo-frame mt-3">
              <img src={current.src} alt={current.alt} />
            </div>
            <p className="m-0 mt-4 font-bold" style={{ fontSize: 'var(--fs-body)' }}>
              {current.caption}
            </p>
            <p className="secondary m-0 mt-1">{current.alt}</p>
            <div className="mt-4 flex gap-3">
              <button type="button" className="btn-secondary flex-1" onClick={() => step(-1)}>
                <ChevronLeft size={20} aria-hidden="true" />
                {a11y.lightboxPrev}
              </button>
              <button type="button" className="btn-secondary flex-1" onClick={() => step(1)}>
                {a11y.lightboxNext}
                <ChevronRight size={20} aria-hidden="true" />
              </button>
            </div>
          </div>
        </div>
      )}
    </section>
  )
}