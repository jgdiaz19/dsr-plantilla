// Pruebas de contrato: la misma prueba para cualquier servicio, sin importar su lenguaje.
// Antes levanta los contenedores con `npm run arriba`.
import { describe, expect, it } from "vitest";

const servicios = [
  { nombre: "TypeScript", url: process.env["URL_TS"] ?? "http://localhost:3000" },
  { nombre: "Java", url: process.env["URL_JAVA"] ?? "http://localhost:8080" },
];

describe.each(servicios)("contrato de la sede en $nombre", ({ url }) => {
  it("GET /salud responde 200 con la sede y su estado", async () => {
    const r = await fetch(`${url}/salud`);
    expect(r.status).toBe(200);
    expect(r.headers.get("content-type")).toMatch(/^application\/json/);
    expect(await r.json()).toEqual({ sede: expect.any(String) as string, estado: "activa" });
  });

  it("GET /vecina trae el estado de la otra sede", async () => {
    const propia = (await (await fetch(`${url}/salud`)).json()) as { sede: string };
    const r = await fetch(`${url}/vecina`);
    expect(r.status).toBe(200);
    const { vecina } = (await r.json()) as { vecina: { sede: string; estado: string } };
    expect(vecina.estado).toBe("activa");
    expect(vecina.sede).not.toBe(propia.sede);
  });

  it("una ruta desconocida responde 404 con problem+json", async () => {
    const r = await fetch(`${url}/no-existe`);
    expect(r.status).toBe(404);
    expect(r.headers.get("content-type")).toMatch(/^application\/problem\+json/);
  });

  it("un método no permitido responde 405 e indica cuál se acepta", async () => {
    const r = await fetch(`${url}/salud`, { method: "DELETE" });
    expect(r.status).toBe(405);
    expect(r.headers.get("allow")).toBe("GET");
  });
});
