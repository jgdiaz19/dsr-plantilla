package mx.uv.dsr;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Una sede de la biblioteca: cumple el mismo contrato que el servicio en TypeScript. */
public final class Sede implements AutoCloseable {
  private final String nombre;
  private final URI vecina;
  private final Duration espera;
  private final HttpServer servidor;
  private final ExecutorService hilos = Executors.newVirtualThreadPerTaskExecutor();
  private final HttpClient cliente;

  /** Crea la sede; con puerto 0 el sistema elige uno libre. */
  public Sede(String nombre, int puerto, URI vecina, Duration espera) throws IOException {
    this.nombre = nombre;
    this.vecina = vecina;
    this.espera = espera;
    this.cliente = HttpClient.newBuilder().connectTimeout(espera).build();
    this.servidor = HttpServer.create(new InetSocketAddress(puerto), 0);
    // Un hilo virtual por petición: esperar a la red no ocupa un hilo del sistema.
    servidor.setExecutor(hilos);
    servidor.createContext("/", this::atender);
  }

  public void iniciar() {
    servidor.start();
  }

  public int puerto() {
    return servidor.getAddress().getPort();
  }

  @Override
  public void close() {
    servidor.stop(0);
    cliente.shutdownNow();
    hilos.shutdownNow();
  }

  private void atender(HttpExchange peticion) throws IOException {
    try (peticion) {
      String ruta = peticion.getRequestURI().getPath();
      if (!ruta.equals("/salud") && !ruta.equals("/vecina")) {
        problema(peticion, 404, "No existe el recurso");
      } else if (!peticion.getRequestMethod().equals("GET")) {
        peticion.getResponseHeaders().set("Allow", "GET");
        problema(peticion, 405, "Método no permitido");
      } else if (ruta.equals("/salud")) {
        responder(peticion, 200, "{\"sede\":\"%s\",\"estado\":\"activa\"}".formatted(nombre));
      } else {
        consultarVecina(peticion);
      }
    }
  }

  /** Pregunta su estado a la otra sede. La red falla: siempre hay un tiempo límite. */
  private void consultarVecina(HttpExchange peticion) throws IOException {
    HttpRequest consulta =
        HttpRequest.newBuilder(vecina.resolve("/salud")).timeout(espera).GET().build();
    try {
      HttpResponse<String> r = cliente.send(consulta, HttpResponse.BodyHandlers.ofString());
      if (r.statusCode() == 200) {
        responder(peticion, 200, "{\"vecina\":%s}".formatted(r.body()));
      } else {
        problema(peticion, 502, "La sede vecina respondió con un error");
      }
    } catch (HttpTimeoutException e) {
      problema(peticion, 504, "La sede vecina tardó demasiado");
    } catch (IOException e) {
      problema(peticion, 502, "No hay comunicación con la sede vecina");
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      problema(peticion, 503, "La sede se está deteniendo");
    }
  }

  private static void responder(HttpExchange p, int estado, String json) throws IOException {
    enviar(p, estado, "application/json; charset=utf-8", json);
  }

  /** Errores con el formato estándar de RFC 9457 (application/problem+json). */
  private static void problema(HttpExchange p, int estado, String titulo) throws IOException {
    String json = "{\"title\":\"%s\",\"status\":%d}".formatted(titulo, estado);
    enviar(p, estado, "application/problem+json; charset=utf-8", json);
  }

  private static void enviar(HttpExchange p, int estado, String tipo, String texto)
      throws IOException {
    byte[] cuerpo = texto.getBytes(StandardCharsets.UTF_8);
    p.getResponseHeaders().set("Content-Type", tipo);
    p.sendResponseHeaders(estado, cuerpo.length);
    p.getResponseBody().write(cuerpo);
  }
}
