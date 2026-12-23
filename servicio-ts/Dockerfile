# Se construye desde la raíz del repositorio (ver compose.yaml).
FROM node:26-alpine
WORKDIR /app
COPY package.json package-lock.json ./
COPY servicio-ts/package.json servicio-ts/
COPY pruebas/package.json pruebas/
RUN npm ci --omit=dev --ignore-scripts --no-audit --no-fund --workspace servicio-ts
COPY servicio-ts/src servicio-ts/src
USER node
EXPOSE 3000
# Node ejecuta TypeScript directamente: no hace falta compilar.
CMD ["node", "servicio-ts/src/servidor.ts"]
