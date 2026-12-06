import { defineConfig, loadEnv } from 'vite';
import tailwindcss from '@tailwindcss/vite';

export default defineConfig(({ command, mode }) => {
  const { BACK_URL } = loadEnv(mode, import.meta.dirname, 'BACK_');

  if (command === 'serve' && !BACK_URL) {
    throw new Error('BACK_URL est vide : dans le fichier .env, mettez BACK_URL=http://localhost:8080');
  }

  return {
    plugins: [tailwindcss()],
    server: {
      port: 5173,
      strictPort: true,
      proxy: { '^/api/': { target: BACK_URL, changeOrigin: false } },
    },
    build: {
      rolldownOptions: { input: ['index.html', 'connexion.html', 'admin.html', 'panier.html'] },
    },
  };
});
