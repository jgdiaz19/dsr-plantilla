package mx.uv.dsr;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;

/** Revisión de salud que ejecuta Docker dentro del contenedor (ver compose.yaml). */
public final class Revisar {
  private Revisar() {}

  public static void main(String[] args) {
    String puerto = System.getenv().getOrDefault("PUERTO", "8080");
    try {
      var url = URI.create("http://127.0.0.1:" + puerto + "/salud").toURL();
      var conexion = (HttpURLConnection) url.openConnection();
      conexion.setConnectTimeout(1000);
      conexion.setReadTimeout(1000);
      System.exit(conexion.getResponseCode() == 200 ? 0 : 1);
    } catch (IOException e) {
      System.exit(1);
    }
  }
}
