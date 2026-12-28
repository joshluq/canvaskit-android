# 🗺️ Roadmap: CanvasKitTooltip & CanvasKitCoachmark (Contextual Feedback)

> **Documento de Especificación Arquitectónica e Ingeniería**  
> **Proyecto:** `canvasKit` (Atelier Design System)  
> **Estado:** 📋 Planificado / Roadmap  
> **Público Objetivo:** Ingenieros Android, Arquitectos y Agentes de IA  

---

## 1. Visión y Propósito

Los tooltips y globos de ayuda contextual son indispensables para explicar acciones complejas, abreviaturas o guiar al usuario por funcionalidades nuevas de la interfaz (*product onboarding* o *feature discovery*).

En Jetpack Compose estándar, los tooltips nativos (`PlainTooltip` / `RichTooltip`) suelen ser rígidos, presentan dificultades para calcular con precisión la posición de anclaje fuera de los límites de la pantalla (*screen edge collision*), no soportan flechas direccionables estilizadas y dependen de ripples genéricos.

**`CanvasKitTooltip`** y **`CanvasKitCoachmark`** se diseñarán bajo la filosofía **Atelier**:
* **Pure Motion:** Aparición y desaparición elástica con física de escala y resorte (`scaleIn(spring(LowBouncy))`).
* **Anclaje Inteligente con Prevención de Colisiones:** La burbuja detecta automáticamente si está cerca del borde superior, inferior o lateral de la pantalla e invierte su orientación para no salirse de la vista.
* **Flecha Direccionable Precisa (*Arrow/Caret*):** Puntero geométrico dibujado con radio de curvatura suave tokenizado hacia el elemento ancla.
* **Accesibilidad por Defecto (WCAG AA):** Soporte para gestos de pulsación prolongada (*long press*), teclado físico y anuncio accesible automático.

---

## 2. Taxonomía y Variantes de Componente

Ubicación: `/library/src/main/java/es/joshluq/canvaskit/components/feedback/`

### 2.1 `CanvasKitTooltip` (Tooltip Atómico / Informativo)
* **Propósito:** Texto breve explicativo sobre iconos o controles que carecen de etiqueta visible (e.g. un ícono de compartir o un indicador de estado).
* **Activación:** 
  * Al mantener pulsado (*Long Press*).
  * Al pasar el ratón por encima en dispositivos con puntero (*Hover*).
  * Mediante foco de teclado físico.
* **Estilo:** Fondo `backgroundInverse` (o contraste marcado), texto `textInverse`, esquinas redondeadas (`shapes.small`) y flecha de 6dp apuntando al objetivo.

### 2.2 `CanvasKitCoachmark` (Tooltip Enriquecido / Onboarding Guiado)
* **Propósito:** Guiar al usuario a través de un tutorial paso a paso o destacar una funcionalidad nueva (e.g., *"¡Nuevo! Ahora puedes programar tus transferencias periódicas"*).
* **Slot API:**
  * `headline: @Composable () -> Unit`: Título en negrita.
  * `body: @Composable () -> Unit`: Párrafo explicativo.
  * `action: @Composable () -> Unit`: Botón de acción principal (e.g. `CanvasKitButton` con "Entendido" o "Siguiente").
  * `dismissAction: @Composable () -> Unit`: Botón o cruz de cierre.
* **Foco con Halo / Foco Spotlight:** Opción de oscurecer el resto de la pantalla (*scrim*) dejando iluminado únicamente el elemento ancla.

---

## 3. Especificación de API

### 3.1 `CanvasKitTooltipBox` (Contenedor de Anclaje)

```kotlin
package es.joshluq.canvaskit.components.feedback

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier

@Immutable
enum class CanvasKitTooltipPosition {
    Top,
    Bottom,
    Start,
    End,
    Auto // Calcula la mejor posición según el espacio libre en pantalla
}

@Composable
fun CanvasKitTooltipBox(
    tooltip: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    position: CanvasKitTooltipPosition = CanvasKitTooltipPosition.Auto,
    enabled: Boolean = true,
    content: @Composable () -> Unit
)
```

### 3.2 `CanvasKitTooltip`

```kotlin
@Composable
fun CanvasKitTooltip(
    text: String,
    modifier: Modifier = Modifier,
    showArrow: Boolean = true
)
```

### 3.3 `CanvasKitCoachmark`

```kotlin
@Composable
fun CanvasKitCoachmark(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    stepIndicator: String? = null, // e.g. "1 de 3"
    primaryAction: (@Composable () -> Unit)? = null,
    secondaryAction: (@Composable () -> Unit)? = null,
    onDismiss: () -> Unit
)
```

---

## 4. Pure Motion & Micro-Animaciones

* **Entrada Elástica:** Escala desde el punto de anclaje (`TransformOrigin` centrado en la flecha) usando `spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium)`.
* **Salida Inmediata:** Desvanecimiento rápido con `fadeOut(animationSpec = tween(durationMillis = CanvasKitTheme.motion.short1))`.
* **Micro-Hápticos:** Al aparecer un `CanvasKitCoachmark` importante, disparar sutilmente `CanvasKitTheme.haptics.tick()`.

---

## 5. Accesibilidad (A11y)

* **Asociación Semántica:** El elemento ancla debe declarar `Modifier.semantics { tooltip = ... }` o asociar su `contentDescription` con el texto del tooltip para TalkBack.
* **No Bloqueante:** El tooltip debe poder cerrarse tocando cualquier punto fuera de él o presionando la tecla Escape / botón Atrás.
* **Contraste WCAG AA:** Garantizar relación de contraste mínima de 4.5:1 entre el fondo de la burbuja y el texto interior en modos Claro y Oscuro.

---

## 6. Fases de Implementación (Milestones)

### 📌 Fase 1: Motor Geométrico de Posicionamiento (Popup Position Provider)
* [ ] Crear `CanvasKitTooltipPositionProvider` implementando `PopupPositionProvider` de Compose.
* [ ] Manejo de colisiones en bordes de pantalla (*Screen Bounds Clamping*).
* [ ] Cálculo dinámico del desplazamiento del puntero/flecha (*Caret Offset*).

### 📌 Fase 2: Componente `CanvasKitTooltip`
* [ ] Implementar la burbuja atómica `CanvasKitTooltip.kt`.
* [ ] Dibujado del caret / flecha mediante `Canvas` o `Shape` con esquinas redondeadas.
* [ ] Integración con gestos de Long-Press y Hover.
* [ ] Crear Multi-Preview obligatorio `CanvasKitTooltipPreview.kt` (Light, Dark, RTL, 2.0x Font Scaling).

### 📌 Fase 3: Componente `CanvasKitCoachmark`
* [ ] Implementar la burbuja enriquecida `CanvasKitCoachmark.kt` con Slot API de acciones.
* [ ] Soporte para scrim de fondo y contador de pasos (e.g. *"Paso 1 de 4"*).
* [ ] Multi-Preview obligatorio `CanvasKitCoachmarkPreview.kt`.

### 📌 Fase 4: Integración en Showcase & Documentación
* [ ] Crear pantalla interactiva `TooltipsCoachmarksScreen.kt` en el módulo `:showcase`.
* [ ] Actualizar `README.md` y `AGENTS.md` con las nuevas adiciones.
