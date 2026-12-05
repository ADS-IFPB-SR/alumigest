import { fileURLToPath, URL } from 'url'
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

const backendProxy = {
  '/api': {
    target: 'http://localhost:8081',
    changeOrigin: true,
  },
  '/logo-alumiportas.png': {
    target: 'http://localhost:8081',
    changeOrigin: true,
  },
};

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    host: true,
    // Permite conexões via domínios wildcard (ex: nip.io para testes com WhatsApp em dev local) e túneis
    allowedHosts: true,
    proxy: backendProxy,
  },
  preview: {
    host: '127.0.0.1',
    port: 5173,
    proxy: backendProxy,
  },
})

