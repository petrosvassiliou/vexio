import AppKit
import SwiftUI

// MARK: - AppKit Auto-Select-All TextField for Double-Click Page & Canvas Inline Label Editing

public struct SelectAllInlineTextField: NSViewRepresentable {
    @Binding public var text: String
    public var placeholder: String
    public var fontFamily: String
    public var fontSize: CGFloat
    public var fontWeight: NSFont.Weight
    public var alignment: NSTextAlignment
    public var isCanvasInPlace: Bool
    public var onCommit: () -> Void
    public var onCancel: () -> Void

    public init(
        text: Binding<String>,
        placeholder: String = "",
        fontFamily: String = "",
        fontSize: CGFloat = 12.5,
        fontWeight: NSFont.Weight = .semibold,
        alignment: NSTextAlignment = .left,
        isCanvasInPlace: Bool = false,
        onCommit: @escaping () -> Void,
        onCancel: @escaping () -> Void
    ) {
        self._text = text
        self.placeholder = placeholder
        self.fontFamily = fontFamily
        self.fontSize = fontSize
        self.fontWeight = fontWeight
        self.alignment = alignment
        self.isCanvasInPlace = isCanvasInPlace
        self.onCommit = onCommit
        self.onCancel = onCancel
    }

    private func resolvedNSFont() -> NSFont {
        if !fontFamily.isEmpty, let custom = NSFont(name: fontFamily, size: fontSize) {
            return custom
        }
        return NSFont.systemFont(ofSize: fontSize, weight: fontWeight)
    }

    public func makeCoordinator() -> Coordinator {
        Coordinator(parent: self)
    }

    public func makeNSView(context: Context) -> NSTextField {
        let tf = NSTextField(string: text)
        tf.placeholderString = placeholder
        tf.font = resolvedNSFont()
        tf.alignment = alignment
        if isCanvasInPlace {
            tf.isBordered = false
            tf.drawsBackground = true
            tf.backgroundColor = NSColor.textBackgroundColor
            tf.focusRingType = .none
        } else {
            tf.isBordered = true
            tf.bezelStyle = .roundedBezel
            tf.focusRingType = .exterior
        }
        tf.delegate = context.coordinator
        DispatchQueue.main.async {
            tf.window?.makeFirstResponder(tf)
            tf.currentEditor()?.selectAll(nil)
        }
        return tf
    }

    public func updateNSView(_ nsView: NSTextField, context: Context) {
        nsView.alignment = alignment
        nsView.font = resolvedNSFont()
        if nsView.stringValue != text {
            nsView.stringValue = text
        }
    }

    public final class Coordinator: NSObject, NSTextFieldDelegate {
        var parent: SelectAllInlineTextField
        private var didFinish = false

        init(parent: SelectAllInlineTextField) {
            self.parent = parent
        }

        public func controlTextDidChange(_ obj: Notification) {
            guard let tf = obj.object as? NSTextField else { return }
            parent.text = tf.stringValue
        }

        public func control(_ control: NSControl, textView: NSTextView, doCommandBy commandSelector: Selector) -> Bool {
            if commandSelector == #selector(NSResponder.insertNewline(_:)) {
                didFinish = true
                parent.onCommit()
                return true
            } else if commandSelector == #selector(NSResponder.cancelOperation(_:)) {
                didFinish = true
                parent.onCancel()
                return true
            }
            return false
        }

        public func controlTextDidEndEditing(_ obj: Notification) {
            if !didFinish {
                didFinish = true
                parent.onCommit()
            }
        }
    }
}

// MARK: - Pure Apple HIG Unified NSToolbar (Keynote / OmniGraffle Native macOS Pattern)

public struct VexioNativeMacToolbarContent: ToolbarContent {
    @ObservedObject public var session: VexioDocumentSession
    @ObservedObject public var i18n: VexioLocalization
    @Binding public var isBackstagePresented: Bool

    public let undoManager: UndoManager?
    public let onRequestOpenFile: () -> Void
    public let onRequestSaveFile: () -> Void
    public let onRequestSaveAsFile: () -> Void
    public let onRequestImportStencil: () -> Void
    public let onRequestExport: (VexioExportFormat) -> Void
    public let onRequestDataVisualizerExport: () -> Void
    public let onRequestOffscreenPreview: () -> Void

    public init(
        session: VexioDocumentSession,
        i18n: VexioLocalization,
        isBackstagePresented: Binding<Bool>,
        undoManager: UndoManager?,
        onRequestOpenFile: @escaping () -> Void,
        onRequestSaveFile: @escaping () -> Void,
        onRequestSaveAsFile: @escaping () -> Void,
        onRequestImportStencil: @escaping () -> Void,
        onRequestExport: @escaping (VexioExportFormat) -> Void,
        onRequestDataVisualizerExport: @escaping () -> Void,
        onRequestOffscreenPreview: @escaping () -> Void
    ) {
        self.session = session
        self.i18n = i18n
        self._isBackstagePresented = isBackstagePresented
        self.undoManager = undoManager
        self.onRequestOpenFile = onRequestOpenFile
        self.onRequestSaveFile = onRequestSaveFile
        self.onRequestSaveAsFile = onRequestSaveAsFile
        self.onRequestImportStencil = onRequestImportStencil
        self.onRequestExport = onRequestExport
        self.onRequestDataVisualizerExport = onRequestDataVisualizerExport
        self.onRequestOffscreenPreview = onRequestOffscreenPreview
    }

    public var body: some ToolbarContent {
        // 1. Leading Sidebar Toggle (Apple HIG Standard)
        ToolbarItem(placement: .navigation) {
            Button {
                withAnimation(.snappy(duration: 0.2)) {
                    session.showStencilNavigator.toggle()
                }
            } label: {
                Label(i18n.t("stencils"), systemImage: "sidebar.left")
            }
            .help("Toggle Stencil Sidebar (⌥⌘1)")
        }

        // 2. Center-Leading Canvas Tool Group & Keynote/OmniGraffle Object Menus
        ToolbarItemGroup(placement: .principal) {
            ControlGroup {
                Button {
                    session.activeTool = .pointer
                } label: {
                    Label("Select", systemImage: "cursorarrow")
                }
                .help("Select Tool (⌘1)")

                Button {
                    session.activeTool = .connector
                } label: {
                    Label("Connect", systemImage: "point.topleft.down.curvedto.point.bottomright.up")
                }
                .help("Dynamic Connector Tool (⌘2)")

                Button {
                    session.activeTool = .text
                } label: {
                    Label("Text", systemImage: "character.textbox")
                }
                .help("Text Box Tool (⌘3)")

                Menu {
                    Button {
                        session.activeTool = .rectangle
                    } label: {
                        Label("Rectangle (⌘4)", systemImage: "rectangle")
                    }
                    Button {
                        session.activeTool = .roundedRect
                    } label: {
                        Label("Rounded Rectangle (⇧⌘4)", systemImage: "rectangle.roundedtop")
                    }
                    Button {
                        session.activeTool = .ellipse
                    } label: {
                        Label("Ellipse / Circle (⌘5)", systemImage: "oval")
                    }
                    Button {
                        session.activeTool = .diamond
                    } label: {
                        Label("Decision Diamond", systemImage: "diamond")
                    }
                    Button {
                        session.activeTool = .triangle
                    } label: {
                        Label("Triangle", systemImage: "triangle")
                    }
                    Button {
                        session.activeTool = .hexagon
                    } label: {
                        Label("Hexagon", systemImage: "hexagon")
                    }
                    Button {
                        session.activeTool = .star
                    } label: {
                        Label("Star", systemImage: "star")
                    }
                    Divider()
                    Button {
                        session.activeTool = .line
                    } label: {
                        Label("Straight Line", systemImage: "line.diagonal")
                    }
                    Button {
                        session.activeTool = .arc
                    } label: {
                        Label("Circular / Elliptical Arc", systemImage: "circle.bottomhalf.filled")
                    }
                    Button {
                        session.activeTool = .freeform
                    } label: {
                        Label("Freeform Curve (⌘6)", systemImage: "scribble")
                    }
                    Divider()
                    Button {
                        session.activeTool = .wall
                    } label: {
                        Label("Architectural Wall (⌃⇧W)", systemImage: "rectangle.split.3x1")
                    }
                    Button {
                        session.activeTool = .dimension
                    } label: {
                        Label("Associative Dimension (⌃⇧D)", systemImage: "ruler")
                    }
                    Button {
                        session.activeTool = .connectionPoint
                    } label: {
                        Label("Connection Point Tool (⌃⇧1)", systemImage: "plus.circle.dashed")
                    }
                    Button {
                        session.activeTool = .editVertices
                    } label: {
                        Label("Edit Sub-Shape Vertices", systemImage: "point.3.connected.trianglepath.dotted")
                    }
                    Divider()
                    Button {
                        session.activeTool = .ink
                    } label: {
                        Label("Markup Pen Ink", systemImage: "pencil.tip")
                    }
                    Button {
                        session.activeTool = .highlighter
                    } label: {
                        Label("Highlighter", systemImage: "highlighter")
                    }
                    Button {
                        session.activeTool = .inkEraser
                    } label: {
                        Label("Ink Eraser", systemImage: "eraser")
                    }
                } label: {
                    Label("Shape", systemImage: "square.on.circle")
                }
                .help("Drawing & Architectural Tools")
            }

            // Native Insert Menu (Keynote-style)
            Menu {
                Button {
                    session.addNewPage()
                } label: {
                    Label("New Page", systemImage: "doc.badge.plus")
                }
                Divider()
                Button {
                    session.insertContainerBox(undoManager: undoManager)
                } label: {
                    Label("Container", systemImage: "macwindow")
                }
                Button {
                    session.insertSwimlanePool(undoManager: undoManager)
                } label: {
                    Label("Cross-Functional Swimlanes", systemImage: "rectangle.split.1x2")
                }
                Button {
                    session.attachCalloutNote(undoManager: undoManager)
                } label: {
                    Label("Callout Annotation", systemImage: "bubble.left")
                }
                Button {
                    session.createSubprocessDrilldown(undoManager: undoManager)
                } label: {
                    Label("Subprocess Page Link", systemImage: "arrow.turn.down.right")
                }
                Menu("Title & Heading Presets") {
                    ForEach(VexioTextHeadingPreset.allCases) { preset in
                        Button(preset.displayName) {
                            session.applyOrInsertHeading(preset, forceInsert: true, undoManager: undoManager)
                        }
                    }
                }
                Divider()
                Menu("Associative Dimension") {
                    ForEach([
                        ("Aligned Length", "aligned"),
                        ("Horizontal Span", "horizontal"),
                        ("Vertical Span", "vertical"),
                        ("Angular (2 Shapes)", "angular"),
                        ("Radial (R)", "radial"),
                        ("Diameter (⌀)", "diameter"),
                    ], id: \.1) { lbl, slug in
                        Button(lbl) {
                            let fmt = i18n.unitPreference.isMetric ? "0 mm" : "0.00 in"
                            session.insertAssociativeDimensionOnSelection(
                                dimKind: slug,
                                unitFormat: slug == "angular" ? "0.0 deg" : fmt,
                                undoManager: undoManager
                            )
                        }
                    }
                }
                Menu("Door & Window Wall Opening") {
                    ForEach([
                        ("Single Door (90°)", "single_door", 0.75),
                        ("Double French Door", "double_door", 1.20),
                        ("Sliding Door", "sliding_door", 1.10),
                        ("Pocket Door", "pocket_door", 0.75),
                        ("Casement Window", "window", 0.95),
                        ("Cased Opening", "cased_opening", 0.85),
                    ], id: \.1) { lbl, slug, wIn in
                        Button(lbl) {
                            session.insertWallOpeningOnSelection(
                                openingKind: slug,
                                openingWidthIn: wIn,
                                undoManager: undoManager
                            )
                        }
                    }
                }
                Divider()
                Button {
                    NotificationCenter.default.post(name: .vexioOpenHyperlinkSheet, object: nil)
                } label: {
                    Label("Hyperlink & ScreenTip…", systemImage: "link")
                }
                Button {
                    NotificationCenter.default.post(name: .vexioOpenInsertFieldSheet, object: nil)
                } label: {
                    Label("Dynamic Formula Field…", systemImage: "number.square")
                }
                Button {
                    NotificationCenter.default.post(name: .vexioOpenDomainWizardsSheet, object: "gantt")
                } label: {
                    Label("Enterprise Diagram Wizards…", systemImage: "wand.and.stars")
                }
                Divider()
                Button {
                    NotificationCenter.default.post(name: .vexioOpenStencilCatalogSheet, object: nil)
                } label: {
                    Label("Official Stencil Catalog…", systemImage: "icloud.and.arrow.down")
                }
                Button {
                    onRequestImportStencil()
                } label: {
                    Label("Import Stencil (.vssx / draw.io .xml)…", systemImage: "folder.badge.plus")
                }
            } label: {
                Label("Insert", systemImage: "plus.square.on.square")
            }
            .help("Insert Pages, Containers, Swimlanes, Dimensions, Wizards & Stencils")

            // Native Arrange Menu (OmniGraffle / Keynote style)
            Menu {
                Menu("Align Shapes") {
                    Button("Align Left") { session.alignSelectedShapes(mode: "left", undoManager: undoManager) }
                    Button("Align Center") { session.alignSelectedShapes(mode: "center", undoManager: undoManager) }
                    Button("Align Right") { session.alignSelectedShapes(mode: "right", undoManager: undoManager) }
                    Divider()
                    Button("Align Top") { session.alignSelectedShapes(mode: "top", undoManager: undoManager) }
                    Button("Align Middle") { session.alignSelectedShapes(mode: "middle", undoManager: undoManager) }
                    Button("Align Bottom") { session.alignSelectedShapes(mode: "bottom", undoManager: undoManager) }
                }
                Menu("Distribute Shapes") {
                    Button("Distribute Horizontally") { session.distributeSelectedShapes(axis: "horizontal", undoManager: undoManager) }
                    Button("Distribute Vertically") { session.distributeSelectedShapes(axis: "vertical", undoManager: undoManager) }
                }
                Divider()
                Button("Bring to Front") { session.reorderSelectedShapes(mode: "front", undoManager: undoManager) }
                Button("Send to Back") { session.reorderSelectedShapes(mode: "back", undoManager: undoManager) }
                Divider()
                Button("Group (⌘G)") { session.groupSelectedShapes(undoManager: undoManager) }
                    .disabled(!session.canGroupSelectedShapes)
                Button("Ungroup (⇧⌘G)") { session.ungroupSelectedShapes(undoManager: undoManager) }
                    .disabled(!session.canUngroupSelectedShapes)
                Divider()
                Button("Rotate 90° Counter-Clockwise") { session.rotateOrFlipSelectedShapes(deltaDegrees: 90.0, undoManager: undoManager) }
                Button("Rotate 90° Clockwise") { session.rotateOrFlipSelectedShapes(deltaDegrees: -90.0, undoManager: undoManager) }
                Button("Flip Horizontal") { session.rotateOrFlipSelectedShapes(toggleFlipX: true, undoManager: undoManager) }
                Button("Flip Vertical") { session.rotateOrFlipSelectedShapes(toggleFlipY: true, undoManager: undoManager) }
                Divider()
                Menu("Boolean Shape Operations") {
                    ForEach(VexioBooleanOperation.allCases) { op in
                        Button(op.displayName) {
                            session.applyBooleanOperation(op, undoManager: undoManager)
                        }
                    }
                }
            } label: {
                Label("Arrange", systemImage: "square.3.layers.3d")
            }
            .help("Align, Distribute, Order, Group, Rotate & Combine Shapes")

            // Native Layout & Theme Menu
            Menu {
                Menu("Auto-Layout Page") {
                    ForEach(AutoLayoutPreset.allCases) { preset in
                        Button(preset.rawValue) {
                            session.applyAutoLayout(preset, undoManager: undoManager)
                        }
                    }
                }
                Menu("Connector Routing") {
                    ForEach(ConnectorRoutingStyle.allCases) { style in
                        Button(style.rawValue) {
                            session.setConnectorRoutingStyle(style, undoManager: undoManager)
                        }
                    }
                    Divider()
                    Button("Reset Selected Connector Route") {
                        session.resetSelectedConnectorRouting(undoManager: undoManager)
                    }
                }
                Divider()
                Menu("Diagram Theme") {
                    ForEach(VexioThemePreset.allCases) { theme in
                        Button(theme.displayName) {
                            session.applyThemeAndVariant(themeSlug: theme.rawValue, variantIndex: 0, undoManager: undoManager)
                        }
                    }
                }
                Menu("Borders & Title Blocks") {
                    ForEach(VexioBorderTitleStyle.allCases.filter { $0 != .none }) { style in
                        Button(style.displayName) {
                            session.applyBordersAndTitles(style: style, undoManager: undoManager)
                        }
                    }
                    Divider()
                    Button("Customize Title Block…") {
                        NotificationCenter.default.post(name: .vexioOpenBordersAndTitlesSheet, object: nil)
                    }
                    Button("Remove Border & Title") {
                        session.applyBordersAndTitles(style: .none, undoManager: undoManager)
                    }
                }
                Divider()
                Button("Page Setup… (⇧⌘P)") {
                    NotificationCenter.default.post(name: .vexioOpenPageSetupSheet, object: session.activePageId)
                }
                Button("AutoCAD Scale & Layers…") {
                    NotificationCenter.default.post(name: .vexioOpenCadToolsSheet, object: nil)
                }
            } label: {
                Label("Layout", systemImage: "wand.and.stars")
            }
            .help("Auto-Layout, Connector Routing, Themes & Page Setup")

            // Native Data, Validation & Review Menu
            Menu {
                Button("Link External Data (.xlsx / .csv / .sqlite)…") {
                    session.presentImportExternalDataModal(undoManager: undoManager)
                }
                Button("Refresh External Data") {
                    session.refreshExternalDataSources(undoManager: undoManager)
                }
                Button("Two-Way Writeback…") {
                    session.presentTwoWayWritebackModal(recordsetId: 0, undoManager: undoManager)
                }
                Divider()
                Toggle("Show Live Data Graphics", isOn: Binding(
                    get: { session.dataGraphicConfig.isEnabled },
                    set: { enabled in
                        session.dataGraphicConfig.isEnabled = enabled
                        session.commitDataGraphicConfig(undoManager: undoManager)
                    }
                ))
                Button("Insert / Update Page Legend") {
                    session.dataGraphicConfig.showLegendOnPage = true
                    session.insertOrRefreshPageLegend(undoManager: undoManager)
                }
                Button("Bill of Materials (BOM) Report…") {
                    session.presentBomReportExportModal()
                }
                Divider()
                Menu("Validate Diagram Rules") {
                    ForEach(ValidationStandardKind.allCases) { std in
                        Button("Validate \(std.rawValue)") {
                            session.runDiagramValidation(standard: std)
                        }
                    }
                }
                Divider()
                Button("Review Comments…") {
                    NotificationCenter.default.post(name: .vexioOpenCommentsSheet, object: nil)
                }
                Button("Presentation Slide Snippets…") {
                    NotificationCenter.default.post(name: .vexioOpenSlideSnippetsSheet, object: nil)
                }
                Button("VBA Macro Studio…") {
                    NotificationCenter.default.post(name: .vexioOpenVbaStudioSheet, object: nil)
                }
            } label: {
                Label("Data & Rules", systemImage: "chart.bar.doc.horizontal")
            }
            .help("External Data Linking, Data Graphics, Validation & Review")

            // 1-Click draw.io XML / Diagram-as-Code Studio Button
            Button {
                NotificationCenter.default.post(name: .vexioOpenMarkupStudioSheet, object: nil)
            } label: {
                Label("draw.io / XML", systemImage: "chevron.left.forwardslash.chevron.right")
            }
            .help("Import or Edit draw.io XML, Mermaid, PlantUML & Graphviz DOT (⌥⌘M)")
        }

        // 3. Trailing Primary Actions (Export/Share, ShapeSheet Toggle, Inspector Toggle)
        ToolbarItemGroup(placement: .primaryAction) {
            Button {
                NotificationCenter.default.post(name: .vexioOpenFindReplaceSheet, object: nil)
            } label: {
                Label("Find", systemImage: "magnifyingglass")
            }
            .help("Find & Replace Text or Shape Data (⌘F)")

            Button {
                withAnimation(.snappy(duration: 0.2)) {
                    session.showShapeSheetDrawer.toggle()
                }
            } label: {
                Label("ShapeSheet", systemImage: "function")
            }
            .help("Toggle ShapeSheet Formula Editor (⌥⌘S)")

            Menu {
                ForEach(VexioExportFormat.allCases) { fmt in
                    Button(fmt.displayName) {
                        onRequestExport(fmt)
                    }
                }
                Divider()
                Button("Export Data Visualizer Workbook (.xlsx)…") {
                    onRequestDataVisualizerExport()
                }
                Button("High-DPI Render Preview…") {
                    onRequestOffscreenPreview()
                }
            } label: {
                Label("Export", systemImage: "square.and.arrow.up")
            }
            .help("Export Diagram (.vsdx, .drawio, .xml, .pdf, .svg, .png, .dwg, .dxf, .pptx)")

            Button {
                withAnimation(.snappy(duration: 0.2)) {
                    session.showInspectorSidebar.toggle()
                }
            } label: {
                Label("Inspector", systemImage: "sidebar.right")
            }
            .help("Toggle Format & Shape Data Inspector (⌥⌘2)")
        }
    }
}
