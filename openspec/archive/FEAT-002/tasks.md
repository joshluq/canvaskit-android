# Implementation Tasks: CanvasKitTooltip & CanvasKitCoachmark Contextual Feedback
**Change ID**: `FEAT-002`

## Phase 1: Specifications & Architecture (Product Owner & Architect)
- [x] Refine `proposal.md` with Business Rules (`BR-01`..`BR-05`) and scope from `ROADMAP_TOOLTIP.md`
- [x] Refine Given/When/Then Acceptance Criteria (`AC-01`..`AC-08`) in `specs/delta_spec.md`
- [x] Complete Technical Design with token extensions, `PopupPositionProvider`, Slot APIs, Pure Motion and A11y (`design.md`)
- [x] Validate OpenSpec artifacts and derived handoff payloads against Draft-07 schemas

## Phase 2: Implementation (Senior Android Developer)
### Milestone 1: Tokens & Geometric Positioning Engine
- [x] Extend `CanvasKitColors` (`Color.kt` + palettes) with `backgroundInverse`, `textInverse`, and `scrim` preserving WCAG AA contrast (>= 4.5:1)
- [x] Implement `CanvasKitTooltipPosition`, `TooltipPlacementResult`, and `CanvasKitTooltipPositionProvider` (`PopupPositionProvider` with edge collision inversion, clamping, and `caretOffsetPx`)
- [x] Write unit tests for `CanvasKitTooltipPositionProvider` covering `Top`, `Bottom`, `Start`, `End`, `Auto`, RTL, and screen edge collisions (`AC-01`, `AC-02`)

### Milestone 2: `CanvasKitTooltipBox` & `CanvasKitTooltip`
- [x] Implement `CanvasKitTooltipBox.kt` with Long Press, Hover, Keyboard Focus, `enabled` guard, and non-blocking dismissal (`AC-03`, `AC-04`, `BR-02`, `BR-03`)
- [x] Implement `CanvasKitTooltip.kt` with `TooltipBubbleShape` caret, Pure Motion (`scaleIn` spring + `fadeOut`), and `2.0x` font scale resilience (`AC-06`, `AC-07`, `BR-04`, `BR-05`)
- [x] Create mandatory `CanvasKitTooltipPreview.kt` (Light, Dark, RTL, 2.0x Font Scale + `PreviewParameterProvider`) (`AC-08`)

### Milestone 3: `CanvasKitCoachmark` & Spotlight Overlay
- [x] Implement `CanvasKitCoachmark.kt` with Slot API (`primaryAction`, `secondaryAction`), `stepIndicator`, `onDismiss`, `tick()` haptic, and `LiveRegionMode.Polite` (`AC-05`, `AC-06`, `AC-07`)
- [x] Implement optional Scrim / Spotlight cutout overlay anchored to target `LayoutCoordinates`
- [x] Create mandatory `CanvasKitCoachmarkPreview.kt` (Light, Dark, RTL, 2.0x Font Scale + `PreviewParameterProvider`) (`AC-08`)

### Milestone 4: Showcase & Documentation
- [x] Implement `TooltipsCoachmarksScreen.kt` in `:showcase` and wire navigation entry (`AC-08`)
- [x] Update `AGENTS.md` component taxonomy
- [x] Run Gradle compilation and unit tests (`:canvaskit:testDebugUnitTest`, `:showcase:assembleDebug`)

## Phase 3: Independent Verification (QA Engineer)
- [x] Map Acceptance Criteria (`AC-01`..`AC-08`) and Business Rules (`BR-01`..`BR-05`) to automated tests & verification
- [x] Verify `:canvaskit:testDebugUnitTest` and `:showcase:assembleDebug` pass with 0 failures
- [x] Verify Quality Gate verdict PASS and archive OpenSpec change
