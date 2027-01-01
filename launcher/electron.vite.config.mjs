import { resolve } from 'path'
import { setDefaultResultOrder } from 'node:dns'
import { defineConfig } from 'electron-vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

setDefaultResultOrder('ipv4first')

export default defineConfig({
  main: {},
  preload: {},
  renderer: {
    server: {
      port: 5175,
      fs: {
        allow: [resolve('.'), ...['valley.png', 'cottage.png', 'apple.svg'].map(file => resolve('../frontend/public', file))]
      }
    },
    resolve: {
      alias: {
        '@renderer': resolve('src/renderer/src')
      }
    },
    plugins: [react(), tailwindcss()]
  }
})
