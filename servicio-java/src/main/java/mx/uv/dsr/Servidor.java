package mx.uv.dsr;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;

/** Punto de entrada: lee la configuración del entorno y levanta la sede. */
public final class Servidor {
  private Servidor() {}

  public static void main(String[] args) throws IOException {
    int puerto = Integer.parseInt(variable("PUERTO", "8080"));
    String nombre = variable("SEDE", "ixtaczoquitlan");
    URI vecina = URI.create(variable("VECINA", "http://localhost:3000"));
    Duration espera = Duration.ofMillis(Long.parseLong(variable("ESPERA_MS", "2000")));

    Sede sede = new Sede(nombre, puerto, vecina, espera);
    sede.iniciar();
    IO.println("Sede en Java escuchando en el puerto " + puerto);
    // Docker avisa con SIGTERM antes de detener el contenedor.
    Runtime.getRuntime().addShutdownHook(new Thread(sede::close));
  }

  private static String variable(String nombre, String porOmision) {
    return System.getenv().getOrDefault(nombre, porOmision);
  }
}
