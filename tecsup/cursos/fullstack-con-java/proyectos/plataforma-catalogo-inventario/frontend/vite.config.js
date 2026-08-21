import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      "/api/productos": {
        target: "http://localhost:8080",
        changeOrigin: true
      },
      "/api/pedidos": {
        target: "http://localhost:8081",
        changeOrigin: true
      }
    }
  }
});
