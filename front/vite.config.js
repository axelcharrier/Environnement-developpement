import { defineConfig } from 'vite';
import tailwindcss from '@tailwindcss/vite';

// L’adresse du back (changeOrigin: false : on reste sur le port 5173)
const BACK = { target: 'http://localhost:8080', changeOrigin: false };

export default defineConfig({
  // Pour utiliser Tailwind
  plugins: [tailwindcss()],
  server: {
    // Le port du front
    port: 5173,
    strictPort: true,
    // Ces adresses sont envoyées au back
    proxy: { '^/api/': BACK, '^/login(\\?.*)?$': BACK },
  },
  build: {
    // Les deux pages du site
    rolldownOptions: { input: ['index.html', 'catalogue.html'] },
  },
});
