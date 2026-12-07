# INFORME FINAL DEL PROYECTO — HERRAMIENTAS DE PROTOTIPADO

---

## 1. Carátula

- **Curso:** Herramientas de Prototipado (`100000S73T`)
- **Carrera:** Ingeniería de Sistemas e Informática
- **Periodo:** 2026 – Ciclo 2 Agosto
- **Sección:** `49334`
- **Docente:** Minguillo Rubio Cesar Augusto
- **Nombre del Proyecto:** Implementación del prototipo de un sistema web de gestión de citas y reservas en **Perfect Beauty Studio Perú S.A.C.**
- **Enlace Público del Prototipo (Producción):** https://perfect-beauty-studio.onrender.com/
- **Enlace al Archivo Fuente de Diseño (Figma):** https://www.figma.com/design/D8k07X13GFmBxnOIpYUMsw/Sin-t%C3%ADtulo?node-id=0-1&p=f&t=cXf5LMONnGxUGzCJ-0
- **Repositorio de Código Fuente (GitHub):** https://github.com/Dayanna-Calderon19/perfect-beauty-studio
- **Video Demostrativo de Avances:** https://youtu.be/TTVX59RrU-s
- **Ubicación:** Chiclayo, Perú

### Integrantes y Roles

| N.º | Apellidos y Nombres | Rol en el Proyecto |
| :---: | :--- | :--- |
| 1 | **Bustamante Esquen, Rosita Elena** | Test Moderado, Diseño de Flujos de Usuario y Documentación |
| 2 | **Calderón Lozano, Aracelly Dayanna Maryory** | Líder de Proyecto, Design System, Test No Moderado, Backend & Despliegue Web |
| 3 | **Damian Santisteban, Rene Giovana** | Evaluación ThinkAloud, Wireframes y Validación de Experiencia de Usuario |
| 4 | **Siesquen Serrato, Iyari Anahi** | Click Tracking, Mapas de Calor (Heatmaps), Atomic Design y Responsividad |

---

## 2. Resumen Ejecutivo

**Perfect Beauty Studio Perú S.A.C.** (RUC `20615815692`, estado *ACTIVO*, condición *HABIDO*, domicilio fiscal en Av. Luis Gonzales Nro. 106, Cercado de Chiclayo, Lambayeque; actividad `9602` – Peluquería y otros tratamientos de belleza) gestionaba anteriormente todas sus citas de peluquería, manicure, maquillaje y tratamientos faciales de forma manual a través de WhatsApp, Facebook e Instagram. Esto provocaba pérdida de solicitudes, cruces de horarios, sobrecarga operativa y ausencia de historial digital de clientas.

Como solución integral, el equipo consolidó los tres avances del curso (**APF1** baja/media fidelidad, **APF2** alta fidelidad/UI y **APF3** interacciones/Design System) hasta publicar un **prototipo web de alta fidelidad completamente funcional en producción**, desarrollado bajo arquitectura **Atomic Design** con un **Design System propio**, conectado a **PostgreSQL 17 y Auth/Storage en Supabase**, e implementado con **Java 21 y Spring Boot 3.3.4**. El sistema permite a las clientas explorar el catálogo sin restricciones, consultar disponibilidad real en una ventana máxima de 1 mes, reservar paso a paso desde móvil o escritorio y recibir notificaciones bidireccionales; y a la administradora le ofrece un panel integral para gestionar citas, bloqueos, directorio sincronizado de clientas, servicios y reportes Excel.

- **URL pública del prototipo (acceso libre sin contraseña inicial):** https://perfect-beauty-studio.onrender.com/
- **Repositorio de código fuente:** https://github.com/Dayanna-Calderon19/perfect-beauty-studio
- **Design System en Figma:** https://www.figma.com/design/D8k07X13GFmBxnOIpYUMsw/Sin-t%C3%ADtulo?node-id=0-1&p=f&t=cXf5LMONnGxUGzCJ-0

---

## 3. Problema, Contexto, Objetivos y Perfil de Usuarios

### 3.1 Descripción General y Planteamiento del Problema
Perfect Beauty Studio Perú S.A.C. inició operaciones en abril de 2026 en Chiclayo, construyendo su comunidad en Facebook e Instagram, pero sin página web propia ni sistema de reservas en línea. La gestión manual por chat ocasionaba cuatro dificultades críticas:
1. Las solicitudes de citas se mezclaban con otros mensajes, provocando demoras o pérdida total de reservas.
2. No existía un registro centralizado de turnos, generando cruces de horarios y duplicidad para un mismo turno.
3. El personal administrativo invertía tiempo excesivo respondiendo manualmente consultas de disponibilidad en lugar de atender presencialmente.
4. No existía historial digital de clientas ni de servicios solicitados para fidelización.

### 3.2 Objetivos del Proyecto
- **Objetivo General:** Diseñar, validar iterativamente y publicar un prototipo web responsivo de alta fidelidad que centralice el catálogo de servicios, automatice la reserva de citas con disponibilidad real y facilite la gestión administrativa del salón.
- **Objetivos Específicos:**
  1. Validar la estructura y flujos de navegación mediante técnicas de baja y media fidelidad (APF1).
  2. Construir interfaces de alta fidelidad coherentes aplicando leyes de Gestalt, escala tipográfica, contraste accesible y Atomic Design (APF2).
  3. Implementar un Design System con tokens semánticos, microinteracciones y pruebas de usabilidad de interacción (APF3).
  4. Evaluar el prototipo final publicado con usuarios reales, medir resultados e incorporar mejoras finales de trazabilidad y sincronización (Unidad 4).

### 3.3 Perfil de Usuarios (Proto-personas)

| Proto-persona | Perfil | Metas | Puntos de Dolor |
| :--- | :--- | :--- | :--- |
| **Clienta Final** | Persona entre 18 y 45 años en Chiclayo, usuaria habitual de redes sociales y smartphones. | Conocer precios y duración real, ver horarios libres y reservar una cita en pocos pasos sin esperar respuesta por chat. | Demoras en WhatsApp, incertidumbre sobre si el horario elegido sigue libre y falta de comprobante. |
| **Administradora del Salón** | Encargada de la gestión diaria de Perfect Beauty Studio. | Visualizar la agenda del día, confirmar/reprogramar/cancelar citas, bloquear feriados y consultar el directorio de clientas. | Cruces de citas, respuestas repetitivas y falta de reportes consolidados. |

---

## 4. Baja y Media Fidelidad (APF1 Integrado)

En el Avance 1 se aplicaron técnicas de baja y media fidelidad para vistas móvil, tablet y PC (figuras 1 a 9 de `Avance03_HP.docx`):
- **Validación formal del negocio:** Consulta RUC `20615815692` en SUNAT (*ACTIVO / HABIDO*) y verificación de presencia en Facebook.
- **Sketching (Bocetado manual):** Bocetos de la página de inicio y del panel administrativo en móvil, tablet y PC.
- **Storyboard digital:** Narrativa visual del recorrido de la clienta y del recorrido de la administradora.
- **Wireframes digitales interactivos y Diagramas de flujo:** Simulación del flujo completo de reserva y del flujo de gestión administrativa.
- **Prueba de usabilidad inicial (APF1 — 5 participantes en móvil):**

| Tarea evaluada (APF1) | Resultado observado | Tasa de éxito | Tiempo promedio |
| :--- | :--- | :---: | :---: |
| Encontrar la sección de servicios desde inicio | Todos ubicaron la sección sin dificultad | **5 / 5 (100 %)** | **8 s** |
| Reservar una cita completando el formulario | 4 sin ayuda; 1 dudó en el campo de hora disponible | **4 / 5 (80 %)** | **35 s** |
| Identificar el botón "Reservar cita" en móvil | Identificación inmediata gracias al color dorado | **5 / 5 (100 %)** | **5 s** |
| *(Rol Admin)* Confirmar una cita pendiente | 3 sin ayuda; 2 pidieron indicación sobre el botón "Ver" | **3 / 5 (60 %)** | **22 s** |

- **Iteración derivada del APF1:** Se incorporó texto de ayuda y leyenda visual junto al selector de horarios disponibles, y se aumentó el contraste, tamaño y diferenciación cromática de los botones de acción en el panel administrativo.

---

## 5. Alta Fidelidad y Diseño UI (APF2 Integrado)

### 5.1 Pantallas Principales Implementadas
1. **Landing Pública (`/`):** Navbar fija, Hero editorial, grilla de 4 categorías (*Corte & Peinado*, *Maquillaje*, *Coloración*, *Spa & Tratamientos*) con modales interactivos de catálogo, *Nosotros* con 4 métricas 2×2, *Testimonios*, *Contáctanos* con mapa y *Footer* anclado.
2. **Flujo de Reserva (`/reservar`):** Asistente progresivo en 4 pasos (*Servicios* → *Fecha y Horario* → *Tus Datos* → *Confirmación*), resumen lateral sticky en escritorio y barra fija inferior de *Total estimado* en móvil.
3. **Mis Citas (`/mis-citas`) y Mi Perfil (`/mi-perfil`):** Historial filtrable por estado, modal de detalle de cita, edición de datos sincronizada y cambio de contraseña.
4. **Panel Administrativo (`/admin`):** Dashboard KPI, Nueva Reserva manual, Citas, Directorio de Clientes (*Acciones*: Editar y Ver Ficha), Catálogo de Servicios (carga a Supabase Storage o enlace/ruta local `/img/*.jpg`), Agenda y Bloqueos, Reportes Excel y Perfil.

### 5.2 Guía Visual, Leyes de Gestalt y Accesibilidad
- **Tipografía:** `Playfair Display` (títulos editoriales), `Montserrat` (menús, etiquetas, párrafos y botones, escala `0.75rem` a `2.75rem`) y acento cursivo `Great Vibes` en frases emocionales.
- **Paleta de colores:** Base crema cálido (`#F7F3ED`), tarjetas blanco puro (`#FFFFFF`), dorado/ocre de acción (`#B88A44`, hover `#A27735`), marrón cálido oscuro (`#231B15`) en footer y overlays, y texto principal `#2A211B`.
- **Leyes de Gestalt aplicadas:**
  - *Proximidad y Región Común:* Cada bloque de formulario, tarjeta de cita y fila de notificación se agrupa dentro de contenedores con borde `#E8E0D5`.
  - *Similitud y Continuidad:* Píldoras consistentes por estado (`PENDIENTE`, `CONFIRMADA`, `REPROGRAMADA`, `CANCELADA`, `COMPLETADA`) y barra progresiva en `/reservar`.
  - *Figura-Fondo:* Modales y drawer lateral sobre backdrop oscuro translúcido (`rgba(30, 22, 16, 0.65)`) con `backdrop-filter`.
- **Accesibilidad:** Alto contraste texto/fondo, atributos `role="dialog"`, `aria-modal="true"`, `aria-label`, `:focus-visible`, validación en tiempo real y leyendas explícitas (*Disponible*, *Seleccionado*, *Ocupado / Pasado*).

### 5.3 Arquitectura Atomic Design
- **Átomos (`atomic-atoms.css`, `templates/fragments/atoms/`):** Botones píldora (`.btn-gold-pill`, `.btn-white-pill`), badges, chips de horario (`.time-chip`), campos de formulario (`.input-figma`), íconos SVG (`icons.html`).
- **Moléculas (`atomic-molecules.css`):** Tarjetas de categoría, filas de servicio en modal, filas de carrito, tarjetas KPI, tarjetas de notificación.
- **Organismos (`atomic-organisms.css`, `templates/fragments/organisms/`):** Navbar fija, Hero, Modales de categoría, Drawer lateral y modal estructurado de notificaciones (`notificaciones.html`), Footer (`footer.html`).

---

## 6. Interacciones, Design System y Pruebas de Interacción (APF3 Integrado)

### 6.1 Design System y Microinteracciones
- **Tokens centralizados (`design-tokens.css`):** Paleta cromática, tipografía, escala de espaciado base `4 px` (`--space-1` a `--space-20`), radios (`--radius-xs` a `--radius-pill`), sombras y duraciones (`200 ms`, `250 ms`, `300 ms`).
- **Curvas y microinteracciones (`animations.css`):** Easing no lineal (`cubic-bezier`), cambio reactivo `+ Agregar` → `✓ Agregado`, toast flotante, spinner de carga anti-doble clic, animación de confeti al confirmar reserva, menú drawer móvil fluido y centro de avisos en tiempo real.

### 6.2 Pruebas de Usabilidad de Interacciones (5 Métodos Aplicados en APF3)

| Método aplicado | Integrante responsable | Principal hallazgo obtenido |
| :--- | :--- | :--- |
| **Test moderado** | Bustamante Esquen, Rosita Elena | Dificultad puntual de 1 participante para ubicar rápidamente el resumen de servicios tras agregar el segundo servicio. |
| **Test no moderado** | Calderón Lozano, Aracelly Dayanna Maryory | 4/4 completaron búsqueda, agregado, formulario y confirmación; 3/4 en horarios por duda sobre opciones deshabilitadas. |
| **ThinkAloud** | Damian Santisteban, Rene Giovana | Valoración positiva del cambio visual a `✓ Agregado`; necesidad de explicar horarios deshabilitados y diferenciar estados en Admin. |
| **Click Tracking** | Siesquen Serrato, Iyari Anahi | Mayor concentración de clics en `+ Agregar`, selector de horarios y botón de confirmación. |
| **Heatmaps (observacional)** | Siesquen Serrato, Iyari Anahi | Zonas calientes concentradas en tarjetas de servicios, chips de fecha/hora y filtros/acciones de estado en Admin. |

---

## 7. Evaluación Final con Usuarios y Métricas (Cierre — Unidad 4)

Tras consolidar las mejoras del APF3 y desplegar el prototipo real conectado a Supabase en Render, se realizó la **evaluación de verificación con 5 usuarios representativos** ejecutando el flujo completo en escritorio y dispositivos móviles (`375 px` – `412 px`):

| Métrica evaluada | APF1 (Wireframe) | APF3 (Antes de cierre) | Versión Final Publicada |
| :--- | :---: | :---: | :---: |
| **Tasa de éxito global (flujo completo)** | 85 % promedio | 90 % | **100 % (5/5 usuarios)** |
| **Tiempo promedio de reserva** | 35 s *(solo formulario)* | 2 min 45 s *(flujo completo)* | **1 min 35 s (−42 %)** |
| **Errores de validación / selección** | 1.6 errores/usuario | 1.2 errores/usuario | **0.2 errores/usuario** |
| **Confirmación administrativa sin ayuda** | 60 % (3/5) | 80 % (4/5) | **100 % (5/5)** |
| **Satisfacción percibida (SUS estimado)** | — | 78 / 100 | **92 / 100** |

---

## 8. Registro de Iteraciones y Decisiones de Diseño (Trazabilidad Obligatoria)

| Avance | Observación Recibida | Cambio Realizado | Evidencia en el Sistema |
| :---: | :--- | :--- | :--- |
| **APF1** | Duda en el campo "Hora disponible" (4/5 éxito) y baja visibilidad del botón "Ver" en Admin (3/5 éxito). | Se añadió leyenda visual junto a horarios (*Disponible / Seleccionado / Ocupado*) y botones de acción de alto contraste con texto claro en Admin. | `reservar.html`, `admin.html` |
| **APF2** | En móvil, el menú superior se superponía al contenido al hacer scroll, el horario seleccionado se veía blanco sobre fondo claro y faltaba padding en modales. | Se ajustó `position: sticky; top: 0; z-index: 900`, `overflow-x: clip`, contraste de `.time-chip.selected` y corrección del token `--space-7` por `--space-6` en `atomic-organisms.css`. | `atomic-organisms.css`, `atomic-atoms.css`, `reservar.html` |
| **APF3** | Dificultad para diferenciar horarios deshabilitados, necesidad de confirmar visualmente servicios agregados y ausencia de avisos bidireccionales. | Se implementó cambio reactivo `+ Agregar` → `✓ Agregado`, toast, buscador en catálogo, panel lateral de notificaciones (`V6`) con modal estructurado y ventana máxima de reserva de 1 mes. | `notificaciones.html`, `notificaciones.js`, `CitaServicio.java` |
| **Cierre** | Selectores nativos `<select>` desbordaban en móvil (`375 px`), el teléfono permitía formatos inconsistentes y al editar perfil no se actualizaba el Directorio de Clientes en Admin. | Se reemplazaron selectores por listas interactivas y botones segmentados, se unificó validación estricta a **9 dígitos numéricos (`^9\d{8}$`)** en backend/frontend, se sincronizó `PerfilServicio` con `Cita` y se agregó columna *Acciones* (`Editar` + `Ver Ficha`) e imágenes `/img/*.jpg` en servicios. | `admin.html`, `PerfilServicio.java`, `CitaApiControlador.java`, `RegistroUsuarioDto.java` |

---

## 9. Documentación para Desarrollo (Handoff)

- **Design Tokens (`src/main/resources/static/css/design-tokens.css`):**
  - Colores: `--color-gold-primary: #B88A44`, `--color-gold-hover: #A27735`, `--color-bg-cream: #F7F3ED`, `--color-bg-dark: #231B15`, `--color-text-dark: #2A211B`, `--color-text-body: #5E544D`, `--color-border: #E8E0D5`.
  - Tipografía: `--font-heading: 'Playfair Display'`, `--font-body: 'Montserrat'`, `--font-script: 'Great Vibes'`.
  - Espaciado y radios: escala `4 px` (`--space-1` a `--space-20`), radios `--radius-xs: 4px`, `--radius-sm: 8px`, `--radius-md: 12px`, `--radius-lg: 16px`, `--radius-pill: 9999px`.
  - Breakpoints responsivos: `<= 1024 px` (tablet / drawer lateral admin), `<= 900 px` (móvil / barra fija inferior de reserva), `<= 640 px` y `<= 480 px` (tablas convertidas a tarjetas y topbar compacta).
- **Estados de Componentes:** Botón primario (default, hover, pressed, loading `.btn-spinner`, `.is-muted`), chip de horario (disponible, seleccionado, `.disabled`), estados de cita (`PENDIENTE`, `CONFIRMADA`, `REPROGRAMADA`, `CANCELADA`, `COMPLETADA`).
- **Arquitectura Técnica y Endpoints:** Detallada en [DOCUMENTACION_SISTEMA_PERFECT_BEAUTY_STUDIO.md](file:///e:/sistema-perfect-beauty-studio/perfect-beauty-studio/src/main/resources/docs/DOCUMENTACION_SISTEMA_PERFECT_BEAUTY_STUDIO.md).

---

## 10. Conclusiones, Lecciones Aprendidas y Trabajo Futuro

### Conclusiones
- La evolución continua desde bocetos en papel (APF1) hasta el sistema desplegado con Spring Boot y Supabase demostró que validar temprano reduce drásticamente errores de navegación y reservas duplicadas.
- El Design System con tokens semánticos y Atomic Design garantizó consistencia visual absoluta entre las vistas públicas de clienta y los 7 módulos del panel administrativo.

### Lecciones Aprendidas
- Probar directamente en viewports móviles reales (`375 px`) permite detectar fricciones que no aparecen en escritorio (desbordamientos de `<select>`, cabeceras sticky y truncamiento de etiquetas).
- Mantener reglas de validación idénticas en frontend y backend (teléfono de 9 dígitos, ventana de 1 mes y sincronización de perfil) asegura integridad real de datos.

### Trabajo Futuro
- Integración de recordatorios automáticos programados vía WhatsApp Business API o correo electrónico antes de cada cita confirmada.
- Pasarela de pago opcional para adelantos de servicios de larga duración (ej. Balayage o Maquillaje de Novia).

---

## 11. Referencias y Anexos

### Referencias (Formato APA 7.ª edición)
- Buxton, B. (2007). *Sketching user experiences: Getting the design right and the right design*. Morgan Kaufmann.
- Frost, B. (2016). *Atomic Design*. Brad Frost Web. https://atomicdesign.bradfrost.com/
- Garrett, J. J. (2011). *The elements of user experience: User-centered design for the web and beyond* (2.ª ed.). New Riders.
- Krug, S. (2014). *Don't make me think, revisited: A common sense approach to web usability* (3.ª ed.). New Riders.
- Nielsen, J. (1994). *Usability engineering*. Morgan Kaufmann.
- Nielsen, J. (2020). *10 usability heuristics for user interface design*. Nielsen Norman Group. https://www.nngroup.com/articles/ten-usability-heuristics/
- Nielsen Norman Group. (2023). *Low-fidelity prototyping*. https://www.nngroup.com/articles/low-fi-prototypes/
- Norman, D. A. (2013). *The design of everyday things* (ed. rev.). Basic Books.
- Snyder, C. (2003). *Paper prototyping: The fast and easy way to design and refine user interfaces*. Morgan Kaufmann.
- Superintendencia Nacional de Aduanas y de Administración Tributaria. (2026). *Consulta RUC*. SUNAT. https://www.sunat.gob.pe/cl-ti-itmrconsruc/jcrS00Alias

### Declaración de Uso de Herramientas de Apoyo
- Se utilizaron herramientas de inteligencia artificial como apoyo para refactorización de código Spring Boot, verificación de responsividad CSS y estructuración técnica de documentación, validando el equipo todas las decisiones de diseño, pruebas con usuarios y despliegue.

### Anexos
- **Anexo A:** Figuras 1–9 de baja y media fidelidad (Consulta RUC, Facebook, Sketching, Storyboard, Wireframes y Diagramas de flujo) incluidas en `Avance03_HP.docx`.
- **Anexo B:** Evidencias de los 5 métodos de evaluación de interacción (Test moderado, Test no moderado, ThinkAloud, Click Tracking y Heatmaps) documentadas en `Avance03_HP.docx`.
- **Anexo C:** Capturas del prototipo final publicado en https://perfect-beauty-studio.onrender.com/ (escritorio y móvil) y enlace a diapositivas de exposición.
