import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://127.0.0.1:8080',
        changeOrigin: true,
        rewrite:(path)=>path.replace(/^\/api/, '')
      },
      '/files': {
        target: 'http://127.0.0.1:8080',
        changeOrigin: true
      },
      '/__proxy__': {
        target: 'http://127.0.0.1:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/__proxy__/, ''),
        configure: (proxy) => {
          // 后端支付/发货接口是 GET + JSON 请求体，浏览器无法发送 GET body，
          // 这里由开发代理把前端的 POST 改写成 GET 后转发
          proxy.on('proxyReq', (proxyReq) => {
            proxyReq.method = 'GET'
          })
        }
      },
      '/chatServer': {
        target: 'ws://127.0.0.1:8080',
        ws: true,
        changeOrigin: true
      }
    }
  }
})
