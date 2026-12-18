import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
export default defineConfig({
  plugins:[react()],
  server:{
    host:'0.0.0.0',
    proxy:{
      '/api':'http://localhost:3000',
      '/attendance/api':{
        target:'http://localhost:5000',
        rewrite:path=>path.replace(/^\/attendance/, '')
      },
      '/academic/api':{
        target:'http://localhost:8080',
        rewrite:path=>path.replace(/^\/academic/, '')
      }
    }
  }
});