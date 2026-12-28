# Living Specification: FEAT-002
# Delta Specification: CanvasKitTooltip & CanvasKitCoachmark Contextual Feedback
**Domain**: `FEAT-002` (`components/feedback`)

## Added Requirements

### REQ-FEAT-002-001: Motor Geométrico de Posicionamiento (`CanvasKitTooltipPositionProvider`)
El sistema debe calcular de forma determinista la posición del popup y el desplazamiento de la flecha (*caret*) evitando colisiones con los bordes de la ventana.
- **AC-01 (Inversión y Clamping en Bordes de Pantalla)**:
  - **Given** un elemento ancla posicionado cerca del borde superior o lateral de `windowSize` y un `CanvasKitTooltipPositionProvider` con `position = CanvasKitTooltipPosition.Auto` (o `Top` sin espacio superior suficiente)
  - **When** se calcula `calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)`
  - **Then** el proveedor invierte la ubicación al lado con mayor espacio disponible (e.g., `Bottom`), aplica *clamping* horizontal/vertical respetando el margen seguro de ventana y mantiene la burbuja 100% visible dentro de `windowSize`.
- **AC-02 (Cálculo Dinámico del Caret Offset)**:
  - **Given** un popup desplazado horizontalmente por *clamping* cerca de un borde de pantalla
  - **When** se resuelve la posición final del popup respecto a `anchorBounds`
  - **Then** `caretOffsetPx` apunta al centro geométrico de `anchorBounds` limitado dentro del rango seguro de las esquinas redondeadas de la burbuja (sin desbordar los bordes del tooltip).

### REQ-FEAT-002-002: `CanvasKitTooltipBox` y `CanvasKitTooltip` (Tooltip Atómico)
El sistema debe proveer un contenedor de anclaje (`CanvasKitTooltipBox`) y una burbuja atómica (`CanvasKitTooltip`) con activación multimodal.
- **AC-03 (Activación por Long Press, Hover y Foco)**:
  - **Given** un `CanvasKitTooltipBox` con `enabled = true` envolviendo un elemento interactivo
  - **When** el usuario realiza una pulsación prolongada (*Long Press*), sitúa el puntero encima (*Hover*) o navega hasta él mediante foco de teclado físico
  - **Then** `CanvasKitTooltip` se muestra en la posición resuelta con flecha opcional (`showArrow = true`) apuntando al elemento ancla.
- **AC-04 (Deshabilitación con `enabled = false`)**:
  - **Given** un `CanvasKitTooltipBox` con `enabled = false`
  - **When** el usuario realiza *Long Press*, *Hover* o enfoca el elemento ancla (o `enabled` cambia a `false` mientras estaba visible)
  - **Then** el tooltip no se muestra (o se cierra inmediatamente si estaba abierto).

### REQ-FEAT-002-003: `CanvasKitCoachmark` (Onboarding Guiado)
El sistema debe proveer un componente enriquecido para flujos de onboarding paso a paso con acciones componibles y foco visual opcional.
- **AC-05 (Slot API, Step Indicator y Scrim/Spotlight)**:
  - **Given** un `CanvasKitCoachmark` configurado con `title`, `description`, `stepIndicator = "1 de 3"`, `primaryAction`, `secondaryAction` y `onDismiss`
  - **When** el coachmark se renderiza sobre un elemento ancla (con o sin *scrim* / *spotlight* iluminando el ancla)
  - **Then** muestra el título, descripción, indicador de pasos y slots de acción respetando el orden de lectura y ejecutando `onDismiss` al pulsar cerrar o tocar fuera.

### REQ-FEAT-002-004: Pure Motion y Micro-Hápticos
El sistema debe implementar animaciones artesanales sin ripples de Material3.
- **AC-06 (Animación Elástica, Salida Rápida y Tick Háptico)**:
  - **Given** un `CanvasKitTooltip` o `CanvasKitCoachmark` pasando a estado visible y luego a oculto
  - **When** inicia la transición de entrada y posteriormente la de salida
  - **Then** la entrada escala con `spring(DampingRatioLowBouncy, StiffnessMedium)` usando un `TransformOrigin` centrado en la flecha, la salida usa `fadeOut(tween(CanvasKitTheme.motion.short1))`, y en `CanvasKitCoachmark` se dispara `CanvasKitTheme.haptics.tick()` al aparecer.

### REQ-FEAT-002-005: Accesibilidad WCAG AA, Multi-Preview y Showcase
El sistema debe cumplir los estándares de accesibilidad y verificación visual de `AGENTS.md`.
- **AC-07 (Semántica, Cierre Esc/Back, Contraste >= 4.5:1 y Font Scale 2.0x)**:
  - **Given** un usuario con TalkBack o teclado físico y escala de fuente `2.0f` en modo Claro u Oscuro
  - **When** interactúa con el elemento ancla y el tooltip/coachmark
  - **Then** el ancla expone semántica accesible, el popup se cierra con `Escape` / botón Atrás / toque externo, el contraste texto/fondo es >= 4.5:1 y no hay truncamiento ni solapamiento de texto.
- **AC-08 (Multi-Preview Obligatorio y Showcase)**:
  - **Given** los componentes públicos `CanvasKitTooltip` y `CanvasKitCoachmark`
  - **When** se inspecciona el paquete `es.joshluq.canvaskit.components.feedback` y el módulo `:showcase`
  - **Then** existen `CanvasKitTooltipPreview.kt` y `CanvasKitCoachmarkPreview.kt` con variantes Light, Dark, RTL y Font Scale 2.0x, además de `TooltipsCoachmarksScreen.kt` integrada en `:showcase`.
