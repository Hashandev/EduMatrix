import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// Vite settings. The React app runs on http://localhost:5173
// (the backend allows this address in SecurityConfig CORS)
export default defineConfig({
  plugins: [react()],
  server: { port: 5173 },
});
