import { defineConfig } from "vitest/config";

export default defineConfig({
  test: {
    projects: [
      // Pruebas de unidad del servicio en TypeScript: no necesitan contenedores.
      { test: { name: "servicio-ts", include: ["servicio-ts/src/**/*.test.ts"] } },
      // Pruebas de contrato: hablan por la red con servicios que ya están en marcha.
      { test: { name: "pruebas", include: ["pruebas/**/*.test.ts"], testTimeout: 10_000 } },
    ],
  },
});
