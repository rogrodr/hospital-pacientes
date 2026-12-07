import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // Encaminha /api para o back-end, assim não precisa configurar CORS.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})