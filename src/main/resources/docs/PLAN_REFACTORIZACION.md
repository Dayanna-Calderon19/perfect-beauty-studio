# Plan de Refactorización Completa e Integración con Supabase — Perfect Beauty Studio

**Proyecto:** Perfect Beauty Studio Perú S.A.C.  
**Tecnologías objetivo:** Java 21, Spring Boot 3.3.4, Thymeleaf, Supabase (PostgreSQL 17 + Supabase Auth), Flyway (migraciones SQL).  
**Estado del plan:** Implementado y verificado (Fases 0 a 7 completadas; pendiente únicamente agregar `SUPABASE_SERVICE_ROLE_KEY` en `.env` si se desea ejecución automática del seed admin sin confirmación de correo).

---

## 1. Diagnóstico de la Estructura Actual

### 1.1 Backend actual (`src/main/java/com/perfectbeautystudio`)
- **Clase principal:** `PerfectBeautyApplication.java`.
- **Configuración:** `config/DataInitializer.java` precarga en memoria 12 servicios (en 4 categorías) y citas de ejemplo al iniciar la aplicación.
- **Modelos (en memoria, sin JPA):** `Appointment.java`, `AppointmentStatus.java` (`PENDIENTE`, `CONFIRMADA`, `REPROGRAMADA`, `CANCELADA`, `COMPLETADA`), `ServiceCategory.java` (`CORTE_PEINADO`, `MAQUILLAJE`, `COLORACION`, `SPA_TRATAMIENTOS`), `ServiceItem.java`.
- **DTOs:** `AppointmentRequestDto.java`, `DashboardStatsDto.java`, `StatusUpdateDto.java`.
- **Repositorios (en memoria con `ConcurrentHashMap`):** `AppointmentRepository.java`, `ServiceItemRepository.java`.
- **Servicios:** `AppointmentService.java`, `AvailabilityService.java` (zona horaria `America/Lima`, L-V 09:00–20:00, Sáb 09:00–18:00, Dom 10:00–16:00), `ServiceCatalogService.java`.
- **Controladores:**
  - `HomeController.java` (`GET /`, `GET /design-system`)
  - `AdminController.java` (`GET /admin`)
  - `AppointmentApiController.java` (`/api/citas`, `/api/disponibilidad`, `/api/disponibilidad/dias`, `/api/stats`, `/api/servicios`, `/api/clientes`)

### 1.2 Dependencias y configuración actual
- `pom.xml` incluye únicamente: `spring-boot-starter-web`, `spring-boot-starter-thymeleaf`, `spring-boot-starter-validation`, `spring-boot-devtools`, `spring-boot-starter-test`.
- **Faltan en `pom.xml`:** `spring-boot-starter-data-jpa`, driver `org.postgresql:postgresql`, `flyway-core` + `flyway-database-postgresql`, `spring-boot-starter-security` (y cliente HTTP / JWT para integrar Supabase Auth).
- `application.properties` no carga `.env` ni configura `spring.datasource.*` ni Flyway.
- `.env` tiene configuradas las variables de conexión PostgreSQL (`DATABASE_URL`, `SPRING_DATASOURCE_*`, `SUPABASE_PROJECT_REF`, `SUPABASE_URL`), pero faltan las claves de API de Supabase (`SUPABASE_ANON_KEY` / `SUPABASE_PUBLISHABLE_KEY` y `SUPABASE_SERVICE_ROLE_KEY`).

### 1.3 Base de datos Supabase (`stigegpdfdvxxsxtivyt`)
- Proyecto activo (`ACTIVE_HEALTHY`, PostgreSQL `17.12`, región `us-east-1`), esquema `public` actualmente vacío (0 tablas).
- El host directo `db.stigegpdfdvxxsxtivyt.supabase.co` resuelve únicamente a dirección IPv6 (`AAAA`). Si el entorno local no posee enrutamiento IPv6, se requerirá la cadena del **Session Pooler (IPv4)** de Supabase.

### 1.4 Frontend actual (`src/main/resources`)
- **Reutilizable (con adaptación a sesiones/roles y endpoints en español si aplica):**
  - Hojas de estilo Atomic Design (`static/css/design-tokens.css`, `animations.css`, `atomic-atoms.css`, `atomic-molecules.css`, `atomic-organisms.css`).
  - Imágenes (`static/img/*`).
  - Estructura base de fragmentos Thymeleaf (`templates/fragments/atoms`, `molecules`, `organisms`, `layouts/main-layout.html`, `pages/index.html`, `pages/admin.html`, `pages/design-system.html`).
  - Scripts `static/js/main.js`, `booking-system.js`, `admin-dashboard.js` (deberán ajustarse a los nuevos endpoints/contratos y vistas de autenticación).

### 1.5 Brechas y puntos de decisión identificados (sin suposiciones)
1. **Nomenclatura:** El código actual está en inglés; la refactorización unificará clases de dominio, atributos, métodos y variables en español, manteniendo convenciones técnicas de Spring Boot (`controller`, `service`, `repository`, `entity`, `configuration`, `dto`, `security`).
2. **Autenticación y roles:** En `Avance03_HP.docx` y el código actual existen 2 roles (`Usuario/Cliente` y `Admin`), pero no hay login ni registro implementado. Se debe confirmar si el cliente podrá reservar como invitado o si requerirá autenticación obligatoria, y cómo se asignará el rol `ADMIN` vs `CLIENTE` en Supabase Auth.
3. **Conectividad IPv4/IPv6 y `service_role`:** Confirmar si se usará Session Pooler IPv4 y contar con `SUPABASE_SERVICE_ROLE_KEY` en `.env` para el seed administrativo de usuarios en Supabase Auth.

---

## 2. Arquitectura Propuesta

### 2.1 Estructura de paquetes (Spring Boot + nomenclatura en español)
```text
com.perfectbeautystudio
├── PerfectBeautyApplication.java
├── configuration/              (Configuración de seguridad, datasource, CORS/beans)
├── security/                   (Integración con Supabase Auth, filtro/sesión, manejo de roles)
├── controller/                 (Controladores MVC Thymeleaf y API REST)
├── dto/                        (Objetos de transferencia de datos de entrada/salida)
├── entity/                     (Entidades JPA mapeadas a tablas PostgreSQL)
├── repository/                 (Interfaces JpaRepository)
└── service/                    (Lógica de negocio, disponibilidad, autenticación y seed)
```

### 2.2 Herramienta de migraciones SQL: Flyway
- **Justificación:** Flyway es el estándar nativo soportado por Spring Boot (`spring-boot-starter` + `flyway-core` + `flyway-database-postgresql`), ejecuta migraciones SQL puras y versionadas (`V1__...sql`, `V2__...sql`) de forma determinista al arrancar la aplicación, mantiene la tabla de historial `flyway_schema_history` y evita cambios manuales fuera de control de versiones.

### 2.3 Integración de Supabase Auth con Spring Boot y Thymeleaf
- La autenticación se delega a **Supabase Auth** (`/auth/v1/token`, `/auth/v1/signup`, `/auth/v1/logout`, `/auth/v1/user`).
- El backend Spring Boot actúa como BFF/orquestador para las vistas Thymeleaf:
  - Recibe credenciales desde formularios Thymeleaf (`/iniciar-sesion`, `/registro`).
  - Valida contra Supabase Auth usando la clave pública/anon desde `.env` (nunca expuesta en el código fuente).
  - Almacena el estado de sesión y rol en sesión HTTP de servidor (`HttpSession` / `SecurityContext` con cookie `HttpOnly`), sin exponer `service_role` ni tokens sensibles en el navegador.
  - Los usuarios de prueba se crean mediante la API administrativa de Supabase (`/auth/v1/admin/users`) usando `SUPABASE_SERVICE_ROLE_KEY` desde `.env`, nunca insertando directamente en `auth.users`.

---

## 3. Plan de Trabajo por Fases

### Fase 0: Confirmación de requerimientos, conectividad y credenciales
- **Objetivo:** Resolver los puntos de decisión abiertos y asegurar conectividad estable a PostgreSQL y Supabase Auth antes de escribir código.
- **Actividades:**
  - Confirmar con el usuario: flujo de acceso del rol Cliente (obligatorio vs. opcional), flujo del rol Admin, y uso de Session Pooler IPv4.
  - Completar `.env` con `SUPABASE_PUBLISHABLE_KEY` / `SUPABASE_ANON_KEY` y `SUPABASE_SERVICE_ROLE_KEY` (provista por el usuario).
  - Crear archivo `.env.example` actualizado y archivo local de credenciales de prueba excluido de Git.
- **Archivos o componentes involucrados:** `.env`, `.env.example`, `.gitignore`.
- **Resultado esperado:** Variables de entorno completas y conectividad verificada hacia PostgreSQL y Supabase Auth.
- **Criterios de validación:** Prueba de conexión JDBC/PostgreSQL exitosa y respuesta válida de la API de Supabase.

---

### Fase 1: Configuración base de Spring Boot, PostgreSQL y Flyway
- **Objetivo:** Preparar la base del proyecto Spring Boot con soporte JPA, PostgreSQL, Flyway y carga de variables `.env`.
- **Actividades:**
  - Actualizar `pom.xml` con `spring-boot-starter-data-jpa`, `postgresql`, `flyway-core`, `flyway-database-postgresql` y `spring-boot-starter-security`.
  - Configurar `application.properties` para importar `.env`, conectar el datasource y habilitar Flyway (`baseline-on-migrate` según corresponda).
  - Crear la estructura de paquetes base (`configuration`, `security`, `controller`, `dto`, `entity`, `repository`, `service`).
- **Archivos o componentes involucrados:** `pom.xml`, `src/main/resources/application.properties`, estructura de paquetes Java.
- **Resultado esperado:** Proyecto compilando con las nuevas dependencias y conectado a Supabase PostgreSQL con Flyway inicializado.
- **Criterios de validación:** `mvn clean compile` exitoso y ejecución de la aplicación sin errores de conexión ni de Flyway.

---

### Fase 2: Módulo de Autenticación y Autorización con Supabase Auth (Primer módulo funcional)
- **Objetivo:** Implementar el inicio de sesión, cierre de sesión, registro (si aplica según Fase 0), manejo de roles (`ADMIN` y `CLIENTE`) y protección de rutas/vistas usando Supabase Auth.
- **Actividades:**
  - Implementar cliente/servicio de autenticación en `service/` que consuma Supabase Auth REST API.
  - Configurar `Spring Security` en `configuration/` para proteger `/admin/**` (solo `ADMIN`) y rutas privadas correspondientes, configurando login/logout y manejo de errores de autenticación.
  - Implementar controlador `AutenticacionController` y vistas Thymeleaf (`/iniciar-sesion`, `/registro` si aplica) manteniendo la estética del Design System.
  - Vincular el `auth_user_id` (UUID de Supabase Auth) con la tabla de perfiles de la aplicación (`perfiles` o `usuarios` según migración de Fase 3).
- **Archivos o componentes involucrados:** `configuration/ConfiguracionSeguridad.java`, `security/*`, `service/AutenticacionServicio.java`, `controller/AutenticacionController.java`, `dto/*`, vistas Thymeleaf de autenticación.
- **Resultado esperado:** Inicio y cierre de sesión funcionales contra Supabase Auth, sesiones seguras en servidor y control de acceso por rol en rutas web y API.
- **Criterios de validación:** Un usuario `CLIENTE` no puede acceder a `/admin`; un usuario `ADMIN` accede correctamente; credenciales inválidas muestran error controlado sin exponer detalles internos.

---

### Fase 3: Diseño de Migraciones SQL y Seed de Usuarios de Prueba
- **Objetivo:** Definir de forma versionada el esquema relacional en PostgreSQL mediante Flyway y crear el mecanismo idempotente de seed de usuarios de prueba con Supabase Auth.
- **Actividades:**
  - Diseñar y crear las migraciones SQL secuenciales en `src/main/resources/db/migration/`:
    - `V1__crear_tabla_perfiles.sql` (vinculada a usuarios de Supabase Auth, rol y datos básicos).
    - `V2__crear_tabla_servicios.sql` (categoría, nombre, descripción, duración, precio, imagen, activo, destacado).
    - `V3__crear_tablas_citas.sql` (citas y tabla intermedia `cita_servicios` con claves primarias, foráneas, restricciones `CHECK`/`UNIQUE` e índices en fecha/estado/código).
  - Implementar mecanismo de seed idempotente para usuarios de prueba (`ADMIN` y `CLIENTE`) mediante la API administrativa de Supabase Auth (`service_role`), evitando duplicados en ejecuciones repetidas.
  - Documentar las credenciales de prueba en un archivo local excluido de Git.
- **Archivos o componentes involucrados:** `src/main/resources/db/migration/V1__*.sql`, `V2__*.sql`, `V3__*.sql`, `configuration/InicializadorDatos.java` (o servicio de seed), `.gitignore`, archivo local de credenciales de prueba.
- **Resultado esperado:** Tablas creadas por Flyway en Supabase `public`, relaciones e índices aplicados, y usuarios de prueba disponibles para login.
- **Criterios de validación:** Inspección de tablas en Supabase (`list_tables`) coincidente con las migraciones; re-ejecución de la app sin duplicar usuarios ni fallar migraciones.

---

### Fase 4: Refactorización del Módulo de Catálogo de Servicios
- **Objetivo:** Migrar la gestión del catálogo de servicios a entidades JPA en español conectadas a PostgreSQL.
- **Actividades:**
  - Crear entidad `Servicio`, enum `CategoriaServicio` y `ServicioRepositorio` (`JpaRepository`).
  - Crear `ServicioCatalogoServicio` con lógica de listado, filtrado por categoría, destacados, creación y activación/desactivación (`toggle`).
  - Migrar la carga inicial de los 12 servicios reales del salón de forma idempotente (vía migración SQL o seed verificado).
- **Archivos o componentes involucrados:** `entity/Servicio.java`, `entity/CategoriaServicio.java`, `repository/ServicioRepositorio.java`, `service/ServicioCatalogoServicio.java`.
- **Resultado esperado:** Catálogo persistido en PostgreSQL y consultable desde backend y API.
- **Criterios de validación:** `GET /api/servicios` y la página principal muestran los 12 servicios desde Supabase; el admin puede crear y activar/desactivar servicios persistiendo tras reiniciar.

---

### Fase 5: Refactorización del Módulo de Disponibilidad y Citas
- **Objetivo:** Migrar la lógica de horarios, validaciones de negocio y gestión de citas a PostgreSQL con JPA y transacciones seguras.
- **Actividades:**
  - Crear entidad `Cita`, enum `EstadoCita` y `CitaRepositorio` (`JpaRepository`).
  - Refactorizar `DisponibilidadServicio` y `CitaServicio` con nombres en español, manejo transaccional (`@Transactional`), cálculo de precios/duración en servidor y prevención de cruces de horarios.
  - Implementar endpoints REST en español/compatibles para disponibilidad, creación de citas, cambio de estado, reprogramación, eliminación, estadísticas y directorio de clientes.
- **Archivos o componentes involucrados:** `entity/Cita.java`, `entity/EstadoCita.java`, `repository/CitaRepositorio.java`, `service/DisponibilidadServicio.java`, `service/CitaServicio.java`, `dto/*`, `controller/CitaApiControlador.java`.
- **Resultado esperado:** Reservas, validaciones de cruce, reprogramaciones y estadísticas persistidas en Supabase PostgreSQL.
- **Criterios de validación:** Creación de cita devuelve `201 Created` con código único; intento de doble reserva en mismo horario devuelve `409 Conflict`; datos persisten en Supabase.

---

### Fase 6: Integración con Vistas Thymeleaf y Frontend
- **Objetivo:** Conectar las plantillas Thymeleaf (`index.html`, `admin.html`, vistas de login/registro) y archivos JS con el backend refactorizado y autenticado.
- **Actividades:**
  - Refactorizar `InicioControlador` y `AdminControlador` para trabajar con las entidades/DTOs en español y la sesión autenticada.
  - Actualizar fragmentos Thymeleaf (navbar con estado de sesión, botón de acceso/cierre de sesión, panel admin protegido).
  - Actualizar `booking-system.js` y `admin-dashboard.js` para consumir los endpoints protegidos y manejar respuestas `401`/`403` adecuadamente.
  - Eliminar las clases antiguas en inglés únicamente cuando sus reemplazos en español estén verificados.
- **Archivos o componentes involucrados:** `controller/*`, `templates/**`, `static/js/*.js`.
- **Resultado esperado:** Flujo completo de Cliente y Admin funcionando de extremo a extremo desde el navegador.
- **Criterios de validación:** Navegación completa en `/` y `/admin` sin errores 404/500 en consola ni en servidor.

---

### Fase 7: Pruebas, Validaciones y Verificación Final
- **Objetivo:** Verificar compilación, integridad de base de datos, seguridad, validaciones de negocio y documentación final.
- **Actividades:**
  - Ejecutar `mvn clean test` y pruebas de arranque completo contra Supabase.
  - Validar flujos de ambos roles (`ADMIN` y `CLIENTE`): login, logout, denegación de acceso no autorizado, reserva de cita, bloqueo de horario ocupado, cambio de estado, reprogramación y gestión de servicios.
  - Verificar que ninguna clave privada o contraseña quede en el código fuente o en Git (`git status`, `.gitignore`).
  - Actualizar `PLAN_REFACTORIZACION.md` marcando cada fase verificada.
- **Archivos o componentes involucrados:** Todo el proyecto, `PLAN_REFACTORIZACION.md`.
- **Resultado esperado:** Sistema refactorizado estable, seguro, compilando y operando íntegramente sobre Supabase.
- **Criterios de validación:** Todos los flujos probados y verificados sin errores, migraciones limpias y repositorio listo.
