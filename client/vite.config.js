import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  // Use relative base so built assets work under subpaths (e.g., /~user/)
  base: './',
  plugins: [vue()],
  server: {
    port: 5173,
    open: true,
    proxy: {
      // proxy API calls to backend during development
      '/organizations': {
        target: process.env.VITE_API_BASE || 'http://localhost:25001/server-0.1.0',
        changeOrigin: true,
        secure: false
      }
    }
  }
})
