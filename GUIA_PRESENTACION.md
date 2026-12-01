# Guía de presentación — ESFOCAR (Grupo 15, DSY1105)

Duración sugerida: 8–10 min + preguntas. Reparte las partes entre los 3 integrantes.

## 0. Antes de presentar (checklist)
- [ ] Microservicios arriba con Neon: `cd backend` y `powershell -ExecutionPolicy Bypass -File .\iniciar-neon.ps1` (abre 2 ventanas: puertos 8081 y 8082).
- [ ] Probar en el navegador: `http://localhost:8081/api/rubricas` y `http://localhost:8082/api/evaluaciones` devuelven JSON.
- [ ] Emulador abierto o teléfono con el APK `release/esfocar-release.apk` (en teléfono físico, la IP de `ServidorConfig.kt` debe ser la del PC en el WiFi).
- [ ] Entrar a la consola de Neon (neon.tech) en una pestaña para mostrar las tablas.
- [ ] Cuentas: `instructor@esfocar.cl` y `alumno@esfocar.cl`.
- [ ] Plan B: si falla la red, la app funciona en "Modo Terreno" — úsalo como demo, no como fallo.

## 1. Apertura (1 min)
- Problema: los docentes evalúan prácticas en terreno (patios, tiro, procedimientos) sin buena conexión y con papel.
- Solución: app Android nativa para registrar evaluaciones estandarizadas, que **nunca pierde datos** (Offline-First).
- Stack en una frase: Jetpack Compose + MVVM + Room en el teléfono, microservicios Spring Boot, PostgreSQL en Neon.

## 2. Arquitectura (2 min) — dibujar/mostrar
```
App Android (Compose + MVVM + Room)
  |-- Retrofit --> ms-rubricas      (8081) --> PostgreSQL Neon
  |-- Retrofit --> ms-evaluaciones  (8082) --> PostgreSQL Neon
  `-- Retrofit --> API externa (JSONPlaceholder) -> avisos/comunicados
```
Puntos a decir:
- Dos microservicios, cada uno con sus tablas, misma base `neondb` en la nube.
- Sin `neon.env` caen automáticamente a H2 local (respaldo); las pruebas usan H2 en memoria.
- Las credenciales de Neon están en `neon.env`, que **no se sube al repositorio**.

## 3. Demo en vivo (4–5 min) — orden recomendado
1. **Login/registro**: ingresar como instructor. Mostrar el registro con RadioButton de rol (Docente, Instructor, Estudiante).
2. **Rúbricas**: lista traída desde ms-rubricas (Procedimientos Policiales, Instrucción Física, Tiro). Mostrar criterios con ponderación que suma 1.0; editar una rúbrica (CRUD).
3. **Evaluar**: crear una evaluación, poner puntajes por criterio, ver la nota 1.00–7.00 con truncamiento (sin redondeo), escribir retroalimentación, tomar foto de evidencia con la cámara.
4. **Offline-First** (lo más fuerte): activar modo avión → la barra pasa a 🟠 "Modo Terreno", la evaluación queda ⏳ amarilla (guardada local). Desactivar modo avión → "Sincronizar pendientes" → pasa a ✔️ verde con Snackbar.
5. **Prueba en Neon**: refrescar la tabla de evaluaciones en la consola de Neon y mostrar el registro nuevo.
6. **Editar y eliminar** una evaluación desde la app (se refleja en el servidor).
7. **Avisos/Comunicados**: API externa con los 3 estados (cargando, éxito, error + reintentar).
8. **Rol estudiante** (`alumno@esfocar.cl`): solo ve sus notas y retroalimentación; sin botón de evaluar ni eliminar (control de permisos por rol).

## 4. Calidad y entrega (1 min)
- Pruebas unitarias JUnit (formularios, notas 1.0–7.0, login, registro): 32 pruebas pasando en la app + pruebas de los microservicios con reporte JaCoCo.
- APK firmado con llave propia (`esfocar-release.jks`, alias `esfocar`); verificación de firma en `release/verificacion-firma.txt` (esquema v2).
- Contraseñas con cifrado (`CifradoContrasena.kt`).
- Trabajo en equipo: tablero Trello y GitHub.

## 5. Cierre (30 s)
Resumir: evaluaciones estandarizadas + funciona sin red + sincroniza a la nube + roles. Mencionar mejoras futuras (autenticación en el servidor, reportes por curso, exportar PDF).

## 6. Preguntas probables y respuestas cortas
| Pregunta | Respuesta |
|---|---|
| ¿Por qué Offline-First? | En terreno no hay internet estable; se guarda en Room y se sincroniza después. |
| ¿Por qué dos microservicios? | Separar responsabilidades: rúbricas (pautas) y evaluaciones (resultados); cada uno escala y se prueba por separado. |
| ¿Por qué Neon? | PostgreSQL gestionado en la nube, gratis para el proyecto; se configura por variables de entorno. |
| ¿Cómo se calcula la nota? | Suma ponderada de criterios (pesos suman 1.0), escala 1.0–7.0, truncada a 2 decimales (`CalculadoraNotas.kt`). |
| ¿Qué pasa si falla el servidor? | La app sigue en Modo Terreno y deja las evaluaciones pendientes. |
| ¿Cómo evitan perder datos? | Primero se guarda local; solo se marca sincronizada tras respuesta exitosa del servidor. |
| ¿Dónde se guardan las claves? | `neon.env` (fuera del repo) y llave de firma en `app/esfocar-release.jks`. |

## 7. Reparto sugerido
- Integrante 1: apertura + arquitectura + Neon/backend.
- Integrante 2: demo de la app (login, rúbricas, evaluar, offline).
- Integrante 3: pruebas, APK firmado, roles, cierre y preguntas.
