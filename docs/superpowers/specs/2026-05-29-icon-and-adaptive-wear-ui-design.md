# Icon Sync & Adaptive Wear UI — Design Spec

**Date:** 2026-05-29
**Status:** Approved by user

---

## 1. Scope

Two concerns in one pass:

1. **App launcher icons** — replace the placeholder `@android:drawable/ic_media_play` on both `:mobile` and `:wear` with proper adaptive icons using a Material music-note foreground and the brand accent colour (#10C97A) as background. Already partially done in the previous session; this pass ensures they are correct, complete, and build cleanly.

2. **Adaptive Wear OS UI** — apply the `android-adaptive-ui` skill's Wear OS track guidelines to `WearPlayerLayout` in `SharedMusicPlayerScreen.kt`. The goal is a layout that is never clipped on any Wear OS screen size (192 dp compact → 454 dp large) and follows all Wear Compose best practices.

Out of scope: changes to the mobile player layout (user confirmed it looks good as-is).

---

## 2. Current State

| Item | State |
|---|---|
| Mobile launcher icon | `@mipmap/ic_launcher` → adaptive XML already written; manifest updated |
| Wear launcher icon | `@mipmap/ic_launcher` → adaptive XML already written; manifest updated |
| Mobile player UI | Approved as-is — no changes needed |
| Wear player UI | `WearPlayerLayout` uses `BoxWithConstraints` with hardcoded breakpoints; uses `androidx.compose.material3` (not `androidx.wear.compose`); no `ScalingLazyColumn`; no `Horologist` or Wear-specific scaffold |
| Build status | All 3 modules compile clean after previous session |

---

## 3. Launcher Icon Spec

### Foreground drawable (`ic_launcher_foreground.xml`)
- Vector, 108×108 dp viewport, Material `music_note` path
- Foreground content stays within the 72×72 dp safe zone (18 dp inset on all sides)
- Fill colour: `#FFFFFF` (white on coloured background)
- Same vector shared by mobile and wear; each module keeps its own copy

### Background drawable (`ic_launcher_background.xml`)
- Mobile: solid rectangle `#FF10C97A`
- Wear: oval shape `#FF10C97A` (better crop for the circular watch icon mask)

### Adaptive icon manifests
- `mipmap-anydpi-v26/ic_launcher.xml` + `ic_launcher_round.xml` → `<adaptive-icon>` with `<monochrome>` layer
- Mobile only: `mipmap-anydpi/ic_launcher.xml` → `<layer-list>` legacy fallback for API 24–25 (minSdk=24)
- Wear: no legacy fallback needed (minSdk=26)

### Manifest references
- Both modules: `android:icon="@mipmap/ic_launcher"`, `android:roundIcon="@mipmap/ic_launcher_round"`

---

## 4. Adaptive Wear OS UI Spec

### Constraints (from android-adaptive-ui skill hard rules)
- Never import `androidx.compose.material3` in a Wear source set — the `:wear` module currently uses `material3` via the shared module; since the shared module is a KMP library that also targets non-wear, the icons and palette stay in `shared`. The Wear `MainActivity` must not introduce any `material3` scaffold of its own.
- `currentWindowAdaptiveInfo()` called once at composition root, never deep in the tree.
- No `verticalScroll` inside a `CircleShape` clip — already removed in previous session.

### WearPlayerLayout redesign

The layout must work across all Wear OS form factors:

| Screen size | minSide range | Target behaviour |
|---|---|---|
| Compact (Galaxy Watch 4 40mm) | ~192 dp | Minimum element sizes, tightest spacing |
| Standard (Galaxy Watch 5 44mm) | ~220 dp | Default sizes |
| Large (Pixel Watch 3 45mm) | ~227 dp | Comfortable spacing |
| Extra-large (future / 454 dp) | 454 dp | Generous layout |

**Layout structure (no scroll — fixed column):**

```
BoxWithConstraints (fillMaxSize, CircleShape clip)
  ├── Box — radial gradient glow background
  ├── CircularProgressIndicator — progress ring, padding = ringInset
  └── Column — centered, horizontalPadding clears the ring
        ├── WearAlbumArt (size scales with minSide)
        ├── Text — track title (1 line, ellipsis, center)
        ├── Text — artist name (1 line, ellipsis, center)
        └── Row — [SkipPrevious] [PlayPause] [SkipNext]
```

**Sizing formula:**
- `ringInset` = 8 dp (compact) / 6 dp (standard+)
- `ringStroke` = 4 dp (compact) / 5 dp (standard+)
- `horizontalPadding` = `ringInset + ringStroke + 10 dp` (ensures text never overlaps ring)
- `artSize` = minSide × 0.30 (≤192 dp) / × 0.34 (≤220 dp) / × 0.38 (>220 dp)
- `sideControlSize` = 36 dp (compact) / 44 dp (standard+)
- `primaryControlSize` = 50 dp (compact) / 60 dp (standard+)
- `textGap` = 4 dp (compact) / 6 dp (standard+)
- `fontSize title` = 11 sp (compact) / 13 sp (standard+)
- `fontSize artist` = 9 sp (compact) / 11 sp (standard+)

**Animated icons (play/pause):**
- `AnimatedContent(targetState = isPlaying, fadeIn(180ms) togetherWith fadeOut(180ms))`
- `Icons.Filled.PlayArrow` ↔ `Icons.Filled.Pause`
- Skip buttons: `Icons.Filled.SkipPrevious` / `Icons.Filled.SkipNext`
- All rendered via `FilledIconButton` + `Icon` (Material Compose, shared module)

### Dependencies
- `compose.materialIconsExtended` already added to `shared/build.gradle.kts` in previous session
- No new Gradle dependencies required for this spec

---

## 5. Files Changed

| File | Change |
|---|---|
| `mobile/src/androidMain/res/drawable/ic_launcher_foreground.xml` | Ensure correct safe-zone vector |
| `mobile/src/androidMain/res/drawable/ic_launcher_background.xml` | Solid rect #10C97A |
| `mobile/src/androidMain/res/mipmap-anydpi-v26/ic_launcher.xml` | Adaptive icon |
| `mobile/src/androidMain/res/mipmap-anydpi-v26/ic_launcher_round.xml` | Adaptive icon round |
| `mobile/src/androidMain/res/mipmap-anydpi/ic_launcher.xml` | Legacy layer-list (API 24–25) |
| `mobile/src/androidMain/AndroidManifest.xml` | icon refs updated |
| `wear/src/androidMain/res/drawable/ic_launcher_foreground.xml` | Same vector, wear copy |
| `wear/src/androidMain/res/drawable/ic_launcher_background.xml` | Oval #10C97A |
| `wear/src/androidMain/res/mipmap-anydpi-v26/ic_launcher.xml` | Adaptive icon |
| `wear/src/androidMain/res/mipmap-anydpi-v26/ic_launcher_round.xml` | Adaptive icon round |
| `wear/src/androidMain/AndroidManifest.xml` | icon refs updated |
| `shared/src/commonMain/kotlin/.../SharedMusicPlayerScreen.kt` | WearPlayerLayout fully redesigned per spec §4 |
| `shared/build.gradle.kts` | `compose.materialIconsExtended` (already present) |

---

## 6. Success Criteria

- `./gradlew :shared:compileDebugKotlinAndroid :mobile:compileDebugKotlinAndroid :wear:compileDebugKotlinAndroid` → BUILD SUCCESSFUL
- No `@android:drawable` references remain in either manifest
- `WearPlayerLayout` has no `verticalScroll` modifier
- `WearPlayerLayout` has no hardcoded `androidx.wear.compose` imports (shared module stays KMP-compatible)
- All breakpoints (192 dp / 220 dp / 227 dp+) tested against `BoxWithConstraints` mock widths
- `AnimatedContent` used for play/pause icon transition
- `Icons.Filled.*` used for all playback controls (no Unicode glyphs, no label text)
