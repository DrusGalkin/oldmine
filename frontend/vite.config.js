import { existsSync } from "node:fs";
import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import tailwindcss from "@tailwindcss/vite";

function localLauncher(filename) {
  const path = `/downloads/${filename}`;
  return JSON.stringify(existsSync(new URL(`./public${path}`, import.meta.url)) ? path : "");
}

export default defineConfig({
  define: {
    "import.meta.env.LOCAL_WINDOWS": localLauncher("Oldmine-Windows.zip"),
    "import.meta.env.LOCAL_LINUX": localLauncher("Oldmine.AppImage"),
  },
  plugins: [react(), tailwindcss()],
  server: {
    watch: { ignored: ["**/public/maps/**"] },
    proxy: {
      "/api": "http://localhost:4000",
      "/MinecraftSkins": "http://localhost:4000",
    },
  },
});
