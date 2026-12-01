# AGENTS.md — Vexio Master Workspace Constitution & Architectural Invariants

## 1. Mission
**Vexio** is a 1:1 Microsoft Visio Professional / Plan 2 & draw.io functional parity suite built atop a single, deterministic, zero-UI-dependency **Rust** core (`crates/*`), delivered strictly through 100% native platform applications (`apps/windows`, `apps/macos`, `apps/android-googlebook`).

## 2. Non-Negotiable Directives
1. **Zero Stubs / Zero Watered-Down Features:** Never commit `todo!()`, `unimplemented!()`, placeholder match arms, fake mock parsers, or stripped-down formula sets. Every module must implement real, deterministic algorithms backed by automated unit and round-trip tests.
2. **Zero-Wrapper Native Mandate & Platform-Authentic UI:**
   - **Windows (`apps/windows`):** 100% Native **WinUI 3 / Windows App SDK** (C++20 / CppWinRT) with **Windows 11 Fluent Design** (`MicaBackdrop`, native `MenuBar`, `CommandBar`, `AppBarButton`/`AppBarToggleButton`, `DropDownButton`/`SplitButton`, `Segoe Fluent Icons`, `AutoSuggestBox`, `Pivot`, `Expander`, `ToggleSwitch`, `NumberBox`, `InfoBar`) + DirectX 12 `ISwapChainPanelNative` over `vexio.h` C-ABI.
   - **macOS (`apps/macos`):** 100% Native **Swift 6 + SwiftUI/AppKit** following **Pure Apple Human Interface Guidelines** (Keynote / OmniGraffle layout: native macOS Menu Bar `Commands`, native Unified `NSToolbar` with SF Symbols & `Menu`s, `.navigationTitle` + `.navigationDocument`, `.listStyle(.sidebar)` + `.searchable` Stencil Sidebar, native segmented/Form/DisclosureGroup Right Inspector, no Windows-style Office ribbon) + Metal `CAMetalLayer` + Quick Look extensions.
   - **Android & Googlebook OS (`apps/android-googlebook`):** 100% Native Kotlin + Jetpack Compose Material 3 Expressive + Compose Adaptive / Navigation 3 + Vulkan NDK/JNI.
   - **Prohibited Frameworks:** Electron, Tauri webviews, PWAs, Capacitor, Cordova, React Native, Flutter, or stretched phone layouts on desktop/tablet are strictly forbidden.

## 3. Monorepo Map
- `crates/vexio-shapesheet`: Cell/section store, unit-aware values, formula parser, 238+ ShapeSheet functions, and reactive topological DAG (`GUARD`, `SETF`, `DEPENDSON`, `PAR`, `PNT`, `INTERSECTX/Y`, `GRAVITY`).
- `crates/vexio-vsdx`: Lossless OpenXML OPC reader/writer (`.vsdx`, `.vssx`, `.vstx`, `.vsdm`, `.vssm`, `.vstm`) preserving unknown parts, relationships, themes, masters, background pages, and `vbaProject.bin`.
- `crates/vexio-vsd-legacy`: Legacy OLE2 Compound File Binary reader/writer (`.vsd`, `.vss`, `.vst`) + DatadiagramML XML (`.vdx`) & Web Drawing (`.vdw`) codecs.
- `crates/vexio-cad`: Native offline `.dwg` / `.dxf` parser and `.dwg` / `.dxf` exporter with CAD layer mapping, architectural scale locking, and CAD-to-ShapeSheet geometry conversion.
- `crates/vexio-render`: `wgpu` rendering pipeline (DX12, Metal, Vulkan), vector path tessellation, rich text layout, and R*-tree spatial index for 120 FPS at 50,000+ shapes.
- `crates/vexio-core`: Document transactions, Undo/Redo WAL, full bidirectional draw.io (`.drawio`, `.xml`, `.drawio.svg`, `.drawio.png`, `<mxlibrary>`), Mermaid/PlantUML/DOT interop, dynamic orthogonal/curved connector routing with obstacle avoidance & line jumps, containers/lists/swimlanes, auto-layouts, BPMN 2.0 / UML 2.5 / SharePoint validation, two-way Data Linking, Data Graphics, Legends, BOM Shape Reports, Markup Ink, sandboxed VBA-compatible Automation engine, PDF/A/SVG/EPS/DXF/HTML/raster/tiled-print exports, and C-ABI/Swift/JNI FFI surfaces.
- `apps/*`: Native OS shells (`windows`, `macos`, `android-googlebook`).

## 4. Mandatory Rule Modules (`.agents/rules/`)
- `.agents/rules/core-rust.md` (`always_on`)
- `.agents/rules/visio-parity.md` (`always_on`)
- `.agents/rules/windows-ui.md` (`model_decision`)
- `.agents/rules/macos-liquid.md` (`model_decision`)
- `.agents/rules/googlebook-m3e.md` (`model_decision`)

## 5. Verification Gates
- Run `cargo test --workspace` after every Rust core change; zero failing tests or compiler warnings allowed.
