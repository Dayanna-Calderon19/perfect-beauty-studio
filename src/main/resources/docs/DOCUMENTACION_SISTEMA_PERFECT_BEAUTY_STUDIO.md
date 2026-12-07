# Documentación Técnica y Funcional — Perfect Beauty Studio Perú S.A.C.

> **Versión:** 2.0 (Producción — Spring Boot + Supabase PostgreSQL + Supabase Auth + Flyway + Render)  
> **URL Pública:** https://perfect-beauty-studio.onrender.com/  
> **Repositorio:** https://github.com/Dayanna-Calderon19/perfect-beauty-studio  
> **Curso:** Herramientas de Prototipado — Ingeniería de Sistemas e Informática (2026)

---

## 1. Descripción General del Proyecto

### 1.1 Contexto de la Empresa
- **Razón Social:** Perfect Beauty Studio Perú S.A.C.
- **RUC:** `20615815692` (Estado: *ACTIVO* / Condición: *HABIDO*)
- **Domicilio Fiscal:** Av. Luis Gonzales Nro. 106, Cercado de Chiclayo, Lambayeque, Perú.
- **Actividad Económica Principal:** `9602` – Peluquería y otros tratamientos de belleza.

### 1.2 Problemática Identificada
Antes de la implementación del sistema, la gestión de citas dependía exclusivamente de mensajes manuales en **WhatsApp, Facebook e Instagram**, lo que ocasionaba:
1. Pérdida o demora en la atención de solicitudes al mezclarse con conversaciones personales.
2. Ausencia de un registro centralizado, generando **cruces de horarios y duplicidad de reservas**.
3. Sobrecarga operativa del personal administrativo respondiendo manualmente disponibilidad de turnos.
4. Inexistencia de un historial digital sincronizado de clientes, servicios y notificaciones.

### 1.3 Propósito y Alcance del Sistema
Implementar un **sistema web responsivo de gestión de citas, reservas y administración** que centralice el catálogo de servicios, muestre disponibilidad de horarios en tiempo real (en ventana máxima de 1 mes), notifique de forma bidireccional a clientas y administradora, y ofrezca un panel de gestión completo desplegado en la nube.

### 1.4 Stack Tecnológico y Arquitectura
- **Backend:** Java 21 + Spring Boot `3.3.4` (`spring-boot-starter-web`, `spring-boot-starter-thymeleaf`, `spring-boot-starter-validation`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security`).
- **Base de datos y Migraciones:** PostgreSQL 17 en **Supabase** + **Flyway** (`V1` a `V6` en `src/main/resources/db/migration`).
- **Autenticación y Almacenamiento:** **Supabase Auth** (`SupabaseAuthCliente`) + **Supabase Storage** (`SupabaseStorageServicio`) + sesión HTTP de servidor (`HttpSession` / `SecurityContext`).
- **Frontend:** HTML5 + Thymeleaf bajo arquitectura **Atomic Design** (`design-tokens.css`, `animations.css`, `atomic-atoms.css`, `atomic-molecules.css`, `atomic-organisms.css`, `fragments/atoms/`, `fragments/organisms/`), con JavaScript modular (`cliente-modales.js`, `notificaciones.js`).
- **Despliegue:** Render (`https://perfect-beauty-studio.onrender.com/`) con despliegue continuo desde `main`.

---

## 2. Arquitectura del Código (`com.perfectbeautystudio`)

- **`configuration/`**: `ConfiguracionSeguridad.java`, `PropiedadesSupabase.java`, `SemillaUsuariosPrueba.java`
- **`security/`**: `UsuarioAutenticado.java`
- **`controller/`**:
  - `InicioControlador.java` (`/`)
  - `AutenticacionControlador.java` (`/iniciar-sesion`, `/registro`, `/cerrar-sesion`)
  - `PerfilControlador.java` (`/reservar`, `/mis-citas`, `/mi-perfil`, `/mi-perfil/contrasena`, `/mis-citas/{id}/cancelar`)
  - `AdminControlador.java` (`/admin`)
  - `CitaApiControlador.java` (`/api/citas/**`, `/api/disponibilidad/**`, `/api/servicios/**`, `/api/clientes/**`, `/api/bloqueos/**`, `/api/reportes/**`, `/api/stats`, `/api/perfil/**`)
  - `NotificacionApiControlador.java` (`/api/notificaciones/**`)
  - `ConfiguracionGlobalVista.java`
- **`entity/`**: `Perfil`, `RolUsuario` (`CLIENTE`, `ADMIN`), `Servicio`, `CategoriaServicio`, `HorarioServicio`, `Cita`, `EstadoCita` (`PENDIENTE`, `CONFIRMADA`, `REPROGRAMADA`, `CANCELADA`, `COMPLETADA`), `BloqueoAgenda`, `Notificacion`.
- **`repository/`**: `PerfilRepositorio`, `ServicioRepositorio`, `HorarioServicioRepositorio`, `CitaRepositorio`, `BloqueoAgendaRepositorio`, `NotificacionRepositorio`.
- **`service/`**: `AutenticacionServicio`, `CitaServicio`, `DisponibilidadServicio`, `NotificacionServicio`, `PerfilServicio`, `ServicioCatalogoServicio`, `SupabaseAuthCliente`, `SupabaseStorageServicio`.
- **`dto/`**: `InicioSesionDto`, `RegistroUsuarioDto`, `SolicitudCitaDto`, `ActualizacionEstadoDto`, `EstadisticasPanelDto`.

### Migraciones Flyway (`src/main/resources/db/migration`)
1. `V1__crear_tabla_perfiles.sql`: Tabla de perfiles vinculados a `auth_user_id` de Supabase Auth y rol.
2. `V2__crear_tabla_servicios.sql`: Catálogo de servicios con categoría, precio, duración, imagen y estado activo.
3. `V3__crear_tablas_citas.sql`: Tabla de citas (`codigo`, `estado`, duración, total) y tabla puente `cita_servicios`.
4. `V4__insertar_servicios_iniciales.sql`: Carga inicial de los 12 servicios del estudio.
5. `V5__crear_horarios_servicio_y_bloqueos.sql`: Franjas horarias por servicio y bloqueos de fechas/horarios.
6. `V6__crear_tabla_notificaciones.sql`: Notificaciones persistentes para clientas y administradora.

---

## 3. Roles y Seguridad (`ConfiguracionSeguridad`)

| Rol / Acceso | Permisos | Vistas Principales |
| :--- | :--- | :--- |
| **Visitante (Público)** | Sin login: navega la landing, catálogo por categorías, nosotros, contacto y consulta disponibilidad pública (`/api/servicios`, `/api/disponibilidad/**`). | `/` , `/iniciar-sesion`, `/registro` |
| **Cliente (`CLIENTE`)** | Reserva citas paso a paso (máximo 1 mes), consulta sus citas y detalles, cancela citas activas, edita su perfil/contraseña y recibe notificaciones en tiempo real. | `/reservar`, `/mis-citas`, `/mi-perfil` |
| **Administradora (`ADMIN`)** | Gestión integral: Dashboard KPI, Nueva Reserva manual, Citas (confirmar, completar, reprogramar, cancelar, eliminar), Directorio de Clientes (ver ficha y editar datos), Catálogo de Servicios (imagen en Storage o URL/ruta local), Agenda y Bloqueos, Reportes Excel y Perfil. | `/admin` y `/api/**` administrativos |

---

## 4. Reglas de Negocio y Validaciones Unificadas

1. **Ventana máxima de reserva (1 mes):** Tanto en cliente (`/reservar`) como en panel administrativo (`/admin`) y backend (`CitaServicio.validarVentanaUnMes`), solo se admiten fechas desde hoy (`America/Lima`) hasta 1 mes adelante (`hoy.plusMonths(1)`).
2. **Validación estricta de teléfono celular peruano:** Todos los formularios de registro, reserva, perfil y edición de clientes (frontend y backend: `RegistroUsuarioDto`, `SolicitudCitaDto`, `AutenticacionServicio`, `CitaServicio`, `PerfilServicio`, `CitaApiControlador`) admiten exactamente **9 dígitos numéricos iniciando en 9** (`^9\d{8}$`).
3. **Sincronización de perfil y directorio de clientes:** Cuando una clienta actualiza su nombre o teléfono desde `/mi-perfil` o el modal de perfil, `PerfilServicio` actualiza automáticamente sus citas asociadas y `CitaApiControlador.listarClientes()` prioriza los datos vigentes del `Perfil` vinculado. Adicionalmente, la administradora puede editar datos desde la columna **Acciones** del Directorio de Clientes (`PUT /api/clientes/actualizar`).
4. **Concurrencia e integridad de horarios:** `CitaServicio.crearCita(...)` está sincronizado (`synchronized`) y valida contra `DisponibilidadServicio` (considerando duración total acumulada y bloqueos de agenda) devolviendo `409 Conflict` si el bloque fue ocupado.
5. **Notificaciones bidireccionales:**
   - Al crearse una reserva de cliente, la administradora recibe notificación inmediata (`NotificacionServicio`).
   - Al confirmarse, reprogramarse o cancelarse una cita desde `/admin`, la clienta recibe notificación en su panel lateral (`notificaciones :: panel`) con modal de detalle estructurado y botón de navegación directa.

---

## 5. Endpoints Principales

### 5.1 Vistas MVC
- `GET /`: Landing pública con Hero, Servicios por categoría, Nosotros, Testimonios y Contacto.
- `GET /iniciar-sesion`, `GET /registro`, `POST /cerrar-sesion`: Autenticación con Supabase Auth.
- `GET /reservar`: Flujo guiado en 4 pasos (Servicios → Fecha y Horario → Tus Datos → Confirmación).
- `GET /mis-citas`: Historial y detalle de citas de la clienta autenticada.
- `GET /mi-perfil`: Gestión de datos personales (`POST /mi-perfil`) y cambio de contraseña (`POST /mi-perfil/contrasena`).
- `GET /admin`: Panel administrativo integral.

### 5.2 API REST (`/api`)
- `GET /api/servicios`, `POST /api/servicios`, `PUT /api/servicios/{id}`, `PATCH /api/servicios/{id}/toggle`
- `GET /api/disponibilidad`, `GET /api/disponibilidad/dias`
- `POST /api/citas`, `GET /api/citas`, `PATCH /api/citas/{id}/status`, `PUT /api/citas/{id}/reschedule`, `DELETE /api/citas/{id}`
- `GET /api/mis-citas`, `POST /api/mis-citas/{id}/cancelar`
- `GET /api/clientes`, `GET /api/clientes/{telefono}/citas`, `PUT /api/clientes/actualizar`
- `GET /api/bloqueos`, `POST /api/bloqueos`, `DELETE /api/bloqueos/{id}`
- `GET /api/notificaciones`, `POST /api/notificaciones/{id}/leer`, `POST /api/notificaciones/leer-todas`
- `PUT /api/perfil`, `PUT /api/perfil/contrasena`
- `GET /api/stats`, `GET /api/reportes/citas`, `GET /api/reportes/clientes`, `GET /api/reportes/servicios`, `GET /api/reportes/ingresos`

---

## 6. Ejecución y Pruebas
- **Ejecutar pruebas unitarias:** `mvn test` (`DisponibilidadServicioTest` — 6 pruebas pasando sin errores).
- **Ejecutar localmente:** `mvn spring-boot:run` (requiere variables de entorno de Supabase en `.env`).
- **Entorno público en producción:** https://perfect-beauty-studio.onrender.com/
