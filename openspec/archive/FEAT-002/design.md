# Architecture & Technical Design: CanvasKitTooltip & CanvasKitCoachmark Contextual Feedback
**Change ID**: `FEAT-002`
**Target Platform**: Android (Kotlin 2.3+ / Jetpack Compose)
**Target Modules**: `:library`, `:showcase`
**Architectural Standards**: Atelier Design System (`AGENTS.md`), Slot APIs, Stateless / Hoisted UI, Pure Motion, WCAG AA

---

## 1. Design Tokens & Theme Extensions (`:library/core/tokens`)

### 1.1 Tokens Inversos y Scrim en `CanvasKitColors`
Al auditar `Color.kt`, `CanvasKitColors` actualmente expone `backgroundPrimary`, `backgroundSecondary`, `brandPrimary`, `brandAccent`, `textPrimary`, `textSecondary`, `contentColor`, `borderSubtle`, `error/success/warning` y `onBrandAccent`, pero **no** define `backgroundInverse` ni `textInverse`.

Para cumplir `ROADMAP_TOOLTIP.md` manteniendo retrocompatibilidad total:
- Añadir en `CanvasKitColors`:
  - `val backgroundInverse: Color` (Light: `DeepNavy` / `Slate900`, Dark: `White` / `Gray100`)
  - `val textInverse: Color` (Light: `White`, Dark: `Slate950`)
  - `val scrim: Color` (Light/Dark: `Color.Black.copy(alpha = 0.52f)` o equivalente tokenizado)
- Proveer valores por defecto en `lightCanvasKitColors(...)` y `darkCanvasKitColors(...)` para no romper llamadas existentes ni paletas en `core/tokens/palettes/`.
- Verificar relación de contraste >= 4.5:1 entre `backgroundInverse` y `textInverse` en Light y Dark Mode.

---

## 2. Motor Geométrico de Posicionamiento (`PopupPositionProvider`)

Ubicación: `library/src/main/java/es/joshluq/canvaskit/components/feedback/CanvasKitTooltipPositionProvider.kt`

### 2.1 Modelos Inmutables
```kotlin
@Immutable
enum class CanvasKitTooltipPosition {
    Top,
    Bottom,
    Start,
    End,
    Auto
}

@Immutable
internal data class TooltipPlacementResult(
    val offset: IntOffset,
    val resolvedPosition: CanvasKitTooltipPosition,
    val caretOffsetPx: Float,
    val transformOrigin: TransformOrigin
)
```

### 2.2 Algoritmo de `CanvasKitTooltipPositionProvider`
Implementa `PopupPositionProvider` y expone un callback o estado observado (`onPlacementResolved: (TooltipPlacementResult) -> Unit`) para que la burbuja conozca:
1. **Dirección resuelta (`resolvedPosition`)**:
   - En modo `Auto`, evalúa el espacio libre alrededor de `anchorBounds` dentro de `windowSize` (prioridad por defecto: `Top` -> `Bottom` -> `End` -> `Start`, respetando `LayoutDirection.Rtl` para `Start`/`End`).
   - Si se solicitó una dirección explícita (`Top`, `Bottom`, `Start`, `End`) pero el espacio disponible `< popupContentSize + anchorGapPx + screenEdgePaddingPx`, invierte automáticamente al lado opuesto si este tiene más espacio.
2. **Clamping en bordes de pantalla**:
   - Margen de seguridad horizontal y vertical: `screenEdgePaddingPx` (derivado de `CanvasKitTheme.spacing.medium`).
   - `x = desiredX.coerceIn(screenEdgePaddingPx, (windowSize.width - popupContentSize.width - screenEdgePaddingPx).coerceAtLeast(screenEdgePaddingPx))`
   - `y = desiredY.coerceIn(screenEdgePaddingPx, (windowSize.height - popupContentSize.height - screenEdgePaddingPx).coerceAtLeast(screenEdgePaddingPx))`
3. **Cálculo de `caretOffsetPx` y `TransformOrigin`**:
   - Para `Top` / `Bottom`: distancia desde el borde izquierdo del popup al centro X de `anchorBounds`, acotada por `[cornerRadiusPx + caretHalfWidthPx, popupWidth - cornerRadiusPx - caretHalfWidthPx]`.
   - Para `Start` / `End`: distancia desde el borde superior del popup al centro Y de `anchorBounds`, acotada análogamente.
   - `transformOrigin` se sitúa exactamente en la punta del caret para que `scaleIn` nazca desde el elemento ancla.

---

## 3. Especificación de Componentes (`components/feedback/`)

### 3.1 `CanvasKitTooltipBox`
Ubicación: `library/src/main/java/es/joshluq/canvaskit/components/feedback/CanvasKitTooltipBox.kt`
- **Contrato API**:
  - `tooltip: @Composable () -> Unit`
  - `modifier: Modifier = Modifier` (primer parámetro opcional según `AGENTS.md` 5.2)
  - `position: CanvasKitTooltipPosition = CanvasKitTooltipPosition.Auto`
  - `enabled: Boolean = true`
  - `isVisible: Boolean? = null` (opcional para control hoisted; si es `null`, gestiona visibilidad interna)
  - `onDismissRequest: (() -> Unit)? = null`
  - `content: @Composable () -> Unit`
- **Activación multimodal**:
  - **Long Press**: `pointerInput(enabled)` con `detectTapGestures(onLongPress = ...)` sin ripple de Material.
  - **Hover**: `hoverable` / `PointerEventType.Enter` & `Exit` para dispositivos con puntero.
  - **Foco de Teclado**: `onFocusChanged` cuando el foco proviene de navegación física/teclado.
  - **Cierre**: `Popup(properties = PopupProperties(focusable = true, dismissOnBackPress = true, dismissOnClickOutside = true))` o `onDismissRequest`. Si `enabled` pasa a `false`, oculta inmediatamente.

### 3.2 `CanvasKitTooltip`
Ubicación: `library/src/main/java/es/joshluq/canvaskit/components/feedback/CanvasKitTooltip.kt`
- **Contrato API**:
  ```kotlin
  @Composable
  fun CanvasKitTooltip(
      text: String,
      modifier: Modifier = Modifier,
      showArrow: Boolean = true,
  )
  ```
- **Diseño Visual y Shape**:
  - Fondo `CanvasKitTheme.colors.backgroundInverse`, texto `CanvasKitTheme.colors.textInverse` con `CanvasKitTheme.typography.bodySmall` (o `labelMedium`).
  - Esquinas `CanvasKitTheme.shapes.small` y flecha (`caret`) de `6.dp` dibujada mediante `Shape` personalizada (`TooltipBubbleShape`) o `Canvas` con vértice suavizado apuntando hacia `resolvedPosition` en `caretOffsetPx` (leído vía `CompositionLocal` interno `LocalTooltipPlacement` suministrado por `CanvasKitTooltipBox`).
  - Contenedor sin altura fija (`wrapContentHeight()`, `widthIn(max = 280.dp)`) para soportar `fontScale = 2.0f`.

### 3.3 `CanvasKitCoachmark`
Ubicación: `library/src/main/java/es/joshluq/canvaskit/components/feedback/CanvasKitCoachmark.kt`
- **Contrato API**:
  ```kotlin
  @Composable
  fun CanvasKitCoachmark(
      title: String,
      description: String,
      modifier: Modifier = Modifier,
      stepIndicator: String? = null,
      primaryAction: (@Composable () -> Unit)? = null,
      secondaryAction: (@Composable () -> Unit)? = null,
      showArrow: Boolean = true,
      onDismiss: () -> Unit,
  )
  ```
- **Spotlight / Scrim Opcional**:
  - Componente complementario o parámetro en `CanvasKitCoachmarkOverlay` / `CanvasKitTooltipBox` que dibuja un `Canvas` a pantalla completa con `CanvasKitTheme.colors.scrim` y `BlendMode.Clear` (en `graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)`) sobre el rectángulo del ancla (`anchorBounds` + padding), dejando iluminado el elemento objetivo.
- **Micro-Hápticos**:
  - Al entrar en composición visible (`LaunchedEffect(Unit)`), invoca `CanvasKitTheme.haptics.tick()`.

---

## 4. Pure Motion, Accesibilidad y Previews

### 4.1 Pure Motion
- **Entrada**: `scaleIn(animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium), transformOrigin = placement.transformOrigin) + fadeIn(animationSpec = tween(durationMillis = CanvasKitTheme.motion.short1))`
- **Salida**: `fadeOut(animationSpec = tween(durationMillis = CanvasKitTheme.motion.short1))`

### 4.2 Accesibilidad (WCAG AA)
- **Semántica del ancla**: `Modifier.semantics { ... }` asociando descripción contextual y estado expandido/colapsado cuando aplique.
- **LiveRegion**: `Modifier.semantics { liveRegion = LiveRegionMode.Polite }` en `CanvasKitCoachmark` / contenido anunciado al aparecer.
- **Touch Targets**: El botón de cierre (`X`) y los slots de acción en `CanvasKitCoachmark` garantizan `defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)` o `minimumInteractiveComponentSize()`.
- **Escalado 2.0x**: Sin alturas fijas; textos con `softWrap = true`.

### 4.3 Multi-Previews y Showcase (`:showcase`)
- `CanvasKitTooltipPreview.kt` y `CanvasKitCoachmarkPreview.kt` en `es.joshluq.canvaskit.components.feedback` con anotaciones/previews para **Light**, **Dark**, **RTL** (`LayoutDirection.Rtl`) y **Dynamic Font Scale (`fontScale = 2.0f`)**, usando `PreviewParameterProvider` para estados.
- `TooltipsCoachmarksScreen.kt` en `:showcase` siguiendo el patrón 4-Layer UI (Screen / Coordinator / Content / Components) para probar `Top`, `Bottom`, `Start`, `End`, `Auto` (en esquinas de pantalla) y flujo de `CanvasKitCoachmark` multipaso con spotlight.
