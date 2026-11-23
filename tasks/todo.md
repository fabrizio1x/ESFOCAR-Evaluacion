# Tareas de Frontend — Evaluación Parcial 4 y 5
**Responsable:** Fabrizio Martínez (Frontend & UI/UX en Compose)  
**Proyecto:** Sistema de Evaluación Práctica — ESFOCAR (DSY1105)

---

## 📋 Lista de Tareas (Frontend)

- [x] **Tarea 1: Configurar Dependencias de Retrofit y Cliente Base**
  - Agregar dependencias de Retrofit 2 y Gson Converter en `app/build.gradle.kts`.
  - Crear modelo `Comunicado.kt` e interfaz `ApiService.kt` con `RetrofitClient` apuntando a API pública (estilo Clase 06-11).
  - *Verificación:* Compilación limpia `./gradlew assembleDebug`.

- [x] **Tarea 2: Diseñar Pantalla de API Externa en Compose (`ComunicadosScreen.kt`)**
  - Crear pantalla con `LazyColumn` y tarjetas `Card` Material 3 para mostrar comunicados.
  - Manejar los 3 estados de clase: Cargando (`CircularProgressIndicator`), Éxito (tarjetas) y Error (`Text` en rojo con botón reintentar).
  - *Verificación:* Vista previa y ejecución funcional en el teléfono/emulador.

- [x] **Tarea 3: Integrar Pestaña de Comunicados en el Home (`HomeActivity.kt`)**
  - Agregar la opción "Comunicados" en la barra de navegación del `Scaffold`.
  - Conectar la navegación con transición suave `AnimatedContent`.
  - *Verificación:* Navegación fluida entre Evaluaciones, Rúbricas y Comunicados.

- [x] **Tarea 4: Interfaz Visual para Modo Offline-First y Sincronización**
  - En `TopAppBar`, mostrar badge de estado: 🟢 *"Conectado a Servidor"* o 🟠 *"Modo Terreno"*.
  - En cada tarjeta de evaluación del Home, agregar el indicador:
    - ✔️ Verde: Sincronizada con el microservicio Spring Boot.
    - ⏳ Amarillo: Guardada local en el teléfono.
  - Agregar botón "Sincronizar pendientes" con mensaje `Snackbar`.
  - *Verificación:* Al activar Modo Avión, la UI cambia inmediatamente a "Modo Terreno" y las evaluaciones quedan en amarillo.

- [x] **Tarea 5: Pruebas Unitarias de Frontend (JUnit 4)**
  - En `src/test`, crear pruebas unitarias de validación de formularios y notas (1.0 a 7.0).
  - Seguir el patrón de la Clase 20-11: Arrange - Act - Assert.
  - *Verificación:* Ejecución limpia con `./gradlew test`.

- [x] **Tarea 5.1: Rol de Estudiante y Selector RadioButton en Registro**
  - Reemplazar `Checkbox` por `RadioButton` en `RegisterScreen.kt` para selección única de rol (Docente, Instructor, Estudiante).
  - Implementar rol "Estudiante": cuenta demo `alumno@esfocar.cl`, filtrado de notas propias y retroalimentación pedagógica en `HomeActivity.kt`.
  - Ocultar botón flotante de evaluar y opciones de subida/eliminación de documentos para estudiantes (control de permisos RBAC).
  - *Verificación:* 32 pruebas unitarias pasando con 0 errores (`RegisterViewModelTest.kt`).

- [ ] **Tarea 6: Generación del APK Release Firmado y Documentación**
  - Generar almacén de claves `.jks` en Android Studio y configurar `signingConfigs`.
  - Compilar `assembleRelease` y obtener `app-release.apk`.
  - Tomar captura del APK y `.jks` para el `README.md`.
  - *Verificación:* APK generado y funcional para instalar en teléfono físico.
