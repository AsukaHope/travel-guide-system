import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 构建 GitHub Pages 演示版时设置环境变量 VITE_DEMO=true：
//  - 使用 hash 路由 + 内置模拟数据（无需后端）
//  - base 设为仓库名 /travel-guide-system/
const isDemo = process.env.VITE_DEMO === 'true'

export default defineConfig({
  base: isDemo ? '/travel-guide-system/' : '/',
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
