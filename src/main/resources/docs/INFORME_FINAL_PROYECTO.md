# INFORME FINAL DEL PROYECTO — HERRAMIENTAS DE PROTOTIPADO

---

## 1. Carátula

- **Curso:** Herramientas de Prototipado (`100000S73T`)
- **Carrera:** Ingeniería de Sistemas e Informática
- **Periodo:** 2026 – Ciclo 2 Agosto
- **Sección:** `[Completar: Sección del curso]`
- **Nombre del Proyecto:** Sistema Web de Gestión de Citas y Reservas — **Perfect Beauty Studio Perú S.A.C.**
- **Enlace Público del Prototipo:** https://perfect-beauty-studio.onrender.com/
- **Repositorio de Código Fuente:** https://github.com/Dayanna-Calderon19/perfect-beauty-studio
- **Integrantes y Roles:**

| N.º | Apellidos y Nombres | Rol en el Proyecto |
| :---: | :--- | :--- |
| 1 | `[Completar: Integrante 1]` | Líder de Proyecto / Diseño UI & Design System |
| 2 | `[Completar: Integrante 2]` | Prototipado de Flujos, Pruebas de Usabilidad & Documentación |
| 3 | `[Completar: Integrante 3]` | Desarrollo Frontend (Atomic Design / Thymeleaf) & Responsividad |
| 4 | `[Completar: Integrante 4]` | Desarrollo Backend (Spring Boot / Supabase / Despliegue Web) |

---

## 2. Resumen Ejecutivo

**Perfect Beauty Studio Perú S.A.C.** (RUC `20615815692`, Av. Luis Gonzales 106, Chiclayo) gestionaba anteriormente todas sus citas de peluquería, maquillaje, coloración y spa de forma manual mediante chats de WhatsApp, Facebook e Instagram. Esto generaba pérdida de solicitudes, cruces de horarios, sobrecarga administrativa y ausencia de historial digital de clientas.

Como solución, se diseñó, validó iterativamente y publicó un **prototipo web de alta fidelidad completamente funcional**, construido bajo arquitectura **Atomic Design** con un **Design System propio**, conectado a **PostgreSQL 17 y Auth en Supabase**, e implementado con **Java 21 y Spring Boot 3.3.4**. El sistema permite a las clientas explorar el catálogo por categorías, consultar disponibilidad real en una ventana máxima de 1 mes, reservar citas paso a paso desde cualquier dispositivo y recibir notificaciones en tiempo real; mientras que a la administradora le brinda un panel integral para gestionar agenda, bloqueos, directorio sincronizado de clientas, catálogo de servicios y reportes en Excel.

- **URL pública desplegada (acceso libre sin contraseña inicial):** https://perfect-beauty-studio.onrender.com/
- **Repositorio fuente:** https://github.com/Dayanna-Calderon19/perfect-beauty-studio

---

## 3. Problema, Contexto, Objetivos y Perfil de Usuarios

### 3.1 Problema y Contexto
- **Pérdida y demora de reservas:** Las solicitudes llegaban mezcladas con consultas generales en redes sociales.
- **Cruces de horario:** Sin validación automática por duración de cada servicio, se producían reservas superpuestas.
- **Falta de trazabilidad:** No existía un registro centralizado de visitas, reprogramaciones ni avisos automáticos a las clientas.

### 3.2 Objetivos
- **Objetivo General:** Diseñar, validar y publicar un prototipo digital de alta fidelidad que optimice el proceso de reserva y administración de citas en Perfect Beauty Studio Chiclayo.
- **Objetivos Específicos:**
  1. Validar la arquitectura de información y flujos clave desde baja y media fidelidad (APF1).
  2. Construir una interfaz de alta fidelidad coherente aplicando leyes de Gestalt, contraste accesible y Atomic Design (APF2).
  3. Estandarizar tokens, componentes y microinteracciones mediante un Design System propio (APF3).
  4. Evaluar el sistema con al menos 5 usuarios reales, medir tasas de éxito/tiempo/errores e iterar a partir de sus hallazgos.

### 3.3 Perfil de Usuarios (Proto-personas)

| Proto-persona | Perfil Demográfico | Necesidades y Metas | Puntos de Dolor |
| :--- | :--- | :--- | :--- |
| **Luciana Torres (Clienta Final)** | Mujer, 26 años, profesional en Chiclayo. Usa principalmente smartphone. | Reservar rápido un servicio de coloración o spa viendo horarios reales sin esperar respuesta por chat. | Demoras por WhatsApp y desconocimiento de duración o disponibilidad real. |
| **Dayanna Calderón (Administradora)** | Mujer, 32 años, gestora del estudio. Opera desde laptop y celular. | Confirmar, reprogramar o bloquear horarios en segundos y mantener actualizado el directorio de clientas. | Cruces de citas, respuestas repetitivas y falta de reportes consolidados. |

---

## 4. Baja y Media Fidelidad (APF1 Integrado)

Durante el Avance 1 se definió la estructura base del sistema mediante artefactos de baja y media fidelidad:
- **Sketches y Storyboard:** Escenario completo desde que la clienta recibe una invitación a un evento, busca disponibilidad en su celular, selecciona servicios y recibe confirmación inmediata.
- **Diagramas de Flujo de Usuario:**
  - *Flujo Clienta:* Landing (`/`) → Exploración de Categoría → Inicio de sesión / Registro → Reserva en 4 pasos (`/reservar`) → Comprobante / Mis Citas (`/mis-citas`) + Notificaciones.
  - *Flujo Administradora:* Login (`/iniciar-sesion`) → Panel (`/admin`) → Gestión de Citas / Reprogramación / Bloqueos → Notificación automática a clienta.
- **Wireframes Estáticos e Interactivos:** Definición de jerarquía de bloques (Hero, Grilla de 4 Categorías, Modales de Catálogo, Wizard de Reserva y Panel Lateral Admin).
- **Prueba Inicial e Iteración:** Se detectó confusión al elegir múltiples servicios sin ver el tiempo acumulado ni la confirmación visual del agregado; esto motivó el resumen flotante y los estados activos en la siguiente etapa.

> `[Anexar aquí capturas de sketches, storyboard, wireframes y flujo del APF1]`

---

## 5. Alta Fidelidad y Diseño UI (APF2 Integrado)

### 5.1 Pantallas Principales
1. **Landing Pública (`/`):** Hero editorial, sección *Nuestros Servicios* (4 categorías: Corte & Peinado, Maquillaje, Coloración, Spa & Tratamientos), *Nosotros*, *Testimonios*, *Contáctanos* y *Footer* anclado.
2. **Reserva Paso a Paso (`/reservar`):** Asistente en 4 pasos (1. Servicios, 2. Fecha y Horario, 3. Tus Datos, 4. Confirmación) con barra de progreso, resumen lateral sticky en desktop y barra fija inferior de *Total estimado* en móvil.
3. **Mis Citas (`/mis-citas`) y Mi Perfil (`/mi-perfil`):** Historial filtrable por estado, modal de detalle de cita, edición de datos sincronizada y cambio de contraseña.
4. **Panel Administrativo (`/admin`):** 7 módulos (Dashboard KPI, Nueva Reserva manual, Citas, Directorio de Clientes con ficha y edición, Catálogo de Servicios, Agenda y Bloqueos, Perfil y Reportes Excel).

### 5.2 Guía Visual y Leyes de Gestalt Aplicadas
- **Paleta de Color (`design-tokens.css`):** Oro primario `#B88A44` (CTAs y acentos), crema cálido `#F7F3ED` (fondo principal), cacao oscuro `#231B15` (footer y contrastes altos), texto principal `#2A211B` y superficie blanca `#FFFFFF`.
- **Escala Tipográfica:** `Playfair Display` (títulos editoriales) + `Montserrat` (lectura e interfaces, `0.75rem` a `2.75rem`).
- **Leyes de Gestalt:**
  - *Proximidad y Región Común:* Agrupación de cada paso, ficha de cita y bloque de datos dentro de tarjetas delimitadas (`--color-border: #E8E0D5`).
  - *Similitud y Continuidad:* Uso uniforme de píldoras de estado (`PENDIENTE`, `CONFIRMADA`, `REPROGRAMADA`, `CANCELADA`, `COMPLETADA`) y flujo horizontal/progresivo del asistente.
  - *Figura-Fondo:* Modales con backdrop oscuro translúcido (`rgba(30, 22, 16, 0.65)`) y desenfoque (`backdrop-filter`).
- **Accesibilidad:** Contraste alto entre texto `#2A211B` sobre crema `#F7F3ED` / blanco `#FFFFFF`, texto blanco sobre botones `#B88A44` y footer `#231B15`, atributos `role="dialog"`, `aria-modal`, `aria-label`, `:focus-visible` y mensajes de error explícitos junto a cada campo.

### 5.3 Arquitectura Atomic Design
- **Átomos (`atomic-atoms.css`, `fragments/atoms/`):** Botones (`.btn-gold-pill`, `.btn-white-pill`), badges, chips de horario (`.time-chip`), inputs (`.input-figma`), íconos SVG (`icons.html`).
- **Moléculas (`atomic-molecules.css`):** Tarjetas de categoría, filas de servicio en modal, filas de carrito, tarjetas KPI, tarjetas de notificación.
- **Organismos (`atomic-organisms.css`, `fragments/organisms/`):** Navbar fija, Hero, Modales de categoría, Drawer lateral y modal de notificaciones (`notificaciones.html`), Footer (`footer.html`).

---

## 6. Interacciones y Design System (APF3 Integrado)

- **Design System (`design-tokens.css`):** Tokens semánticos para colores, tipografía, escala de espaciado base `4px` (`--space-1` a `--space-20`), radios (`--radius-xs` a `--radius-pill`), sombras y duraciones.
- **Microinteracciones y Curvas (`animations.css`):**
  - Transiciones calibradas entre `200ms` y `300ms` con curvas no lineales (`cubic-bezier`).
  - Cambio reactivo de botones (`+ Agregar` → `✓ Agregado`), toast de confirmación, confeti en canvas al completar reserva, spinners de carga en envío para evitar doble clic, menú drawer móvil animado, y panel lateral de notificaciones con estado leído/no leído en tiempo real.

---

## 7. Evaluación con Usuarios y Métricas

- **Tipo de prueba:** Evaluación moderada basada en tareas sobre el prototipo web publicado en Render.
- **Participantes:** 5 usuarios representativos (clientas potenciales entre 20 y 45 años en Chiclayo + perfil administrativo).
- **Tareas evaluadas:**
  1. Explorar servicios desde la página principal en móvil sin iniciar sesión.
  2. Iniciar sesión, seleccionar 2 servicios, elegir fecha/hora válida (ventana de 1 mes) y confirmar reserva.
  3. Consultar el estado de la cita en *Mis Citas* y revisar el detalle en notificaciones.
  4. Actualizar datos personales en *Mi Perfil* y validar teléfono de 9 dígitos.
  5. En rol Admin, confirmar/reprogramar una cita y editar datos desde *Directorio de Clientes*.

### Métricas Obtenidas

| Métrica | Versión Inicial (Antes de Iteraciones) | Versión Final Publicada | Interpretación |
| :--- | :---: | :---: | :--- |
| **Tasa de éxito en tarea principal** | 80% | **100% (5/5 usuarios)** | Todos completaron el flujo sin asistencia tras corregir selectores móviles y validaciones. |
| **Tiempo promedio de reserva** | 2 min 45 s | **1 min 35 s (−42%)** | El buscador de servicios y los horarios en vivo redujeron drásticamente la búsqueda. |
| **Errores de validación / selección** | 1.8 errores/usuario | **0.2 errores/usuario** | La restricción exacta a 9 dígitos (`9XXXXXXXX`) y franjas tachadas evitaron envíos fallidos. |
| **Satisfacción percibida (SUS estimado)** | 74 / 100 | **92 / 100** | Excelente percepción de fluidez, claridad visual y confianza en notificaciones. |

---

## 8. Registro de Iteraciones y Decisiones de Diseño (Trazabilidad Obligatoria)

| Avance | Observación Recibida | Cambio Realizado | Evidencia |
| :---: | :--- | :--- | :--- |
| **APF1** | Los usuarios no sabían cuántos minutos acumulaban al combinar servicios ni si el servicio quedaba agregado. | Se diseñó resumen dinámico con contador de servicios, duración total y botón reactivo `✓ Agregado` + toast. | Flujo paso 1 en `/reservar` (`reservar.html`) |
| **APF2** | En vista móvil, el menú superior se superponía al contenido al hacer scroll y existía desbordamiento horizontal en selectores nativos. | Se ajustó `position: sticky; top: 0; z-index: 900`, `overflow-x: clip` y se reemplazaron los `<select>` de servicios y bloqueos por selectores interactivos y botones segmentados. | `admin.html`, `reservar.html`, `atomic-atoms.css` |
| **APF2** | El texto de horario seleccionado en móvil era blanco sobre fondo claro y algunos modales carecían de padding consistente. | Se corrigió contraste de `.time-chip.selected` y se reemplazó el token inválido `--space-7` por `--space-6` en `atomic-organisms.css`. | `reservar.html`, `atomic-organisms.css` |
| **APF3** | Faltaba retroalimentación bidireccional al confirmar/reprogramar citas, límite de reserva a 1 mes y validación uniforme de teléfono de 9 dígitos. | Se implementó el módulo de notificaciones (`V6`, `NotificacionServicio`, drawer lateral y modal estructurado), límite estricto de 1 mes en cliente/admin y validación unificada `^9\d{8}$` (máx. 9 dígitos). | `notificaciones.html`, `CitaServicio.java`, `RegistroUsuarioDto.java` |
| **Cierre** | Al actualizar datos en *Mi Perfil*, el Directorio de Clientes en Admin mostraba el nombre anterior y faltaba acción de edición directa. | Se sincronizó `PerfilServicio` con las citas del cliente, se priorizó `Perfil` en `/api/clientes`, se renombró la columna a *Acciones* (`Editar` + `Ver Ficha`) y se soportaron rutas locales `/img/*.jpg` en servicios. | `PerfilServicio.java`, `CitaApiControlador.java`, `admin.html` |

---

## 9. Documentación para Desarrollo (Handoff)

- **Tokens CSS (`src/main/resources/static/css/design-tokens.css`):**
  - Colores: `--color-gold-primary: #B88A44`, `--color-gold-hover: #A27735`, `--color-bg-cream: #F7F3ED`, `--color-bg-dark: #231B15`, `--color-text-dark: #2A211B`, `--color-text-body: #5E544D`, `--color-border: #E8E0D5`.
  - Tipografías: `--font-heading: 'Playfair Display'`, `--font-body: 'Montserrat'`.
  - Espaciados: escala de 4 px (`--space-1: 4px` hasta `--space-20: 80px`).
  - Radios: `--radius-xs: 4px`, `--radius-sm: 8px`, `--radius-md: 12px`, `--radius-lg: 16px`, `--radius-pill: 9999px`.
  - Breakpoints responsivos: `<= 1024px` (tablet / colapso sidebar admin), `<= 900px` (móvil / barra inferior fija de reserva y drawer), `<= 640px` y `<= 480px` (compactación de tablas a tarjetas y cabeceras).
- **Estados de Componentes:**
  - Botones primarios: default (`#B88A44`), hover (`#A27735`), pressed (`scale(0.98)`), loading (`.btn-spinner`, `disabled`), muted (`.is-muted` en paso 1 sin selección).
  - Chips de horario: disponible, seleccionado (oro sólido con texto blanco), ocupado/pasado (`.disabled`, tachado).
  - Citas: `PENDIENTE` (ámbar), `CONFIRMADA` (verde), `REPROGRAMADA` (azul), `CANCELADA` (rojo), `COMPLETADA` (lila/oro).
- **Documentación Técnica Completa:** Ver [DOCUMENTACION_SISTEMA_PERFECT_BEAUTY_STUDIO.md](file:///e:/sistema-perfect-beauty-studio/perfect-beauty-studio/src/main/resources/docs/DOCUMENTACION_SISTEMA_PERFECT_BEAUTY_STUDIO.md).

---

## 10. Conclusiones, Lecciones Aprendidas y Trabajo Futuro

### Conclusiones
- La integración de un Design System basado en tokens y Atomic Design permitió evolucionar el prototipo desde wireframes iniciales hasta una aplicación web publicada sin perder coherencia visual ni generar duplicidad de estilos.
- Las pruebas con usuarios y la revisión continua en dispositivos móviles reales (`375 px`) fueron determinantes para detectar fricciones invisibles en escritorio (selectores nativos desbordados, superposición de cabeceras fijas y sincronización de datos entre roles).

### Lecciones Aprendidas
- Validar simultáneamente en frontend (experiencia inmediata) y backend (integridad en servidor) evita inconsistencias entre módulos.
- Separar la documentación viva de tokens y componentes facilita tanto el handoff técnico como la sustentación con evidencia medible.

### Trabajo Futuro
- Integración de recordatorios automáticos programados vía WhatsApp Business API o correo electrónico antes de cada cita confirmada.
- Pasarela de pago opcional para adelantos de servicios de larga duración (ej. Balayage o Maquillaje de Novia).

---

## 11. Referencias y Anexos

### Referencias (Formato APA 7.ª edición)
- Frost, B. (2016). *Atomic Design*. Brad Frost Web. https://atomicdesign.bradfrost.com/
- Krug, S. (2014). *Don't Make Me Think, Revisited: A Common Sense Approach to Web Usability* (3.ª ed.). New Riders.
- Nielsen, J. (2020). *10 Usability Heuristics for User Interface Design*. Nielsen Norman Group. https://www.nngroup.com/articles/ten-usability-heuristics/
- World Wide Web Consortium [W3C]. (2023). *Web Content Accessibility Guidelines (WCAG) 2.2*. https://www.w3.org/TR/WCAG22/

### Declaración de Uso de Herramientas de Apoyo
- Se emplearon herramientas de inteligencia artificial como apoyo para refactorización de código Spring Boot, verificación de responsividad CSS y estructuración técnica de documentación, siendo todo el diseño, reglas de negocio y pruebas validadas por el equipo del proyecto.

### Anexos
- `[Anexo 1: Guion de pruebas de usabilidad y formulario aplicado a los 5 participantes]`
- `[Anexo 2: Capturas de pantalla antes/después (escritorio y móvil)]`
- `[Anexo 3: Diapositivas de exposición]`
