# Documentación Técnica y Funcional — Perfect Beauty Studio Perú S.A.C.

> **Fuente base:** Análisis de `Avance03_HP.docx` (Curso: Herramientas de Prototipado — Ingeniería de Sistemas e Informática, 2026) contrastado con la implementación actual del prototipo web v2.0 en Spring Boot.

---

## 1. Descripción General del Proyecto

### 1.1 Contexto de la Empresa
- **Razón Social:** Perfect Beauty Studio Perú S.A.C.
- **RUC:** `20615815692` (Estado: *ACTIVO* / Condición: *HABIDO*)
- **Domicilio Fiscal:** Av. Luis Gonzales Nro. 106, Cercado de Chiclayo, Lambayeque, Perú.
- **Actividad Económica Principal:** `9602` – Peluquería y otros tratamientos de belleza.

### 1.2 Problemática Identificada
Antes de la implementación del sistema, la gestión de citas dependía exclusivamente de mensajes manuales en **WhatsApp, Facebook e Instagram**, lo que ocasionaba:
1. Pérdida o demora en la atención de solicitudes de citas al mezclarse con otros chats.
2. Ausencia de un registro centralizado, generando **cruces de horarios y duplicidad de reservas**.
3. Sobrecarga operativa del personal administrativo respondiendo manualmente disponibilidad de horarios.
4. Inexistencia de un historial digital de clientes y servicios solicitados.

### 1.3 Propósito y Alcance del Sistema
Implementar un **sistema web responsivo de gestión de citas y reservas** que centralice el catálogo de servicios, muestre disponibilidad de horarios en tiempo real para los clientes y brinde a la administradora un panel de control para confirmar, reprogramar, completar o cancelar citas.

### 1.4 Stack Tecnológico y Arquitectura
- **Backend:** Java 21 + Spring Boot `3.3.4` (`spring-boot-starter-web`, `spring-boot-starter-thymeleaf`, `spring-boot-starter-validation`).
- **Frontend:** HTML5 + Thymeleaf bajo arquitectura **Atomic Design** (`atoms`, `molecules`, `organisms`, `layouts`, `pages`), CSS modular con tokens semánticos (`design-tokens.css`, `animations.css`) y JavaScript vanilla (`main.js`, `booking-system.js`, `admin-dashboard.js`).
- **Persistencia:** Repositorios en memoria (`ConcurrentHashMap` en `AppointmentRepository` y `ServiceItemRepository`) con precarga inicial (`DataInitializer`) y preparación de entorno (`.env`) para conexión a **PostgreSQL en Supabase**.

---

## 2. Tipos de Usuarios (Roles del Sistema)

El sistema contempla **2 perfiles de usuario** claramente diferenciados:

| Perfil | Descripción | Acceso Principal |
| :--- | :--- | :--- |
| **Usuario (Cliente Final)** | Persona (principalmente entre 18 y 45 años) que navega desde móvil, tablet o PC para explorar servicios, verificar horarios disponibles y reservar una cita sin esperar respuesta por chat. | Página pública (`/`) y catálogo (`/design-system` como referencia UI). |
| **Administrador (Admin del Salón)** | Administradora o encargada del salón responsable de revisar la agenda diaria, confirmar o cancelar reservas, reprogramar turnos, administrar el catálogo de servicios y consultar el directorio de clientes. | Panel administrativo (`/admin`) y endpoints de gestión en `/api/**`. |

---

## 3. Requisitos del Sistema

### 3.1 Requisitos Funcionales — Usuario (Cliente)

| Código | Requisito Funcional |
| :--- | :--- |
| **RF-U01** | **Visualización del catálogo por categorías:** El usuario puede explorar los servicios organizados en 4 categorías (`Corte & Peinado`, `Maquillaje`, `Coloración`, `Spa & tratamientos`), visualizando imagen, nombre, descripción, duración estimada y precio en soles (`S/`). |
| **RF-U02** | **Selección múltiple de servicios:** El usuario puede agregar o quitar uno o más servicios a su reserva mediante botones reactivos (`+ Agregar` → `✓ Agregado`). |
| **RF-U03** | **Resumen flotante de reserva:** Al seleccionar al menos un servicio, el sistema muestra una barra/resumen flotante con la cantidad de servicios seleccionados, el monto total acumulado y el acceso directo al modal de reserva. |
| **RF-U04** | **Consulta de disponibilidad en vivo:** Al elegir una fecha, el usuario visualiza los horarios disponibles y los horarios ocupados/pasados deshabilitados en tiempo real, considerando la duración total de los servicios elegidos. |
| **RF-U05** | **Registro de cita en línea:** El usuario completa sus datos personales (nombre completo, teléfono celular, correo opcional, fecha, horario y notas opcionales) y registra su cita. |
| **RF-U06** | **Comprobante digital y enlace a WhatsApp:** Tras confirmar la reserva, el sistema muestra un comprobante con código único (`PBS-XXXX`), resumen de servicios, fecha/hora y un botón directo para enviar el detalle por WhatsApp al salón. |

### 3.2 Requisitos Funcionales — Administrador (Admin)

| Código | Requisito Funcional |
| :--- | :--- |
| **RF-A01** | **Dashboard con métricas clave:** El administrador visualiza estadísticas en tiempo real (`DashboardStatsDto`): total de citas, citas pendientes, confirmadas, completadas, ingresos estimados, etc. |
| **RF-A02** | **Listado y filtrado de citas:** El administrador puede consultar todas las citas registradas con su código, cliente, servicios, fecha, hora, duración, monto y estado actual. |
| **RF-A03** | **Gestión de estados de cita:** El administrador puede cambiar el estado de cualquier cita entre: `PENDIENTE`, `CONFIRMADA`, `REPROGRAMADA`, `CANCELADA` y `COMPLETADA`. |
| **RF-A04** | **Reprogramación de citas:** El administrador puede cambiar la fecha y hora de una cita existente validando nuevamente la disponibilidad del nuevo horario. |
| **RF-A05** | **Eliminación de citas:** El administrador puede eliminar registros de citas cuando corresponda. |
| **RF-A06** | **Gestión del catálogo de servicios:** El administrador puede crear nuevos servicios y activar o desactivar (`toggle`) servicios existentes sin eliminarlos. |
| **RF-A07** | **Directorio de clientes:** El administrador puede consultar la lista consolidada de clientes (agrupados por teléfono), su historial de visitas, último servicio y última fecha de atención. |

### 3.3 Requisitos No Funcionales

| Código | Categoría | Requisito |
| :--- | :--- | :--- |
| **RNF-01** | **Usabilidad y Diseño** | Interfaz coherente con la identidad visual de lujo cálido (paleta crema/beige, dorado/ocre y marrón oscuro; tipografías `Playfair Display` y `Montserrat`) y principios de **Leyes de Gestalt** y **Atomic Design**. |
| **RNF-02** | **Responsividad** | Adaptabilidad completa a dispositivos móviles, tablets y escritorio, con menú hamburguesa fluido en móvil. |
| **RNF-03** | **Microinteracciones y Feedback** | Respuestas visuales inmediatas (200ms–300ms con curvas `cubic-bezier`): cambio de estado en botones, toast notifications, spinner de carga en envío y modal de confirmación animado. |
| **RNF-04** | **Concurrencia e Integridad** | El registro de citas (`AppointmentService.createAppointment`) está sincronizado (`synchronized`) para evitar que dos clientes reserven simultáneamente el mismo horario. |
| **RNF-05** | **Zona Horaria Local** | Los cálculos de fechas y horarios pasados operan estrictamente en la zona horaria `America/Lima`. |
| **RNF-06** | **Seguridad de Credenciales** | Las credenciales de base de datos (Supabase PostgreSQL) se gestionan mediante `.env` excluido del control de versiones en `.gitignore`. |

---

## 4. Funcionalidades y Endpoints del Sistema

### 4.1 Vistas Web (Controladores MVC)
- `GET /` (`HomeController`): Página principal con secciones Hero, Servicios por categoría, Nosotros, Testimonios/Contacto, Resumen flotante y Modal de reserva.
- `GET /admin` (`AdminController`): Panel administrativo con KPIs, tabla de citas, gestión de servicios y clientes.
- `GET /design-system`: Catálogo visual de componentes Atomic Design y tokens del sistema.

### 4.2 API REST (`AppointmentApiController` — Prefijo `/api`)

| Método | Ruta | Rol Principal | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/servicios` | Usuario / Admin | Lista todos los servicios del catálogo. |
| `POST` | `/api/servicios` | Admin | Crea un nuevo servicio en el catálogo. |
| `PATCH` | `/api/servicios/{id}/toggle` | Admin | Activa o desactiva un servicio existente. |
| `GET` | `/api/disponibilidad?date=YYYY-MM-DD&duration=60` | Usuario / Admin | Devuelve los bloques horarios del día indicando si están libres u ocupados. |
| `GET` | `/api/disponibilidad/dias?from=YYYY-MM-DD&days=30&duration=60` | Usuario / Admin | Devuelve disponibilidad agregada por día (hasta un máximo de 90 días). |
| `POST` | `/api/citas` | Usuario | Registra una nueva cita en estado `PENDIENTE` y genera código `PBS-XXXX`. |
| `GET` | `/api/citas` | Admin | Lista todas las citas registradas ordenadas de más reciente a más antigua. |
| `PATCH` | `/api/citas/{id}/status` | Admin | Actualiza el estado de la cita (`PENDIENTE`, `CONFIRMADA`, `REPROGRAMADA`, `CANCELADA`, `COMPLETADA`). |
| `PUT` | `/api/citas/{id}/reschedule` | Admin | Reprograma fecha (`newDate`) y hora (`newTime`) de la cita. |
| `DELETE` | `/api/citas/{id}` | Admin | Elimina una cita por ID. |
| `GET` | `/api/stats` | Admin | Obtiene estadísticas generales para el dashboard. |
| `GET` | `/api/clientes` | Admin | Lista clientes agrupados por teléfono con conteo de visitas. |

---

## 5. Validaciones y Reglas de Negocio

### 5.1 Validaciones de Reserva de Cita (`POST /api/citas`)
1. **Campos obligatorios del cliente:**
   - `clientName` no puede ser nulo ni vacío (`400 Bad Request`: *"El nombre es obligatorio."*).
   - `clientPhone` no puede ser nulo ni vacío (`400 Bad Request`: *"El teléfono celular es obligatorio."*).
   - `serviceIds` debe contener al menos 1 servicio (`400 Bad Request`: *"Debe seleccionar al menos un servicio."*).
   - `clientEmail` y `notes` son opcionales.
2. **Cálculo automático en servidor:**
   - El servidor recalcula el precio total (`totalPrice`) y la duración total (`totalDurationMinutes`) a partir de los IDs de servicios reales en catálogo (no confía en montos enviados por el cliente).
3. **Prevención de doble reserva y cruces de horario:**
   - Antes de guardar, `AvailabilityService.isAvailable(date, time, totalDuration, null)` verifica que el bloque horario completo no exceda la capacidad configurada (`booking.capacity=1`) ni choque con citas activas existentes.
   - Si el horario ya fue tomado, responde `409 Conflict` (*"Ese horario ya no está disponible. Por favor elige otro."*).
   - En frontend, los horarios no disponibles se muestran deshabilitados (`.time-chip.disabled`) para impedir su selección y el botón de envío se bloquea con spinner durante la petición para evitar doble clic.

### 5.2 Reglas de Horarios de Atención (`AvailabilityService`)
- **Lunes a Viernes:** `09:00` a `20:00`
- **Sábados:** `09:00` a `18:00`
- **Domingos:** `10:00` a `16:00`
- **Intervalo base (`booking.slot-minutes`):** `60` minutos.
- **Bloqueo de horas pasadas:** Si la fecha consultada corresponde al día actual (`LocalDate.now(America/Lima)`), los horarios anteriores o iguales a la hora actual se marcan como no disponibles.
- **Rango de consulta de días:** Limitado a un máximo de `90` días (`Math.min(days, 90)`).

### 5.3 Validaciones del Administrador
1. **Cambio de estado (`PATCH /api/citas/{id}/status`):**
   - Valida que el estado pertenezca al enum `AppointmentStatus`; de lo contrario retorna `400 Bad Request` (*"Estado no válido"*).
   - Si el `id` de la cita no existe, retorna `404 Not Found`.
2. **Reprogramación (`PUT /api/citas/{id}/reschedule`):**
   - Valida el formato de fecha `YYYY-MM-DD` (`LocalDate.parse`).
   - Verifica disponibilidad en el nuevo día y hora excluyendo la propia cita (`excludeId`). Si hay cruce, retorna `409 Conflict`.
3. **Creación de servicios (`POST /api/servicios`):**
   - Valida que `category` corresponda a un valor válido de `ServiceCategory` y que `durationMinutes` (entero) y `price` (`BigDecimal`) tengan formato numérico válido; ante error retorna `400 Bad Request`.

### 5.4 Seguridad y Autenticación (Estado Actual vs. Recomendación)
- **Estado actual (prototipo v2.0):** Las rutas `/admin` y `/api/**` son accesibles directamente para facilitar la demostración académica y pruebas de usabilidad.
- **Recomendación para producción:** Proteger `/admin` y las rutas administrativas de `/api/**` (`PATCH`, `PUT`, `DELETE`, `POST /api/servicios`, `GET /api/citas`, `GET /api/clientes`, `GET /api/stats`) mediante **Spring Security** o autenticación con **Supabase Auth (JWT)** restringida al rol `ADMIN`, manteniendo públicas únicamente las rutas de consulta de catálogo, disponibilidad y creación de cita del cliente.

---

## 6. Síntesis de Pruebas de Usabilidad (Avance 03)

En `Avance03_HP.docx` se evaluó el sistema mediante **5 métodos** (Test moderado, Test no moderado, Think Aloud, Click Tracking y Heatmaps observacionales) aplicados a ambos roles:
- **Hallazgos clave en Usuario (Cliente):**
  - El cambio de `+ Agregar` a `✓ Agregado` y el modal final de confirmación brindan alta seguridad al reservar.
  - Se detectó la necesidad de hacer aún más visible el resumen de servicios seleccionados y explicar visualmente por qué ciertos horarios aparecen deshabilitados.
- **Hallazgos clave en Administrador (Admin):**
  - Diferenciar claramente los estados de las citas mediante badges de color (`Pendiente`, `Confirmada`, `Reprogramada`, `Cancelada`, `Completada`) y dar mayor visibilidad/contraste a los botones de acción agiliza la gestión diaria.
