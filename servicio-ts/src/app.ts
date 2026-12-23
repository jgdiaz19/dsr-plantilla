import { createServer, type Server, type ServerResponse } from "node:http";

export interface Opciones {
  /** Nombre de la sede que atiende este servicio. */
  sede: string;
  /** Dirección de la sede vecina, por ejemplo http://sede-java:8080 */
  vecina: string;
  /** Tiempo máximo de espera a la vecina, en milisegundos. */
  esperaMs: number;
}

function responder(res: ServerResponse, estado: number, cuerpo: unknown): void {
  res.writeHead(estado, { "Content-Type": "application/json; charset=utf-8" });
  res.end(JSON.stringify(cuerpo));
}

/** Errores con el formato estándar de RFC 9457 (application/problem+json). */
function problema(res: ServerResponse, estado: number, titulo: string): void {
  res.writeHead(estado, { "Content-Type": "application/problem+json; charset=utf-8" });
  res.end(JSON.stringify({ title: titulo, status: estado }));
}

/** Pregunta su estado a la otra sede. La red falla: siempre hay un tiempo límite. */
async function consultarVecina(res: ServerResponse, { vecina, esperaMs }: Opciones): Promise<void> {
  try {
    const r = await fetch(`${vecina}/salud`, { signal: AbortSignal.timeout(esperaMs) });
    if (!r.ok) {
      problema(res, 502, "La sede vecina respondió con un error");
      return;
    }
    responder(res, 200, { vecina: (await r.json()) as unknown });
  } catch (error) {
    const tardo = error instanceof DOMException && error.name === "TimeoutError";
    if (tardo) problema(res, 504, "La sede vecina tardó demasiado");
    else problema(res, 502, "No hay comunicación con la sede vecina");
  }
}

export function crearServidor(opciones: Opciones): Server {
  return createServer((req, res) => {
    const ruta = new URL(req.url ?? "/", "http://local").pathname;
    if (ruta !== "/salud" && ruta !== "/vecina") {
      problema(res, 404, "No existe el recurso");
    } else if (req.method !== "GET") {
      res.setHeader("Allow", "GET");
      problema(res, 405, "Método no permitido");
    } else if (ruta === "/salud") {
      responder(res, 200, { sede: opciones.sede, estado: "activa" });
    } else {
      void consultarVecina(res, opciones);
    }
  });
}
