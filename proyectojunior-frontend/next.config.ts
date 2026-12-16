import type { NextConfig } from "next";

// Dirección del backend de Spring Boot. En desarrollo local es el puerto 8080;
// en Docker se indica con la variable de entorno BACKEND_URL al construir la imagen.
const urlBackend = process.env.BACKEND_URL ?? "http://localhost:8080";

const nextConfig: NextConfig = {
  // Opciones de Next.js 16 que venían activadas. Quedan apagadas porque la aplicación
  // carga sus datos desde el navegador (la sesión es una cookie) y no las necesita.
  // cacheComponents: true,
  // partialPrefetching: true,
  turbopack: {
    rules: {
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },
  // El navegador siempre habla con este servidor (puerto 3000): las llamadas a /api
  // se reenvían al backend. Así la cookie de sesión funciona sin configurar CORS.
  async rewrites() {
    return [
      {
        source: "/api/:path*",
        destination: `${urlBackend}/api/:path*`,
      },
    ];
  },
};

export default nextConfig;