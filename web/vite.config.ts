import path from "node:path";
import tailwindcss from "@tailwindcss/vite";
import react from "@vitejs/plugin-react";
import { defineConfig } from "vite";

// The console calls the public API through Kong, like any customer, using the generated TypeScript SDK.
const kong = { target: "http://127.0.0.1:8000", changeOrigin: false };
export default defineConfig({
  plugins: [react(), tailwindcss()],
  resolve: { alias: { "@": path.resolve(__dirname, "./src") } },
  server: { port: 5196, strictPort: true, proxy: { "/v1": kong, "/v2": kong, "/oauth2": kong } },
});
