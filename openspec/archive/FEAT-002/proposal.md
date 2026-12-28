# Change Proposal: CanvasKitTooltip & CanvasKitCoachmark Contextual Feedback
**Change ID**: `FEAT-002`
**Status**: Approved
**Created At**: 2026-12-28 20:18:37
**Source Roadmap**: `ROADMAP_TOOLTIP.md`

## 1. Intent & Business Value
Los tooltips y globos de ayuda contextual (*coachmarks*) son esenciales para explicar acciones complejas, iconos sin etiqueta visible, abreviaturas y guiar al usuario en flujos de *onboarding* o descubrimiento de nuevas funcionalidades (*feature discovery*).

En Jetpack Compose estándar, los componentes nativos (`PlainTooltip` / `RichTooltip`) presentan limitaciones críticas para el sistema de diseño **Atelier (`canvasKit`)**:
- Rigidez en el posicionamiento y dificultad para resolver colisiones con los bordes de pantalla (*screen edge collision*).
- Ausencia de una flecha direccionable (*caret*) estilizada y tokenizada hacia el elemento ancla.
- Dependencia de ripples genéricos y `MaterialTheme`, rompiendo la filosofía **Pure Motion** y la independencia de tokens de `CanvasKitTheme`.

Con **`CanvasKitTooltip`**, **`CanvasKitTooltipBox`** y **`CanvasKitCoachmark`**, el ecosistema **Kit** gana un sistema de feedback contextual de nivel producción:
- **Anclaje inteligente** con inversión automática de eje y *clamping* dentro de los límites de pantalla.
- **Pure Motion** con entrada elástica (`spring(DampingRatioLowBouncy)`) desde el origen de la flecha, salida rápida (`motion.short1`) y feedback háptico sutil (`CanvasKitTheme.haptics.tick()`).
- **Accesibilidad WCAG AA por defecto** (Long Press, Hover, foco de teclado físico, TalkBack, contraste >= 4.5:1 y escalado de fuente `2.0x`).

## 2. Scope of Changes
- **Target Modules**:
  - `:library` (`es.joshluq.canvaskit.components.feedback`, `es.joshluq.canvaskit.core.tokens`)
  - `:showcase` (pantalla interactiva `TooltipsCoachmarksScreen.kt` y registro en catálogo)
  - Documentación raíz (`README.md`, `AGENTS.md`)
- **Key Capabilities**:
  1. **Motor Geométrico de Posicionamiento (`CanvasKitTooltipPositionProvider`)**: Implementación de `PopupPositionProvider` con detección de colisiones en bordes de pantalla, inversión automática en modo `Auto` y cálculo dinámico de `caretOffset`.
  2. **Tooltip Atómico (`CanvasKitTooltip` + `CanvasKitTooltipBox`)**: Burbuja informativa breve con flecha opcional (`showArrow`), activación por *Long Press*, *Hover* y foco de teclado.
  3. **Coachmark Enriquecido (`CanvasKitCoachmark`)**: Burbuja de onboarding guiado con Slot API (`primaryAction`, `secondaryAction`), indicador de pasos (`stepIndicator`), cierre explícito (`onDismiss`) y soporte opcional de *scrim* / *spotlight* sobre el elemento ancla.
  4. **Pure Motion & Haptics**: Animaciones elásticas tokenizadas con `TransformOrigin` anclado en la flecha y micro-háptico `tick()` en coachmarks.
  5. **Multi-Preview & Showcase**: Previews obligatorios (Light, Dark, RTL, 2.0x Font Scale) y pantalla demostrativa interactiva en `:showcase`.

## 3. Dependencies & Compatibility
- **Dependencies**: Android API 26+ (Target SDK 35), Kotlin 2.3+, Jetpack Compose (`PopupPositionProvider`, `Canvas`, `PointerInput`), `CanvasKitTheme` tokens (`colors`, `typography`, `shapes`, `spacing`, `motion`, `haptics`).
- **Breaking Changes**: Ninguno en la API pública de componentes existentes. Si se añaden tokens semánticos inversos (`backgroundInverse`, `textInverse`) en `CanvasKitColors`, deben proveer valores por defecto compatibles en `lightCanvasKitColors` y `darkCanvasKitColors`.

## 4. Reglas de Negocio con Consecuencia de Fallo (BR-xx)
| ID Regla | Enunciado de Regla | Condición de Fallo | Consecuencia en Sistema / Error |
|---|---|---|---|
| **BR-01** | **Prevención de Colisión en Bordes de Pantalla**: El popup debe permanecer íntegramente dentro de `windowSize` con margen de seguridad (`spacing.medium`), invirtiendo su posición cuando no quepa en el lado preferido o en modo `Auto`. | El elemento ancla está pegado a un borde superior, inferior o lateral y no hay espacio en la dirección solicitada. | El proveedor invierte el eje (`Top <-> Bottom`, `Start <-> End`), aplica *clamping* a las coordenadas del popup y recalcula `caretOffsetPx` para seguir apuntando al centro del ancla sin salirse de la burbuja. |
| **BR-02** | **Control de Estado `enabled`**: Cuando `CanvasKitTooltipBox` tiene `enabled = false`, no debe mostrarse ningún tooltip ante gestos ni foco. | Se dispara Long Press, Hover o foco de teclado con `enabled = false`, o `enabled` cambia a `false` mientras está visible. | El evento es ignorado si está cerrado; si estaba abierto, se oculta inmediatamente sin invocar animaciones bloqueantes. |
| **BR-03** | **Cierre No Bloqueante y Escape Accesible**: Todo tooltip o coachmark visible debe poder cerrarse tocando fuera, pulsando `Escape` o usando el botón Atrás del sistema. | El usuario pulsa fuera de la burbuja, presiona `Esc` o navega atrás con el sistema. | Se ejecuta `onDismiss` / cierre del popup en `motion.short1` ms, devolviendo el foco lógico al elemento ancla cuando aplique. |
| **BR-04** | **Cumplimiento WCAG AA y Escalado 2.0x**: Todo texto en `CanvasKitTooltip` y `CanvasKitCoachmark` debe tener contraste >= 4.5:1 y escalar hasta `2.0x` sin truncamientos ni solapamientos. | Uso de paletas Light/Dark o `fontScale = 2.0f` con textos largos. | Prohibidas alturas fijas en contenedores de texto; se usa `wrapContentHeight()` y tokens de contraste inverso verificados en ambas polaridades. |
| **BR-05** | **Pure Motion y Cero Ripple / MaterialTheme**: Las animaciones e interacciones deben usar exclusivamente `CanvasKitTheme` y física de resorte/fade, sin ripples genéricos ni `MaterialTheme`. | Uso de `MaterialTheme`, `LocalContentColor` de M3 o `rememberRipple()` dentro de `:library`. | Rechazo en revisión de arquitectura / lint; el componente debe depender únicamente de `CanvasKitTheme`. |

## 5. Dudas Abiertas Bloqueantes (HITL Halt Gate)
> **GATE BLOQUEANTE**: Si existen dudas abiertas sin resolver, queda prohibido avanzar a diseño e implementación (`/opsx apply`).
- [x] No existen dudas abiertas bloqueantes pendientes. (Nota de diseño: `CanvasKitColors` actualmente no define `backgroundInverse`/`textInverse`, por lo que `design.md` especifica su incorporación retrocompatible con valores por defecto en `Color.kt`).

<!-- APPROVAL_AUDIT -->
**Approved By**: `Stakeholder/PO/Architect`  
**Approved At**: `2026-12-28T19:21:55.531281+00:00`
