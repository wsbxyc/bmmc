import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'
import vueDevtools from 'vite-plugin-vue-devtools'

export default defineConfig({
  plugins: [
    vue(),
    vueDevtools()
  ],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src')
    }
  },
  server: {
    port: 5000,
    host: '0.0.0.0',
    proxy: {
      '/api': {
        target: 'http://localhost:8888',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
        timeout: 60000, // 设置超时时间为 60 秒
        proxyTimeout: 60000 // 代理超时时间
      },
      '/images': {
        target: 'http://localhost:8888',
        changeOrigin: true,
        rewrite: (path) => path,
        timeout: 60000,
        proxyTimeout: 60000
      },
      '/files': {
        target: 'http://localhost:8888',
        changeOrigin: true,
        rewrite: (path) => path,
        timeout: 60000,
        proxyTimeout: 60000
      }
    }
  },
  build: {
    outDir: 'dist',
    assetsDir: 'assets',
    sourcemap: false
  }
})