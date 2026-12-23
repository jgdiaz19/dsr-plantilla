# Plantilla del curso: Desarrollo de Sistemas en Red

Repositorio base para las prácticas y el proyecto integrador de la EE Desarrollo de Sistemas en Red (Licenciatura en Ingeniería de Software, Universidad Veracruzana).

Trae dos sedes de la Biblioteca Universitaria que se comunican por la red: una en TypeScript y otra en Java. Las dos cumplen el mismo contrato, así que cada una puede preguntarle su estado a la otra sin saber en qué lenguaje está escrita.

## Requisitos

| Programa       | Versión                                         | Para comprobarlo         |
| -------------- | ----------------------------------------------- | ------------------------ |
| Git            | cualquiera reciente                             | `git --version`          |
| Node.js        | 26 LTS (mínimo 24)                              | `node --version`         |
| Java (JDK)     | 25 LTS, por ejemplo Eclipse Temurin             | `java -version`          |
| Docker Desktop | con Docker Compose v2 (en Linux, Docker Engine) | `docker compose version` |

No hace falta instalar Maven: `servicio-java/mvnw` lo descarga la primera vez.

## Primeros pasos

```bash
git clone <url-de-tu-repositorio>
cd <tu-repositorio>
npm install
npm run arriba      # construye y levanta las dos sedes
npm run test:red    # prueba el contrato por la red
```

Con las sedes en ejecución, consulta su estado con curl:

```bash
curl http://localhost:3000/salud     # sede en TypeScript
curl http://localhost:8080/vecina    # la sede en Java consulta a la de TypeScript
```

Después provoca una falla y observa la respuesta de la sede que permanece activa:

```bash
docker compose stop sede-java
curl -i http://localhost:3000/vecina   # 502: no hay comunicación
docker compose start sede-java
npm run abajo                          # al terminar
```

## Comandos

| Comando                                              | Qué hace                                                  |
| ---------------------------------------------------- | --------------------------------------------------------- |
| `npm run check`                                      | Tipos, ESLint, Prettier y pruebas de unidad de TypeScript |
| `npm run format`                                     | Da formato a TypeScript, JSON, YAML y Markdown            |
| `npm run arriba` / `npm run abajo`                   | Levanta o detiene los contenedores                        |
| `npm run test:red`                                   | Pruebas de contrato contra los contenedores               |
| `./mvnw verify` (dentro de `servicio-java/`)         | Compila y ejecuta las pruebas de Java                     |
| `./mvnw spotless:apply` (dentro de `servicio-java/`) | Da formato al código Java                                 |

En PowerShell o CMD usa `.\mvnw.cmd` en lugar de `./mvnw`.

## Estructura

```
contratos/        # interfaz de cada servicio; se define antes de escribir el código
servicio-ts/      # sede en TypeScript (Node.js la ejecuta sin compilar)
servicio-java/    # sede en Java (solo JDK, un hilo virtual por petición)
pruebas/          # pruebas de contrato por la red, iguales para cualquier lenguaje
compose.yaml      # las dos sedes en una misma red
.github/          # integración continua y formato de pull request
```

Hay prácticas que usan solo uno de los dos servicios: la guía de cada una lo indica.

## Flujo de trabajo

1. Crea un issue con lo que vas a hacer.
2. Crea una rama: `git switch -c feat/nombre-corto`.
3. Haz commits pequeños con Conventional Commits: `feat: ...`, `fix: ...`, `test: ...`.
4. Sube la rama y abre un pull request; llena la plantilla completa, incluida la sección «Uso de IA».
5. Espera la CI en verde.

## Problemas frecuentes

| Problema                                         | Solución                                                                              |
| ------------------------------------------------ | ------------------------------------------------------------------------------------- |
| `Cannot connect to the Docker daemon`            | Abre Docker Desktop y espera a que indique que está en marcha                         |
| `port is already allocated`                      | Otro programa usa el puerto 3000 o 8080: deténlo o cambia el primer número en `ports` |
| `release version 25 not supported`               | `java -version` muestra un JDK anterior: instala el 25 y revisa `JAVA_HOME`           |
| `localhost` responde, pero entre contenedores no | Dentro de un contenedor, `localhost` es él mismo: usa el nombre del servicio          |
| Docker no funciona en tu laptop                  | Abre el repositorio en GitHub Codespaces, que ya trae Docker                          |

## Nota sobre la versión de TypeScript

La plantilla usa TypeScript 6.0 porque typescript-eslint, a diciembre de 2026, todavía no admite TypeScript 7. Cuando lo haga, basta con actualizar la dependencia.
