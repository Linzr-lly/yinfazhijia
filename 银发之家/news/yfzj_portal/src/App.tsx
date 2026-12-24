import { useCallback, useEffect, useState } from 'react'
import { a11y, brand, dining, residences } from './content'
import { storage, TEXT_SIZE_KEY } from './components/shared'
import { SiteHeader, Hero } from './components/Header'
import { AssuranceBand, Welcome } from './components/Welcome'
import { CareSection } from './components/Care'
import { DailyLife } from './components/Gallery'
import { Dining } from './components/Dining'
import { Residences, FloorPlan } from './components/Residences'
import { Testimonials, Faq } from './components/Faq'
import { TourSection } from './components/Tour'
import { SiteFooter } from './components/Footer'

export default function App() {
  const [large, setLarge] = useState(false)
  const [announce, setAnnounce] = useState('')
  const [mealIndex, setMealIndex] = useState(1)
  const [residenceIndex, setResidenceIndex] = useState(0)

  // 恢复字号偏好（存储不可用时安全降级为标准字号）
  useEffect(() => {
    const stored = storage.get(TEXT_SIZE_KEY)
    if (stored === 'large') setLarge(true)
  }, [])

  useEffect(() => {
    document.documentElement.setAttribute('data-text-size', large ? 'large' : 'standard')
  }, [large])

  const toggleTextSize = useCallback(() => {
    setLarge((prev) => {
      const next = !prev
      storage.set(TEXT_SIZE_KEY, next ? 'large' : 'standard')
      setAnnounce(a11y.textSizeAnnounce(next))
      return next
    })
  }, [])

  const meal = dining.meals[mealIndex]
  const home = residences.items[residenceIndex]

  return (
    <>
      <a className="skip-link no-print" href="#main">
        {a11y.skipLink}
      </a>

      <div className="app-shell">
        <SiteHeader large={large} onToggleTextSize={toggleTextSize} />
        <main id="main">
          <Hero />
          <AssuranceBand />
          <Welcome />
          <CareSection />
          <DailyLife />
          <Dining active={mealIndex} onChange={setMealIndex} />
          <Residences active={residenceIndex} onChange={setResidenceIndex} />
          <Testimonials />
          <Faq />
          <TourSection />
        </main>
        <SiteFooter />
      </div>

      <span aria-live="polite" className="sr-only">
        {announce}
      </span>

      {/* 打印专用区块：置于 app-shell 之外，打印时仅输出当前菜单或户型 */}
      <div id="print-menu" className="print-only">
        <h2>
          {brand.name} · {meal.tab}示例菜单
        </h2>
        <p>
          {brand.location} · {brand.phone}
        </p>
        <table>
          <tbody>
            {meal.dishes.map((d) => (
              <tr key={d.name}>
                <td>{d.name}</td>
                <td>{d.tag ?? ''}</td>
              </tr>
            ))}
          </tbody>
        </table>
        <p>{dining.note}</p>
      </div>

      <div id="print-plan" className="print-only">
        <h2>
          {brand.name} · {home.name}户型图
        </h2>
        <p>
          {residences.areaLabel} {home.area} · {residences.priceLabel} {home.price}{' '}
          {residences.fromLabel}
        </p>
        <FloorPlan plan={home.plan} />
        <table>
          <tbody>
            {home.rooms.map((r) => (
              <tr key={r.label}>
                <td>{r.label}</td>
                <td>{r.size ?? ''}</td>
              </tr>
            ))}
          </tbody>
        </table>
        <p>{residences.note}</p>
      </div>
    </>
  )
}