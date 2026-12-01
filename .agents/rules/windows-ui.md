---
trigger: model_decision
description: "Apply when creating, modifying, or reviewing Windows native application code under apps/windows or Windows C-ABI / DirectX 12 SwapChain bindings."
---

# Windows Native Target Rules (`apps/windows` — WinUI 3 Fluent + DirectX 12)

1. **Zero Webviews:** Build strictly with **WinUI 3 / Windows App SDK** (C++20 / CppWinRT) and **DirectX 12** (`ISwapChainPanelNative` bound to `vexio_viewport_create_dx12_swapchain` via `vexio.h`). Never use `WebView2`, Electron, or Tauri.
2. **Modern Windows 11 Fluent Design System:**
   - Enable native **Windows 11 `MicaBackdrop`** and adaptive Fluent theme brushes (`LayerFillColorDefaultBrush`, `CardBackgroundFillColorDefaultBrush`, `SubtleFillColorSecondaryBrush`, `DividerStrokeColorDefaultBrush`) across Light and Dark modes.
   - Use genuine native WinUI 3 controls: **`MenuBar`** (`File`, `Edit`, `View`, `Insert`, `Format`, `Arrange`, `Data`, `Process`, `Review`, `Developer`, `Help` with `MenuFlyoutItem`, `MenuFlyoutSubItem`, `FontIcon`, and keyboard accelerators) paired with a native **`CommandBar`** (`AppBarButton`, `AppBarToggleButton`, `AppBarSeparator`, `DropDownButton`, `SplitButton` using crisp `Segoe Fluent Icons` glyphs) — never raw `RadioButton` dots for tabs or unstyled text strips.
3. **Native WinUI 3 Workstation Panes:**
   - Collapsible left `Shapes` / Stencils pane with native `AutoSuggestBox` (`QueryIcon="Find"`), `ComboBox`, and `ListView`.
   - Native right Inspector pane using WinUI 3 `Pivot` / `Expander` / `NumberBox` / `ToggleSwitch` / `ComboBox` controls (`Shape Data`, `Size & Position`, `Format Shape`, `External Data`, `Layer Properties`).
   - Bottom Page Tab strip, horizontal/vertical Ruler & Grid overlays, Fluent Status Bar with `Slider` zoom control, and dockable bottom **ShapeSheet Editor** split-view.
