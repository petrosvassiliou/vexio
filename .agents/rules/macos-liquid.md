---
trigger: model_decision
description: "Apply when creating, modifying, or reviewing macOS native application code under apps/macos, Swift-Bridge bindings, Metal rendering, or Quick Look extensions."
---

# macOS Native Target Rules (`apps/macos` — Swift 6 + Pure Apple HIG + Metal)

1. **100% Native Apple Architecture:** Build strictly in **Swift 6** using **SwiftUI + AppKit** and **Metal** (`CAMetalLayer` bound directly to `vexio-core` `wgpu` Metal backend). Never embed `WKWebView` for the app shell or canvas.
2. **Pure Apple Human Interface Guidelines (Keynote / OmniGraffle Native UX):**
   - Use native macOS window chrome: `.navigationTitle`, `.navigationSubtitle`, `.navigationDocument`, and a genuine **macOS Unified `NSToolbar` (`.toolbar`)** with native `ToolbarItemGroup`s, `Picker`, `Menu`, `ControlGroup`, and crisp SF Symbols — NEVER render a Windows-style Office Ribbon or blue `"File"` pill button inside the macOS window.
   - Provide a native left-hand **Sidebar (`List` with `.listStyle(.sidebar)` + `.searchable`)** for Stencils, a center Metal diagram canvas (with dockable/floating tool palette & bottom native page/zoom bar), and a native right-hand **Inspector** using standard macOS `.pickerStyle(.segmented)`, `Form` / `DisclosureGroup`, `ColorPicker`, `Stepper`, `Toggle`, and `TextField` controls.
3. **Deep macOS System Integration:**
   - Complete global **macOS Menu Bar** (`File`, `Edit`, `Insert`, `Format`, `Arrange`, `Data`, `Process`, `Review`, `View`, `Developer`, `Window`, `Help`) with native `Cmd` shortcuts and Help search.
   - Native **Quick Look Thumbnail (`QLThumbnailProvider`)** and **Quick Look Preview (`QLPreviewProvider`)** App Extensions rendering `.vsdx`, `.vssx`, `.vstx`, `.vsd`, and `.drawio` files offline via `vexio_render_preview_rgba`.
   - `NSUserActivity` **Continuity / Handoff**, Stage Manager responsiveness, and multi-touch Trackpad support (`NSMagnificationGestureRecognizer`, two-finger pan, rotation).
