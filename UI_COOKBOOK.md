# UI_COOKBOOK

## Purpose
This document defines the agreed UI patterns for the shared music player across device sizes in EventgateRevamp.

## Pattern Matrix
| Device class | Trigger | Layout pattern | Playlist pattern | Primary goal |
|---|---|---|---|---|
| Phone (mobile) | width < `700.dp` | Single-column player | Collapsible bottom sheet | Keep core controls visible while giving access to long playlists |
| Tablet / large screen | width >= `700.dp` | Three-pane layout | Persistent left pane | Use available width for simultaneous browse + playback |
| Wear | `isWear = true` | Compact radial player | No playlist pane | Preserve readability and tap targets on round/small screens |

## 1) Mobile Pattern: Single Column + Collapsible Bottom Sheet
### Why
- Mobile height is constrained; inline playlists can clip or push controls off-screen.
- A bottom sheet keeps playback controls prioritized while playlist stays quickly accessible.

### Implementation
- Use `BottomSheetScaffold` in mobile branch.
- Use `sheetPeekHeight = 92.dp` for a compact collapsed state.
- Keep playlist in `sheetContent` with drag handle and explicit `Expand/Collapse` action.
- Keep player content scrollable (`verticalScroll`) in the body.

### Example (current)
- `shared/src/commonMain/kotlin/com/rakuten/eventgate/shared/ui/screens/MusicPlayerScreen.kt`
- `MobilePlayerContent(...)` uses:
  - `BottomSheetScaffold(...)`
  - `PlaylistPanel(...)` inside `sheetContent`

## 2) Tablet Pattern: Multi-Pane (3-Pane)
### Why
- Tablets benefit from simultaneous visibility of playlist, artwork/metadata, and transport controls.

### Implementation
- Use `BoxWithConstraints` and `TabletBreakpoint = 700.dp`.
- Render 3 panes in a `Row`:
  1. Playlist pane (left)
  2. Artwork + metadata pane (center)
  3. Progress + transport pane (right)

### Example (current)
- `shared/src/commonMain/kotlin/com/rakuten/eventgate/shared/ui/screens/MusicPlayerScreen.kt`
- `TabletPlayerContent(...)` with weighted columns and `PlaylistPanel(...)` pinned on the left.

## 3) Wear Pattern: Focused Compact Player
### Why
- Wear screens require minimal, high-contrast controls and reduced information density.

### Implementation
- Keep dedicated wear UI path in `SharedMusicPlayerScreen`.
- Use radial progress, compact album art, and three transport controls.
- Avoid playlist pane on wear to reduce interaction complexity.

### Example (current)
- `shared/src/commonMain/kotlin/com/rakuten/eventgate/shared/player/SharedMusicPlayerScreen.kt`
- `WearPlayerLayout(...)`

## Shared Rules Across All Sizes
- Theme tokens from `shared/ui/theme/Color.kt` and `EventGateTheme`.
- Touch targets: minimum `48.dp` for icon buttons.
- Playback state source: `SharedMusicPlayerScreen` (single source of truth).
- Active row playlist progress uses current track progress; non-active rows stay at `0f`.
- Artwork uses CD-disc pattern with rotation when `isPlaying` is true.

## Component Responsibilities
- `ArtworkCard`: CD-disc artwork and rotation animation.
- `PlayerControls` (`PlayerMetaRow`, `PlayerProgressSection`, `PlayerTransportControls`): reusable transport UI.
- `PlaylistPanel`: selectable queue list + active-state progress.
- `MusicPlayerScreen`: adaptive orchestration by width.
- `SharedMusicPlayerScreen`: playback state, queue mapping, and behavior (shuffle/repeat/selection).

## Extension Guidance
- Foldables: start from tablet multi-pane and tune hinge/posture behavior per pane width.
- Car UI: avoid bottom sheets; prefer deterministic pane/navigation scaffolds.
- If adding new breakpoints, preserve existing `700.dp` behavior as baseline and document rationale here.
