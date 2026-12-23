import { crearServidor } from "./app.ts";

const puerto = Number(process.env["PUERTO"] ?? 3000);
const servidor = crearServidor({
  sede: process.env["SEDE"] ?? "xalapa",
  vecina: process.env["VECINA"] ?? "http://localhost:8080",
  esperaMs: Number(process.env["ESPERA_MS"] ?? 2000),
});

servidor.listen(puerto, () => {
  console.log(`Sede en TypeScript escuchando en el puerto ${String(puerto)}`);
});

// Docker avisa con SIGTERM antes de detener el contenedor.
process.on("SIGTERM", () => {
  servidor.close();
  servidor.closeIdleConnections();
});
