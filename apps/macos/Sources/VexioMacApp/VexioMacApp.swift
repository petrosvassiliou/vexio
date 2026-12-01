import AppKit
import SwiftUI

// MARK: - Native AppKit Lifecycle Delegate (NSDocument Tabbing, Metal & Continuity Handoff)

// MARK: - Native Unsaved Changes Save / Don't Save / Cancel Coordinator (App Quit & Window Close)

@MainActor
public enum VexioUnsavedChangesCoordinator {
    public static func runSavePanel(
        for session: VexioDocumentSession,
        attachedTo window: NSWindow?,
        completion: @escaping @MainActor (Bool) -> Void
    ) {
        if let existingURL = session.currentFileURL {
            do {
                try session.saveToURL(existingURL)
                completion(true)
            } catch {
                session.statusMessage = error.localizedDescription
                completion(false)
            }
            return
        }

        let i18n = VexioLocalization.shared
        let panel = NSSavePanel()
        panel.title = i18n.t("saveAs")
        let formats: [(label: String, ext: String)] = [
            ("Visio Drawing (.vsdx)", "vsdx"),
            ("draw.io Diagram (.drawio)", "drawio"),
            ("draw.io Uncompressed XML (.xml)", "xml"),
            ("draw.io Editable Vector SVG (.drawio.svg)", "drawio.svg"),
            ("draw.io Editable Image PNG (.drawio.png)", "drawio.png"),
            ("Visio Stencil (.vssx)", "vssx"),
            ("Visio Template (.vstx)", "vstx"),
            ("Visio Legacy Binary (.vsd)", "vsd"),
            ("Visio XML Drawing (.vdx)", "vdx"),
            ("AutoCAD Drawing Exchange (.dxf)", "dxf"),
            ("Vector PDF Document (.pdf)", "pdf"),
            ("Scalable Vector Graphics (.svg)", "svg"),
            ("PNG Image (.png)", "png"),
        ]
        let popup = NSPopUpButton(frame: NSRect(x: 0, y: 0, width: 260, height: 26), pullsDown: false)
        for item in formats {
            popup.addItem(withTitle: item.label)
        }
        let accessory = NSStackView()
        accessory.orientation = .horizontal
        accessory.spacing = 8
        accessory.edgeInsets = NSEdgeInsets(top: 8, left: 12, bottom: 8, right: 12)
        let fmtLabel = NSTextField(labelWithString: "Format:")
        fmtLabel.font = NSFont.systemFont(ofSize: 12, weight: .medium)
        accessory.addArrangedSubview(fmtLabel)
        accessory.addArrangedSubview(popup)
        panel.accessoryView = accessory
        panel.nameFieldStringValue = "\(session.documentTitle).vsdx"
        panel.canCreateDirectories = true
        panel.isExtensionHidden = false

        let handleSaveResponse: @MainActor (NSApplication.ModalResponse) -> Void = { response in
            guard response == .OK, var chosenURL = panel.url else {
                completion(false)
                return
            }
            let idx = max(0, min(popup.indexOfSelectedItem, formats.count - 1))
            let chosenExt = formats[idx].ext
            if chosenURL.pathExtension.lowercased() != chosenExt {
                chosenURL = chosenURL.deletingPathExtension().appendingPathExtension(chosenExt)
            }
            do {
                try session.saveToURL(chosenURL)
                completion(true)
            } catch {
                session.statusMessage = error.localizedDescription
                completion(false)
            }
        }

        if let hostWindow = window, hostWindow.isVisible {
            panel.beginSheetModal(for: hostWindow) { response in
                Task { @MainActor in
                    handleSaveResponse(response)
                }
            }
        } else {
            let response = panel.runModal()
            handleSaveResponse(response)
        }
    }

    public static func promptSaveChanges(
        for session: VexioDocumentSession,
        attachedTo window: NSWindow?,
        completion: @escaping @MainActor (_ shouldProceed: Bool) -> Void
    ) {
        let i18n = VexioLocalization.shared
        let alert = NSAlert()
        alert.alertStyle = .warning
        let titleFmt = i18n.t("unsavedPromptTitle")
        alert.messageText = titleFmt.replacingOccurrences(of: "%@", with: session.documentTitle)
        alert.informativeText = i18n.t("unsavedPromptMessage")

        let saveBtn = alert.addButton(withTitle: i18n.t("saveFile"))
        saveBtn.keyEquivalent = "\r"

        let cancelBtn = alert.addButton(withTitle: i18n.t("cancel"))
        cancelBtn.keyEquivalent = "\u{1b}"

        let dontSaveBtn = alert.addButton(withTitle: i18n.t("dontSave"))
        dontSaveBtn.keyEquivalent = "d"
        dontSaveBtn.keyEquivalentModifierMask = [.command]
        dontSaveBtn.hasDestructiveAction = true

        let handleAlertResponse: @MainActor (NSApplication.ModalResponse) -> Void = { response in
            switch response {
            case .alertFirstButtonReturn:
                runSavePanel(for: session, attachedTo: window) { didSave in
                    completion(didSave)
                }
            case .alertThirdButtonReturn:
                // Don't Save — proceed with closing/quitting
                completion(true)
            default:
                // Cancel
                completion(false)
            }
        }

        if let hostWindow = window, hostWindow.isVisible {
            hostWindow.makeKeyAndOrderFront(nil)
            alert.beginSheetModal(for: hostWindow) { response in
                Task { @MainActor in
                    handleAlertResponse(response)
                }
            }
        } else {
            NSApp.activate(ignoringOtherApps: true)
            let response = alert.runModal()
            handleAlertResponse(response)
        }
    }

    public static func confirmIfDirty(
        for session: VexioDocumentSession,
        attachedTo window: NSWindow?,
        completion: @escaping @MainActor (_ shouldProceed: Bool) -> Void
    ) {
        let targetWindow = window ?? NSApp.keyWindow ?? NSApp.mainWindow ?? NSApp.windows.first(where: { $0.isVisible })
        targetWindow?.makeFirstResponder(nil)
        guard session.checkHasUnsavedChangesLive() else {
            completion(true)
            return
        }
        promptSaveChanges(for: session, attachedTo: targetWindow, completion: completion)
    }
}

@MainActor
public final class VexioAppDelegate: NSObject, NSApplicationDelegate {
    public var pendingExternalURL: URL?
    public var isConfirmedForceTerminating: Bool = false

    private struct WeakSessionEntry {
        weak var session: VexioDocumentSession?
        weak var window: NSWindow?
        weak var closeHandler: AnyObject?
        var requestCloseClosure: (@MainActor () -> Void)?
    }

    private var trackedSessions: [ObjectIdentifier: WeakSessionEntry] = [:]

    public func registerSession(
        _ session: VexioDocumentSession,
        window: NSWindow?,
        closeHandler: AnyObject? = nil,
        requestCloseClosure: (@MainActor () -> Void)? = nil
    ) {
        trackedSessions[ObjectIdentifier(session)] = WeakSessionEntry(
            session: session,
            window: window,
            closeHandler: closeHandler,
            requestCloseClosure: requestCloseClosure
        )
    }

    public func unregisterSession(_ session: VexioDocumentSession) {
        trackedSessions.removeValue(forKey: ObjectIdentifier(session))
    }

    public func requestCloseWindow(_ targetWindow: NSWindow?) {
        let resolvedWindow = targetWindow ?? NSApp.keyWindow ?? NSApp.mainWindow ?? NSApp.windows.first(where: { $0.isVisible })
        guard let win = resolvedWindow else { return }
        if let entry = trackedSessions.values.first(where: { $0.window === win }),
           let closure = entry.requestCloseClosure {
            closure()
            return
        }
        if let entry = trackedSessions.values.first(where: { $0.session != nil }),
           let session = entry.session {
            VexioUnsavedChangesCoordinator.confirmIfDirty(for: session, attachedTo: win) { shouldClose in
                guard shouldClose else { return }
                win.close()
            }
            return
        }
        win.performClose(nil)
    }

    public func applicationDidFinishLaunching(_ notification: Notification) {
        NSWindow.allowsAutomaticWindowTabbing = true
        let savedAppearance = UserDefaults.standard.string(forKey: "vexio.appearanceMode") ?? "light"
        switch savedAppearance {
        case "dark":
            NSApp.appearance = NSAppearance(named: .darkAqua)
        case "system":
            NSApp.appearance = nil
        default:
            NSApp.appearance = NSAppearance(named: .aqua)
        }
    }

    public func applicationShouldOpenUntitledFile(_ sender: NSApplication) -> Bool {
        // Prevent macOS from popping up an external system NSOpenPanel before our in-app window appears!
        false
    }

    public func applicationShouldTerminateAfterLastWindowClosed(_ sender: NSApplication) -> Bool {
        false
    }

    public func applicationShouldTerminate(_ sender: NSApplication) -> NSApplication.TerminateReply {
        if isConfirmedForceTerminating {
            return .terminateNow
        }
        for window in NSApp.windows {
            window.makeFirstResponder(nil)
        }
        trackedSessions = trackedSessions.filter { $0.value.session != nil }
        let dirtyQueue: [(VexioDocumentSession, NSWindow?)] = trackedSessions.values.compactMap { entry in
            guard let s = entry.session, s.checkHasUnsavedChangesLive() else { return nil }
            let win = entry.window ?? NSApp.keyWindow ?? NSApp.mainWindow ?? NSApp.windows.first(where: { $0.isVisible })
            return (s, win)
        }
        guard !dirtyQueue.isEmpty else {
            return .terminateNow
        }

        confirmDirtyQueueForTermination(dirtyQueue, index: 0)
        return .terminateLater
    }

    private func confirmDirtyQueueForTermination(
        _ queue: [(VexioDocumentSession, NSWindow?)],
        index: Int
    ) {
        guard index < queue.count else {
            isConfirmedForceTerminating = true
            NSApp.reply(toApplicationShouldTerminate: true)
            return
        }
        let (session, win) = queue[index]
        guard session.checkHasUnsavedChangesLive() else {
            confirmDirtyQueueForTermination(queue, index: index + 1)
            return
        }
        let hostWin = win ?? NSApp.keyWindow ?? NSApp.mainWindow ?? NSApp.windows.first(where: { $0.isVisible })
        VexioUnsavedChangesCoordinator.promptSaveChanges(for: session, attachedTo: hostWin) { [weak self] shouldProceed in
            guard let self else {
                NSApp.reply(toApplicationShouldTerminate: shouldProceed)
                return
            }
            if shouldProceed {
                self.confirmDirtyQueueForTermination(queue, index: index + 1)
            } else {
                NSApp.reply(toApplicationShouldTerminate: false)
            }
        }
    }

    public func application(_ application: NSApplication, open urls: [URL]) {
        guard let first = urls.first else { return }
        pendingExternalURL = first
        NotificationCenter.default.post(name: .vexioOpenExternalURL, object: first)
    }

    public func application(
        _ application: NSApplication,
        continue userActivity: NSUserActivity,
        restorationHandler: @escaping ([any NSUserActivityRestoring]) -> Void
    ) -> Bool {
        guard userActivity.activityType == VexioDocumentSession.continuityEditingActivityType else {
            return false
        }
        if let urlString = userActivity.userInfo?["fileURLString"] as? String,
           let documentURL = URL(string: urlString),
           FileManager.default.fileExists(atPath: documentURL.path) {
            NotificationCenter.default.post(name: .vexioOpenExternalURL, object: documentURL)
        }
        return true
    }
}

private struct VexioMainWindowHostView: View {
    @StateObject private var session = VexioDocumentSession()
    @State private var initialURL: URL? = nil

    var body: some View {
        VexioWorkspaceView(session: session, fileURL: initialURL)
            .onAppear {
                if let delegate = NSApp.delegate as? VexioAppDelegate,
                   let launchURL = delegate.pendingExternalURL {
                    delegate.pendingExternalURL = nil
                    session.openLocalFile(from: launchURL)
                }
            }
            .onOpenURL { url in
                session.openLocalFile(from: url)
            }
            .onReceive(NotificationCenter.default.publisher(for: .vexioOpenExternalURL)) { note in
                if let url = note.object as? URL {
                    session.openLocalFile(from: url)
                }
            }
    }
}

// MARK: - Vexio macOS Native Application Entry Point

@main
public struct VexioMacApp: App {
    @NSApplicationDelegateAdaptor(VexioAppDelegate.self) private var appDelegate
    @AppStorage("vexio.appearanceMode") private var appearanceMode: String = "light"

    public init() {}

    private var resolvedColorScheme: ColorScheme? {
        switch appearanceMode {
        case "dark": return .dark
        case "system": return nil
        default: return .light
        }
    }

    public var body: some Scene {
        WindowGroup("Vexio") {
            VexioMainWindowHostView()
                .preferredColorScheme(resolvedColorScheme)
        }
        .windowToolbarStyle(.unified(showsTitle: true))
        .defaultSize(width: 1440, height: 900)
        .windowResizability(.contentMinSize)
        .commands {
            SidebarCommands()
            ToolbarCommands()
            VexioGlobalMenuCommands()
        }
    }
}

// MARK: - Global macOS Menu Bar Commands & Shortcuts (Indexed by macOS Help Search)

public struct VexioGlobalMenuCommands: Commands {
    @FocusedValue(\.vexioDocumentSession) private var session

    public init() {}

    public var body: some Commands {
        // App Menu: Check for Updates… (Fixes Remark #8)
        CommandGroup(after: .appInfo) {
            Button("Check for Updates…") {
                Task { @MainActor in
                    await VexioUpdateManager.shared.checkForUpdates(userInitiated: true)
                }
            }
        }

        // File Menu: In-App New / Open / Stencils / Page Setup / Save / Export
        CommandGroup(replacing: .newItem) {
            Button("New / Startup Hub…") {
                NotificationCenter.default.post(name: .vexioShowFileBackstage, object: nil)
            }
            .keyboardShortcut("n", modifiers: [.command])

            Button("Open Diagram, draw.io, or CAD File…") {
                NotificationCenter.default.post(name: .vexioOpenFileSheet, object: nil)
            }
            .keyboardShortcut("o", modifiers: [.command])

            Button("Import / Edit draw.io XML…") {
                NotificationCenter.default.post(name: .vexioOpenMarkupStudioSheet, object: nil)
            }
            .keyboardShortcut("m", modifiers: [.command, .option])

            Divider()

            Button("Import Stencil (.vssx / .vss / draw.io .xml)…") {
                NotificationCenter.default.post(name: .vexioImportStencilSheet, object: nil)
            }
            .keyboardShortcut("i", modifiers: [.command, .shift])

            Button("Official & Enterprise Stencil Catalog…") {
                NotificationCenter.default.post(name: .vexioOpenStencilCatalogSheet, object: nil)
            }

            Divider()

            Button("Page Setup…") {
                NotificationCenter.default.post(name: .vexioOpenPageSetupSheet, object: nil)
            }
            .keyboardShortcut("p", modifiers: [.command, .shift])

            Divider()

            Button("Save") {
                NotificationCenter.default.post(name: .vexioSaveFileSheet, object: nil)
            }
            .keyboardShortcut("s", modifiers: [.command])

            Button("Save As…") {
                NotificationCenter.default.post(name: .vexioSaveAsFileSheet, object: nil)
            }
            .keyboardShortcut("s", modifiers: [.command, .shift])

            Menu("Export") {
                ForEach(VexioExportFormat.allCases) { fmt in
                    Button(fmt.displayName) {
                        NotificationCenter.default.post(name: .vexioExportFormatRequested, object: fmt.rawValue)
                    }
                }
            }

            Divider()

            Button("Close Window") {
                (NSApp.delegate as? VexioAppDelegate)?.requestCloseWindow(NSApp.keyWindow)
            }
            .keyboardShortcut("w", modifiers: [.command])
        }

        // Insert Menu (Apple HIG Keynote / OmniGraffle Standard)
        CommandMenu("Insert") {
            Button("New Page") {
                session?.addNewPage()
            }
            .keyboardShortcut("n", modifiers: [.command, .shift])
            .disabled(session == nil)

            Divider()

            Button("Text Box") {
                session?.insertTextBoxAndBeginEditing(atCanvasInches: CGPoint(x: 4.5, y: 4.5), undoManager: NSApp.keyWindow?.undoManager)
            }
            .disabled(session == nil)

            Button("Container") {
                session?.insertContainerBox(undoManager: NSApp.keyWindow?.undoManager)
            }
            .disabled(session == nil)

            Button("Cross-Functional Swimlanes") {
                session?.insertSwimlanePool(undoManager: NSApp.keyWindow?.undoManager)
            }
            .disabled(session == nil)

            Button("Callout Annotation") {
                session?.attachCalloutNote(undoManager: NSApp.keyWindow?.undoManager)
            }
            .disabled(session == nil)

            Button("Subprocess Drill-Down Page") {
                session?.createSubprocessDrilldown(undoManager: NSApp.keyWindow?.undoManager)
            }
            .disabled(session == nil)

            Divider()

            Button("Hyperlink & ScreenTip…") {
                NotificationCenter.default.post(name: .vexioOpenHyperlinkSheet, object: nil)
            }
            .keyboardShortcut("k", modifiers: [.command])
            .disabled(session == nil)

            Button("Dynamic ShapeSheet Field…") {
                NotificationCenter.default.post(name: .vexioOpenInsertFieldSheet, object: nil)
            }
            .disabled(session == nil)

            Button("Enterprise Diagram Wizards…") {
                NotificationCenter.default.post(name: .vexioOpenDomainWizardsSheet, object: "gantt")
            }
            .disabled(session == nil)
        }

        // Format Menu: Native OS Font & Color Panels + Rich Text Formatting Shortcuts
        CommandMenu("Format") {
            Button("Show OS Fonts…") {
                NSFontManager.shared.orderFrontFontPanel(nil)
            }
            .keyboardShortcut("t", modifiers: [.command])

            Button("Show OS Colors…") {
                NSColorPanel.shared.orderFront(nil)
            }
            .keyboardShortcut("c", modifiers: [.command, .shift])

            Divider()

            Menu("Text Headings & Titles") {
                ForEach(VexioTextHeadingPreset.allCases) { preset in
                    Button(preset.displayName) {
                        session?.applyOrInsertHeading(preset, forceInsert: false, undoManager: NSApp.keyWindow?.undoManager)
                    }
                }
                Divider()
                Button("Borders & Titles…") {
                    NotificationCenter.default.post(name: .vexioOpenBordersAndTitlesSheet, object: nil)
                }
                Divider()
                Button("draw.io XML / Mermaid / PlantUML / DOT Studio…") {
                    NotificationCenter.default.post(name: .vexioOpenMarkupStudioSheet, object: nil)
                }
                Button("Presentation Mode & Slide Snippets…") {
                    NotificationCenter.default.post(name: .vexioOpenSlideSnippetsSheet, object: nil)
                }
                .keyboardShortcut("p", modifiers: [.command, .option])
                Button("VBA Macro Automation Studio…") {
                    NotificationCenter.default.post(name: .vexioOpenVbaStudioSheet, object: nil)
                }
                .keyboardShortcut("v", modifiers: [.command, .option])
                Button("Hyperlink & ScreenTip…") {
                    NotificationCenter.default.post(name: .vexioOpenHyperlinkSheet, object: nil)
                }
                .keyboardShortcut("k", modifiers: [.command])
                Button("Enterprise Diagram Wizards…") {
                    NotificationCenter.default.post(name: .vexioOpenDomainWizardsSheet, object: "gantt")
                }
                Button("AutoCAD Scale Lock & Layer Convert…") {
                    NotificationCenter.default.post(name: .vexioOpenCadToolsSheet, object: nil)
                }
            }
            .disabled(session == nil)

            Divider()

            Button("Bold") {
                session?.applyTextStyle(toggleStyleMask: 1, undoManager: NSApp.keyWindow?.undoManager)
            }
            .keyboardShortcut("b", modifiers: [.command])
            .disabled(session == nil)

            Button("Italic") {
                session?.applyTextStyle(toggleStyleMask: 2, undoManager: NSApp.keyWindow?.undoManager)
            }
            .keyboardShortcut("i", modifiers: [.command])
            .disabled(session == nil)

            Button("Underline") {
                session?.applyTextStyle(toggleStyleMask: 4, undoManager: NSApp.keyWindow?.undoManager)
            }
            .keyboardShortcut("u", modifiers: [.command])
            .disabled(session == nil)

            Divider()

            Button("Align Left") {
                session?.applyTextStyle(horizAlign: 0, undoManager: NSApp.keyWindow?.undoManager)
            }
            .disabled(session == nil)

            Button("Align Center") {
                session?.applyTextStyle(horizAlign: 1, undoManager: NSApp.keyWindow?.undoManager)
            }
            .disabled(session == nil)

            Button("Align Right") {
                session?.applyTextStyle(horizAlign: 2, undoManager: NSApp.keyWindow?.undoManager)
            }
            .disabled(session == nil)
            Divider()

            Button("Group Shapes") {
                session?.groupSelectedShapes(undoManager: NSApp.keyWindow?.undoManager)
            }
            .keyboardShortcut("g", modifiers: [.command])
            .disabled(!(session?.canGroupSelectedShapes ?? false))

            Button("Ungroup Shapes") {
                session?.ungroupSelectedShapes(undoManager: NSApp.keyWindow?.undoManager)
            }
            .keyboardShortcut("g", modifiers: [.command, .shift])
            .disabled(!(session?.canUngroupSelectedShapes ?? false))

            Menu("Align Shapes") {
                Button("Align Left") { session?.alignSelectedShapes(mode: "left", undoManager: NSApp.keyWindow?.undoManager) }
                Button("Align Center") { session?.alignSelectedShapes(mode: "center", undoManager: NSApp.keyWindow?.undoManager) }
                Button("Align Right") { session?.alignSelectedShapes(mode: "right", undoManager: NSApp.keyWindow?.undoManager) }
                Divider()
                Button("Align Top") { session?.alignSelectedShapes(mode: "top", undoManager: NSApp.keyWindow?.undoManager) }
                Button("Align Middle") { session?.alignSelectedShapes(mode: "middle", undoManager: NSApp.keyWindow?.undoManager) }
                Button("Align Bottom") { session?.alignSelectedShapes(mode: "bottom", undoManager: NSApp.keyWindow?.undoManager) }
            }
            .disabled(session == nil)

            Menu("Distribute Shapes") {
                Button("Distribute Horizontally") { session?.distributeSelectedShapes(axis: "horizontal", undoManager: NSApp.keyWindow?.undoManager) }
                Button("Distribute Vertically") { session?.distributeSelectedShapes(axis: "vertical", undoManager: NSApp.keyWindow?.undoManager) }
            }
            .disabled(session == nil)
        }

        // Deterministic Journal Undo / Redo
        CommandGroup(replacing: .undoRedo) {
            Button("Undo") {
                session?.performUndo(undoManager: NSApp.keyWindow?.undoManager)
            }
            .keyboardShortcut("z", modifiers: [.command])
            .disabled(session == nil)

            Button("Redo") {
                session?.performRedo(undoManager: NSApp.keyWindow?.undoManager)
            }
            .keyboardShortcut("z", modifiers: [.command, .shift])
            .disabled(session == nil)
        }

        // Workspace Panels & Viewport Zoom
        CommandGroup(after: .sidebar) {
            Divider()

            Button(session?.smartGuidesEnabled == false ? "Enable Smart Guides" : "Disable Smart Guides") {
                session?.smartGuidesEnabled.toggle()
            }
            .disabled(session == nil)

            Button(session?.showStencilNavigator == true ? "Hide Stencil Navigator" : "Show Stencil Navigator") {
                withAnimation(LiquidGlassPhysics.standardSpring) {
                    session?.showStencilNavigator.toggle()
                }
            }
            .keyboardShortcut("1", modifiers: [.command, .option])
            .disabled(session == nil)

            Button(session?.showInspectorSidebar == true ? "Hide Inspector Sidebar" : "Show Inspector Sidebar") {
                withAnimation(LiquidGlassPhysics.standardSpring) {
                    session?.showInspectorSidebar.toggle()
                }
            }
            .keyboardShortcut("2", modifiers: [.command, .option])
            .disabled(session == nil)

            Button(session?.showShapeSheetDrawer == true ? "Hide ShapeSheet Formula Editor" : "Show ShapeSheet Formula Editor") {
                withAnimation(LiquidGlassPhysics.panelExpansionSpring) {
                    session?.showShapeSheetDrawer.toggle()
                }
            }
            .keyboardShortcut("s", modifiers: [.command, .option])
            .disabled(session == nil)

            Divider()

            Button("Zoom In") {
                guard let session else { return }
                session.setManualZoomScale(session.zoomScale * 1.25)
            }
            .keyboardShortcut("+", modifiers: [.command])
            .disabled(session == nil)

            Button("Zoom Out") {
                guard let session else { return }
                session.setManualZoomScale(session.zoomScale / 1.25)
            }
            .keyboardShortcut("-", modifiers: [.command])
            .disabled(session == nil)

            Button("Fit Page to Window") {
                session?.fitViewportToActivePage()
            }
            .keyboardShortcut("0", modifiers: [.command])
            .disabled(session == nil)

            Divider()

            Menu("Appearance") {
                Button("System Default") { UserDefaults.standard.set("system", forKey: "vexio.appearanceMode") }
                Button("Light") { UserDefaults.standard.set("light", forKey: "vexio.appearanceMode") }
                Button("Dark") { UserDefaults.standard.set("dark", forKey: "vexio.appearanceMode") }
            }

            Menu("Ruler & Measurement Units") {
                Button("System Locale Default") { VexioLocalization.shared.unitPreference = .osDefault }
                Divider()
                Button("Millimeters (mm)") { VexioLocalization.shared.unitPreference = .mm }
                Button("Centimeters (cm)") { VexioLocalization.shared.unitPreference = .cm }
                Button("Meters (m)") { VexioLocalization.shared.unitPreference = .m }
                Button("Inches (in)") { VexioLocalization.shared.unitPreference = .inch }
            }

            Menu("Interface Language") {
                ForEach(VexioAppLanguage.allCases) { lang in
                    Button(lang.nativeDisplayName) {
                        VexioLocalization.shared.language = lang
                    }
                }
            }
        }

        // Tools Menu (All 16 Visio Drawing & Diagramming Tools)
        CommandMenu("Tools") {
            Button("Select Tool") { session?.activeTool = .pointer }
                .keyboardShortcut("1", modifiers: [.command])
                .disabled(session == nil)

            Button("Pan Tool") { session?.activeTool = .pan }
                .disabled(session == nil)

            Button("Dynamic Connector Tool") { session?.activeTool = .connector }
                .keyboardShortcut("2", modifiers: [.command])
                .disabled(session == nil)

            Divider()

            Button("Line Tool") { session?.activeTool = .line }
                .disabled(session == nil)

            Button("Arc Tool") { session?.activeTool = .arc }
                .disabled(session == nil)

            Button("Freeform Spline Tool") { session?.activeTool = .freeform }
                .keyboardShortcut("6", modifiers: [.command])
                .disabled(session == nil)

            Divider()

            Button("Rectangle Tool") { session?.activeTool = .rectangle }
                .keyboardShortcut("4", modifiers: [.command])
                .disabled(session == nil)

            Button("Rounded Rectangle Tool") { session?.activeTool = .roundedRect }
                .keyboardShortcut("4", modifiers: [.command, .shift])
                .disabled(session == nil)

            Button("Circle / Ellipse Tool") { session?.activeTool = .ellipse }
                .keyboardShortcut("5", modifiers: [.command])
                .disabled(session == nil)

            Button("Diamond Tool") { session?.activeTool = .diamond }
                .disabled(session == nil)

            Button("Triangle Tool") { session?.activeTool = .triangle }
                .disabled(session == nil)

            Button("Hexagon Tool") { session?.activeTool = .hexagon }
                .disabled(session == nil)

            Button("Star Tool") { session?.activeTool = .star }
                .disabled(session == nil)

            Divider()

            Button("Text Block Tool") { session?.activeTool = .text }
                .keyboardShortcut("3", modifiers: [.command])
                .disabled(session == nil)

            Button("Markup Pen Ink Tool") { session?.activeTool = .ink }
                .keyboardShortcut("7", modifiers: [.command])
                .disabled(session == nil)

            Button("Highlighter Tool") { session?.activeTool = .highlighter }
                .keyboardShortcut("7", modifiers: [.command, .shift])
                .disabled(session == nil)
        }

        // Shape, Boolean Operations, Visual Presets & ShapeSheet Protection Menu
        CommandMenu("Shape") {
            Button("Duplicate Selection") {
                session?.duplicateSelectedShapes(undoManager: NSApp.keyWindow?.undoManager)
            }
            .keyboardShortcut("d", modifiers: [.command])
            .disabled(session == nil)

            Button("Delete Selection") {
                session?.deleteSelectedShapes(undoManager: NSApp.keyWindow?.undoManager)
            }
            .disabled(session == nil)

            Menu("Arrange Order") {
                Button("Bring to Front") {
                    session?.reorderSelectedShapes(mode: "front", undoManager: NSApp.keyWindow?.undoManager)
                }
                Button("Bring Forward") {
                    session?.reorderSelectedShapes(mode: "forward", undoManager: NSApp.keyWindow?.undoManager)
                }
                Button("Send Backward") {
                    session?.reorderSelectedShapes(mode: "backward", undoManager: NSApp.keyWindow?.undoManager)
                }
                Button("Send to Back") {
                    session?.reorderSelectedShapes(mode: "back", undoManager: NSApp.keyWindow?.undoManager)
                }
            }
            .disabled(session == nil)

            Divider()

            Menu("Shape Operations") {
                Button("Union") {
                    session?.applyBooleanOperation(.union, undoManager: NSApp.keyWindow?.undoManager)
                }
                Button("Combine") {
                    session?.applyBooleanOperation(.combine, undoManager: NSApp.keyWindow?.undoManager)
                }
                Button("Fragment") {
                    session?.applyBooleanOperation(.fragment, undoManager: NSApp.keyWindow?.undoManager)
                }
                Button("Intersect") {
                    session?.applyBooleanOperation(.intersect, undoManager: NSApp.keyWindow?.undoManager)
                }
                Button("Subtract") {
                    session?.applyBooleanOperation(.subtract, undoManager: NSApp.keyWindow?.undoManager)
                }
                Button("Trim") {
                    session?.applyBooleanOperation(.trim, undoManager: NSApp.keyWindow?.undoManager)
                }
                Button("Join") {
                    session?.applyBooleanOperation(.join, undoManager: NSApp.keyWindow?.undoManager)
                }
                Divider()
                Button("Offset (+0.125 in)") {
                    session?.applyBooleanOperation(.offset, offsetInches: 0.125, undoManager: NSApp.keyWindow?.undoManager)
                }
            }
            .disabled(session == nil)

            Menu("Visual Effects") {
                ForEach(VexioVisualEffectPreset.allCases) { preset in
                    Button(preset.displayName) {
                        session?.applyVisualPreset(preset, undoManager: NSApp.keyWindow?.undoManager)
                    }
                }
            }
            .disabled(session == nil)

            Divider()

            Button("Rotate 90° Clockwise") {
                session?.rotateSelectedShape(byDegrees: 90.0, undoManager: NSApp.keyWindow?.undoManager)
            }
            .keyboardShortcut("r", modifiers: [.command])
            .disabled(session == nil)

            Button("Rotate 90° Counter-Clockwise") {
                session?.rotateSelectedShape(byDegrees: -90.0, undoManager: NSApp.keyWindow?.undoManager)
            }
            .keyboardShortcut("r", modifiers: [.command, .shift])
            .disabled(session == nil)

            Divider()

            Button("Protect Width with GUARD()") {
                guard let session else { return }
                let val = session.readCellEvaluatedValue(cellName: "Width")
                try? session.setCellFormula(
                    cellName: "Width",
                    formula: "GUARD(\(val.isEmpty ? "1.50 in" : val))",
                    mode: .forceSetF,
                    undoManager: NSApp.keyWindow?.undoManager
                )
            }
            .keyboardShortcut("g", modifiers: [.command, .option])
            .disabled(session == nil)

            Button("Override GUARD(Width) via SETF") {
                try? session?.setCellFormula(
                    cellName: "Width",
                    formula: "1.50 in",
                    mode: .forceSetF,
                    undoManager: NSApp.keyWindow?.undoManager
                )
            }
            .keyboardShortcut("g", modifiers: [.command, .option, .shift])
            .disabled(session == nil)

            Divider()

            Menu("Connector Routing") {
                ForEach(ConnectorRoutingStyle.allCases) { style in
                    Button(style.rawValue) {
                        session?.setConnectorRoutingStyle(style, undoManager: NSApp.keyWindow?.undoManager)
                    }
                }
            }
            .disabled(session == nil)
        }

        // Enterprise Diagramming, Themes, Subprocess, Compare, Connectors & Validation Menu
        CommandMenu("Diagram") {
            Button("Insert New Page") {
                session?.addNewPage()
            }
            .keyboardShortcut("n", modifiers: [.command, .shift])
            .disabled(session == nil)

            Button("Create Subprocess…") {
                session?.createSubprocessDrilldown(undoManager: NSApp.keyWindow?.undoManager)
            }
            .keyboardShortcut("p", modifiers: [.command, .shift])
            .disabled(session == nil)

            Divider()

            Menu("Themes & Variants (6×4)") {
                ForEach(VexioThemePreset.allCases) { theme in
                    Menu(theme.displayName) {
                        ForEach(0..<4, id: \.self) { variantIdx in
                            Button("Variant \(variantIdx + 1)") {
                                session?.applyThemeAndVariant(
                                    themeSlug: theme.rawValue,
                                    variantIndex: UInt8(variantIdx),
                                    undoManager: NSApp.keyWindow?.undoManager
                                )
                            }
                        }
                    }
                }
            }
            .disabled(session == nil)

            Divider()

            Button("Pin Baseline Snapshot for Compare") {
                session?.captureComparisonBaseline()
            }
            .disabled(session == nil)

            Button("Diagram Compare with Snapshot") {
                session?.compareWithSnapshot()
            }
            .keyboardShortcut("d", modifiers: [.command, .shift])
            .disabled(session == nil)

            Divider()

            Menu("Plan 2 Data & Cloud Connectors") {
                Button("Import Data Visualizer Swimlane Flow") {
                    session?.importDataVisualizerSample(undoManager: NSApp.keyWindow?.undoManager)
                }
                Button("Import Cloud Discovery Topology (AWS / Azure / GCP)") {
                    session?.importCloudTopologySample(undoManager: NSApp.keyWindow?.undoManager)
                }
                Button("Import Entra ID / LDAP (.ldif) Org Chart") {
                    session?.importEntraLdifSample(undoManager: NSApp.keyWindow?.undoManager)
                }
                Divider()
                Button("Merge Remote CRDT Co-Authoring Batch") {
                    session?.applyRemoteCrdtBatch()
                }
            }
            .disabled(session == nil)

            Divider()

            Menu("Auto-Layout Active Page") {
                ForEach(AutoLayoutPreset.allCases) { preset in
                    Button(preset.rawValue) {
                        session?.applyAutoLayout(preset, undoManager: NSApp.keyWindow?.undoManager)
                    }
                }
            }
            .disabled(session == nil)

            Button("Auto-Layout Top-to-Bottom") {
                session?.applyAutoLayout(.hierarchicalTopDown, undoManager: NSApp.keyWindow?.undoManager)
            }
            .keyboardShortcut("l", modifiers: [.command, .shift])
            .disabled(session == nil)

            Divider()

            Button("Validate BPMN 2.0 Rules") {
                session?.runDiagramValidation(standard: .bpmn20)
            }
            .keyboardShortcut("v", modifiers: [.command, .shift])
            .disabled(session == nil)

            Button("Validate UML 2.5 Rules") {
                session?.runDiagramValidation(standard: .uml25)
            }
            .disabled(session == nil)

            Button("Validate SharePoint Workflow Rules") {
                session?.runDiagramValidation(standard: .sharePointWorkflow)
            }
            .disabled(session == nil)
        }

        // Preserve macOS Help Search while appending ShapeSheet documentation quick-trigger
        CommandGroup(after: .help) {
            Button("Vexio ShapeSheet Formula & GUARD Reference") {
                withAnimation(LiquidGlassPhysics.panelExpansionSpring) {
                    session?.showShapeSheetDrawer = true
                    session?.statusMessage = "ShapeSheet supports 220+ functions: GUARD, SETF, PAR, PNT, INTERSECTX/Y, GRAVITY"
                }
            }
        }
    }
}
