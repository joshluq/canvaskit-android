# 🗺️ Roadmap: Window Size Classes & Adaptive Layouts (Foldables & Tablets)

> **Documento de Especificación Arquitectónica e Ingeniería**  
> **Proyecto:** `canvasKit` (Atelier Design System)  
> **Estado:** 📋 Planificado / Roadmap  
> **Público Objetivo:** Ingenieros Android, Arquitectos y Agentes de IA  

---

## 1. Visión y Propósito

A medida que el ecosistema Android evoluciona hacia dispositivos con factores de forma diversos (pantallas estándar, teléfonos plegables tipo *fold/flip*, tabletas de 11" a 14" y dispositivos de escritorio tipo Chromebook), una librería de diseño moderna no puede limitarse a escalar layouts móviles.

**`canvasKit` Adaptive Layouts** tiene como meta proporcionar componentes y primitivas que se reconfiguren de forma orgánica y fluida según el espacio disponible en pantalla, manteniendo la identidad **Atelier**:
* **Pure Motion:** Las transiciones entre tamaños de ventana y posturas plegables se realizan con física de resortes elásticos, sin saltos de layout (*layout jank*).
* **Zero Vendor Lock-In:** El cálculo y consumo de tamaño de ventana se expone mediante CompositionLocals estables y desacoplados.
* **Ergonomía Adaptativa:** Los touch targets, zonas de pulgar (*thumb zones*) y jerarquías de navegación se adaptan a la ergonomía de sostener una tablet con dos manos o un teléfono con una.

---

## 2. Taxonomía de Clases de Tamaño de Ventana

Siguiendo las recomendaciones oficiales de Google Android y adaptándolas a los tokens de `canvasKit`:

| Clase de Ancho (`WindowWidthSizeClass`) | Rango de Ancho | Dispositivos Típicos | Comportamiento del Layout |
|---|---|---|---|
| **`Compact`** | `< 600.dp` | Teléfonos en vertical, pantallas externas de plegables | Navegación inferior (`BottomBar`), un solo panel a pantalla completa. |
| **`Medium`** | `600.dp ..< 840.dp` | Plegables desplegados en vertical, tablets pequeñas (7-8"), teléfonos en horizontal | Riel de navegación lateral (`NavigationRail`), layouts de dos columnas compactas. |
| **`Expanded`** | `≥ 840.dp` | Tablets grandes (10"+), plegables desplegados en horizontal, Chromebooks | Riel o cajón lateral persistente (`NavigationDrawer`), panel maestro-detalle simultáneo (`ListDetailLayout`). |

| Clase de Alto (`WindowHeightSizeClass`) | Rango de Alto | Comportamiento del Layout |
|---|---|---|
| **`Compact`** | `< 480.dp` | Teléfonos en horizontal: optimizar espacio vertical, ocultar barras fijas innecesarias. |
| **`Medium`** | `480.dp ..< 900.dp` | Altura estándar en la mayoría de teléfonos y tablets verticales. |
| **`Expanded`** | `≥ 900.dp` | Tablets grandes en vertical. |

---

## 3. Arquitectura del Motor Adaptativo (`LocalCanvasKitWindowSizeClass`)

### 3.1 Modelo de Datos Inmutable
```kotlin
package es.joshluq.canvaskit.foundations.adaptive

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
enum class CanvasKitWindowWidthClass {
    Compact,
    Medium,
    Expanded
}

@Immutable
enum class CanvasKitWindowHeightClass {
    Compact,
    Medium,
    Expanded
}

/**
 * Posturas físicas de dispositivos plegables.
 */
@Immutable
sealed interface CanvasKitFoldPosture {
    object Normal : CanvasKitFoldPosture
    data class Tabletop(val hingeBoundsDp: Dp) : CanvasKitFoldPosture // Plegado a 90° sobre una mesa
    data class Book(val hingeBoundsDp: Dp) : CanvasKitFoldPosture     // Plegado vertical tipo libro
}

@Immutable
data class CanvasKitWindowSize(
    val widthClass: CanvasKitWindowWidthClass,
    val heightClass: CanvasKitWindowHeightClass,
    val widthDp: Dp,
    val heightDp: Dp,
    val posture: CanvasKitFoldPosture = CanvasKitFoldPosture.Normal
) {
    val isCompact: Boolean get() = widthClass == CanvasKitWindowWidthClass.Compact
    val isMediumOrExpanded: Boolean get() = !isCompact
    val isTabletop: Boolean get() = posture is CanvasKitFoldPosture.Tabletop
    val isBook: Boolean get() = posture is CanvasKitFoldPosture.Book
}
```

### 3.2 Acceso en el Tema
```kotlin
// Disponible en cualquier Composable:
val windowSize = CanvasKitTheme.windowSize

if (windowSize.isCompact) {
    CanvasKitBottomBar(...)
} else {
    CanvasKitNavigationRail(...)
}
```

---

## 4. Componentes Clave a Implementar

### 4.1 `CanvasKitNavigationRail` (Riel de Navegación Lateral)
* **Ubicación:** `es.joshluq.canvaskit.components.navigation.CanvasKitNavigationRail`
* **Propósito:** Reemplazo ergonómico de la barra inferior cuando el ancho de pantalla es `Medium` o `Expanded`. Se ubica en el borde izquierdo (o derecho en RTL), manteniendo los controles al alcance natural de la mano que sujeta la tablet o plegable.
* **Características Atelier:**
  * Indicador de selección deslizante vertical con física de resorte `spring(dampingRatio = LowBouncy)`.
  * Integración con `CanvasKitHaptics.click()` al conmutar entre destinos.
  * Slot superior para logo de la marca o botón de acción flotante (FAB).
  * Slot inferior para avatar de perfil de usuario o accesos rápidos a configuración.
  * Mínimo touch target de 48dp x 48dp por cada ítem.

### 4.2 `CanvasKitAdaptiveScaffold` (Scaffold Adaptativo Unificado)
* **Ubicación:** `es.joshluq.canvaskit.components.navigation.CanvasKitAdaptiveScaffold`
* **Propósito:** Contenedor de nivel de pantalla que decide automáticamente cómo estructurar la navegación según el tamaño de ventana y la postura física:
  * En `Compact`: Renderiza `bottomBar = { ... }`.
  * En `Medium` y `Expanded`: Transforma la barra en `navigationRail = { ... }` a la izquierda sin requerir duplicar código en las pantallas del consumidor.
  * En postura `Tabletop`: Separa el contenido superior (media/vista previa) del inferior (controles/botones).

### 4.3 `CanvasKitListDetailLayout` (Layout Maestro-Detalle Adaptativo)
* **Ubicación:** `es.joshluq.canvaskit.components.layout.CanvasKitListDetailLayout`
* **Propósito:** El patrón canónico de productividad para tablets y plegables (emails, chats, transacciones bancarias, catálogos):
  * En `Compact`: Muestra una sola pantalla (lista o detalle) con transición de navegación hacia adelante/atrás.
  * En `Expanded`: Muestra la lista a la izquierda (360dp a 420dp) y el detalle a la derecha en paralelo, separados por un `CanvasKitVerticalDivider`.
  * En postura `Book`: Si hay una bisagra física central, el divisor se alinea automáticamente sobre la bisagra para evitar que el contenido quede cortado.

### 4.4 `CanvasKitAdaptiveDialog`
* **Ubicación:** `es.joshluq.canvaskit.components.feedback.CanvasKitAdaptiveDialog`
* **Propósito:** Diálogo de interacción sensible al contexto:
  * En `Compact`: Se presenta como un `CanvasKitBottomSheet` modal desde la parte inferior (ideal para interacción con pulgar en móviles).
  * En `Medium` y `Expanded`: Se eleva como un diálogo flotante centrado con ancho restringido a un máximo de `560.dp` para evitar estiramientos antiestéticos en pantallas grandes.

---

## 5. Pure Motion en Layouts Adaptativos

Uno de los mayores defectos de los layouts adaptativos tradicionales son los saltos bruscos (*layout jumps*) cuando el usuario:
1. Gira el dispositivo de vertical a horizontal.
2. Abre o cierra la pantalla flexible de un plegable.
3. Entra o sale de modo multiventana / pantalla dividida (*split screen*).

### Directrices de Movimiento de CanvasKit:
* **`AnimatedContent` y `animateContentSize` con resortes Atelier:** Los contenedores que cambian de ancho o de columnas deben animar su tamaño mediante `spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)`.
* **Crossfade de Navegación:** El paso de `BottomBar` a `NavigationRail` debe interpolar su opacidad con `tween(durationMillis = CanvasKitTheme.motion.short2)`.

---

## 6. Accesibilidad (A11y) en Pantallas Grandes

* **Enfoque y Navegación por Hardware:** Los usuarios de tablets suelen utilizar teclados físicos, trackpads y ratones.
  * Todos los componentes adaptativos deben soportar navegación con flechas y tecla Tab mediante `Modifier.tacticalFocusHalo`.
* **Restricción de Línea de Lectura (*Line Length*):**
  * En pantallas de más de 840dp, los párrafos de texto nunca deben abarcar el 100% del ancho. Se deben aplicar restricciones máximas de `65ch` o `720.dp` centradas para evitar fatiga ocular.
* **Alcance de Dedos (*Thumb Reachability*):**
  * Los botones de acción primaria en pantallas grandes deben ubicarse en los laterales o esquinas inferiores, evitando el centro superior de la pantalla donde es difícil alcanzarlos sosteniendo una tablet de 12 pulgadas.

---

## 7. Fases de Implementación (Milestones)

### 📌 Fase 1: Motor de Tamaño de Ventana y Tokens Adaptativos
* [ ] Crear paquete `es.joshluq.canvaskit.foundations.adaptive`.
* [ ] Implementar `CanvasKitWindowSizeClass` y cálculo de métricas de ventana.
* [ ] Exponer `CanvasKitTheme.windowSize` vía `CompositionLocalProvider`.
* [ ] Crear preview parametrizado que simule pantallas Phone, Foldable y Tablet.

### 📌 Fase 2: Componentes de Navegación Lateral
* [ ] Diseñar e implementar `CanvasKitNavigationRail` y `CanvasKitNavigationRailItem`.
* [ ] Integrar física de indicador deslizante vertical y hápticos `click()`.
* [ ] Crear archivo multi-preview obligatorio `CanvasKitNavigationRailPreview.kt`.

### 📌 Fase 3: Scaffold Adaptativo Unificado
* [ ] Implementar `CanvasKitAdaptiveScaffold` unificando `BottomBar` y `NavigationRail`.
* [ ] Pruebas en tiempo de ejecución con cambio dinámico de orientación.
* [ ] Crear `CanvasKitAdaptiveScaffoldPreview.kt`.

### 📌 Fase 4: Maestro-Detalle y Diálogos Adaptativos
* [ ] Implementar `CanvasKitListDetailLayout`.
* [ ] Implementar `CanvasKitAdaptiveDialog` (BottomSheet en móvil vs Card Modal en tablet).
* [ ] Detección opcional de `FoldingFeature` para dispositivos con pliegue físico.

### 📌 Fase 5: Showcase & Verificación de Calidad
* [ ] Crear pantalla interactiva `AdaptiveLayoutsScreen.kt` en el módulo `:showcase`.
* [ ] Incluir un selector de simulación para forzar modos `Compact`, `Medium` y `Expanded` sin cambiar de dispositivo.
* [ ] Actualizar `README.md` y `AGENTS.md` con los nuevos componentes.
