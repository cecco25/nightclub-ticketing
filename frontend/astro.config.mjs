import node from '@astrojs/node';
import vue from '@astrojs/vue';
import tailwindcss from '@tailwindcss/vite';
// @ts-check
import { defineConfig } from 'astro/config';
import fs from 'fs';

// https://astro.build/config
export default defineConfig({
  output: 'server',
  integrations: [vue()],

  vite: {
    plugins: [tailwindcss()],
    server: {
      https: {
        key: fs.readFileSync('./localhost-key.pem'),
        cert: fs.readFileSync('./localhost.pem'),
      },
      proxy: {
        '/api': { target: 'http://localhost:9090', changeOrigin: true },
      },
    },
    resolve: {
      alias: {
        '@ui': new URL('./src/components/ui', import.meta.url).pathname,
        '@': new URL('./src', import.meta.url).pathname,
      },
    },
  },

  adapter: node({
    mode: 'standalone',
  }),
});
