import { createServer, type Server } from "node:http";
import type { AddressInfo } from "node:net";
import { afterEach, describe, expect, it } from "vitest";
import { crearServidor } from "./app.ts";

const abiertos: Server[] = [];

/** Levanta un servidor en un puerto libre y devuelve su URL. */
async function levantar(servidor: Server): Promise<string> {
  abiertos.push(servidor);
  await new Promise<void>((listo) => servidor.listen(0, "127.0.0.1", listo));
  const { port } = servidor.address() as AddressInfo;
  return `http://127.0.0.1:${String(port)}`;
}

afterEach(() => {
  for (const s of abiertos.splice(0)) {
    s.closeAllConnections();
    s.close();
  }
});

const sede = (vecina: string) => crearServidor({ sede: "prueba", vecina, esperaMs: 100 });

describe("servicio en TypeScript", () => {
  it("informa su estado", async () => {
    const url = await levantar(sede("http://127.0.0.1:1"));
    const r = await fetch(`${url}/salud`);
    expect(r.status).toBe(200);
    expect(await r.json()).toEqual({ sede: "prueba", estado: "activa" });
  });

  it("devuelve lo que responde la sede vecina", async () => {
    const vecina = await levantar(sede("http://127.0.0.1:1"));
    const url = await levantar(sede(vecina));
    const r = await fetch(`${url}/vecina`);
    expect(await r.json()).toEqual({ vecina: { sede: "prueba", estado: "activa" } });
  });

  it("responde 502 si la vecina está caída", async () => {
    const url = await levantar(sede("http://127.0.0.1:1"));
    expect((await fetch(`${url}/vecina`)).status).toBe(502);
  });

  it("responde 504 si la vecina no contesta a tiempo", async () => {
    const muda = await levantar(createServer(() => undefined));
    const url = await levantar(sede(muda));
    expect((await fetch(`${url}/vecina`)).status).toBe(504);
  });
});
