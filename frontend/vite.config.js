import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  // Yerelde (npm run dev) "/api" ile başlayan istekleri backend'e (8080) iletir.
  // Böylece ön yüz ve backend tarayıcıya aynı adresmiş gibi görünür, CORS sorunu çıkmaz.
  // Canlıda (Vercel) bu ayar kullanılmaz; orada adres VITE_API_ADRESI'nden gelir.
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
