import { defineConfig, viteCssLayerPlugin } from '@vben/vite-config';

export default defineConfig(async () => {
  return {
    application: {},
    vite: {
      plugins: [
        // tdesign 的 css 包进 @layer td，使 Tailwind 工具类可覆盖组件样式
        viteCssLayerPlugin({
          layerName: 'td',
          packageName: 'tdesign-vue-next',
        }),
      ],
      server: {
        proxy: {
          '/oauth': {
            changeOrigin: true,
            rewrite: (path) => path.replace(/^\/oauth/, '/auth'),
            target: 'http://127.0.0.1:30100',
            ws: true,
          },
          '/gateway': {
            changeOrigin: true,
            target: 'http://127.0.0.1:30200',
            ws: true,
          },
          '/task': {
            changeOrigin: true,
            target: 'http://127.0.0.1:34000',
            ws: true,
          },
        },
      },
    },
  };
});
