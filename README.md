# Sistema de Registro y Evaluación Práctica — Escuela de Formación (Caso 006D)

Aplicación móvil nativa en Android desarrollada con Jetpack Compose y arquitectura MVVM para la digitalización, estandarización y registro de evaluaciones prácticas en terreno para docentes e instructores de sección.

Proyecto académico desarrollado para la asignatura Desarrollo de Aplicaciones Móviles (DSY1105) — Duoc UC.

---

## Integrantes (Grupo 15)

* Fabrizio Esteban Martínez Rodríguez
* Martín González Donaire
* Dinko Pedro Ocampo Zlosilo

---

## Descripción del Proyecto

El sistema está orientado exclusivamente a docentes e instructores para evaluar el desempeño práctico de estudiantes en simulación de procedimientos, técnicas operativas e instrucción en terreno.

La solución está diseñada con enfoque Offline-First, permitiendo operar con normalidad en patios y sectores con conectividad a internet limitada o inexistente, garantizando que ninguna evaluación ni evidencia se pierda en el dispositivo.

### Funcionalidades Principales:
* Interfaz Declarativa: Construida con Jetpack Compose y componentes Material Design 3.
* Autenticación de Instructores: Acceso por correo institucional y contraseña validada.
* Módulo de Rúbricas: Consulta y selección de pautas e instrumentos oficiales de evaluación.
* Calificaciones Estandarizadas: Escala de notas de 1.00 a 7.00 con 2 decimales y truncamiento estricto (sin redondeo).
* Retroalimentación Pedagógica: Registro de observaciones cualitativas para el estudiante.
* Persistencia Local: Almacenamiento seguro en base de datos local (SQLite / Room) para trabajo en terreno.
* Recursos Nativos: Captura de evidencia mediante la cámara del dispositivo y verificación del estado de conexión de red.
* Microservicios propios (Spring Boot): rúbricas y evaluaciones con base de datos PostgreSQL en Neon (H2 local como respaldo) y CRUD completo.
* Sincronización: las evaluaciones se guardan primero en el teléfono y se envían al servidor cuando hay red. Se pueden editar (retroalimentación) y eliminar desde la app.
* API externa (Retrofit): avisos y comunicados institucionales en la pestaña "Avisos".

---

## Arquitectura

```
App Android (Compose + MVVM + Room)
   |-- Retrofit --> ms-rubricas       (Spring Boot, puerto 8081, PostgreSQL en Neon (H2 local como respaldo))
   |-- Retrofit --> ms-evaluaciones   (Spring Boot, puerto 8082, PostgreSQL en Neon (H2 local como respaldo))
   `-- Retrofit --> API externa de comunicados (JSONPlaceholder)
```

El código de la app está en `app/` y el de los microservicios en `backend/`.

---

## Endpoints utilizados

### API externa (Retrofit)

Base: `https://jsonplaceholder.typicode.com/`

| Método | Ruta | Uso en la app |
|---|---|---|
| GET | `/posts` | Lista de avisos y comunicados |
| GET | `/posts/{id}` | Detalle de un aviso |

### Microservicio de rúbricas (`ms-rubricas`, puerto 8081)

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/rubricas` | Lista las rúbricas activas con sus criterios (la app las muestra en "Rúbricas") |
| GET | `/api/rubricas/{id}` | Obtiene una rúbrica |
| POST | `/api/rubricas` | Crea una rúbrica (las ponderaciones deben sumar 1.0) |
| PUT | `/api/rubricas/{id}` | Actualiza una rúbrica |
| DELETE | `/api/rubricas/{id}` | Elimina una rúbrica |

### Microservicio de evaluaciones (`ms-evaluaciones`, puerto 8082)

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/evaluaciones` | Lista todas las evaluaciones (filtro opcional `?aspirante=`) |
| GET | `/api/evaluaciones/{id}` | Obtiene una evaluación |
| POST | `/api/evaluaciones` | Crea una evaluación (nota entre 1.0 y 7.0, truncada a 2 decimales) |
| PUT | `/api/evaluaciones/{id}` | Actualiza una evaluación |
| DELETE | `/api/evaluaciones/{id}` | Elimina una evaluación |

Cada microservicio tiene su consola de base de datos en `http://localhost:<puerto>/h2-console` (JDBC URL `jdbc:h2:file:./data/rubricas` o `jdbc:h2:file:./data/evaluaciones`, usuario `sa`, sin contraseña).

### Base de datos en la nube (Neon)

Los microservicios usan una base de datos PostgreSQL en Neon (en la nube). Ambos comparten la misma base `neondb`, cada uno con sus propias tablas.

1. Copiar `backend/neon.env.example` como `backend/neon.env`.
2. Completar `backend/neon.env` con los datos de conexión de Neon:
   * `DB_URL`: la cadena de conexión en formato JDBC, `jdbc:postgresql://HOST/neondb?sslmode=require` (sin usuario ni contraseña dentro).
   * `DB_USER`: el usuario de Neon.
   * `DB_PASSWORD`: la contraseña de Neon.
3. Ejecutar `backend/iniciar-neon.ps1` (por ejemplo `powershell -ExecutionPolicy Bypass -File .\iniciar-neon.ps1` desde la carpeta `backend`). Se abre una ventana por cada microservicio.

El archivo `neon.env` no se sube al repositorio. Si no existe `neon.env` (o no están definidas esas variables), los microservicios usan H2 local como antes. Las pruebas siempre usan H2 en memoria.

---

## Tablero de Tareas
* Trello: [Tablero de Planificación — Proyecto ESF Grupo 15](https://trello.com/b/7V3ETAD3/proyecto-esf-grupo-15)

---

## Requisitos y Pasos para Ejecutar

Requisitos: JDK 21, Android Studio con SDK 37 y un emulador (API 26+) o un teléfono.

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/fabrizio1x/ESFOCAR-Evaluacion.git
   ```
2. Levantar los microservicios (cada uno en su propia terminal):
   ```bash
   cd backend
   ./gradlew :ms-rubricas:bootRun
   ./gradlew :ms-evaluaciones:bootRun
   ```
3. Abrir la carpeta raíz en Android Studio y esperar la sincronización de Gradle.
4. Ejecutar la app con Run 'app'. En el emulador la app llega al computador por `10.0.2.2` (ver `ServidorConfig.kt`); en un teléfono físico hay que cambiar esa IP por la del computador en la red WiFi.
5. Ingresar con una cuenta de prueba, por ejemplo `instructor@esfocar.cl`.

La app funciona sin los microservicios (modo terreno): guarda todo en el teléfono y sincroniza después.

### Pruebas

```bash
./gradlew :app:testDebugUnitTest :app:createDebugUnitTestCoverageReport   # app (reporte en app/build/reports/coverage)
cd backend && ./gradlew test                                              # microservicios (reporte JaCoCo en build/reports/jacoco)
```

---

## APK firmado y llave (.jks)

* APK firmado: `release/esfocar-release.apk`
* Llave de firma: `app/esfocar-release.jks` (alias `esfocar`). La configuración está en `app/build.gradle.kts`, bloque `signingConfigs`.
* Para volver a generarlo: `./gradlew :app:assembleRelease` (queda en `app/build/outputs/apk/release/`).

Captura de la verificación de la firma (`apksigner verify`) y de la llave: ver `release/verificacion-firma.txt`.
