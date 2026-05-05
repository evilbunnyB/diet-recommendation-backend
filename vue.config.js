const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({
  transpileDependencies: true,
  lintOnSave: false,  // ← 加上这行，关闭 ESLint
  devServer: {
    proxy: {
      '/api': {
        target: 'http://localhost:8081',
        changeOrigin: true
      },
      '/upload': {
        target: 'http://localhost:8081',
        changeOrigin: true
      }
    }
  }
})