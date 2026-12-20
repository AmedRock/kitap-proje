// Başlangıç noktası.
// BrowserRouter: adres çubuğuna göre sayfa değiştirmeyi sağlar (App.jsx'teki <Routes>).
// OturumSaglayici: giriş yapan kullanıcıyı bütün sayfalara verir.

import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router'
import './index.css'
import './sayfalar/IcSayfalar.css'
import App from './App.jsx'
import OturumSaglayici from './bilesenler/OturumSaglayici'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <BrowserRouter>
      <OturumSaglayici>
        <App />
      </OturumSaglayici>
    </BrowserRouter>
  </StrictMode>,
)
