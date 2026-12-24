import { useEffect, useState } from 'react'
import { CaseSensitive, Menu, X, Phone, ArrowRight } from 'lucide-react'
import { brand, nav, a11y, hero } from '../content'
import { Reveal, scrollToId } from './shared'

export function SiteHeader({
  large,
  onToggleTextSize,
}: {
  large: boolean
  onToggleTextSize: () => void
}) {
  const [menuOpen, setMenuOpen] = useState(false)

  useEffect(() => {
    if (!menuOpen) return
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setMenuOpen(false)
    }
    document.addEventListener('keydown', onKey)
    return () => document.removeEventListener('keydown', onKey)
  }, [menuOpen])

  const go = (id: string) => {
    setMenuOpen(false)
    scrollToId(id)
  }

  return (
    <header
      className="no-print sticky top-0 z-50 border-b border-linen bg-paper"
      style={{ minHeight: 76 }}
    >
      <div className="shell flex items-center justify-between gap-4" style={{ minHeight: 76 }}>
        <a
          href="#main"
          className="flex items-center gap-3 tap"
          onClick={(e) => {
            e.preventDefault()
            window.scrollTo({ top: 0, behavior: 'smooth' })
          }}
        >
          <img src="./favicon.svg" alt="" width={34} height={34} aria-hidden="true" />
          <span className="font-body font-bold whitespace-nowrap" style={{ fontSize: 'var(--fs-control)' }}>
            {brand.name}
          </span>
        </a>

        <nav aria-label="主导航" className="hidden lg:block">
          <ul className="flex items-center gap-1">
            {nav.map((item) => (
              <li key={item.id}>
                <a
                  href={`#${item.id}`}
                  className="tap inline-flex items-center px-3 font-bold text-evergreen transition-colors duration-200 hover:text-clay"
                  style={{ fontSize: 'var(--fs-control)' }}
                  onClick={(e) => {
                    e.preventDefault()
                    go(item.id)
                  }}
                >
                  {item.label}
                </a>
              </li>
            ))}
          </ul>
        </nav>

        <div className="flex items-center gap-2">
          <button
            type="button"
            className="pill whitespace-nowrap"
            aria-pressed={large}
            onClick={onToggleTextSize}
            title={`${a11y.textSizeLabel}：${large ? a11y.textSizeLarge : a11y.textSizeStandard}`}
          >
            <CaseSensitive size={20} aria-hidden="true" />
            <span className="flex items-center gap-1.5">
              <span className="hidden sm:inline">{a11y.textSizeLabel}</span>
              <span className={large ? 'text-honey' : 'opacity-80'}>
                {large ? a11y.textSizeLarge : a11y.textSizeStandard}
              </span>
            </span>
          </button>

          <a
            href="#tour"
            className="btn-primary hidden lg:inline-flex"
            onClick={(e) => {
              e.preventDefault()
              go('tour')
            }}
          >
            {hero.secondaryCta}
            <ArrowRight size={18} aria-hidden="true" />
          </a>

          <button
            type="button"
            className="pill tap lg:hidden"
            aria-expanded={menuOpen}
            aria-controls="mobile-nav"
            aria-label={menuOpen ? a11y.menuClose : a11y.menuOpen}
            onClick={() => setMenuOpen((v) => !v)}
          >
            {menuOpen ? <X size={22} aria-hidden="true" /> : <Menu size={22} aria-hidden="true" />}
          </button>
        </div>
      </div>

      <div
        id="mobile-nav"
        hidden={!menuOpen}
        className="lg:hidden border-t border-linen bg-paper"
      >
        <div className="shell py-4">
          <ul className="flex flex-col">
            {nav.map((item) => (
              <li key={item.id}>
                <a
                  href={`#${item.id}`}
                  className="tap flex items-center border-b border-linen font-bold text-evergreen"
                  style={{ fontSize: 'var(--fs-control)' }}
                  onClick={(e) => {
                    e.preventDefault()
                    go(item.id)
                  }}
                >
                  {item.label}
                </a>
              </li>
            ))}
          </ul>
          <a
            href={brand.phoneHref}
            className="tap mt-4 flex items-center gap-2 font-bold text-clay"
            style={{ fontSize: 'var(--fs-control)' }}
          >
            <Phone size={20} aria-hidden="true" />
            {brand.phone}
          </a>
          <a
            href="#tour"
            className="btn-primary mt-3 w-full"
            onClick={(e) => {
              e.preventDefault()
              go('tour')
            }}
          >
            {hero.secondaryCta}
          </a>
        </div>
      </div>
    </header>
  )
}

export function Hero() {
  return (
    <section className="bg-ivory" style={{ paddingTop: 48, paddingBottom: 64 }}>
      <div className="shell">
        <div
          className="grid items-center gap-8 lg:gap-14 lg:grid-cols-12"
          style={{ minHeight: 570 }}
        >
          <div className="lg:col-span-5">
            <Reveal>
              <p className="eyebrow m-0" style={{ color: 'var(--color-clay)', letterSpacing: '0.06em' }}>{hero.eyebrow}</p>
            </Reveal>
            <Reveal delay={0.06}>
              <h1
                className="font-display"
                style={{
                  fontSize: 'clamp(40px, 3.75vw, 54px)',
                  lineHeight: 1.08,
                  letterSpacing: '-0.02em',
                  margin: '16px 0 0',
                  fontWeight: 600,
                }}
              >
                {hero.titleLines.map((line) => (
                  <span key={line} className="block">
                    {line}
                  </span>
                ))}
              </h1>
            </Reveal>
            <Reveal delay={0.12}>
              <p className="lede measure mt-5 mb-0 text-pine">{hero.lede}</p>
            </Reveal>
            <Reveal delay={0.18}>
              <div className="mt-8 flex flex-col gap-3 sm:flex-row">
                <a
                  href="#care"
                  className="btn-primary w-full sm:w-auto"
                  onClick={(e) => {
                    e.preventDefault()
                    scrollToId('care')
                  }}
                >
                  {hero.primaryCta}
                  <ArrowRight size={20} aria-hidden="true" />
                </a>
                <a
                  href="#tour"
                  className="btn-secondary w-full sm:w-auto"
                  onClick={(e) => {
                    e.preventDefault()
                    scrollToId('tour')
                  }}
                >
                  {hero.secondaryCta}
                </a>
              </div>
            </Reveal>
            <Reveal delay={0.24}>
              <a
                href={brand.phoneHref}
                className="tap mt-5 inline-flex items-center gap-2 font-bold text-clay underline decoration-clay/40 underline-offset-4"
                style={{ fontSize: 'var(--fs-secondary)' }}
              >
                <Phone size={18} aria-hidden="true" />
                {hero.phoneLine}
              </a>
            </Reveal>
          </div>

          <div className="lg:col-span-7">
            <div className="relative">
              <div className="photo-frame hero-photo">
                <img src={hero.image} alt={hero.imageAlt} width={1200} height={900} />
              </div>
              <div
                className="mt-3 rounded-card border border-linen bg-paper p-4 lg:absolute lg:bottom-5 lg:left-5 lg:mt-0 lg:w-[240px]"
                style={{ fontSize: 'var(--fs-secondary)' }}
              >
                {hero.caption}
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}