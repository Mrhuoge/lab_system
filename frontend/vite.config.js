import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";
import vuetify from "vite-plugin-vuetify";

export default defineConfig({
  plugins: [
    vue(),
    vuetify({ autoImport: true })
  ],
  server: {
    port: 5173,
    proxy: {
      "/auth": "http://localhost:8080",
      "/device": "http://localhost:8080",
      "/user": "http://localhost:8080",
      "/borrow-record": "http://localhost:8080",
      "/admin": "http://localhost:8080",
      "/experiment": "http://localhost:8080",
      "/experiment-booking": "http://localhost:8080"
    }
  }
});
