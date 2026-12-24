import { Phone, MapPin } from 'lucide-react'
import { brand, footer } from '../content'
import { scrollToId } from './shared'

export function SiteFooter() {
  return (
    <footer className="on-dark bg-evergreen text-paper">
      <div className="shell" style={{ paddingBlock: 56 }}>
        <p
          className="font-display m-0"
          style={{ fontSize: 'clamp(30px, 3.6vw, 44px)', fontWeight: 600, lineHeight: 1.1 }}
        >
          {brand.name}
        </p>
        <p className="m-0 mt-2 text-sage" style={{ fontSize: 'var(--fs-secondary)' }}>
          {footer.tagline}
        </p>

        <div className="mt-10 grid gap-8 md:grid-cols-3">
          <div>
            <h2 className="m-0 font-bold text-sage" style={{ fontSize: 'var(--fs-secondary)' }}>
              {footer.linksTitle}
            </h2>
            <ul className="m-0 mt-3 list-none p-0">
              {footer.links.map((l) => (
                <li key={l.id}>
                  <a
                    href={`#${l.id}`}
                    className="tap inline-flex items-center text-paper underline decoration-paper/30 underline-offset-4 transition-colors duration-200 hover:text-honey"
                    style={{ fontSize: 'var(--fs-footer-link)' }}
                    onClick={(e) => {
                      e.preventDefault()
                      scrollToId(l.id)
                    }}
                  >
                    {l.label}
                  </a>
                </li>
              ))}
            </ul>
          </div>

          <div>
            <h2 className="m-0 font-bold text-sage" style={{ fontSize: 'var(--fs-secondary)' }}>
              {footer.visitTitle}
            </h2>
            <p className="m-0 mt-3 text-paper" style={{ fontSize: 'var(--fs-footer-link)', lineHeight: 1.6 }}>
              {footer.visitingLine}
            </p>
            <p className="m-0 mt-3 flex items-start gap-2 text-sage" style={{ fontSize: 'var(--fs-secondary)', lineHeight: 1.6 }}>
              <MapPin size={18} aria-hidden="true" className="mt-1 shrink-0" />
              {brand.address}
            </p>
          </div>

          <div>
            <h2 className="m-0 font-bold text-sage" style={{ fontSize: 'var(--fs-secondary)' }}>
              {footer.contactTitle}
            </h2>
            <a
              href={brand.phoneHref}
              className="tap mt-3 inline-flex items-center gap-2 font-bold text-paper underline decoration-paper/30 underline-offset-4 transition-colors duration-200 hover:text-honey"
              style={{ fontSize: 'var(--fs-footer-link)' }}
            >
              <Phone size={20} aria-hidden="true" />
              {brand.phone}
            </a>
            <p className="m-0 mt-3 text-sage" style={{ fontSize: 'var(--fs-secondary)', lineHeight: 1.6 }}>
              {brand.location}
            </p>
          </div>
        </div>

        <p
          className="m-0 mt-10 border-t border-paper/20 pt-6 text-sage"
          style={{ fontSize: 'var(--fs-secondary)', lineHeight: 1.6 }}
        >
          {footer.disclaimer}
        </p>
      </div>
    </footer>
  )
}