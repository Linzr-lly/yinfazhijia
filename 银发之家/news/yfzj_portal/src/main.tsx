import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'

// 自托管字体：本地 npm 包导入，绝不使用任何字体 CDN
import '@fontsource-variable/fraunces'
import '@fontsource/atkinson-hyperlegible/400.css'
import '@fontsource/atkinson-hyperlegible/700.css'

import './index.css'
import App from './App'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
)