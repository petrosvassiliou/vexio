# Vexio

<p align="center">
  <strong>Enterprise-Grade 1:1 Microsoft Visio Professional / Plan 2 &amp; draw.io Native Suite</strong><br/>
  Deterministic Rust ShapeSheet &amp; CAD Engine • Native Windows 11 Fluent WinUI 3 (DirectX 12) • Native macOS 15+ Pure Apple HIG (Metal) • Native Android &amp; Googlebook OS Compose M3E (Vulkan)
</p>

<p align="center">
  <a href="https://github.com/petrosvassiliou/vexio/releases/tag/v0.9.8-beta"><img src="https://img.shields.io/badge/release-v0.9.8--beta-2563eb?style=for-the-badge" alt="Release v0.9.8-beta" /></a>
  <a href="https://github.com/petrosvassiliou/vexio/actions"><img src="https://img.shields.io/badge/Rust_Engine-Zero_Stubs_%E2%80%A2_120_FPS-0f766e?style=for-the-badge" alt="Rust Core" /></a>
  <img src="https://img.shields.io/badge/Stencils-33_Packs_%E2%80%A2_756%2B_Masters-b45309?style=for-the-badge" alt="33 Built-In Stencil Packs" />
</p>

| Windows 11 Native (`Fluent WinUI 3 + DirectX 12`) | macOS 15+ Native (`Swift 6 Apple HIG + Metal`) | Android & Googlebook OS (`Compose M3E + Vulkan`) |
| :---: | :---: | :---: |
| ![Vexio on Windows 11 — WinUI 3 + DirectX 12](docs/screenshots/windows-01-winui3-workstation.png) | ![Vexio on macOS 15 — Swift 6 + Metal](docs/screenshots/macos-01-liquid-glass-workstation.png) | ![Vexio on Android & Googlebook OS — Jetpack Compose M3E + Vulkan](docs/screenshots/android-01-googlebook-workstation.png) |

**Vexio** is a 100% native, offline-first **1:1 Microsoft Visio Professional / Plan 2** and **draw.io (`diagrams.net`)** diagramming, CAD interop, process engineering, and reactive data-visualization suite.

Every file codec, reactive ShapeSheet formula, A\* connector router, AutoCAD `.dwg`/`.dxf` translator, structural validator, and GPU tessellation pass executes inside a **single, deterministic, zero-UI-dependency Rust workspace (`crates/*`)**, delivered exclusively through **strictly native OS shells** (`apps/windows`, `apps/macos`, and `apps/android-googlebook`) — zero webviews, Electron, Tauri, or browser wrappers.

---

## Download Installers (`v0.9.8-beta`)

All compiled native installers are published on the [**`v0.9.8-beta` Releases Page**](https://github.com/petrosvassiliou/vexio/releases/tag/v0.9.8-beta):

| Platform | Architecture & Graphics Stack | Direct Installer Download |
| :--- | :--- | :--- |
| **Windows 11 Native** | `x64` (`Fluent WinUI 3` + `DirectX 12`) | [**`Vexio-Windows-v0.9.8-beta-x64.msix`**](https://github.com/petrosvassiliou/vexio/releases/download/v0.9.8-beta/Vexio-Windows-v0.9.8-beta-x64.msix) |
| **Windows 11 Native** | `ARM64` (`Fluent WinUI 3` + `DirectX 12`) | [**`Vexio-Windows-v0.9.8-beta-arm64.msix`**](https://github.com/petrosvassiliou/vexio/releases/download/v0.9.8-beta/Vexio-Windows-v0.9.8-beta-arm64.msix) |
| **macOS 15+ Native** | `Universal2` Apple Silicon + Intel (`Swift 6 Apple HIG` + `Metal` + `Quick Look`) | [**`Vexio-v0.9.8-beta-Universal2.dmg`**](https://github.com/petrosvassiliou/vexio/releases/download/v0.9.8-beta/Vexio-v0.9.8-beta-Universal2.dmg) |
| **Android & Googlebook OS** | `arm64-v8a` + `x86_64` APK (`Jetpack Compose M3E` + `Vulkan`) | [**`Vexio-Android-Googlebook-v0.9.8-beta.apk`**](https://github.com/petrosvassiliou/vexio/releases/download/v0.9.8-beta/Vexio-Android-Googlebook-v0.9.8-beta.apk) |
| **Android & Googlebook OS** | `arm64-v8a` + `x86_64` Play App Bundle (`AAB`) | [**`Vexio-Android-Googlebook-v0.9.8-beta.aab`**](https://github.com/petrosvassiliou/vexio/releases/download/v0.9.8-beta/Vexio-Android-Googlebook-v0.9.8-beta.aab) |

### Package Manager Manifests (`Homebrew` & `WinGet`)
- **macOS (`Homebrew Cask` — [`packaging/homebrew/Casks/vexio.rb`](packaging/homebrew/Casks/vexio.rb)):**
  ```bash
  brew install --cask ./packaging/homebrew/Casks/vexio.rb
  ```
- **Windows 11 (`WinGet` — [`packaging/winget/`](packaging/winget)):**
  ```powershell
  winget install --manifest .\packaging\winget
  ```

---

## Native Multi-Platform Workstation Gallery

### 1. Windows 11 Native Workstation (`Fluent WinUI 3 / C++20 + DirectX 12`)
Built strictly with **WinUI 3 / Windows App SDK 1.6** (`C++20` / `CppWinRT`), Windows 11 **`MicaBackdrop`**, native **`MenuBar`** + **`CommandBar`** (`Segoe Fluent Icons`), `AutoSuggestBox` stencil search, `Pivot` + `Expander` inspector, and **DirectX 12** (`ISwapChainPanelNative` over `vexio.h` C-ABI).

| Windows 11 Fluent Workstation | Docked ShapeSheet Split-View & Live `SETF` Formula Bar |
| :---: | :---: |
| ![Windows 11 WinUI 3 Workstation](docs/screenshots/windows-01-winui3-workstation.png) | ![Windows 11 WinUI 3 — BPMN 2.0 & Docked ShapeSheet Editor](docs/screenshots/windows-02-bpmn-shapesheet.png) |

---

### 2. macOS 15+ Native Workstation (`Swift 6 + Pure Apple HIG + Metal`)
Built strictly in **Swift 6** (`SwiftUI` + `AppKit`) following pure **Apple Human Interface Guidelines** (Keynote / OmniGraffle style): native macOS System Menu Bar, native unified `NSToolbar` with Finder document proxy icon, native sidebar `List` (`.listStyle(.sidebar)`), segmented right Inspector, docked tool rail & bottom status bar, `CAMetalLayer` **Metal** viewport rendering, Continuity/Handoff, and **`VexioQuickLookExtension`** (`.vsdx`, `.vssx`, `.vstx`, `.vsd`, `.drawio`).

| Light Aqua Native macOS Workstation | Dark Aqua, BPMN 2.0 Validation & Docked ShapeSheet |
| :---: | :---: |
| ![macOS 15 Swift 6 Native Workstation](docs/screenshots/macos-01-liquid-glass-workstation.png) | ![macOS 15 Swift 6 — Dark Mode BPMN 2.0 & ShapeSheet](docs/screenshots/macos-02-dark-bpmn-shapesheet.png) |

---

### 3. Android & Googlebook OS Native Workstation (`Kotlin + Jetpack Compose M3E + Vulkan JNI`)
Built strictly in **100% Native Kotlin** with **Jetpack Compose Material 3 Expressive**, **Compose Adaptive / Navigation 3** multi-pane desktop scaffolds, freeform multi-window support, USI low-latency stylus palm rejection, and **Vulkan NDK** (`libvexio_core.so` / `libvexio_jni.so`).

| Expanded 3-Pane Googlebook Workstation (Light M3E) | Dark M3E Workstation, `Σ` Formula Bar & BPMN 2.0 |
| :---: | :---: |
| ![Android & Googlebook OS — Material 3 Expressive 3-Pane Workstation](docs/screenshots/android-01-googlebook-workstation.png) | ![Android & Googlebook OS — Dark Mode Formula Bar & BPMN 2.0](docs/screenshots/android-02-dark-bpmn-shapesheet.png) |

---

## Complete Feature Matrix (`v0.9.8-beta`)

### 1. Lossless Visio, Legacy Binary, draw.io, Diagram-as-Code & Offline AutoCAD Interop
- **OpenXML Visio Packages (`vexio-vsdx`):** Lossless read/write for `.vsdx`, `.vssx`, `.vstx`, `.vsdm`, `.vssm`, and `.vstm`. Preserves unrecognized XML elements, custom OPC relationships, embedded raster/vector media, document metadata, themes/variants, master stencils, background pages, headers/footers, and `vbaProject.bin` streams across load → edit → save cycles.
- **Legacy Visio Binary & XML Formats (`vexio-vsd-legacy`):** Native OLE2 Compound File Binary reader/writer for legacy `.vsd`, `.vss`, and `.vst` (`Visio v5`–`v11`) plus DatadiagramML XML (`.vdx`), Visio Web Drawing (`.vdw`), and `.emf` / `.wmf` vector metafile import.
- **Full Bidirectional draw.io (`diagrams.net` / `mxGraph`) Support (`v0.9.6-beta`+):** Native 100% offline codec for multi-page **`.drawio`**, **`.dio`**, and **`.xml`** (`<mxfile>` & `<mxGraphModel>`, both uncompressed XML and raw-DEFLATE + Base64 compressed `<diagram>` streams), live **Import / Edit Diagram XML** studio & direct clipboard XML paste, embedded **`.drawio.svg`** (`content="..."`) and **`.drawio.png`** (`tEXt`/`zTXt`/`iTXt` `mxfile` metadata chunks) round-trip, and **draw.io `<mxlibrary>` Custom Stencil Packs**.
- **100% Offline AutoCAD `.dwg` & `.dxf` Engine (`vexio-cad`):** Native offline parser for `.dwg` (`AC1015` through `AC1032` R2018/R2024 Reed-Solomon + LZ77 decompression) and `.dxf`, plus binary **`.dwg`** (`AC1018`) and vector-accurate **`.dxf`** export with CAD layer visibility/lock/color mapping, `GUARD`-enforced architectural scale locking, and lossless CAD-to-ShapeSheet geometry conversion.
- **Bidirectional Mermaid, PlantUML & Graphviz DOT Interop:** Native zero-stub parsers, hierarchical Sugiyama rank layout, `subgraph` / `package` / `cluster_*` Container materialization, and clean round-trip exporters for **Mermaid** (`.mmd`, `.mermaid`), **PlantUML** (`.puml`, `.plantuml`), and **Graphviz DOT** (`.dot`, `.gv`).

### 2. 1:1 Reactive ShapeSheet Formula Engine (`vexio-shapesheet`)
- **238 Built-In ShapeSheet Functions:** Full Visio ShapeSheet formula parity across geometry/path introspection (`PATHLEN`, `SHAPELENGTH`, `AREA`, `POINTALONGPATH`, `TANGENTALONGPATH`, `NEARESTPOINTONPATH`, `DISTTOPATH`, `BOUNDINGBOXDIST`, `PTINPATH`), dynamic sheet references (`CONTAINERSHEETREF()!Cell`, `LISTSHEETREF()!Cell`, `CALLOUTTARGETREF()!Cell`, `CONNECTORSHEETREF(i)!Cell`), Smart-Shape Action triggers (`CALLTHIS`, `RUNMACRO`, `GOTOPAGE`, `OPENTEXTWIN`), trigonometry, statistics, formatting, coordinate transforms (`PAR`, `PNT`, `LOCTOPAR`, `PARTOLOC`, `INTERSECTX`, `INTERSECTY`, `GRAVITY`), cell indirection (`EVALCELL`, `SETF`, `SETATREF`, `SETATREFEXPR`, `DEPENDSON`), and elapsed duration arithmetic.
- **Canonical Visio Unit System & `GUARD(expr)` DAG:** Internal precision in canonical Visio units (`inches`, `radians`, `days`) with lossless display units (`mm`, `cm`, `m`, `in`, `ft`, `pt`, `pica`, `deg`, `rad`, `%`), cross-page references (`Pages[PageName]!Sheet.N!Cell`), incremental dirty-subgraph invalidation, and deterministic Visio error tokens (`#DIV/0!`, `#VALUE!`, `#NAME?`, `#REF!`).

### 3. Visio Authoring, AEC Walls/Dimensions & 33 Built-In Stencil Libraries
- **23 Precision Authoring Tools:** Pointer & marquee select, hand pan, dynamic connector, **Architectural Wall Tool** with auto-healing `L-Corner` miters & `T-Joins` plus parametric Door & Window Openings, **Associative Architectural Dimension Tool**, **Text Block Transform**, **Format Painter**, **Connection Point Tool**, straight line, arc, freeform curve, sub-shape vertex editor, geometric primitives, rich text box, stylus pen, highlighter, and ink eraser.
- **33 Built-In Offline `.vssx` Stencil Libraries (756+ Masters):** Core flowcharting, Microsoft 365 & Azure, AWS/GCP/OCI/Kubernetes/VMware, Palo Alto/Fortinet/Cisco/Rack/PDU/NAS, BPMN 2.0, CMMN 1.1 / DMN 1.3, UML 2.5, C4 / EIP, SysML / IDEF, Crow's Foot / Data Vault, Org Charts, Gantt / VSM, Floor Plans, IEEE/IEC Electrical, P&ID, IoT, and UI Wireframes — plus `"My Shapes"` custom `.vssx` stencil authoring.

### 4. Visio Plan 2 Enterprise Intelligence, Routing, Validation & Exports
- **Dynamic Connector Routing & 45 Canonical Arrowheads:** A\* orthogonal, curved, and straight obstacle-avoiding routing, configurable line jumps, static port glue, and dynamic walking glue.
- **Structural Diagram Validation:** Built-in rule engines for **BPMN 2.0**, **UML 2.5**, and **SharePoint / Workflow**.
- **Two-Way Data Linking, 13 Domain Wizards & Sandboxed VBA Automation:** Bidirectional `.xlsx`, `.csv`, `.sqlite`, and `.json` linking, Data Visualizer round-trip, Icon Sets, Data Bars, Color-by-Value Legends, `.xlsx` BOM Shape Reports, 13 domain wizards (`Calendar`, `PivotDiagram`, `Mind Map`, `Lean VSM`, `Fault Tree MOCUS`, `Gantt`, `Timeline`, `PERT`, `SQL DDL ⇄ ERD`, `Org Chart`, `42U Rack`, `Architectural Room`), Diagram Compare, and gas-metered Sandboxed VBA Studio.
- **Publication & Office Exports:** Archival **PDF/A**, vector **SVG**, PostScript **EPS**, AutoCAD **DXF / DWG**, **draw.io** (`.drawio` / `.xml`), high-DPI **PNG / JPEG**, standalone **HTML**, multi-page **Tiled Printing**, **Power Automate** (`.flow.json`), **Power BI** (`.pbi.json`), **PowerPoint** (`.pptx`), and **Word** (`.docx`).

---

## Monorepo Architecture

```text
vexio/
├── crates/
│   ├── vexio-shapesheet/       # Unit-aware cell/section store, formula AST, 238 functions & reactive DAG
│   ├── vexio-vsdx/             # Lossless OpenXML OPC codec (.vsdx, .vssx, .vstx, .vsdm, .vssm, .vstm)
│   ├── vexio-vsd-legacy/       # Legacy OLE2/CFB (.vsd, .vss, .vst), DatadiagramML (.vdx) & .vdw codecs
│   ├── vexio-cad/              # Offline .dwg/.dxf parser & exporter with CAD layer/scale locking
│   ├── vexio-render/           # wgpu pipeline (DirectX 12, Metal, Vulkan), lyon & R*-tree spatial index
│   └── vexio-core/             # ACID WAL, A* routing, draw.io interop, BPMN/UML rules, Data Linking & FFI
│       └── include/vexio.h     # Canonical C-ABI header consumed by C++20 (WinUI 3) & Swift 6 (macOS)
├── apps/
│   ├── windows/                # Native Windows 11 Fluent WinUI 3 (C++20 / CppWinRT) + DirectX 12 + MSIX
│   ├── macos/                  # Native macOS 15+ Pure Apple HIG (Swift 6 / AppKit + SwiftUI) + Metal + Quick Look
│   └── android-googlebook/     # Native Kotlin + Jetpack Compose Material 3 Expressive + Vulkan JNI
├── stencils/                   # 33 deterministic OpenXML .vssx stencil packs (756+ masters)
├── packaging/                  # Homebrew Cask & WinGet package manifests
└── .agents/rules/              # Architectural invariants & native platform HIG contracts
```

---

## Build, Test & Verification Commands

### 1. Rust Core Workspace Gate
```bash
RUSTFLAGS="-D warnings" cargo test --workspace
```

### 2. Regenerate Built-In `.vssx` Stencil Packs (33 Libraries / 756+ Masters)
```bash
cargo run -p vexio-core --example export_builtin_stencils
```

### 3. 50,000-Shape 120 FPS & Multi-Format Corpus Regression Suite
```bash
cargo test -p vexio-core --test corpus_and_50k_bench --release
```

### 4. Native Platform Builds
- **Windows 11 (`apps/windows` — Fluent WinUI 3 + DirectX 12 + MSIX):**
  ```powershell
  cargo build --release -p vexio-core --target x86_64-pc-windows-msvc
  cmake -S apps/windows -B apps/windows/build -G "Visual Studio 17 2022" -A x64 `
    -DVEXIO_AUTO_BUILD_RUST_CORE=OFF `
    -DVEXIO_RUST_TARGET_DIR="$PWD/target/x86_64-pc-windows-msvc"
  cmake --build apps/windows/build --config Release
  ```
- **macOS 15+ (`apps/macos` — Swift 6 Apple HIG + Metal + Quick Look):**
  ```bash
  cargo build --release -p vexio-core --target aarch64-apple-darwin
  cargo build --release -p vexio-core --target x86_64-apple-darwin
  mkdir -p target/universal/release
  lipo -create -output target/universal/release/libvexio_core.a \
    target/aarch64-apple-darwin/release/libvexio_core.a \
    target/x86_64-apple-darwin/release/libvexio_core.a
  swift build --package-path apps/macos -c release --arch arm64 --arch x86_64
  ```
- **Android & Googlebook OS (`apps/android-googlebook` — Kotlin + Compose M3E + Vulkan NDK):**
  ```bash
  cargo ndk --platform 29 -t arm64-v8a -t x86_64 \
    -o apps/android-googlebook/app/src/main/jniLibs \
    build --release -p vexio-core
  gradle -p apps/android-googlebook assembleRelease bundleRelease
  ```

---

## CI/CD Pipelines (`.github/workflows/`)

| Workflow | Trigger | Runner | Pipeline Scope |
| :--- | :--- | :--- | :--- |
| [`ci-rust-wasm.yml`](.github/workflows/ci-rust-wasm.yml) | `push`, `pull_request` | `ubuntu-latest` | `RUSTFLAGS="-D warnings" cargo test --workspace` + 50k 120 FPS benchmark & 33 `.vssx` stencil verification |
| [`release-windows-msix.yml`](.github/workflows/release-windows-msix.yml) | `v*` tags, `workflow_dispatch` | `windows-2022` | `x86_64` & `aarch64` MSVC `vexio-core`, Windows App SDK 1.6 Fluent WinUI 3 + DirectX 12 build, and signed MSIX GitHub Release packaging |
| [`release-macos-dmg.yml`](.github/workflows/release-macos-dmg.yml) | `v*` tags, `workflow_dispatch` | `macos-15` | Universal2 `lipo` `libvexio_core.a`, Swift 6 Apple HIG `VexioMacApp` + `VexioQuickLookExtension`, and `.dmg` GitHub Release packaging |
| [`release-android-googlebook.yml`](.github/workflows/release-android-googlebook.yml) | `v*` tags, `workflow_dispatch` | `ubuntu-latest` | Android NDK + `cargo-ndk` (`arm64-v8a`, `x86_64`) `libvexio_core.so` / `libvexio_jni.so`, unit tests, and Gradle `assembleRelease` & `bundleRelease` APK/AAB |
| [`capture-platform-screenshots.yml`](.github/workflows/capture-platform-screenshots.yml) | `workflow_dispatch` | `macos-15`, `windows-2022`, `ubuntu-latest` | Automated high-DPI screenshot generation across native macOS, Windows 11 WinUI 3, and Android/Googlebook Compose M3E |
