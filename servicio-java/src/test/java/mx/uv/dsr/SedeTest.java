package mx.uv.dsr;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SedeTest {
  private static final URI CAIDA = URI.create("http://127.0.0.1:1");
  private static final Duration ESPERA = Duration.ofMillis(300);

  @Test
  @DisplayName("informa su estado")
  void informaSuEstado() throws Exception {
    try (var sede = levantar(CAIDA)) {
      var r = consultar(sede, "/salud");
      assertEquals(200, r.statusCode());
      assertEquals("{\"sede\":\"prueba\",\"estado\":\"activa\"}", r.body());
    }
  }

  @Test
  @DisplayName("devuelve lo que responde la sede vecina")
  void devuelveLoQueRespondeLaVecina() throws Exception {
    try (var vecina = levantar(CAIDA);
        var sede = levantar(direccion(vecina))) {
      var r = consultar(sede, "/vecina");
      assertEquals("{\"vecina\":{\"sede\":\"prueba\",\"estado\":\"activa\"}}", r.body());
    }
  }

  @Test
  @DisplayName("responde 502 si la vecina está caída")
  void respondeErrorSiLaVecinaEstaCaida() throws Exception {
    try (var sede = levantar(CAIDA)) {
      assertEquals(502, consultar(sede, "/vecina").statusCode());
    }
  }

  @Test
  @DisplayName("responde 504 si la vecina no contesta a tiempo")
  void respondeErrorSiLaVecinaTarda() throws Exception {
    // Acepta conexiones, pero nunca contesta.
    try (var muda = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
        var sede = levantar(URI.create("http://127.0.0.1:" + muda.getLocalPort()))) {
      assertEquals(504, consultar(sede, "/vecina").statusCode());
    }
  }

  private static Sede levantar(URI vecina) throws IOException {
    var sede = new Sede("prueba", 0, vecina, ESPERA);
    sede.iniciar();
    return sede;
  }

  private static URI direccion(Sede sede) {
    return URI.create("http://127.0.0.1:" + sede.puerto());
  }

  private static HttpResponse<String> consultar(Sede sede, String ruta) throws Exception {
    try (var cliente = HttpClient.newHttpClient()) {
      var peticion = HttpRequest.newBuilder(direccion(sede).resolve(ruta)).build();
      return cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
    }
  }
}
