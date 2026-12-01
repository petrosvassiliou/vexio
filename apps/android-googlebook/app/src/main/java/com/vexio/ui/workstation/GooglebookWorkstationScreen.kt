package com.vexio.ui.workstation

import android.app.Activity
import android.content.ClipData
import android.content.ClipDescription
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Point
import android.graphics.RectF
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import android.view.DragEvent
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AlignHorizontalCenter
import androidx.compose.material.icons.filled.AlignHorizontalLeft
import androidx.compose.material.icons.filled.AlignHorizontalRight
import androidx.compose.material.icons.filled.AlignVerticalBottom
import androidx.compose.material.icons.filled.AlignVerticalCenter
import androidx.compose.material.icons.filled.AlignVerticalTop
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.BorderOuter
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.FilterFrames
import androidx.compose.material.icons.filled.FlipToBack
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Grid4x4
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.JoinFull
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LegendToggle
import androidx.compose.material.icons.filled.LibraryAdd
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LineWeight
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PivotTableChart
import androidx.compose.material.icons.filled.Polyline
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SaveAs
import androidx.compose.material.icons.filled.Schema
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.StrikethroughS
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material.icons.filled.VerticalAlignCenter
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material.icons.filled.VerticalSplit
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.input.motionprediction.MotionEventPredictor
import com.vexio.MainActivity
import com.vexio.core.CrossWindowShapePayload
import com.vexio.core.DataGraphicUiState
import com.vexio.core.DiagramLayerUiItem
import com.vexio.core.DiagramPageTab
import com.vexio.core.ExternalRecordsetUiItem
import com.vexio.core.FormulaCommitStatus
import com.vexio.core.InspectedObjectUiState
import com.vexio.core.PendingUnsavedPromptKind
import com.vexio.core.Plan2SamplePayloads
import com.vexio.core.ReviewCommentUiItem
import com.vexio.core.ShapeDataUiItem
import com.vexio.core.ShapeSheetCellEntry
import com.vexio.core.StencilMasterItem
import com.vexio.core.VexioAppLanguage
import com.vexio.core.VexioBooleanOp
import com.vexio.core.VexioCursorKind
import com.vexio.core.VexioPagePresetSpec
import com.vexio.core.VexioSessionViewModel
import com.vexio.core.VexioThemePreset
import com.vexio.core.VexioTool
import com.vexio.core.VexioVisualPreset
import com.vexio.core.WorkstationUiState
import com.vexio.ui.i18n.VexioI18n
import com.vexio.ui.icons.VexioIcons
import com.vexio.ui.theme.LocalVexioSemanticColors
import com.vexio.ui.theme.VexioExpressiveMotion
import com.vexio.ui.theme.rememberExpressiveScaleState
import com.vexio.ui.theme.rememberExpressiveToolButtonShape
import com.vexio.ui.theme.rememberMorphingToolbarShape
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

const val ACTION_NEW_DOCUMENT_WINDOW = "com.vexio.action.NEW_DOCUMENT_WINDOW"
const val EXTRA_DOCUMENT_TEMPLATE = "vexio.template"
const val VEXIO_MASTER_CLIP_MIME = "application/vnd.vexio.master+json"

private val SUPPORTED_DIAGRAM_EXTENSIONS = setOf(
    "vsdx", "vsdm", "vssx", "vssm", "vstx", "vstm", "vsd", "vss", "vst", "vdx", "vdw", "dwg", "dxf",
    "drawio", "dio", "xml", "svg", "png",
    "xlsx", "csv", "tsv", "sqlite", "db", "sqlite3", "json"
)

/**
 * Navigation 3 typed workstation destination keys enabling adaptive backstack management across
 * compact convertible windows, split-screen dual panes, and ultra-wide Googlebook monitors.
 */
sealed interface WorkstationNavKey {
    data object CanvasMain : WorkstationNavKey
    data class StencilDrawer(val category: String) : WorkstationNavKey
    data object InspectorPane : WorkstationNavKey
    data object ShapeSheetStudio : WorkstationNavKey
    data object Plan2Operations : WorkstationNavKey
}

enum class AdaptiveWorkstationPosture {
    COMPACT_CONVERTIBLE,
    EXPANDED_DUAL_PANE,
    ULTRAWIDE_DESKTOP
}

/**
 * Launches a brand-new, independent freeform desktop window on Googlebook OS so multiple Visio
 * diagrams run side-by-side simultaneously with multi-resume (`allow_multiple_resumed_activities`).
 */
fun launchNewDocumentWindow(
    context: Context,
    template: String = "blank",
    initialDocumentUri: Uri? = null
) {
    val intent = Intent(context, MainActivity::class.java).apply {
        action = if (initialDocumentUri != null) Intent.ACTION_VIEW else ACTION_NEW_DOCUMENT_WINDOW
        if (initialDocumentUri != null) {
            data = initialDocumentUri
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }
        putExtra(EXTRA_DOCUMENT_TEMPLATE, template)
        putExtra("vexio.window_nonce", System.nanoTime())
        addFlags(
            Intent.FLAG_ACTIVITY_NEW_DOCUMENT or
                Intent.FLAG_ACTIVITY_MULTIPLE_TASK or
                Intent.FLAG_ACTIVITY_NEW_TASK
        )
    }
    context.startActivity(intent)
}

/**
 * Maps `VexioCursorKind` returned by `NativeBridge.nativePushMotionBatch` to hardware OS cursors
 * via `android.view.PointerIcon.getSystemIcon`.
 */
fun resolveHardwarePointerIcon(
    context: Context,
    cursorKind: VexioCursorKind
): android.view.PointerIcon {
    val systemType = when (cursorKind) {
        VexioCursorKind.ARROW -> android.view.PointerIcon.TYPE_ARROW
        VexioCursorKind.CROSSHAIR -> android.view.PointerIcon.TYPE_CROSSHAIR
        VexioCursorKind.MOVE_ALL -> android.view.PointerIcon.TYPE_ALL_SCROLL
        VexioCursorKind.RESIZE_NS -> android.view.PointerIcon.TYPE_VERTICAL_DOUBLE_ARROW
        VexioCursorKind.RESIZE_EW -> android.view.PointerIcon.TYPE_HORIZONTAL_DOUBLE_ARROW
        VexioCursorKind.RESIZE_NWSE -> android.view.PointerIcon.TYPE_TOP_LEFT_DIAGONAL_DOUBLE_ARROW
        VexioCursorKind.RESIZE_NESW -> android.view.PointerIcon.TYPE_TOP_RIGHT_DIAGONAL_DOUBLE_ARROW
        VexioCursorKind.TEXT_IBEAM -> android.view.PointerIcon.TYPE_TEXT
        VexioCursorKind.GRAB_HAND -> android.view.PointerIcon.TYPE_GRAB
        VexioCursorKind.GRABBING_HAND -> android.view.PointerIcon.TYPE_GRABBING
        VexioCursorKind.GLUE_SNAP -> android.view.PointerIcon.TYPE_ALIAS
        VexioCursorKind.FORBIDDEN_GUARD -> android.view.PointerIcon.TYPE_NO_DROP
    }
    return android.view.PointerIcon.getSystemIcon(context, systemType)
}

/**
 * Primary Googlebook OS Workstation Composable.
 *
 * Delivers zero-flicker freeform desktop window resizing, Compose Adaptive + Navigation 3 multi-pane
 * reflow, Vulkan `SurfaceView` zero-copy motion/USI stylus batching, hardware mouse cursors,
 * cross-window Drag & Drop, hardware keyboard shortcuts, SAF file triggers, and native vector PDF printing.
 */
@Composable
fun GooglebookWorkstationScreen(
    viewModel: VexioSessionViewModel,
    onOpenDocumentRequested: () -> Unit,
    onSaveDocumentRequested: () -> Unit,
    onSaveAsDocumentRequested: () -> Unit,
    onExternalUriDropped: (Uri) -> Unit,
    onImportStencilRequested: () -> Unit = {},
    onLinkExternalDataRequested: () -> Unit = {},
    onRefreshExternalDataRequested: () -> Unit = { viewModel.refreshExternalRecordsets() },
    onTwoWayWritebackRequested: (Int) -> Unit = {},
    onExportBomReportRequested: () -> Unit = {},
    onExportJpgRequested: () -> Unit = { viewModel.exportPlan2Artifact("jpg") },
    onExportFormatRequested: (String) -> Unit = { fmt -> viewModel.exportPlan2Artifact(fmt) },
    onSaveAndExitRequested: () -> Unit = { onSaveDocumentRequested() },
    onSaveThenContinueRequested: (() -> Unit) -> Unit = { cont ->
        onSaveDocumentRequested()
        cont()
    },
    onDiscardAndExitRequested: () -> Unit = { },
    onPrintRequested: () -> Unit = { }
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val semanticColors = LocalVexioSemanticColors.current
    val rootFocusRequester = remember { FocusRequester() }
    val formulaFocusRequester = remember { FocusRequester() }

    val executeUnsavedActionImmediately: (PendingUnsavedPromptKind, String?) -> Unit = { kind, tplSlug ->
        viewModel.dismissUnsavedPrompt()
        viewModel.clearUnsavedRecovery()
        when (kind) {
            PendingUnsavedPromptKind.EXIT_WINDOW -> onDiscardAndExitRequested()
            PendingUnsavedPromptKind.NEW_BLANK,
            PendingUnsavedPromptKind.RECOVERED_SESSION -> {
                viewModel.createBlankWithPagePreset(
                    "Untitled_Diagram.vsdx",
                    if (uiState.metricUnits) VexioPagePresetSpec.A4_LANDSCAPE else VexioPagePresetSpec.LETTER_LANDSCAPE
                )
            }
            PendingUnsavedPromptKind.OPEN_FILE -> {
                viewModel.setStartBackstageVisible(false)
                onOpenDocumentRequested()
            }
            PendingUnsavedPromptKind.LOAD_TEMPLATE -> {
                if (!tplSlug.isNullOrBlank()) {
                    viewModel.loadStarterTemplate(tplSlug)
                }
            }
        }
    }

    BackHandler(enabled = !uiState.showStartBackstage && uiState.isDirty && uiState.pendingUnsavedPrompt == null) {
        viewModel.requestUnsavedPrompt(PendingUnsavedPromptKind.EXIT_WINDOW)
    }

    val activeUnsavedPrompt = uiState.pendingUnsavedPrompt
    if (activeUnsavedPrompt != null) {
        val lang = uiState.language
        val pendingTpl = uiState.pendingUnsavedTemplateSlug
        AlertDialog(
            onDismissRequest = viewModel::dismissUnsavedPrompt,
            title = {
                Text(
                    text = VexioI18n.unsavedPromptTitle(uiState.documentTitle, lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(
                    text = VexioI18n.unsavedPromptMessage(lang),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissUnsavedPrompt()
                        if (activeUnsavedPrompt == PendingUnsavedPromptKind.EXIT_WINDOW) {
                            onSaveAndExitRequested()
                        } else if (activeUnsavedPrompt == PendingUnsavedPromptKind.RECOVERED_SESSION) {
                            onSaveDocumentRequested()
                        } else {
                            onSaveThenContinueRequested {
                                executeUnsavedActionImmediately(activeUnsavedPrompt, pendingTpl)
                            }
                        }
                    }
                ) {
                    Text(lang.saveLabel)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = viewModel::dismissUnsavedPrompt) {
                        Text(VexioI18n.cancelButton(lang))
                    }
                    OutlinedButton(
                        onClick = {
                            executeUnsavedActionImmediately(activeUnsavedPrompt, pendingTpl)
                        }
                    ) {
                        Text(
                            text = VexioI18n.dontSaveButton(lang),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        )
    }

    // Navigation 3 typed backstack preserving adaptive pane state across live window resizing
    val navBackStack = remember {
        mutableStateListOf<WorkstationNavKey>(WorkstationNavKey.CanvasMain)
    }

    DisposableEffect(Unit) {
        rootFocusRequester.requestFocus()
        onDispose { }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .focusRequester(rootFocusRequester)
            .focusTarget()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val ctrlOrMeta = keyEvent.isCtrlPressed || keyEvent.isMetaPressed
                val shift = keyEvent.isShiftPressed
                val alt = keyEvent.isAltPressed

                when {
                    // Shift + F5 -> Toggle Visio ShapeSheet Studio Drawer
                    shift && !ctrlOrMeta && keyEvent.key == Key.F5 -> {
                        viewModel.toggleShapeSheetDrawer()
                        if (navBackStack.lastOrNull() != WorkstationNavKey.ShapeSheetStudio) {
                            navBackStack.add(WorkstationNavKey.ShapeSheetStudio)
                        }
                        true
                    }
                    // Alt + F9 -> Sandboxed VBA Macro Studio
                    alt && !ctrlOrMeta && keyEvent.key == Key.F9 -> {
                        viewModel.setVbaMacroDialogVisible(true)
                        true
                    }
                    // Ctrl + K -> Shape Hyperlink & ScreenTip
                    ctrlOrMeta && !shift && keyEvent.key == Key.K -> {
                        viewModel.setHyperlinkDialogVisible(true)
                        true
                    }
                    // Ctrl + 6 -> Edit Sub-Shape Vertices
                    ctrlOrMeta && keyEvent.key == Key.Six -> {
                        viewModel.selectTool(VexioTool.EDIT_VERTICES)
                        true
                    }
                    // Delete / ForwardDelete -> Delete selected shape
                    !ctrlOrMeta && (keyEvent.key == Key.Delete || keyEvent.key == Key.Backspace && alt) -> {
                        if (uiState.inlineTextEditor == null) {
                            viewModel.deleteSelectedShape()
                            true
                        } else {
                            false
                        }
                    }
                    // Ctrl + Z / Ctrl + Shift + Z -> Undo / Redo
                    ctrlOrMeta && !shift && keyEvent.key == Key.Z -> {
                        viewModel.performUndo()
                        true
                    }
                    ctrlOrMeta && ((shift && keyEvent.key == Key.Z) || keyEvent.key == Key.Y) -> {
                        viewModel.performRedo()
                        true
                    }
                    // Ctrl + S / Ctrl + Shift + S -> SAF Save / Save As
                    ctrlOrMeta && !shift && keyEvent.key == Key.S -> {
                        onSaveDocumentRequested()
                        true
                    }
                    ctrlOrMeta && shift && keyEvent.key == Key.S -> {
                        onSaveAsDocumentRequested()
                        true
                    }
                    // Ctrl + O -> SAF Open Document (prompts Save / Don't Save / Cancel if dirty!)
                    ctrlOrMeta && keyEvent.key == Key.O -> {
                        if (uiState.isDirty) {
                            viewModel.requestUnsavedPrompt(PendingUnsavedPromptKind.OPEN_FILE)
                        } else {
                            onOpenDocumentRequested()
                        }
                        true
                    }
                    // Ctrl + N -> Launch New Independent Side-by-Side Document Window
                    ctrlOrMeta && keyEvent.key == Key.N -> {
                        launchNewDocumentWindow(context, template = "blank")
                        true
                    }
                    // Ctrl + W / Ctrl + Q / Alt + F4 -> Close Window (prompts Save / Don't Save / Cancel if dirty!)
                    (ctrlOrMeta && !shift && (keyEvent.key == Key.W || keyEvent.key == Key.Q)) ||
                        (alt && !ctrlOrMeta && keyEvent.key == Key.F4) -> {
                        if (uiState.isDirty) {
                            viewModel.requestUnsavedPrompt(PendingUnsavedPromptKind.EXIT_WINDOW)
                        } else {
                            (context as? Activity)?.finish()
                        }
                        true
                    }
                    // Ctrl + Shift + W -> Architectural Wall Tool
                    ctrlOrMeta && shift && keyEvent.key == Key.W -> {
                        viewModel.selectTool(
                            if (uiState.activeTool == VexioTool.WALL) VexioTool.POINTER else VexioTool.WALL
                        )
                        true
                    }
                    // Ctrl + Shift + D -> Associative Dimension Tool
                    ctrlOrMeta && shift && keyEvent.key == Key.D -> {
                        viewModel.selectTool(
                            if (uiState.activeTool == VexioTool.DIMENSION) VexioTool.POINTER else VexioTool.DIMENSION
                        )
                        true
                    }
                    // Ctrl + P -> Native OS Vector PDF PrintManager
                    ctrlOrMeta && !shift && keyEvent.key == Key.P -> {
                        onPrintRequested()
                        true
                    }
                    // Ctrl + Shift + P -> Format Painter (Visio Ctrl+Shift+P Parity)
                    ctrlOrMeta && shift && keyEvent.key == Key.P -> {
                        viewModel.copySelectedShapeFormat()
                        viewModel.selectTool(
                            if (uiState.activeTool == VexioTool.FORMAT_PAINTER) VexioTool.POINTER else VexioTool.FORMAT_PAINTER
                        )
                        true
                    }
                    // Ctrl + F / Ctrl + H -> Find & Replace Dialog
                    ctrlOrMeta && !shift && (keyEvent.key == Key.F || keyEvent.key == Key.H) -> {
                        viewModel.setFindReplaceDialogVisible(true)
                        true
                    }
                    // Ctrl + D -> Duplicate Selected Shape
                    ctrlOrMeta && !shift && keyEvent.key == Key.D -> {
                        viewModel.duplicateSelectedShapes()
                        true
                    }
                    // Ctrl + G / Ctrl + Shift + G -> Group / Ungroup Selected Shapes
                    ctrlOrMeta && !shift && keyEvent.key == Key.G -> {
                        viewModel.groupSelectedShapes()
                        true
                    }
                    ctrlOrMeta && shift && keyEvent.key == Key.G -> {
                        viewModel.ungroupSelectedShapes()
                        true
                    }
                    // Escape -> Cancel Inline Edit / Close Backstage / Return to Select Tool
                    !ctrlOrMeta && keyEvent.key == Key.Escape -> {
                        when {
                            uiState.inlineTextEditor != null -> viewModel.cancelInlineTextEdit()
                            uiState.showStartBackstage -> viewModel.setStartBackstageVisible(false)
                            else -> viewModel.selectTool(VexioTool.POINTER)
                        }
                        true
                    }
                    // Ctrl + Shift + 1 -> Connection Point Tool (Visio Shift+Ctrl+1 Parity)
                    ctrlOrMeta && shift && keyEvent.key == Key.One -> {
                        viewModel.selectTool(
                            if (uiState.activeTool == VexioTool.CONNECTION_POINT) VexioTool.POINTER else VexioTool.CONNECTION_POINT
                        )
                        true
                    }
                    // Ctrl + Shift + 4 -> Text Block Transform Tool (Visio Shift+Ctrl+4 Parity)
                    ctrlOrMeta && shift && keyEvent.key == Key.Four -> {
                        viewModel.selectTool(
                            if (uiState.activeTool == VexioTool.TEXT_BLOCK_TRANSFORM) VexioTool.POINTER else VexioTool.TEXT_BLOCK_TRANSFORM
                        )
                        true
                    }
                    // Ctrl + 1..9 -> Visio Authoring Tool Parity
                    ctrlOrMeta && !shift && keyEvent.key == Key.One -> {
                        viewModel.selectTool(VexioTool.POINTER)
                        true
                    }
                    ctrlOrMeta && keyEvent.key == Key.Two -> {
                        viewModel.selectTool(VexioTool.TEXT_BLOCK)
                        true
                    }
                    ctrlOrMeta && keyEvent.key == Key.Three -> {
                        viewModel.selectTool(VexioTool.CONNECTOR)
                        true
                    }
                    ctrlOrMeta && !shift && keyEvent.key == Key.Four -> {
                        viewModel.selectTool(VexioTool.STYLUS_INK)
                        true
                    }
                    ctrlOrMeta && keyEvent.key == Key.Five -> {
                        viewModel.selectTool(VexioTool.FREEFORM)
                        true
                    }
                    ctrlOrMeta && keyEvent.key == Key.Seven -> {
                        viewModel.selectTool(VexioTool.HIGHLIGHTER)
                        true
                    }
                    ctrlOrMeta && keyEvent.key == Key.Eight -> {
                        viewModel.selectTool(VexioTool.RECTANGLE)
                        true
                    }
                    ctrlOrMeta && keyEvent.key == Key.Nine -> {
                        viewModel.selectTool(VexioTool.ELLIPSE)
                        true
                    }
                    // Ctrl + Plus / Minus / 0 -> Viewport Zoom
                    ctrlOrMeta && (keyEvent.key == Key.Equals || keyEvent.key == Key.NumPadAdd) -> {
                        viewModel.adjustZoom(15)
                        true
                    }
                    ctrlOrMeta && (keyEvent.key == Key.Minus || keyEvent.key == Key.NumPadSubtract) -> {
                        viewModel.adjustZoom(-15)
                        true
                    }
                    ctrlOrMeta && keyEvent.key == Key.Zero -> {
                        viewModel.setZoomPercent(100)
                        true
                    }
                    else -> false
                }
            }
    ) {
        val posture = when {
            maxWidth >= 1180.dp -> AdaptiveWorkstationPosture.ULTRAWIDE_DESKTOP
            maxWidth >= 760.dp -> AdaptiveWorkstationPosture.EXPANDED_DUAL_PANE
            else -> AdaptiveWorkstationPosture.COMPACT_CONVERTIBLE
        }

        var activeColorPickerTarget by remember { mutableStateOf<VexioColorPickerTarget?>(null) }
        var pageSetupTargetPageId by remember { mutableStateOf<Int?>(null) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // 1. Clean Top Workstation Header Bar (Double-Click Title Rename, Quick Search, Save, Language & Workspace Panes)
            WorkstationHeaderBar(
                uiState = uiState,
                posture = posture,
                onToggleBackstage = { viewModel.setStartBackstageVisible(!uiState.showStartBackstage) },
                onCreateBlankA4 = {
                    viewModel.createBlankWithPagePreset("Drawing_A4.vsdx", VexioPagePresetSpec.A4_LANDSCAPE)
                },
                onRenameDocument = viewModel::renameDocument,
                onSelectLanguage = viewModel::setLanguage,
                onCheckUpdates = { viewModel.checkForUpdatesAsync(userInitiated = true) },
                onImportStencilClick = onImportStencilRequested,
                onNewWindowClick = { launchNewDocumentWindow(context, template = "blank") },
                onOpenClick = onOpenDocumentRequested,
                onSaveClick = onSaveDocumentRequested,
                onSaveAsClick = onSaveAsDocumentRequested,
                onExportJpgClick = onExportJpgRequested,
                onExportFormat = onExportFormatRequested,
                onPrintClick = onPrintRequested,
                onUndoClick = viewModel::performUndo,
                onRedoClick = viewModel::performRedo,
                onFindClick = { viewModel.setFindReplaceDialogVisible(true) },
                onOpenPageSetupClick = { pageSetupTargetPageId = uiState.activePageId },
                onToggleTheme = viewModel::toggleDarkTheme,
                onToggleStencilDrawer = viewModel::toggleStencilDrawer,
                onToggleShapeSheet = viewModel::toggleShapeSheetDrawer,
                onToggleInspector = viewModel::toggleInspectorPane
            )

            // 1b. Classic Collapsible Multi-Tab Visio Ribbon with Standard File Menu, Underline Tabs & Iconized Command Groups
            ClassicVisioM3Ribbon(
                uiState = uiState,
                viewModel = viewModel,
                onNewBlankClick = {
                    if (uiState.isDirty) {
                        viewModel.requestUnsavedPrompt(PendingUnsavedPromptKind.NEW_BLANK)
                    } else {
                        viewModel.createBlankWithPagePreset(
                            "Untitled_Diagram.vsdx",
                            if (uiState.metricUnits) VexioPagePresetSpec.A4_LANDSCAPE else VexioPagePresetSpec.LETTER_LANDSCAPE
                        )
                    }
                },
                onOpenBackstage = { viewModel.setStartBackstageVisible(true) },
                onNewWindowClick = { launchNewDocumentWindow(context, template = "blank") },
                onOpenFileClick = {
                    if (uiState.isDirty) {
                        viewModel.requestUnsavedPrompt(PendingUnsavedPromptKind.OPEN_FILE)
                    } else {
                        onOpenDocumentRequested()
                    }
                },
                onSaveClick = onSaveDocumentRequested,
                onSaveAsClick = onSaveAsDocumentRequested,
                onExportJpgClick = onExportJpgRequested,
                onExportFormat = onExportFormatRequested,
                onOpenPageSetupClick = { pageSetupTargetPageId = uiState.activePageId },
                onPrintClick = onPrintRequested,
                onCheckUpdatesClick = { viewModel.checkForUpdatesAsync(userInitiated = true) },
                onCloseDocumentClick = {
                    if (uiState.isDirty) {
                        viewModel.requestUnsavedPrompt(PendingUnsavedPromptKind.EXIT_WINDOW)
                    } else {
                        onDiscardAndExitRequested()
                    }
                },
                onImportStencilClick = onImportStencilRequested,
                onOpenCatalogClick = { viewModel.setOfficialStencilCatalogDialogVisible(true) },
                onLinkExternalDataClick = onLinkExternalDataRequested,
                onRefreshExternalDataClick = onRefreshExternalDataRequested,
                onTwoWayWritebackClick = { onTwoWayWritebackRequested(0) },
                onExportBomReportClick = onExportBomReportRequested,
                onOpenColorPicker = { target -> activeColorPickerTarget = target },
                onTogglePlan2Strip = {
                    viewModel.togglePlan2Ribbon()
                    if (navBackStack.lastOrNull() != WorkstationNavKey.Plan2Operations) {
                        navBackStack.add(WorkstationNavKey.Plan2Operations)
                    }
                }
            )

            // 2. Developer ShapeSheet Formula Bar (Hidden by default until user toggles ShapeSheet / Shift+F5)
            androidx.compose.animation.AnimatedVisibility(
                visible = uiState.isShapeSheetDrawerExpanded,
                enter = expandVertically(VexioExpressiveMotion.spatialSpring()) + fadeIn(),
                exit = shrinkVertically(VexioExpressiveMotion.spatialSpring()) + fadeOut()
            ) {
                ShapeSheetFormulaBar(
                    uiState = uiState,
                    formulaFocusRequester = formulaFocusRequester,
                    onFormulaChanged = viewModel::updateFormulaBarInput,
                    onForceSetfToggled = viewModel::setForceSetfOverride,
                    onCommitFormula = { viewModel.commitCellFormula() }
                )
            }

            // 2b. Material 3 Expressive Plan 2 Enterprise Control Strip (Collapsible)
            androidx.compose.animation.AnimatedVisibility(
                visible = uiState.isPlan2RibbonExpanded,
                enter = expandVertically(VexioExpressiveMotion.spatialSpring()) + fadeIn(),
                exit = shrinkVertically(VexioExpressiveMotion.spatialSpring()) + fadeOut()
            ) {
                Plan2ExpressiveControlStrip(
                    uiState = uiState,
                    onBooleanOp = { op -> viewModel.performBooleanOp(op) },
                    onSelectTheme = { slug, variant -> viewModel.applyDocumentTheme(slug, variant) },
                    onToggleVisualPreset = { preset -> viewModel.applyVisualPreset(preset.slug) },
                    onCreateSubprocess = { viewModel.createOrLinkSubprocess() },
                    onCompareDiagram = { viewModel.compareWithBaseline() },
                    onImportDataVisualizer = {
                        viewModel.importDataVisualizer(
                            Plan2SamplePayloads.dataVisualizerCsv.toByteArray(Charsets.UTF_8)
                        )
                    },
                    onImportCloudDiscovery = {
                        viewModel.importCloudDiscovery(Plan2SamplePayloads.cloudDiscoveryJson)
                    },
                    onImportEntraOrgChart = {
                        viewModel.importEntraOrLdifOrgChart(Plan2SamplePayloads.entraOrgChartLdif)
                    },
                    onSyncCrdtPeerDelta = {
                        val nextLogical = uiState.crdtLogicalClock + 1
                        val crdtDeltaJson = """
                            [
                              {
                                "SetCell": {
                                  "ts": { "wall_ms": ${1_760_000_000_000L + nextLogical}, "logical": $nextLogical, "replica_id": "${uiState.crdtReplicaId}" },
                                  "page_id": ${uiState.activePageId},
                                  "shape_id": ${uiState.selectedShapeId},
                                  "cell_name": "PinX",
                                  "formula": "5.00 in",
                                  "force_setf": false
                                }
                              }
                            ]
                        """.trimIndent()
                        viewModel.applyCrdtBatchJson(crdtDeltaJson, uiState.crdtReplicaId)
                    },
                    onExportPlan2Format = onExportFormatRequested
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 3. Multi-Pane Compose Adaptive / Navigation 3 Workstation Body
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .animateContentSize(VexioExpressiveMotion.sizeReflowSpring)
            ) {
                // Supporting Pane A: 2-Column Visual Stencil Tile Navigator + Custom .vssx/.vss Import
                if (uiState.isStencilDrawerExpanded) {
                    StencilMasterDrawerPane(
                        uiState = uiState,
                        posture = posture,
                        onSelectCategory = { cat ->
                            viewModel.selectStencilCategory(cat)
                            navBackStack.add(WorkstationNavKey.StencilDrawer(cat))
                        },
                        onMasterSelected = { master ->
                            viewModel.highlightStencilMaster(master.masterId)
                        },
                        onMasterDoubleClicked = { master ->
                            viewModel.dropStencilAtViewportCenter(master)
                        },
                        onToggleGridView = viewModel::toggleStencilViewMode,
                        onImportStencilRequested = onImportStencilRequested,
                        onOpenOfficialCatalogRequested = {
                            viewModel.setOfficialStencilCatalogDialogVisible(true)
                        },
                        onAddToMyShapesRequested = {
                            viewModel.addSelectionToMyShapes()
                        },
                        onExportMyShapesVssxRequested = {
                            onExportFormatRequested("vssx")
                        },
                        onOpenNewWindowRequested = {
                            launchNewDocumentWindow(context, template = "blank")
                        }
                    )
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                // Docked Left Vertical Tool Rail (8 Grouped Authoring Tools with Flyouts — Zero Stacked Horizontal Bar!)
                if (!uiState.isToolbarFloating) {
                    VisioLeftToolRail(
                        uiState = uiState,
                        isFloating = false,
                        onSelectTool = viewModel::selectTool,
                        onFormatPainterClick = {
                            viewModel.copySelectedShapeFormat()
                            viewModel.selectTool(
                                if (uiState.activeTool == VexioTool.FORMAT_PAINTER) VexioTool.POINTER else VexioTool.FORMAT_PAINTER
                            )
                        },
                        onToggleFloating = viewModel::toggleToolbarDockMode
                    )
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                // Primary Center Pane: Calibrated Metric/Imperial Rulers + Vulkan SurfaceView + ShapeSheet Grid
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    // Vulkan Canvas + Synchronized Rulers + Cross-Window Drag & Drop Target
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(semanticColors.canvasBackdrop)
                    ) {
                        CanvasRulerFrame(
                            uiState = uiState,
                            viewModel = viewModel,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            VulkanCanvasDropZone(
                                uiState = uiState,
                                viewModel = viewModel,
                                onExternalUriDropped = onExternalUriDropped,
                                onOpenNewWindowRequested = {
                                    launchNewDocumentWindow(context, template = "blank")
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Optional Floating Vertical Tool Capsule (when user undocks the Left Tool Rail)
                        if (uiState.isToolbarFloating) {
                            VisioLeftToolRail(
                                uiState = uiState,
                                isFloating = true,
                                onSelectTool = viewModel::selectTool,
                                onFormatPainterClick = {
                                    viewModel.copySelectedShapeFormat()
                                    viewModel.selectTool(
                                        if (uiState.activeTool == VexioTool.FORMAT_PAINTER) VexioTool.POINTER else VexioTool.FORMAT_PAINTER
                                    )
                                },
                                onToggleFloating = viewModel::toggleToolbarDockMode,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = if (uiState.showCanvasRulers) 28.dp else 10.dp)
                            )
                        }

                        // USI / Active Stylus Live Telemetry Pill Badge
                        androidx.compose.animation.AnimatedVisibility(
                            visible = uiState.isStylusActive,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(14.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = semanticColors.stylusInkContainer,
                                border = BorderStroke(1.dp, semanticColors.stylusInkAccent),
                                shadowElevation = 4.dp
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = VexioIcons.MarkupPen,
                                        contentDescription = null,
                                        tint = semanticColors.stylusInkAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "USI Stylus • ${(uiState.lastStylusPressure * 100).toInt()}% • ${uiState.lastStylusTiltDeg}°",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = semanticColors.stylusInkAccent
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Collapsible ShapeSheet Live Cell Table (Shift+F5)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = uiState.isShapeSheetDrawerExpanded,
                        enter = expandVertically(VexioExpressiveMotion.spatialSpring()) + fadeIn(),
                        exit = shrinkVertically(VexioExpressiveMotion.spatialSpring()) + fadeOut()
                    ) {
                        ShapeSheetSectionTablePane(
                            uiState = uiState,
                            onCellSelected = { cellName ->
                                viewModel.selectShapeSheetCell(cellName)
                                formulaFocusRequester.requestFocus()
                            }
                        )
                    }
                }

                // Supporting Pane B: Inspector & Validation Pane
                val showInspectorPane = uiState.isInspectorExpanded &&
                    posture != AdaptiveWorkstationPosture.COMPACT_CONVERTIBLE
                if (showInspectorPane) {
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ShapeInspectorPane(
                        uiState = uiState,
                        viewModel = viewModel,
                        onOpenColorPicker = { target -> activeColorPickerTarget = target },
                        onLinkExternalDataClick = onLinkExternalDataRequested,
                        onRefreshExternalDataClick = onRefreshExternalDataRequested,
                        onTwoWayWritebackClick = onTwoWayWritebackRequested,
                        onExportBomReportClick = onExportBomReportRequested,
                        onSelectCell = { cellName ->
                            viewModel.selectShapeSheetCell(cellName)
                            formulaFocusRequester.requestFocus()
                        },
                        onQuickGuardToggle = { cell ->
                            val toggledFormula = if (cell.isGuarded) {
                                cell.formula.removePrefix("GUARD(").removePrefix("guard(").removeSuffix(")")
                            } else {
                                "GUARD(${cell.formula})"
                            }
                            viewModel.commitCellFormula(
                                cellName = cell.cellName,
                                formula = toggledFormula,
                                forceSetf = true
                            )
                        }
                    )
                }
            }

            // 4. Bottom Page Switcher, Selection Telemetry & Visio Zoom Slider Bar
            WorkstationBottomStatusBar(
                uiState = uiState,
                posture = posture,
                onSelectPage = viewModel::selectPage,
                onRenamePage = viewModel::renamePage,
                onAddPage = viewModel::addNewPage,
                onDuplicatePage = { pid -> viewModel.duplicatePage(pid) },
                onDeletePage = { pid -> viewModel.deletePage(pid) },
                onSetPageBackground = { pid, isBg, backId, colorHex ->
                    viewModel.setPageBackground(pid, isBg, backId, colorHex)
                },
                onAddBackgroundPage = { pid -> viewModel.addNewBackgroundPage(pid) },
                onOpenPageSetup = { pid ->
                    viewModel.selectPage(pid)
                    pageSetupTargetPageId = pid
                },
                onCreateSubprocess = { viewModel.createOrLinkSubprocess() },
                onAutoLayoutPage = { viewModel.autoLayoutActivePage() },
                onToggleRulers = viewModel::toggleCanvasRulers,
                onToggleSmartGuides = viewModel::toggleSmartGuides,
                onZoomDelta = viewModel::adjustZoom,
                onSetZoomPercent = viewModel::setZoomPercent,
                onFitPage = viewModel::fitPageToWindow,
                onZoomReset = { viewModel.setZoomPercent(100) }
            )
        }

        val setupPid = pageSetupTargetPageId
        if (setupPid != null) {
            val targetTab = uiState.pages.firstOrNull { it.pageId == setupPid }
                ?: uiState.pages.firstOrNull()
            if (targetTab != null) {
                PageSetupDialog(
                    pageTab = targetTab,
                    allPages = uiState.pages,
                    metricUnits = uiState.metricUnits,
                    lang = uiState.language,
                    onDismiss = { pageSetupTargetPageId = null },
                    onApply = { wIn, hIn, metric, isBg, backId, colorHex ->
                        viewModel.applyCustomPageSetup(
                            pageId = targetTab.pageId,
                            widthInches = wIn,
                            heightInches = hIn,
                            metricUnits = metric,
                            isBackground = isBg,
                            backPageId = backId,
                            pageColorHex = colorHex
                        )
                        pageSetupTargetPageId = null
                    }
                )
            } else {
                pageSetupTargetPageId = null
            }
        }

        // Full-Spectrum Material 3 Color Picker Dialog (Text Color, Highlight, Shape Fill, Line Color)
        val pickerTarget = activeColorPickerTarget
        if (pickerTarget != null) {
            val lang = uiState.language
            val (dialogTitle, initialHex, allowClear) = when (pickerTarget) {
                VexioColorPickerTarget.TEXT_FG -> Triple(lang.textColorLabel, uiState.textColorHex, false)
                VexioColorPickerTarget.TEXT_BG -> Triple(
                    lang.highlightColorLabel,
                    if (uiState.textBgColorHex == "none") "#FEF08A" else uiState.textBgColorHex,
                    true
                )
                VexioColorPickerTarget.SHAPE_FILL -> Triple(lang.fillColorLabel, uiState.shapeFillColorHex, false)
                VexioColorPickerTarget.SHAPE_LINE -> Triple(lang.lineColorLabel, uiState.shapeLineColorHex, false)
            }
            FullSpectrumColorPickerDialog(
                title = dialogTitle,
                initialHex = initialHex,
                allowClearNone = allowClear,
                clearLabel = lang.clearHighlightLabel,
                lang = lang,
                onDismiss = { activeColorPickerTarget = null },
                onClearNone = {
                    activeColorPickerTarget = null
                    if (pickerTarget == VexioColorPickerTarget.TEXT_BG) {
                        viewModel.applyRichTextStyle(bgColorHex = "none")
                    }
                },
                onColorSelected = { selectedHex ->
                    activeColorPickerTarget = null
                    when (pickerTarget) {
                        VexioColorPickerTarget.TEXT_FG -> viewModel.applyRichTextStyle(colorHex = selectedHex)
                        VexioColorPickerTarget.TEXT_BG -> viewModel.applyRichTextStyle(bgColorHex = selectedHex)
                        VexioColorPickerTarget.SHAPE_FILL -> viewModel.applyShapeFillColor(selectedHex)
                        VexioColorPickerTarget.SHAPE_LINE -> viewModel.applyShapeLineColor(selectedHex)
                    }
                }
            )
        }

        // In-App Welcome / Startup Hub (No external OS launch file dialog)
        if (uiState.showStartBackstage) {
            InAppStartBackstageOverlay(
                uiState = uiState,
                onClose = { viewModel.setStartBackstageVisible(false) },
                onCreateNewBlank = {
                    if (uiState.isDirty) {
                        viewModel.setStartBackstageVisible(false)
                        viewModel.requestUnsavedPrompt(PendingUnsavedPromptKind.NEW_BLANK)
                    } else {
                        viewModel.createBlankWithPagePreset("Untitled_Diagram.vsdx", VexioPagePresetSpec.A4_LANDSCAPE)
                    }
                },
                onLoadTemplate = { slug ->
                    if (uiState.isDirty) {
                        viewModel.setStartBackstageVisible(false)
                        viewModel.requestUnsavedPrompt(PendingUnsavedPromptKind.LOAD_TEMPLATE, slug)
                    } else {
                        viewModel.loadStarterTemplate(slug)
                    }
                },
                onOpenFile = {
                    viewModel.setStartBackstageVisible(false)
                    if (uiState.isDirty) {
                        viewModel.requestUnsavedPrompt(PendingUnsavedPromptKind.OPEN_FILE)
                    } else {
                        onOpenDocumentRequested()
                    }
                },
                onSelectLanguage = viewModel::setLanguage,
                onToggleAutoUpdates = viewModel::setAutoCheckUpdates,
                onCheckUpdates = { viewModel.checkForUpdatesAsync(userInitiated = true) }
            )
        }

        // Automatic & Manual Update Check Dialog
        if (uiState.showUpdateDialog) {
            val lang = uiState.language
            AlertDialog(
                onDismissRequest = viewModel::dismissUpdateDialog,
                title = {
                    Text(
                        if (uiState.availableUpdateTag != null) {
                            VexioI18n.localizeUpdateStatus("", uiState.availableUpdateTag, lang)
                        } else {
                            lang.checkUpdatesLabel
                        }
                    )
                },
                text = {
                    Text(
                        VexioI18n.localizeUpdateStatus(
                            uiState.updateStatusMessage,
                            uiState.availableUpdateTag,
                            lang
                        )
                    )
                },
                confirmButton = {
                    if (uiState.availableUpdateUrl != null) {
                        FilledTonalButton(
                            onClick = {
                                val targetUrl = uiState.availableUpdateUrl
                                viewModel.dismissUpdateDialog()
                                if (!targetUrl.isNullOrBlank()) {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                }
                            }
                        ) {
                            Text(
                                if (uiState.availableUpdateTag != null) {
                                    VexioI18n.downloadApkUpdate(lang)
                                } else {
                                    VexioI18n.releaseNotesButton(lang)
                                }
                            )
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = viewModel::dismissUpdateDialog) {
                        Text(VexioI18n.closeButton(lang))
                    }
                }
            )
        }

        // Edit Diagram XML & Diagram-as-Code Studio Dialog (draw.io / Mermaid / PlantUML / Graphviz DOT)
        if (uiState.showMarkupStudioDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.setMarkupStudioDialogVisible(false) },
                title = { Text("Edit Diagram XML & Markup — draw.io · Mermaid · UML · DOT") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            listOf(
                                "drawio" to "draw.io XML (.drawio / .xml)",
                                "mermaid" to "Mermaid (.mmd)",
                                "plantuml" to "PlantUML (.puml)",
                                "dot" to "DOT (.dot)"
                            ).forEach { (slug, label) ->
                                FilterChip(
                                    selected = uiState.markupStudioFormat == slug,
                                    onClick = { viewModel.setMarkupStudioFormat(slug) },
                                    label = { Text(label) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = uiState.markupStudioDraft,
                            onValueChange = viewModel::setMarkupStudioDraft,
                            minLines = 7,
                            maxLines = 12,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    FilledTonalButton(onClick = { viewModel.importDiagramMarkup() }) {
                        Text("Import & Build Diagram")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.setMarkupStudioDialogVisible(false) }) {
                        Text("Close")
                    }
                }
            )
        }

        // Sandboxed VBA Macro Studio Dialog (Alt+F9)
        if (uiState.showVbaMacroDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.setVbaMacroDialogVisible(false) },
                title = { Text("Sandboxed VBA Macro Studio (Alt+F9)") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Deterministic zero-I/O gas-metered VBA execution with full Undo/Redo support.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = uiState.vbaMacroScript,
                            onValueChange = viewModel::setVbaMacroScript,
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            minLines = 7,
                            maxLines = 12,
                            modifier = Modifier.fillMaxWidth()
                        )
                        uiState.lastVbaReportSummary?.let { msg ->
                            Text(msg, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                confirmButton = {
                    FilledTonalButton(onClick = { viewModel.runVbaMacro() }) {
                        Text("Execute in Sandbox")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.setVbaMacroDialogVisible(false) }) {
                        Text("Close")
                    }
                }
            )
        }

        // Review — Threaded Diagram Comments Dialog
        if (uiState.showCommentsDialog) {
            val lang = uiState.language
            var commentAuthor by remember { mutableStateOf("Reviewer") }
            var commentDraft by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { viewModel.setCommentsDialogVisible(false) },
                title = { Text(VexioI18n.commentsDialogTitle(lang)) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        if (uiState.reviewComments.isEmpty()) {
                            Text(
                                text = "Sheet.${uiState.selectedShapeId}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            uiState.reviewComments.forEach { c ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${if (c.resolved) "✓ " else "● "}#${c.id} · ${c.author} (Sheet.${c.shapeId})",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(c.text, style = MaterialTheme.typography.bodySmall)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            CompactHeaderIconButton(
                                                icon = Icons.Default.Check,
                                                tooltip = VexioI18n.applyButton(lang),
                                                active = c.resolved,
                                                onClick = { viewModel.toggleResolveComment(c.id, !c.resolved) }
                                            )
                                            CompactHeaderIconButton(
                                                icon = Icons.Default.DeleteOutline,
                                                tooltip = VexioI18n.ctxDelete(lang),
                                                onClick = { viewModel.deleteReviewComment(c.id) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = commentAuthor,
                            onValueChange = { commentAuthor = it },
                            singleLine = true,
                            label = { Text(VexioI18n.objectNameLabel(lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = commentDraft,
                            onValueChange = { commentDraft = it },
                            minLines = 2,
                            maxLines = 4,
                            label = { Text("${VexioI18n.objectCaptionLabel(lang)} (Sheet.${uiState.selectedShapeId})") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    FilledTonalButton(
                        onClick = {
                            if (commentDraft.isNotBlank()) {
                                viewModel.addReviewComment(commentAuthor, commentDraft)
                                commentDraft = ""
                            }
                        }
                    ) {
                        Text(VexioI18n.applyButton(lang))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.setCommentsDialogVisible(false) }) {
                        Text(VexioI18n.closeButton(lang))
                    }
                }
            )
        }

        // Insert — Shape Hyperlink & ScreenTip Dialog (Ctrl+K)
        if (uiState.showHyperlinkDialog) {
            val lang = uiState.language
            var addrDraft by remember(uiState.hyperlinkAddress) { mutableStateOf(uiState.hyperlinkAddress) }
            var subDraft by remember(uiState.hyperlinkSubAddress) { mutableStateOf(uiState.hyperlinkSubAddress) }
            var descDraft by remember(uiState.hyperlinkDescription) { mutableStateOf(uiState.hyperlinkDescription) }
            var tipDraft by remember(uiState.shapeScreentip) { mutableStateOf(uiState.shapeScreentip) }
            AlertDialog(
                onDismissRequest = { viewModel.setHyperlinkDialogVisible(false) },
                title = { Text(VexioI18n.hyperlinkDialogTitle(uiState.selectedShapeId, lang)) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = addrDraft,
                            onValueChange = { addrDraft = it },
                            singleLine = true,
                            label = { Text("URL / File") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = subDraft,
                            onValueChange = { subDraft = it },
                            singleLine = true,
                            label = { Text(VexioI18n.groupPages(lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = descDraft,
                            onValueChange = { descDraft = it },
                            singleLine = true,
                            label = { Text(VexioI18n.objectCaptionLabel(lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = tipDraft,
                            onValueChange = { tipDraft = it },
                            singleLine = true,
                            label = { Text("ScreenTip") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    FilledTonalButton(
                        onClick = {
                            viewModel.saveHyperlinkAndScreentip(descDraft, addrDraft, subDraft, tipDraft)
                        }
                    ) {
                        Text(VexioI18n.applyButton(lang))
                    }
                },
                dismissButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { viewModel.saveHyperlinkAndScreentip("", "", "", "") }) {
                            Text(VexioI18n.noneLabel(lang))
                        }
                        TextButton(onClick = { viewModel.setHyperlinkDialogVisible(false) }) {
                            Text(VexioI18n.cancelButton(lang))
                        }
                    }
                }
            )
        }

        // Smart-Shape Context Actions (Actions.*) Authoring Dialog
        if (uiState.showSmartActionsDialog) {
            var rowNameDraft by remember { mutableStateOf("ToggleState") }
            var menuDraft by remember { mutableStateOf("Toggle Active Status") }
            var actionFormulaDraft by remember { mutableStateOf("SETF(GetRef(FillForegnd),\"RGB(220,252,231)\")") }
            var checkedFormulaDraft by remember { mutableStateOf("0") }
            var beginGroupDraft by remember { mutableStateOf(false) }

            AlertDialog(
                onDismissRequest = { viewModel.setSmartActionsDialogVisible(false) },
                title = { Text("Smart-Shape Context Actions (Actions.*) — Sheet.${uiState.selectedShapeId}") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        if (uiState.selectedShapeActions.isNotEmpty()) {
                            uiState.selectedShapeActions.forEach { act ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            rowNameDraft = act.rowName
                                            menuDraft = act.menu
                                            actionFormulaDraft = act.actionFormula
                                            checkedFormulaDraft = act.checkedFormula
                                            beginGroupDraft = act.beginGroup
                                        }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "${if (act.checked) "✓ " else "• "}${act.menu} (${act.rowName})",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(onClick = { viewModel.executeSmartAction(act.rowName) }) {
                                            Text("Run")
                                        }
                                        TextButton(onClick = { viewModel.deleteSmartAction(act.rowName) }) {
                                            Text("Delete")
                                        }
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = rowNameDraft,
                            onValueChange = { rowNameDraft = it },
                            singleLine = true,
                            label = { Text("Row Name (Actions.<RowName>)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = menuDraft,
                            onValueChange = { menuDraft = it },
                            singleLine = true,
                            label = { Text("Right-Click Menu Label") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = actionFormulaDraft,
                            onValueChange = { actionFormulaDraft = it },
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            label = { Text("Action Formula (SETF / GOTOPAGE / OPENTEXTWIN / RUNMACRO)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = checkedFormulaDraft,
                            onValueChange = { checkedFormulaDraft = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            label = { Text("Checked Formula (0 / 1 / cell ref)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { beginGroupDraft = !beginGroupDraft }
                        ) {
                            Checkbox(checked = beginGroupDraft, onCheckedChange = { beginGroupDraft = it })
                            Text("Begin separator group above item", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                confirmButton = {
                    FilledTonalButton(
                        onClick = {
                            viewModel.upsertSmartAction(
                                rowName = rowNameDraft,
                                menu = menuDraft,
                                actionFormula = actionFormulaDraft,
                                checkedFormula = checkedFormulaDraft,
                                beginGroup = beginGroupDraft
                            )
                        }
                    ) {
                        Text("Add / Update Action")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.setSmartActionsDialogVisible(false) }) {
                        Text("Done")
                    }
                }
            )
        }

        // Milestone 3 (`v0.8.0-beta`): Insert Dynamic <fld> Text Field Dialog
        if (uiState.showInsertFieldDialog) {
            var presetDraft by remember { mutableStateOf("width") }
            var prefixDraft by remember { mutableStateOf("W: ") }
            var formatDraft by remember { mutableStateOf("0.00 in") }
            val fieldChoices = listOf(
                "width" to "=Width",
                "height" to "=Height",
                "angle" to "=Angle",
                "page_name" to "Page Name",
                "page_number" to "Page #",
                "doc_title" to "Doc Title",
                "shape_name" to "Shape Name"
            )
            AlertDialog(
                onDismissRequest = { viewModel.setInsertFieldDialogVisible(false) },
                title = { Text("Insert Dynamic Text Field (<fld>)") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            fieldChoices.forEach { (slug, label) ->
                                ExpressivePlan2ActionPill(
                                    label = label,
                                    selected = presetDraft == slug,
                                    onClick = { presetDraft = slug }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = presetDraft,
                            onValueChange = { presetDraft = it },
                            singleLine = true,
                            label = { Text("Preset or Formula (e.g. =Width*Height)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = prefixDraft,
                            onValueChange = { prefixDraft = it },
                            singleLine = true,
                            label = { Text("Prefix Label") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = formatDraft,
                            onValueChange = { formatDraft = it },
                            singleLine = true,
                            label = { Text("Display Format") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    FilledTonalButton(onClick = {
                        viewModel.insertDynamicTextField(presetDraft, formatDraft, prefixDraft)
                        viewModel.setInsertFieldDialogVisible(false)
                    }) { Text("Insert Field") }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.setInsertFieldDialogVisible(false) }) { Text("Cancel") }
                }
            )
        }

        // Milestone 3 (`v0.8.0-beta`): Find & Replace Dialog
        if (uiState.showFindReplaceDialog) {
            val lang = uiState.language
            var queryDraft by remember { mutableStateOf("") }
            var replaceDraft by remember { mutableStateOf("") }
            var matchCaseDraft by remember { mutableStateOf(false) }
            var wholeWordDraft by remember { mutableStateOf(false) }
            var allPagesDraft by remember { mutableStateOf(true) }
            AlertDialog(
                onDismissRequest = { viewModel.setFindReplaceDialogVisible(false) },
                title = { Text(VexioI18n.findReplaceTitle(lang)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = queryDraft,
                            onValueChange = { queryDraft = it },
                            singleLine = true,
                            label = { Text(VexioI18n.findFieldLabel(lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = replaceDraft,
                            onValueChange = { replaceDraft = it },
                            singleLine = true,
                            label = { Text(VexioI18n.replaceWithLabel(lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = matchCaseDraft, onCheckedChange = { matchCaseDraft = it })
                                Text("Aa", style = MaterialTheme.typography.bodySmall)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = wholeWordDraft, onCheckedChange = { wholeWordDraft = it })
                                Text("[ab]", style = MaterialTheme.typography.bodySmall)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = allPagesDraft, onCheckedChange = { allPagesDraft = it })
                                Text(VexioI18n.allCategoryPill(lang), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (uiState.lastFindMatches.isNotEmpty()) {
                            Text(
                                "${uiState.lastFindMatches.size} • Sheet.${uiState.lastFindMatches.first().shapeId}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                confirmButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = {
                            viewModel.findInDocument(queryDraft, matchCaseDraft, wholeWordDraft, allPagesDraft)
                        }) { Text(VexioI18n.findAllButton(lang)) }
                        FilledTonalButton(onClick = {
                            viewModel.replaceInDocument(queryDraft, replaceDraft, matchCaseDraft, wholeWordDraft, allPagesDraft)
                        }) { Text(VexioI18n.replaceAllButton(lang)) }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.setFindReplaceDialogVisible(false) }) { Text(VexioI18n.closeButton(lang)) }
                }
            )
        }

        // Milestone 3 (`v0.8.0-beta`): Snap & Glue Matrix Dialog
        if (uiState.showSnapGlueDialog) {
            val lang = uiState.language
            var snapOn by remember(uiState.snapEnabled) { mutableStateOf(uiState.snapEnabled) }
            var glueOn by remember(uiState.glueEnabled) { mutableStateOf(uiState.glueEnabled) }
            var snapMask by remember(uiState.snapTargetsMask) { mutableStateOf(uiState.snapTargetsMask) }
            var glueMask by remember(uiState.glueTypesMask) { mutableStateOf(uiState.glueTypesMask) }
            AlertDialog(
                onDismissRequest = { viewModel.setSnapGlueDialogVisible(false) },
                title = { Text(VexioI18n.snapGlueDialogTitle(lang)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = snapOn, onCheckedChange = { snapOn = it })
                            Text(VexioI18n.enableSnapLabel(lang), style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.width(12.dp))
                            Checkbox(checked = glueOn, onCheckedChange = { glueOn = it })
                            Text(VexioI18n.enableGlueLabel(lang), style = MaterialTheme.typography.bodySmall)
                        }
                        listOf(
                            1 to "Grid",
                            4 to VexioI18n.rulersLabel(lang),
                            8 to VexioI18n.railShapesGroupTooltip(lang),
                            16 to VexioI18n.alignMenuPill(lang).removeSuffix(" ▾"),
                            64 to VexioI18n.toolName(VexioTool.CONNECTION_POINT, lang)
                        ).forEach { (bit, label) ->
                            CompactCheckRow(
                                checked = (snapMask and bit) != 0,
                                label = label,
                                onCheckedChange = { checked ->
                                    snapMask = if (checked) (snapMask or bit) else (snapMask and bit.inv())
                                }
                            )
                        }
                        HorizontalDivider()
                        listOf(
                            1 to VexioI18n.toolName(VexioTool.CONNECTION_POINT, lang),
                            2 to VexioI18n.rulersLabel(lang),
                            4 to VexioI18n.railShapesGroupTooltip(lang)
                        ).forEach { (bit, label) ->
                            CompactCheckRow(
                                checked = (glueMask and bit) != 0,
                                label = "${VexioI18n.enableGlueLabel(lang)}: $label",
                                onCheckedChange = { checked ->
                                    glueMask = if (checked) (glueMask or bit) else (glueMask and bit.inv())
                                }
                            )
                        }
                    }
                },
                confirmButton = {
                    FilledTonalButton(onClick = {
                        viewModel.setSnapGlueSettings(snapOn, glueOn, snapMask, glueMask)
                        viewModel.setSnapGlueDialogVisible(false)
                    }) { Text(VexioI18n.applyButton(lang)) }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.setSnapGlueDialogVisible(false) }) { Text(VexioI18n.cancelButton(lang)) }
                }
            )
        }

        // Milestone 3 (`v0.8.0-beta`): Number Shapes Wizard Dialog
        if (uiState.showNumberShapesDialog) {
            val lang = uiState.language
            var orderDraft by remember { mutableStateOf("top_to_bottom_left_to_right") }
            var prefixDraft by remember { mutableStateOf("") }
            var startDraft by remember { mutableStateOf("1") }
            AlertDialog(
                onDismissRequest = { viewModel.setNumberShapesDialogVisible(false) },
                title = { Text(VexioI18n.numberShapesDialogTitle(lang)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            listOf(
                                "top_to_bottom_left_to_right" to "↓ →",
                                "left_to_right_top_to_bottom" to "→ ↓",
                                "connected_flow" to "Flow",
                                "z_order" to "Z"
                            ).forEach { (slug, label) ->
                                ExpressivePlan2ActionPill(
                                    label = label,
                                    selected = orderDraft == slug,
                                    onClick = { orderDraft = slug }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = startDraft,
                            onValueChange = { startDraft = it },
                            singleLine = true,
                            label = { Text("#") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = prefixDraft,
                            onValueChange = { prefixDraft = it },
                            singleLine = true,
                            label = { Text("Prefix (P-)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    FilledTonalButton(onClick = {
                        viewModel.numberShapesOnPage(
                            orderMode = orderDraft,
                            startNum = startDraft.toIntOrNull() ?: 1,
                            interval = 1,
                            prefix = prefixDraft,
                            targetMode = "both"
                        )
                        viewModel.setNumberShapesDialogVisible(false)
                    }) { Text(VexioI18n.applyButton(lang)) }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.setNumberShapesDialogVisible(false) }) { Text(VexioI18n.cancelButton(lang)) }
                }
            )
        }

        // Enterprise Domain Diagram Wizards Dialog
        if (uiState.showDomainWizardsDialog) {
            val lang = uiState.language
            val wizardChoices = listOf(
                "gantt" to "Gantt",
                "timeline" to "Timeline",
                "pert" to "PERT",
                "sql_reverse" to "SQL → ERD",
                "sql_forward" to "ERD → SQL",
                "org_chart" to "Org Chart",
                "rack_42u" to "42U Rack",
                "arch_room" to "Room",
                "calendar" to VexioI18n.calendarLabel(lang),
                "pivot_diagram" to "PivotDiagram",
                "mind_map" to VexioI18n.mindMapLabel(lang),
                "mind_map_radial" to "Radial",
                "mind_map_export" to "MD",
                "vsm" to "Lean VSM",
                "fta" to VexioI18n.faultTreeLabel(lang)
            )
            AlertDialog(
                onDismissRequest = { viewModel.setDomainWizardsDialogVisible(false) },
                title = { Text(VexioI18n.domainWizardsDialogTitle(lang)) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            wizardChoices.forEach { (slug, label) ->
                                FilterChip(
                                    selected = uiState.domainWizardSlug == slug,
                                    onClick = { viewModel.selectDomainWizardPreset(slug) },
                                    label = { Text(label) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = uiState.domainWizardSpec,
                            onValueChange = viewModel::setDomainWizardSpec,
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            minLines = 6,
                            maxLines = 10,
                            label = { Text("CSV / SQL DDL") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (uiState.domainWizardSlug in setOf("sql_forward", "mind_map_export") &&
                            !uiState.lastDomainWizardOutput.isNullOrBlank()
                        ) {
                            OutlinedTextField(
                                value = uiState.lastDomainWizardOutput.orEmpty(),
                                onValueChange = {},
                                readOnly = true,
                                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                minLines = 4,
                                maxLines = 8,
                                label = {
                                    Text(if (uiState.domainWizardSlug == "sql_forward") "SQL DDL" else "Markdown")
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                },
                confirmButton = {
                    FilledTonalButton(onClick = { viewModel.runDomainWizard() }) {
                        Text(VexioI18n.runWizardButton(lang))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.setDomainWizardsDialogVisible(false) }) {
                        Text(VexioI18n.closeButton(lang))
                    }
                }
            )
        }

        // Presentation Mode Slide Snippets Dialog
        if (uiState.showSlideSnippetsDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.setSlideSnippetsDialogVisible(false) },
                title = { Text("Presentation Mode — Slide Snippets") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(onClick = { viewModel.autoGenerateSlideSnippets() }) {
                                Text("Auto-Generate Slides")
                            }
                            if (uiState.slideSnippets.isNotEmpty()) {
                                OutlinedButton(onClick = { viewModel.deleteSlideSnippet(0) }) {
                                    Text("Clear All")
                                }
                            }
                        }
                        if (uiState.slideSnippets.isEmpty()) {
                            Text(
                                text = "Tap Auto-Generate Slides to create presenter frames from Containers or diagram stages.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            uiState.slideSnippets.forEachIndexed { idx, s ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("#${idx + 1} · ${s.title}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                            if (s.notes.isNotBlank()) {
                                                Text(s.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        TextButton(onClick = { viewModel.focusSlideSnippet(idx, enterPresenter = true) }) {
                                            Text("Present")
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    if (uiState.slideSnippets.isNotEmpty()) {
                        FilledTonalButton(onClick = { viewModel.focusSlideSnippet(0, enterPresenter = true) }) {
                            Text("Start Presentation ▶")
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.setSlideSnippetsDialogVisible(false) }) {
                        Text("Close")
                    }
                }
            )
        }

        // Floating Presentation Mode Stepper Bar
        if (uiState.isPresentationModeActive && uiState.slideSnippets.isNotEmpty()) {
            val safeIdx = uiState.activeSlideIndex.coerceIn(0, uiState.slideSnippets.lastIndex)
            val curSlide = uiState.slideSnippets[safeIdx]
            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 52.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                    tonalElevation = 8.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        TextButton(onClick = { viewModel.focusSlideSnippet(safeIdx - 1, enterPresenter = true) }) {
                            Text("◀ Prev", color = MaterialTheme.colorScheme.inverseOnSurface)
                        }
                        Text(
                            text = "Slide ${safeIdx + 1}/${uiState.slideSnippets.size}: ${curSlide.title}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(onClick = { viewModel.focusSlideSnippet(safeIdx + 1, enterPresenter = true) }) {
                            Text("Next ▶", color = MaterialTheme.colorScheme.inverseOnSurface)
                        }
                        TextButton(onClick = { viewModel.setPresentationModeActive(false) }) {
                            Text("Exit ✕", color = MaterialTheme.colorScheme.inversePrimary)
                        }
                    }
                }
            }
        }

        // Official & Enterprise Stencil Catalog Dialog (.vssx, .vss, .zip SVG)
        if (uiState.showOfficialStencilCatalogDialog) {
            val lang = uiState.language
            AlertDialog(
                onDismissRequest = { viewModel.setOfficialStencilCatalogDialogVisible(false) },
                title = {
                    Text(VexioI18n.officialCatalogTitle(lang))
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = VexioI18n.officialCatalogSubtitle(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        uiState.officialStencilCatalog.forEach { entry ->
                            val isBusy = entry.id in uiState.downloadingStencilPackIds
                            val isInstalled = entry.fileName in uiState.installedStencilFileNames
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text(
                                            text = entry.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${entry.fileName.substringAfterLast('.', "vssx").uppercase()} • ~${entry.approxSizeKb} KB • ${entry.vendor}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    FilledTonalButton(
                                        enabled = !isBusy,
                                        onClick = { viewModel.downloadOfficialStencilPack(entry) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            when {
                                                isBusy -> VexioI18n.installingLabel(lang)
                                                isInstalled -> VexioI18n.installedBadge(lang)
                                                else -> VexioI18n.installButton(lang)
                                            },
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    FilledTonalButton(onClick = { viewModel.downloadAllOfficialStencilPacks() }) {
                        Text(VexioI18n.installAllPacksButton(lang))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.setOfficialStencilCatalogDialogVisible(false) }) {
                        Text(VexioI18n.closeButton(lang))
                    }
                }
            )
        }
    }
}

enum class VexioColorPickerTarget {
    TEXT_FG,
    TEXT_BG,
    SHAPE_FILL,
    SHAPE_LINE
}

private fun resolveComposeFontFamily(familyName: String): FontFamily {
    val norm = familyName.trim().lowercase(java.util.Locale.US)
    return when {
        "mono" in norm || "consolas" in norm || "courier" in norm || "code" in norm -> FontFamily.Monospace
        "serif" in norm && "sans" !in norm || "georgia" in norm || "times" in norm || "cambria" in norm -> FontFamily.Serif
        "cursive" in norm || "script" in norm -> FontFamily.Cursive
        else -> FontFamily.SansSerif
    }
}

private fun parseColorHexOrFallback(hex: String?, fallback: Color): Color {
    val clean = hex?.trim().orEmpty().removePrefix("#")
    if (clean.length == 6) {
        val rgb = clean.toLongOrNull(16)
        if (rgb != null) return Color(0xFF000000L or rgb)
    }
    return fallback
}

@Composable
private fun CompactHeaderIconButton(
    icon: ImageVector,
    tooltip: String,
    enabled: Boolean = true,
    active: Boolean = false,
    onClick: () -> Unit
) {
    val bgColor = when {
        !enabled -> Color.Transparent
        active -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        else -> Color.Transparent
    }
    val tintColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
        active -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    VexioTooltip(text = tooltip) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(bgColor)
                .then(
                    if (enabled) Modifier.clickable(onClick = onClick) else Modifier
                )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tooltip,
                tint = tintColor,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun CompactHeaderChipButton(
    label: String,
    tooltip: String = "",
    leadingIcon: ImageVector? = null,
    onClick: () -> Unit
) {
    val chipContent: @Composable () -> Unit = {
        Surface(
            shape = RoundedCornerShape(7.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f),
            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .height(26.dp)
                .clip(RoundedCornerShape(7.dp))
                .clickable(onClick = onClick)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Text(
                    text = label,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
    if (tooltip.isNotBlank()) {
        VexioTooltip(text = tooltip) { chipContent() }
    } else {
        chipContent()
    }
}

@Composable
private fun WorkstationHeaderBar(
    uiState: WorkstationUiState,
    posture: AdaptiveWorkstationPosture,
    onToggleBackstage: () -> Unit,
    onCreateBlankA4: () -> Unit,
    onRenameDocument: (String) -> Unit,
    onSelectLanguage: (VexioAppLanguage) -> Unit,
    onCheckUpdates: () -> Unit,
    onImportStencilClick: () -> Unit,
    onNewWindowClick: () -> Unit,
    onOpenClick: () -> Unit,
    onSaveClick: () -> Unit,
    onSaveAsClick: () -> Unit,
    onExportJpgClick: () -> Unit = {},
    onExportFormat: (String) -> Unit = {},
    onPrintClick: () -> Unit,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    onFindClick: () -> Unit = {},
    onOpenPageSetupClick: () -> Unit = {},
    onToggleTheme: () -> Unit,
    onToggleStencilDrawer: () -> Unit,
    onToggleShapeSheet: () -> Unit,
    onToggleInspector: () -> Unit
) {
    val lang = uiState.language
    var openSiblingMenuId by remember { mutableStateOf<String?>(null) }
    var isEditingTitle by remember { mutableStateOf(false) }
    var titleFieldValue by remember(uiState.documentTitle) {
        mutableStateOf(
            TextFieldValue(
                text = uiState.documentTitle,
                selection = TextRange(0, uiState.documentTitle.length)
            )
        )
    }
    val titleFocusRequester = remember { FocusRequester() }

    LaunchedEffect(isEditingTitle) {
        if (isEditingTitle) {
            titleFieldValue = TextFieldValue(
                text = uiState.documentTitle,
                selection = TextRange(0, uiState.documentTitle.length)
            )
            runCatching { titleFocusRequester.requestFocus() }
        }
    }

    fun Modifier.hoverSwitchSiblingMenu(menuId: String): Modifier =
        this.pointerInput(menuId) {
            awaitPointerEventScope {
                while (true) {
                    val ev = awaitPointerEvent(PointerEventPass.Initial)
                    if (ev.type == PointerEventType.Enter &&
                        openSiblingMenuId != null &&
                        openSiblingMenuId != menuId
                    ) {
                        openSiblingMenuId = menuId
                    }
                }
            }
        }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp)
        ) {
            // Compact Brand Pill (toggles Start / File Backstage)
            VexioTooltip(text = VexioI18n.startHubMenu(lang)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .height(23.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onToggleBackstage)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(
                            text = "VEXIO",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(Modifier.width(4.dp))

            // Document Title + Micro Format/Unit Badge (Single clean desktop row!)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (isEditingTitle) {
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier
                            .height(25.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp)
                    ) {
                        BasicTextField(
                            value = titleFieldValue,
                            onValueChange = { titleFieldValue = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .width(200.dp)
                                .focusRequester(titleFocusRequester)
                                .onPreviewKeyEvent { ev ->
                                    if (ev.type == KeyEventType.KeyDown && ev.key == Key.Enter) {
                                        onRenameDocument(titleFieldValue.text)
                                        isEditingTitle = false
                                        true
                                    } else if (ev.type == KeyEventType.KeyDown && ev.key == Key.Escape) {
                                        isEditingTitle = false
                                        true
                                    } else {
                                        false
                                    }
                                }
                        )
                    }
                    CompactHeaderIconButton(
                        icon = Icons.Default.Check,
                        tooltip = VexioI18n.applyButton(lang),
                        onClick = {
                            onRenameDocument(titleFieldValue.text)
                            isEditingTitle = false
                        }
                    )
                } else {
                    Text(
                        text = buildString {
                            append(uiState.documentTitle)
                            if (uiState.isDirty) append(" •")
                        },
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .combinedClickable(
                                onClick = {},
                                onDoubleClick = { isEditingTitle = true },
                                onLongClick = { isEditingTitle = true }
                            )
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.width(5.dp))
                VexioTooltip(text = VexioI18n.pageSetupMenuLabel(lang)) {
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .clickable(onClick = onOpenPageSetupClick)
                    ) {
                        Text(
                            text = "${uiState.documentExtension.uppercase()} • ${if (uiState.metricUnits) "MM" else "IN"}",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Compact Quick-Access Icon Strip (Undo, Redo, Save, Find)
            CompactHeaderIconButton(
                icon = Icons.AutoMirrored.Filled.Undo,
                tooltip = VexioI18n.undoTooltip(lang),
                enabled = uiState.canUndo,
                onClick = onUndoClick
            )
            CompactHeaderIconButton(
                icon = Icons.AutoMirrored.Filled.Redo,
                tooltip = VexioI18n.redoTooltip(lang),
                enabled = uiState.canRedo,
                onClick = onRedoClick
            )
            CompactHeaderIconButton(
                icon = Icons.Default.Save,
                tooltip = lang.saveLabel,
                active = uiState.isDirty,
                onClick = onSaveClick
            )
            CompactHeaderIconButton(
                icon = Icons.Default.Search,
                tooltip = VexioI18n.findReplaceTitle(lang),
                active = uiState.showFindReplaceDialog,
                onClick = onFindClick
            )

            VerticalDivider(
                modifier = Modifier
                    .height(18.dp)
                    .padding(horizontal = 3.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // Compact Language Selector (26dp height)
            Box(modifier = Modifier.hoverSwitchSiblingMenu("lang")) {
                CompactHeaderChipButton(
                    label = "${uiState.language.badge} ▾",
                    tooltip = uiState.language.nativeName,
                    onClick = {
                        openSiblingMenuId = if (openSiblingMenuId == "lang") null else "lang"
                    }
                )
                DropdownMenu(
                    expanded = openSiblingMenuId == "lang",
                    onDismissRequest = { if (openSiblingMenuId == "lang") openSiblingMenuId = null }
                ) {
                    VexioAppLanguage.entries.forEach { l ->
                        DropdownMenuItem(
                            text = { Text("${l.badge} — ${l.nativeName}") },
                            leadingIcon = {
                                if (uiState.language == l) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            },
                            onClick = {
                                openSiblingMenuId = null
                                onSelectLanguage(l)
                            }
                        )
                    }
                }
            }

            if (posture != AdaptiveWorkstationPosture.COMPACT_CONVERTIBLE) {
                CompactHeaderIconButton(
                    icon = Icons.Default.OpenInNew,
                    tooltip = VexioI18n.newWindowButton(lang),
                    onClick = onNewWindowClick
                )
            }

            CompactHeaderIconButton(
                icon = if (uiState.isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                tooltip = if (uiState.isDarkTheme) VexioI18n.lightModeTooltip(lang) else VexioI18n.darkModeTooltip(lang),
                onClick = onToggleTheme
            )

            VerticalDivider(
                modifier = Modifier
                    .height(18.dp)
                    .padding(horizontal = 3.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // Workspace Pane Toggles using Purpose-Built Split-Pane Vector Icons
            CompactHeaderIconButton(
                icon = VexioIcons.SidebarLeft,
                tooltip = VexioI18n.toggleStencilsTooltip(lang),
                active = uiState.isStencilDrawerExpanded,
                onClick = onToggleStencilDrawer
            )
            CompactHeaderIconButton(
                icon = VexioIcons.BottomPanel,
                tooltip = VexioI18n.toggleShapeSheetTooltip(lang),
                active = uiState.isShapeSheetDrawerExpanded,
                onClick = onToggleShapeSheet
            )
            if (posture != AdaptiveWorkstationPosture.COMPACT_CONVERTIBLE) {
                CompactHeaderIconButton(
                    icon = VexioIcons.SidebarRight,
                    tooltip = VexioI18n.toggleInspectorTooltip(lang),
                    active = uiState.isInspectorExpanded,
                    onClick = onToggleInspector
                )
            }
        }
    }
}

@Composable
private fun MenuShortcutBadge(shortcut: String) {
    Text(
        text = shortcut,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun RibbonCommandGroup(
    title: String,
    showDividerAfter: Boolean = true,
    content: @Composable () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                content()
            }
            Text(
                text = title,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.2.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f),
                maxLines = 1,
                softWrap = false
            )
        }
        if (showDividerAfter) {
            VerticalDivider(
                modifier = Modifier
                    .height(34.dp)
                    .padding(start = 6.dp, end = 2.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun RibbonSegmentedCluster(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(1.dp),
            modifier = Modifier.padding(1.5.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun RibbonIconBtn(
    icon: ImageVector,
    tooltip: String,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val bgColor = when {
        !enabled -> Color.Transparent
        selected -> MaterialTheme.colorScheme.primaryContainer
        else -> Color.Transparent
    }
    val fgColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.36f)
        selected -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    VexioTooltip(text = tooltip) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(27.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(bgColor)
                .then(
                    if (selected) {
                        Modifier.border(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                    } else {
                        Modifier
                    }
                )
                .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tooltip,
                tint = fgColor,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun RibbonColorIconBtn(
    icon: ImageVector,
    tooltip: String,
    swatchColor: Color,
    isTransparent: Boolean = false,
    onClick: () -> Unit
) {
    VexioTooltip(text = tooltip) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .size(width = 29.dp, height = 27.dp)
                .clip(RoundedCornerShape(6.dp))
                .clickable(onClick = onClick)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = tooltip,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(14.5.dp)
                )
                Spacer(Modifier.height(1.5.dp))
                Box(
                    modifier = Modifier
                        .size(width = 17.dp, height = 3.5.dp)
                        .clip(RoundedCornerShape(1.5.dp))
                        .background(if (isTransparent) Color.Transparent else swatchColor)
                        .border(
                            width = 0.6.dp,
                            color = if (isTransparent) MaterialTheme.colorScheme.outline else Color.Black.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(1.5.dp)
                        )
                )
            }
        }
    }
}

@Composable
private fun RibbonCommandBtn(
    icon: ImageVector,
    label: String,
    tooltip: String = "",
    selected: Boolean = false,
    enabled: Boolean = true,
    hasDropdown: Boolean = false,
    onClick: () -> Unit
) {
    val bgColor = when {
        !enabled -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.45f)
        selected -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val borderColor = when {
        !enabled -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        selected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val fgColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        selected -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val btnContent: @Composable () -> Unit = {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = bgColor,
            border = BorderStroke(0.75.dp, borderColor),
            modifier = Modifier
                .height(27.dp)
                .clip(RoundedCornerShape(6.dp))
                .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.5.dp),
                modifier = Modifier.padding(horizontal = 7.5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else fgColor,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = label,
                    fontSize = 11.5.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = fgColor,
                    maxLines = 1,
                    softWrap = false
                )
                if (hasDropdown) {
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = fgColor.copy(alpha = 0.75f),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
    if (tooltip.isNotBlank()) {
        VexioTooltip(text = tooltip) { btnContent() }
    } else {
        btnContent()
    }
}

@Composable
private fun RibbonSelectBox(
    label: String,
    tooltip: String = "",
    leadingIcon: ImageVector? = null,
    maxWidthDp: Int = 128,
    onClick: () -> Unit
) {
    val boxContent: @Composable () -> Unit = {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .height(27.dp)
                .widthIn(max = maxWidthDp.dp)
                .clip(RoundedCornerShape(6.dp))
                .clickable(onClick = onClick)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 7.dp)
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = label,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
    if (tooltip.isNotBlank()) {
        VexioTooltip(text = tooltip) { boxContent() }
    } else {
        boxContent()
    }
}

/**
 * Workstation Ribbon with Standard Desktop `File` Menu, Underline Menu Tabs, and
 * Distinct Elevated Zero-Scroll Command Deck with Labeled Visio Command Groups & Vector Icons.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClassicVisioM3Ribbon(
    uiState: WorkstationUiState,
    viewModel: VexioSessionViewModel,
    onNewBlankClick: () -> Unit = {},
    onOpenBackstage: () -> Unit,
    onNewWindowClick: () -> Unit = {},
    onOpenFileClick: () -> Unit = {},
    onSaveClick: () -> Unit = {},
    onSaveAsClick: () -> Unit = {},
    onExportJpgClick: () -> Unit = {},
    onExportFormat: (String) -> Unit = {},
    onOpenPageSetupClick: () -> Unit = {},
    onPrintClick: () -> Unit = {},
    onCheckUpdatesClick: () -> Unit = {},
    onCloseDocumentClick: () -> Unit = {},
    onImportStencilClick: () -> Unit,
    onOpenCatalogClick: () -> Unit = {},
    onLinkExternalDataClick: () -> Unit = {},
    onRefreshExternalDataClick: () -> Unit = {},
    onTwoWayWritebackClick: () -> Unit = {},
    onExportBomReportClick: () -> Unit = {},
    onOpenColorPicker: (VexioColorPickerTarget) -> Unit,
    onTogglePlan2Strip: () -> Unit
) {
    val lang = uiState.language
    var fileMenuOpen by remember { mutableStateOf(false) }
    var fileExportExpanded by remember { mutableStateOf(false) }
    var fontMenuOpen by remember { mutableStateOf(false) }
    var fontSizeMenuOpen by remember { mutableStateOf(false) }
    var fontSearchQuery by remember { mutableStateOf("") }
    var pageSizeMenuOpen by remember { mutableStateOf(false) }

    val hasSelection = uiState.selectedShapeId > 0L || uiState.selectedShapeIds.isNotEmpty()
    val hasMultiSelection = uiState.selectedShapeIds.size >= 2

    val tabs = listOf(
        "Home" to lang.homeLabel,
        "Insert" to lang.insertLabel,
        "Design" to lang.designLabel,
        "Data" to lang.dataLabel,
        "Process" to lang.processLabel,
        "Review" to lang.reviewLabel,
        "View" to lang.viewLabel,
        "Developer" to lang.developerLabel
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        // UPPER MENU & TAB NAVIGATION BAR (Distinct Chrome Surface + Underline Active Indicator)
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .padding(horizontal = 10.dp)
            ) {
                // Standard Desktop File Menu Trigger + Full Iconic Dropdown Menu
                Box {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .height(25.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                fileExportExpanded = false
                                fileMenuOpen = !fileMenuOpen
                            }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 9.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(13.5.dp)
                            )
                            Text(
                                text = lang.fileLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                            Icon(
                                imageVector = Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = fileMenuOpen,
                        onDismissRequest = {
                            fileMenuOpen = false
                            fileExportExpanded = false
                        },
                        modifier = Modifier.width(284.dp)
                    ) {
                        DropdownMenuItem(
                            text = { Text(VexioI18n.newBlankDiagramMenu(lang)) },
                            leadingIcon = { Icon(Icons.Default.NoteAdd, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            trailingIcon = { MenuShortcutBadge("Ctrl+N") },
                            onClick = { fileMenuOpen = false; onNewBlankClick() }
                        )
                        DropdownMenuItem(
                            text = { Text(VexioI18n.startHubMenu(lang)) },
                            leadingIcon = { Icon(Icons.Default.DashboardCustomize, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            onClick = { fileMenuOpen = false; onOpenBackstage() }
                        )
                        DropdownMenuItem(
                            text = { Text(VexioI18n.newWindowButton(lang)) },
                            leadingIcon = { Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            onClick = { fileMenuOpen = false; onNewWindowClick() }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text(lang.openFileLabel) },
                            leadingIcon = { Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            trailingIcon = { MenuShortcutBadge("Ctrl+O") },
                            onClick = { fileMenuOpen = false; onOpenFileClick() }
                        )
                        DropdownMenuItem(
                            text = { Text(lang.importStencilLabel) },
                            leadingIcon = { Icon(Icons.Default.Extension, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            onClick = { fileMenuOpen = false; onImportStencilClick() }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text(lang.saveLabel) },
                            leadingIcon = { Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            trailingIcon = { MenuShortcutBadge("Ctrl+S") },
                            onClick = { fileMenuOpen = false; onSaveClick() }
                        )
                        DropdownMenuItem(
                            text = { Text(lang.saveAsLabel) },
                            leadingIcon = { Icon(Icons.Default.SaveAs, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            trailingIcon = { MenuShortcutBadge("Ctrl+Shift+S") },
                            onClick = { fileMenuOpen = false; onSaveAsClick() }
                        )
                        DropdownMenuItem(
                            text = { Text(VexioI18n.exportSubmenuLabel(lang)) },
                            leadingIcon = { Icon(Icons.Default.IosShare, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            trailingIcon = {
                                Icon(
                                    imageVector = if (fileExportExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            onClick = { fileExportExpanded = !fileExportExpanded }
                        )
                        if (fileExportExpanded) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    DropdownMenuItem(
                                        text = { Text("draw.io Diagram (.drawio)", fontSize = 12.sp) },
                                        leadingIcon = { Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        onClick = { fileMenuOpen = false; onExportFormat("drawio") }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("draw.io XML (.xml)", fontSize = 12.sp) },
                                        leadingIcon = { Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        onClick = { fileMenuOpen = false; onExportFormat("drawio.xml") }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("draw.io Editable SVG (.drawio.svg)", fontSize = 12.sp) },
                                        leadingIcon = { Icon(Icons.Default.Polyline, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        onClick = { fileMenuOpen = false; onExportFormat("drawio.svg") }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(VexioI18n.exportPdfItem(lang), fontSize = 12.sp) },
                                        leadingIcon = { Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        onClick = { fileMenuOpen = false; onExportFormat("pdf") }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(VexioI18n.exportSvgItem(lang), fontSize = 12.sp) },
                                        leadingIcon = { Icon(Icons.Default.Polyline, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        onClick = { fileMenuOpen = false; onExportFormat("svg") }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(VexioI18n.exportJpgItem(lang), fontSize = 12.sp) },
                                        leadingIcon = { Icon(Icons.Default.AspectRatio, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        onClick = { fileMenuOpen = false; onExportJpgClick() }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("PNG (.png)", fontSize = 12.sp) },
                                        leadingIcon = { Icon(Icons.Default.AspectRatio, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        onClick = { fileMenuOpen = false; onExportFormat("png") }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("AutoCAD DWG (.dwg)", fontSize = 12.sp) },
                                        leadingIcon = { Icon(Icons.Default.Architecture, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        onClick = { fileMenuOpen = false; onExportFormat("dwg") }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(VexioI18n.exportDxfItem(lang), fontSize = 12.sp) },
                                        leadingIcon = { Icon(Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        onClick = { fileMenuOpen = false; onExportFormat("dxf") }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("PowerPoint (.pptx)", fontSize = 12.sp) },
                                        leadingIcon = { Icon(Icons.Default.Slideshow, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        onClick = { fileMenuOpen = false; onExportFormat("pptx") }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Word Spec (.docx)", fontSize = 12.sp) },
                                        leadingIcon = { Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        onClick = { fileMenuOpen = false; onExportFormat("docx") }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Legacy Visio (.vsd)", fontSize = 12.sp) },
                                        leadingIcon = { Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        onClick = { fileMenuOpen = false; onExportFormat("vsd") }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("BOM Excel (.xlsx)", fontSize = 12.sp) },
                                        leadingIcon = { Icon(Icons.Default.TableView, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        onClick = { fileMenuOpen = false; onExportBomReportClick() }
                                    )
                                }
                            }
                        }
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text(VexioI18n.pageSetupMenuLabel(lang)) },
                            leadingIcon = { Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            onClick = { fileMenuOpen = false; onOpenPageSetupClick() }
                        )
                        DropdownMenuItem(
                            text = { Text(VexioI18n.printMenuLabel(lang)) },
                            leadingIcon = { Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            trailingIcon = { MenuShortcutBadge("Ctrl+P") },
                            onClick = { fileMenuOpen = false; onPrintClick() }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text(lang.checkUpdatesLabel) },
                            leadingIcon = { Icon(Icons.Default.SystemUpdateAlt, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            onClick = { fileMenuOpen = false; onCheckUpdatesClick() }
                        )
                        DropdownMenuItem(
                            text = { Text(VexioI18n.closeDocumentMenuLabel(lang)) },
                            leadingIcon = { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            trailingIcon = { MenuShortcutBadge("Ctrl+W") },
                            onClick = { fileMenuOpen = false; onCloseDocumentClick() }
                        )
                    }
                }

                VerticalDivider(
                    modifier = Modifier
                        .height(18.dp)
                        .padding(horizontal = 6.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                // Crisp Underline Ribbon Navigation Tabs (Visually distinct from command buttons below!)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .horizontalScroll(rememberScrollState())
                ) {
                    tabs.forEach { (tabId, label) ->
                        val selected = uiState.activeRibbonTab == tabId && !uiState.isRibbonCollapsed
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(IntrinsicSize.Max)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .clickable {
                                    if (uiState.activeRibbonTab == tabId && !uiState.isRibbonCollapsed) {
                                        viewModel.toggleRibbonCollapsed()
                                    } else {
                                        viewModel.selectRibbonTab(tabId)
                                    }
                                }
                                .padding(horizontal = 11.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = viewModel::toggleRibbonCollapsed,
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        imageVector = if (uiState.isRibbonCollapsed) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                        contentDescription = "Collapse / Expand Ribbon",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        // ELEVATED COMMAND DECK (Distinct White/SurfaceContainerLowest Card Surface + FlowRow Wrapping = Zero Horizontal Scroll!)
        androidx.compose.animation.AnimatedVisibility(
            visible = !uiState.isRibbonCollapsed,
            enter = expandVertically(VexioExpressiveMotion.spatialSpring()) + fadeIn(),
            exit = shrinkVertically(VexioExpressiveMotion.spatialSpring()) + fadeOut()
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    when (uiState.activeRibbonTab) {
                        "Home" -> {
                            var headingMenuOpen by remember { mutableStateOf(false) }
                            var lineStyleMenuOpen by remember { mutableStateOf(false) }
                            var arrowRouteMenuOpen by remember { mutableStateOf(false) }
                            var alignMenuOpen by remember { mutableStateOf(false) }
                            var distributeMenuOpen by remember { mutableStateOf(false) }

                            // 1. Clipboard Group
                            RibbonCommandGroup(title = VexioI18n.groupClipboard(lang)) {
                                RibbonSegmentedCluster {
                                    RibbonIconBtn(
                                        icon = Icons.Default.ContentCopy,
                                        tooltip = VexioI18n.ctxDuplicate(lang),
                                        enabled = hasSelection,
                                        onClick = { viewModel.duplicateSelectedShapes() }
                                    )
                                    RibbonIconBtn(
                                        icon = VexioIcons.FormatPainter,
                                        tooltip = "${VexioI18n.toolName(VexioTool.FORMAT_PAINTER, lang)} (Ctrl+Shift+P)",
                                        selected = uiState.activeTool == VexioTool.FORMAT_PAINTER,
                                        onClick = {
                                            viewModel.copySelectedShapeFormat()
                                            viewModel.selectTool(
                                                if (uiState.activeTool == VexioTool.FORMAT_PAINTER) VexioTool.POINTER else VexioTool.FORMAT_PAINTER
                                            )
                                        }
                                    )
                                    RibbonIconBtn(
                                        icon = Icons.Default.DeleteOutline,
                                        tooltip = VexioI18n.ctxDelete(lang),
                                        enabled = hasSelection,
                                        onClick = { viewModel.deleteSelectedShape() }
                                    )
                                }
                            }

                            // 2. Font & Text Formatting Group
                            RibbonCommandGroup(title = VexioI18n.groupFont(lang)) {
                                Box {
                                    RibbonSelectBox(
                                        label = VexioI18n.stylesDropdownLabel(lang),
                                        leadingIcon = VexioIcons.TextTool,
                                        maxWidthDp = 116,
                                        onClick = { headingMenuOpen = true }
                                    )
                                    DropdownMenu(
                                        expanded = headingMenuOpen,
                                        onDismissRequest = { headingMenuOpen = false }
                                    ) {
                                        listOf(
                                            "title", "subtitle", "h1", "h2", "h3",
                                            "section_banner", "callout_title", "body", "caption"
                                        ).forEach { slug ->
                                            DropdownMenuItem(
                                                text = { Text(VexioI18n.headingPresetLabel(slug, lang)) },
                                                onClick = {
                                                    headingMenuOpen = false
                                                    viewModel.applyOrInsertHeading(slug, forceInsert = false)
                                                }
                                            )
                                        }
                                    }
                                }

                                Box {
                                    RibbonSelectBox(
                                        label = uiState.textFontFamily,
                                        maxWidthDp = 122,
                                        onClick = {
                                            fontSearchQuery = ""
                                            fontMenuOpen = true
                                        }
                                    )
                                    DropdownMenu(
                                        expanded = fontMenuOpen,
                                        onDismissRequest = { fontMenuOpen = false },
                                        modifier = Modifier
                                            .width(248.dp)
                                            .heightIn(max = 360.dp)
                                    ) {
                                        Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                                            OutlinedTextField(
                                                value = fontSearchQuery,
                                                onValueChange = { fontSearchQuery = it },
                                                singleLine = true,
                                                placeholder = {
                                                    Text(
                                                        VexioI18n.filterFontsPlaceholder(uiState.availableFontFamilies.size, lang),
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                },
                                                textStyle = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        val filteredFonts = uiState.availableFontFamilies.filter {
                                            fontSearchQuery.isBlank() || it.contains(fontSearchQuery.trim(), ignoreCase = true)
                                        }
                                        filteredFonts.forEach { f ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = f,
                                                        fontFamily = resolveComposeFontFamily(f),
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                },
                                                leadingIcon = {
                                                    if (f.equals(uiState.textFontFamily, ignoreCase = true)) {
                                                        Icon(Icons.Default.Check, contentDescription = null)
                                                    }
                                                },
                                                onClick = {
                                                    fontMenuOpen = false
                                                    viewModel.applyRichTextStyle(fontFamily = f)
                                                }
                                            )
                                        }
                                    }
                                }

                                Box {
                                    RibbonSelectBox(
                                        label = "${uiState.textFontSizePt} pt",
                                        maxWidthDp = 66,
                                        onClick = { fontSizeMenuOpen = true }
                                    )
                                    DropdownMenu(
                                        expanded = fontSizeMenuOpen,
                                        onDismissRequest = { fontSizeMenuOpen = false }
                                    ) {
                                        listOf(8, 9, 10, 11, 12, 14, 16, 18, 20, 24, 28, 36, 48, 72).forEach { pt ->
                                            DropdownMenuItem(
                                                text = { Text("$pt pt") },
                                                leadingIcon = {
                                                    if (uiState.textFontSizePt == pt) {
                                                        Icon(Icons.Default.Check, contentDescription = null)
                                                    }
                                                },
                                                onClick = {
                                                    fontSizeMenuOpen = false
                                                    viewModel.applyRichTextStyle(fontSizePt = pt)
                                                }
                                            )
                                        }
                                    }
                                }

                                RibbonSegmentedCluster {
                                    RibbonIconBtn(
                                        icon = Icons.Default.TextIncrease,
                                        tooltip = "+2 pt",
                                        onClick = { viewModel.applyRichTextStyle(fontSizePt = uiState.textFontSizePt + 2) }
                                    )
                                    RibbonIconBtn(
                                        icon = Icons.Default.TextDecrease,
                                        tooltip = "-2 pt",
                                        onClick = { viewModel.applyRichTextStyle(fontSizePt = (uiState.textFontSizePt - 2).coerceAtLeast(6)) }
                                    )
                                }

                                RibbonSegmentedCluster {
                                    RibbonIconBtn(
                                        icon = Icons.Default.FormatBold,
                                        tooltip = "Bold (Ctrl+B)",
                                        selected = uiState.textBold,
                                        onClick = { viewModel.applyRichTextStyle(bold = !uiState.textBold) }
                                    )
                                    RibbonIconBtn(
                                        icon = Icons.Default.FormatItalic,
                                        tooltip = "Italic (Ctrl+I)",
                                        selected = uiState.textItalic,
                                        onClick = { viewModel.applyRichTextStyle(italic = !uiState.textItalic) }
                                    )
                                    RibbonIconBtn(
                                        icon = Icons.Default.FormatUnderlined,
                                        tooltip = "Underline (Ctrl+U)",
                                        selected = uiState.textUnderline,
                                        onClick = { viewModel.applyRichTextStyle(underline = !uiState.textUnderline) }
                                    )
                                    RibbonIconBtn(
                                        icon = Icons.Default.StrikethroughS,
                                        tooltip = "Strikethrough",
                                        selected = uiState.textStrikethrough,
                                        onClick = { viewModel.applyRichTextStyle(strikethrough = !uiState.textStrikethrough) }
                                    )
                                }

                                RibbonColorIconBtn(
                                    icon = Icons.Default.FormatColorText,
                                    tooltip = lang.textColorLabel,
                                    swatchColor = parseColorHexOrFallback(uiState.textColorHex, Color(0xFF0F172A)),
                                    isTransparent = false,
                                    onClick = { onOpenColorPicker(VexioColorPickerTarget.TEXT_FG) }
                                )
                                RibbonColorIconBtn(
                                    icon = Icons.Default.Highlight,
                                    tooltip = lang.highlightColorLabel,
                                    swatchColor = parseColorHexOrFallback(uiState.textBgColorHex, Color(0xFFFEF08A)),
                                    isTransparent = uiState.textBgColorHex == "none",
                                    onClick = { onOpenColorPicker(VexioColorPickerTarget.TEXT_BG) }
                                )
                                if (uiState.textBgColorHex != "none") {
                                    RibbonIconBtn(
                                        icon = Icons.Default.Close,
                                        tooltip = lang.clearHighlightLabel,
                                        onClick = { viewModel.applyRichTextStyle(bgColorHex = "none") }
                                    )
                                }
                            }

                            // 3. Paragraph & Text Alignment Group (Standard 4-Line Paragraph & Vertical Align Icons!)
                            RibbonCommandGroup(title = VexioI18n.groupParagraph(lang)) {
                                RibbonSegmentedCluster {
                                    RibbonIconBtn(
                                        icon = Icons.AutoMirrored.Filled.FormatAlignLeft,
                                        tooltip = VexioI18n.alignTextLeftTooltip(lang),
                                        selected = uiState.textHorizAlign == 0,
                                        onClick = { viewModel.applyRichTextStyle(horizAlign = 0) }
                                    )
                                    RibbonIconBtn(
                                        icon = Icons.Default.FormatAlignCenter,
                                        tooltip = VexioI18n.alignTextCenterTooltip(lang),
                                        selected = uiState.textHorizAlign == 1,
                                        onClick = { viewModel.applyRichTextStyle(horizAlign = 1) }
                                    )
                                    RibbonIconBtn(
                                        icon = Icons.AutoMirrored.Filled.FormatAlignRight,
                                        tooltip = VexioI18n.alignTextRightTooltip(lang),
                                        selected = uiState.textHorizAlign == 2,
                                        onClick = { viewModel.applyRichTextStyle(horizAlign = 2) }
                                    )
                                }
                                RibbonSegmentedCluster {
                                    RibbonIconBtn(
                                        icon = Icons.Default.VerticalAlignTop,
                                        tooltip = VexioI18n.valignTopTooltip(lang),
                                        selected = uiState.textVertAlign == 0,
                                        onClick = { viewModel.applyRichTextStyle(vertAlign = 0) }
                                    )
                                    RibbonIconBtn(
                                        icon = Icons.Default.VerticalAlignCenter,
                                        tooltip = VexioI18n.valignMiddleTooltip(lang),
                                        selected = uiState.textVertAlign == 1,
                                        onClick = { viewModel.applyRichTextStyle(vertAlign = 1) }
                                    )
                                    RibbonIconBtn(
                                        icon = Icons.Default.VerticalAlignBottom,
                                        tooltip = VexioI18n.valignBottomTooltip(lang),
                                        selected = uiState.textVertAlign == 2,
                                        onClick = { viewModel.applyRichTextStyle(vertAlign = 2) }
                                    )
                                }
                                RibbonSegmentedCluster {
                                    RibbonIconBtn(
                                        icon = Icons.AutoMirrored.Filled.FormatListBulleted,
                                        tooltip = VexioI18n.bulletListTooltip(lang),
                                        selected = uiState.textBullets,
                                        onClick = { viewModel.applyRichTextStyle(bullets = !uiState.textBullets) }
                                    )
                                }
                            }

                            // 4. Shape Fill, Line Weight/Dash & Connector Arrowheads Group
                            RibbonCommandGroup(title = VexioI18n.groupShapeStyle(lang)) {
                                RibbonColorIconBtn(
                                    icon = Icons.Default.FormatColorFill,
                                    tooltip = lang.fillColorLabel,
                                    swatchColor = parseColorHexOrFallback(uiState.shapeFillColorHex, Color(0xFFE8F0FE)),
                                    isTransparent = uiState.inspectedObject?.fillPattern == 0,
                                    onClick = { onOpenColorPicker(VexioColorPickerTarget.SHAPE_FILL) }
                                )
                                RibbonColorIconBtn(
                                    icon = Icons.Default.BorderColor,
                                    tooltip = lang.lineColorLabel,
                                    swatchColor = parseColorHexOrFallback(uiState.shapeLineColorHex, Color(0xFF1A73E8)),
                                    isTransparent = false,
                                    onClick = { onOpenColorPicker(VexioColorPickerTarget.SHAPE_LINE) }
                                )
                                Box {
                                    RibbonCommandBtn(
                                        icon = Icons.Default.LineWeight,
                                        label = VexioI18n.lineWeightLabel(lang),
                                        tooltip = VexioI18n.lineArrowsSectionTitle(lang),
                                        hasDropdown = true,
                                        onClick = { lineStyleMenuOpen = true }
                                    )
                                    DropdownMenu(
                                        expanded = lineStyleMenuOpen,
                                        onDismissRequest = { lineStyleMenuOpen = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("${VexioI18n.fillSectionTitle(lang)}: ${VexioI18n.noFillPill(lang)}") },
                                            onClick = { lineStyleMenuOpen = false; viewModel.setCellForSelection("FillPattern", "0") }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("${VexioI18n.fillSectionTitle(lang)}: ${VexioI18n.solidPill(lang)}") },
                                            onClick = { lineStyleMenuOpen = false; viewModel.setCellForSelection("FillPattern", "1") }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("${VexioI18n.fillSectionTitle(lang)}: ${VexioI18n.gradientPill(lang)}") },
                                            onClick = { lineStyleMenuOpen = false; viewModel.applyVisualPreset("grad_linear") }
                                        )
                                        HorizontalDivider()
                                        listOf("0.5 pt", "1 pt", "1.5 pt", "2.25 pt", "3 pt", "4.5 pt").forEach { w ->
                                            DropdownMenuItem(
                                                text = { Text("${VexioI18n.lineWeightLabel(lang)}: $w") },
                                                onClick = { lineStyleMenuOpen = false; viewModel.setCellForSelection("LineWeight", w) }
                                            )
                                        }
                                        HorizontalDivider()
                                        DropdownMenuItem(
                                            text = { Text(VexioI18n.solidPill(lang)) },
                                            onClick = { lineStyleMenuOpen = false; viewModel.setCellForSelection("LinePattern", "1") }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(VexioI18n.dashedPill(lang)) },
                                            onClick = { lineStyleMenuOpen = false; viewModel.setCellForSelection("LinePattern", "2") }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(VexioI18n.dottedPill(lang)) },
                                            onClick = { lineStyleMenuOpen = false; viewModel.setCellForSelection("LinePattern", "3") }
                                        )
                                    }
                                }
                                Box {
                                    RibbonIconBtn(
                                        icon = VexioIcons.ArrowEndOpen,
                                        tooltip = VexioI18n.lineArrowsSectionTitle(lang),
                                        onClick = { arrowRouteMenuOpen = true }
                                    )
                                    DropdownMenu(
                                        expanded = arrowRouteMenuOpen,
                                        onDismissRequest = { arrowRouteMenuOpen = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text(VexioI18n.connectorRouteLabel(16, lang)) },
                                            leadingIcon = { Icon(VexioIcons.ConnectorOrthogonal, contentDescription = null, modifier = Modifier.size(17.dp)) },
                                            onClick = { arrowRouteMenuOpen = false; viewModel.setCellForSelection("ShapeRouteStyle", "16") }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(VexioI18n.connectorRouteLabel(2, lang)) },
                                            leadingIcon = { Icon(VexioIcons.ConnectorCurved, contentDescription = null, modifier = Modifier.size(17.dp)) },
                                            onClick = { arrowRouteMenuOpen = false; viewModel.setCellForSelection("ShapeRouteStyle", "2") }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(VexioI18n.connectorRouteLabel(1, lang)) },
                                            leadingIcon = { Icon(VexioIcons.LineSegment, contentDescription = null, modifier = Modifier.size(17.dp)) },
                                            onClick = { arrowRouteMenuOpen = false; viewModel.setCellForSelection("ShapeRouteStyle", "1") }
                                        )
                                        HorizontalDivider()
                                        listOf(
                                            0 to VexioIcons.ArrowEndNone,
                                            1 to VexioIcons.ArrowEndOpen,
                                            4 to VexioIcons.ArrowEndTriangle,
                                            5 to VexioIcons.ArrowEndOpen,
                                            11 to VexioIcons.ArrowEndDiamond,
                                            27 to VexioIcons.ArrowEndCrowsFoot
                                        ).forEach { (code, arrIcon) ->
                                            DropdownMenuItem(
                                                text = { Text(VexioI18n.arrowheadOptionLabel(code, lang)) },
                                                leadingIcon = { Icon(arrIcon, contentDescription = null, modifier = Modifier.size(17.dp)) },
                                                onClick = { arrowRouteMenuOpen = false; viewModel.setConnectorArrowheads(0, code, 2) }
                                            )
                                        }
                                    }
                                }
                            }

                            // 5. Arrange, Align, Order, Group & Transform Group (Purpose-Built CAD & Visio Vector Icons!)
                            RibbonCommandGroup(title = VexioI18n.arrangeSectionTitle(lang), showDividerAfter = false) {
                                Box {
                                    RibbonCommandBtn(
                                        icon = Icons.Default.AlignHorizontalLeft,
                                        label = VexioI18n.alignMenuPill(lang).removeSuffix(" ▾"),
                                        hasDropdown = true,
                                        onClick = { alignMenuOpen = true }
                                    )
                                    DropdownMenu(
                                        expanded = alignMenuOpen,
                                        onDismissRequest = { alignMenuOpen = false }
                                    ) {
                                        listOf(
                                            "left" to Icons.Default.AlignHorizontalLeft,
                                            "center" to Icons.Default.AlignHorizontalCenter,
                                            "right" to Icons.Default.AlignHorizontalRight,
                                            "top" to Icons.Default.AlignVerticalTop,
                                            "middle" to Icons.Default.AlignVerticalCenter,
                                            "bottom" to Icons.Default.AlignVerticalBottom
                                        ).forEach { (modeSlug, modeIcon) ->
                                            DropdownMenuItem(
                                                text = { Text(VexioI18n.alignOptionLabel(modeSlug, lang)) },
                                                leadingIcon = { Icon(modeIcon, contentDescription = null, modifier = Modifier.size(17.dp)) },
                                                onClick = {
                                                    alignMenuOpen = false
                                                    viewModel.alignSelectedShapes(modeSlug)
                                                }
                                            )
                                        }
                                    }
                                }
                                Box {
                                    RibbonCommandBtn(
                                        icon = VexioIcons.DistributeHorizontally,
                                        label = VexioI18n.distributeMenuPill(lang).removeSuffix(" ▾"),
                                        hasDropdown = true,
                                        onClick = { distributeMenuOpen = true }
                                    )
                                    DropdownMenu(
                                        expanded = distributeMenuOpen,
                                        onDismissRequest = { distributeMenuOpen = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text(VexioI18n.distributeHorizontally(lang)) },
                                            leadingIcon = { Icon(VexioIcons.DistributeHorizontally, contentDescription = null, modifier = Modifier.size(17.dp)) },
                                            onClick = {
                                                distributeMenuOpen = false
                                                viewModel.distributeSelectedShapes("horizontal")
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(VexioI18n.distributeVertically(lang)) },
                                            leadingIcon = { Icon(VexioIcons.DistributeVertically, contentDescription = null, modifier = Modifier.size(17.dp)) },
                                            onClick = {
                                                distributeMenuOpen = false
                                                viewModel.distributeSelectedShapes("vertical")
                                            }
                                        )
                                    }
                                }
                                RibbonSegmentedCluster {
                                    RibbonIconBtn(
                                        icon = VexioIcons.BringToFront,
                                        tooltip = VexioI18n.bringToFrontTooltip(lang),
                                        enabled = hasSelection,
                                        onClick = { viewModel.reorderSelectedShapes("front") }
                                    )
                                    RibbonIconBtn(
                                        icon = VexioIcons.SendToBack,
                                        tooltip = VexioI18n.sendToBackTooltip(lang),
                                        enabled = hasSelection,
                                        onClick = { viewModel.reorderSelectedShapes("back") }
                                    )
                                    RibbonIconBtn(
                                        icon = VexioIcons.GroupShapes,
                                        tooltip = VexioI18n.ctxGroupSelected(lang),
                                        enabled = hasMultiSelection,
                                        onClick = { viewModel.groupSelectedShapes() }
                                    )
                                    RibbonIconBtn(
                                        icon = VexioIcons.UngroupShapes,
                                        tooltip = VexioI18n.ctxUngroupSelected(lang),
                                        enabled = hasSelection,
                                        onClick = { viewModel.ungroupSelectedShapes() }
                                    )
                                }
                                RibbonSegmentedCluster {
                                    RibbonIconBtn(
                                        icon = VexioIcons.RotateLeft90,
                                        tooltip = VexioI18n.rotateLeftTooltip(lang),
                                        enabled = hasSelection,
                                        onClick = { viewModel.rotateOrFlipSelected(deltaAngleDeg = -90.0) }
                                    )
                                    RibbonIconBtn(
                                        icon = VexioIcons.RotateRight90,
                                        tooltip = VexioI18n.rotateRightTooltip(lang),
                                        enabled = hasSelection,
                                        onClick = { viewModel.rotateOrFlipSelected(deltaAngleDeg = 90.0) }
                                    )
                                    RibbonIconBtn(
                                        icon = VexioIcons.FlipHorizontal,
                                        tooltip = VexioI18n.flipHorizTooltip(lang),
                                        enabled = hasSelection,
                                        onClick = { viewModel.rotateOrFlipSelected(flipX = true) }
                                    )
                                    RibbonIconBtn(
                                        icon = VexioIcons.FlipVertical,
                                        tooltip = VexioI18n.flipVertTooltip(lang),
                                        enabled = hasSelection,
                                        onClick = { viewModel.rotateOrFlipSelected(flipY = true) }
                                    )
                                }
                            }
                        }

                        "Insert" -> {
                            var insertHeadingMenuOpen by remember { mutableStateOf(false) }
                            var wallOpeningMenuOpen by remember { mutableStateOf(false) }
                            var dimensionMenuOpen by remember { mutableStateOf(false) }
                            var cadMenuOpen by remember { mutableStateOf(false) }

                            RibbonCommandGroup(title = VexioI18n.groupPages(lang)) {
                                RibbonCommandBtn(
                                    icon = Icons.Default.NoteAdd,
                                    label = VexioI18n.shortNewPage(lang),
                                    tooltip = VexioI18n.newPagePill(lang),
                                    onClick = viewModel::addNewPage
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.Extension,
                                    label = VexioI18n.shortImportStencil(lang),
                                    tooltip = lang.importStencilLabel,
                                    onClick = onImportStencilClick
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.LibraryAdd,
                                    label = VexioI18n.officialPacksShort(lang),
                                    tooltip = VexioI18n.officialCatalogTitle(lang),
                                    onClick = onOpenCatalogClick
                                )
                            }

                            RibbonCommandGroup(title = VexioI18n.groupDiagramParts(lang)) {
                                Box {
                                    RibbonCommandBtn(
                                        icon = VexioIcons.TextTool,
                                        label = VexioI18n.stylesDropdownLabel(lang),
                                        hasDropdown = true,
                                        onClick = { insertHeadingMenuOpen = true }
                                    )
                                    DropdownMenu(
                                        expanded = insertHeadingMenuOpen,
                                        onDismissRequest = { insertHeadingMenuOpen = false }
                                    ) {
                                        listOf(
                                            "title", "subtitle", "h1", "h2", "h3",
                                            "section_banner", "callout_title"
                                        ).forEach { slug ->
                                            DropdownMenuItem(
                                                text = { Text(VexioI18n.headingPresetLabel(slug, lang)) },
                                                onClick = {
                                                    insertHeadingMenuOpen = false
                                                    viewModel.applyOrInsertHeading(slug, forceInsert = true)
                                                }
                                            )
                                        }
                                    }
                                }
                                RibbonCommandBtn(
                                    icon = VexioIcons.TextTool,
                                    label = VexioI18n.toolName(VexioTool.TEXT_BLOCK, lang),
                                    tooltip = VexioI18n.textBoxPill(lang),
                                    selected = uiState.activeTool == VexioTool.TEXT_BLOCK,
                                    onClick = { viewModel.selectTool(VexioTool.TEXT_BLOCK) }
                                )
                                RibbonCommandBtn(
                                    icon = VexioIcons.ContainerFrame,
                                    label = VexioI18n.shortContainer(lang),
                                    onClick = { viewModel.insertContainer() }
                                )
                                RibbonCommandBtn(
                                    icon = VexioIcons.Swimlanes,
                                    label = VexioI18n.shortSwimlanes(lang),
                                    onClick = { viewModel.insertSwimlanes() }
                                )
                                RibbonCommandBtn(
                                    icon = VexioIcons.CalloutNote,
                                    label = VexioI18n.shortCallout(lang),
                                    onClick = { viewModel.attachCallout() }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.AccountTree,
                                    label = VexioI18n.subprocessGroupTitle(lang),
                                    onClick = { viewModel.createOrLinkSubprocess() }
                                )
                            }

                            RibbonCommandGroup(title = VexioI18n.groupAec(lang)) {
                                RibbonCommandBtn(
                                    icon = VexioIcons.ArchitecturalWall,
                                    label = VexioI18n.toolName(VexioTool.WALL, lang),
                                    tooltip = "${VexioI18n.toolName(VexioTool.WALL, lang)} (Ctrl+Shift+W)",
                                    selected = uiState.activeTool == VexioTool.WALL,
                                    onClick = {
                                        viewModel.selectTool(
                                            if (uiState.activeTool == VexioTool.WALL) VexioTool.POINTER else VexioTool.WALL
                                        )
                                    }
                                )
                                Box {
                                    RibbonCommandBtn(
                                        icon = VexioIcons.WallOpeningDoor,
                                        label = VexioI18n.shortWallOpening(lang),
                                        hasDropdown = true,
                                        onClick = { wallOpeningMenuOpen = true }
                                    )
                                    DropdownMenu(
                                        expanded = wallOpeningMenuOpen,
                                        onDismissRequest = { wallOpeningMenuOpen = false }
                                    ) {
                                        listOf(
                                            "single_door", "double_door", "sliding_door",
                                            "pocket_door", "window", "cased_opening"
                                        ).forEach { slug ->
                                            DropdownMenuItem(
                                                text = { Text(VexioI18n.wallOpeningOptionLabel(slug, lang)) },
                                                onClick = {
                                                    wallOpeningMenuOpen = false
                                                    viewModel.insertWallOpening(slug)
                                                }
                                            )
                                        }
                                    }
                                }
                                Box {
                                    RibbonCommandBtn(
                                        icon = VexioIcons.AssociativeDimension,
                                        label = VexioI18n.toolName(VexioTool.DIMENSION, lang),
                                        tooltip = "${VexioI18n.toolName(VexioTool.DIMENSION, lang)} (Ctrl+Shift+D)",
                                        selected = uiState.activeTool == VexioTool.DIMENSION,
                                        hasDropdown = true,
                                        onClick = { dimensionMenuOpen = true }
                                    )
                                    DropdownMenu(
                                        expanded = dimensionMenuOpen,
                                        onDismissRequest = { dimensionMenuOpen = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("${VexioI18n.toolName(VexioTool.DIMENSION, lang)} (Ctrl+Shift+D)") },
                                            leadingIcon = { Icon(VexioIcons.AssociativeDimension, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                            onClick = {
                                                dimensionMenuOpen = false
                                                viewModel.selectTool(
                                                    if (uiState.activeTool == VexioTool.DIMENSION) VexioTool.POINTER else VexioTool.DIMENSION
                                                )
                                            }
                                        )
                                        HorizontalDivider()
                                        listOf("aligned", "horizontal", "vertical", "angular", "radial", "diameter").forEach { slug ->
                                            DropdownMenuItem(
                                                text = { Text(VexioI18n.dimensionOptionLabel(slug, lang)) },
                                                onClick = {
                                                    dimensionMenuOpen = false
                                                    viewModel.insertAssociativeDimension(slug)
                                                }
                                            )
                                        }
                                    }
                                }
                                RibbonCommandBtn(
                                    icon = Icons.Default.AutoFixHigh,
                                    label = VexioI18n.shortHealWalls(lang),
                                    onClick = { viewModel.healWallIntersections() }
                                )
                            }

                            RibbonCommandGroup(title = VexioI18n.groupWizardsCad(lang), showDividerAfter = false) {
                                RibbonCommandBtn(
                                    icon = Icons.Default.AutoAwesome,
                                    label = VexioI18n.shortWizards(lang),
                                    selected = uiState.showDomainWizardsDialog,
                                    onClick = { viewModel.setDomainWizardsDialogVisible(true) }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.Link,
                                    label = VexioI18n.hyperlinkShortLabel(lang),
                                    tooltip = VexioI18n.hyperlinkDialogTitle(uiState.selectedShapeId, lang),
                                    selected = uiState.showHyperlinkDialog,
                                    onClick = { viewModel.setHyperlinkDialogVisible(true) }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.Functions,
                                    label = VexioI18n.fieldShortLabel(lang),
                                    selected = uiState.showInsertFieldDialog,
                                    onClick = { viewModel.setInsertFieldDialogVisible(true) }
                                )
                                Box {
                                    RibbonCommandBtn(
                                        icon = Icons.Default.Layers,
                                        label = "CAD",
                                        selected = uiState.cadScaleLocked,
                                        hasDropdown = true,
                                        onClick = { cadMenuOpen = true }
                                    )
                                    DropdownMenu(
                                        expanded = cadMenuOpen,
                                        onDismissRequest = { cadMenuOpen = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text(VexioI18n.cadLockMenuLabel(uiState.cadScaleLocked, uiState.cadScaleSlug, lang)) },
                                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                            onClick = {
                                                cadMenuOpen = false
                                                val slug = if (uiState.metricUnits) "1:100" else "1/4_in_ft"
                                                viewModel.applyCadArchitecturalScale(slug, !uiState.cadScaleLocked)
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(VexioI18n.cadConvertLayersMenuLabel(lang)) },
                                            leadingIcon = { Icon(Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                            onClick = {
                                                cadMenuOpen = false
                                                viewModel.convertCadLayersToShapeSheet("*")
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        "Design" -> {
                            var bordersMenuOpen by remember { mutableStateOf(false) }
                            var layoutMenuOpen by remember { mutableStateOf(false) }

                            RibbonCommandGroup(title = VexioI18n.pagePropertiesTitle(lang)) {
                                Box {
                                    RibbonSelectBox(
                                        label = VexioI18n.pagePresetLabel(uiState.activePagePreset, lang),
                                        leadingIcon = Icons.Default.AspectRatio,
                                        maxWidthDp = 176,
                                        onClick = { pageSizeMenuOpen = true }
                                    )
                                    DropdownMenu(expanded = pageSizeMenuOpen, onDismissRequest = { pageSizeMenuOpen = false }) {
                                        VexioPagePresetSpec.entries.forEach { preset ->
                                            DropdownMenuItem(
                                                text = { Text(VexioI18n.pagePresetLabel(preset, lang)) },
                                                leadingIcon = {
                                                    if (uiState.activePagePreset == preset) {
                                                        Icon(Icons.Default.Check, contentDescription = null)
                                                    }
                                                },
                                                onClick = {
                                                    pageSizeMenuOpen = false
                                                    viewModel.applyPagePreset(preset)
                                                }
                                            )
                                        }
                                    }
                                }
                                Box {
                                    RibbonCommandBtn(
                                        icon = Icons.Default.BorderOuter,
                                        label = VexioI18n.bordersAndTitlesLabel(lang),
                                        hasDropdown = true,
                                        onClick = { bordersMenuOpen = true }
                                    )
                                    DropdownMenu(
                                        expanded = bordersMenuOpen,
                                        onDismissRequest = { bordersMenuOpen = false }
                                    ) {
                                        listOf(
                                            "modern_banner", "executive_underline", "classic_frame",
                                            "pill_banner", "iso_engineering", "none"
                                        ).forEach { slug ->
                                            DropdownMenuItem(
                                                text = { Text(VexioI18n.borderStyleOption(slug, lang)) },
                                                onClick = {
                                                    bordersMenuOpen = false
                                                    viewModel.applyBorderAndTitle(slug)
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            RibbonCommandGroup(title = VexioI18n.themesGroupTitle(lang)) {
                                VexioThemePreset.entries.forEach { preset ->
                                    RibbonCommandBtn(
                                        icon = if (preset == VexioThemePreset.HAND_DRAWN) VexioIcons.FreeformSpline else Icons.Default.Palette,
                                        label = VexioI18n.themePresetName(preset, lang),
                                        selected = uiState.activeThemeSlug == preset.slug,
                                        onClick = { viewModel.applyDocumentTheme(preset.slug, uiState.activeThemeVariant) }
                                    )
                                }
                            }

                            RibbonCommandGroup(title = VexioI18n.arrangeSectionTitle(lang), showDividerAfter = false) {
                                Box {
                                    RibbonCommandBtn(
                                        icon = Icons.Default.AccountTree,
                                        label = VexioI18n.autoLayoutPill(lang),
                                        hasDropdown = true,
                                        onClick = { layoutMenuOpen = true }
                                    )
                                    DropdownMenu(
                                        expanded = layoutMenuOpen,
                                        onDismissRequest = { layoutMenuOpen = false }
                                    ) {
                                        listOf("hierarchical_tb", "hierarchical_lr", "radial", "force_directed").forEach { algo ->
                                            DropdownMenuItem(
                                                text = { Text(VexioI18n.autoLayoutOption(algo, lang)) },
                                                onClick = {
                                                    layoutMenuOpen = false
                                                    viewModel.autoLayoutActivePage(algo)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        "Data" -> {
                            RibbonCommandGroup(title = VexioI18n.externalDataGroupTitle(lang)) {
                                RibbonCommandBtn(
                                    icon = Icons.Default.Link,
                                    label = VexioI18n.linkDataLabel(lang),
                                    tooltip = ".xlsx, .csv, .sqlite, .json",
                                    selected = uiState.externalRecordsets.isNotEmpty(),
                                    onClick = onLinkExternalDataClick
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.Refresh,
                                    label = VexioI18n.refreshLabel(lang),
                                    onClick = onRefreshExternalDataClick
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.Sync,
                                    label = VexioI18n.writebackLabel(lang),
                                    onClick = onTwoWayWritebackClick
                                )
                            }

                            RibbonCommandGroup(title = VexioI18n.dataGraphicsLabel(lang)) {
                                RibbonCommandBtn(
                                    icon = Icons.Default.Leaderboard,
                                    label = VexioI18n.dataGraphicsLabel(lang),
                                    selected = uiState.dataGraphics.enabled,
                                    onClick = {
                                        val dg = uiState.dataGraphics
                                        viewModel.updatePageDataGraphics(dg.copy(enabled = !dg.enabled))
                                    }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.LegendToggle,
                                    label = VexioI18n.legendLabel(lang),
                                    selected = uiState.dataGraphics.legendVisible,
                                    onClick = { viewModel.insertOrUpdateDataLegend() }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.TableView,
                                    label = "BOM (.xlsx)",
                                    onClick = onExportBomReportClick
                                )
                            }

                            RibbonCommandGroup(title = VexioI18n.connectorsPlan2GroupTitle(lang), showDividerAfter = false) {
                                RibbonCommandBtn(
                                    icon = Icons.Default.GridOn,
                                    label = VexioI18n.dataVisualizerPill(lang),
                                    onClick = {
                                        viewModel.importDataVisualizer(
                                            Plan2SamplePayloads.dataVisualizerCsv.toByteArray(Charsets.UTF_8)
                                        )
                                    }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.CloudSync,
                                    label = VexioI18n.cloudDiscoveryPill(lang),
                                    onClick = { viewModel.importCloudDiscovery(Plan2SamplePayloads.cloudDiscoveryJson) }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.Badge,
                                    label = VexioI18n.entraOrgChartPill(lang),
                                    onClick = { viewModel.importEntraOrLdifOrgChart(Plan2SamplePayloads.entraOrgChartLdif) }
                                )
                            }
                        }

                        "Process" -> {
                            RibbonCommandGroup(title = VexioI18n.validationGroupTitle(lang)) {
                                RibbonCommandBtn(
                                    icon = Icons.Default.Verified,
                                    label = "BPMN 2.0",
                                    tooltip = VexioI18n.validateBpmnPill(lang),
                                    selected = uiState.validationSummary.standard == "BPMN 2.0",
                                    onClick = { viewModel.validateActiveDiagram("bpmn") }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.FactCheck,
                                    label = "UML 2.5",
                                    tooltip = VexioI18n.validateUmlPill(lang),
                                    selected = uiState.validationSummary.standard == "UML 2.5",
                                    onClick = { viewModel.validateActiveDiagram("uml") }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.Rule,
                                    label = "SharePoint",
                                    selected = uiState.validationSummary.standard == "SharePoint",
                                    onClick = { viewModel.validateActiveDiagram("workflow") }
                                )
                            }

                            RibbonCommandGroup(title = VexioI18n.subprocessGroupTitle(lang)) {
                                RibbonCommandBtn(
                                    icon = Icons.Default.AccountTree,
                                    label = VexioI18n.createSubprocessDrillDown(lang),
                                    onClick = { viewModel.createOrLinkSubprocess() }
                                )
                            }

                            RibbonCommandGroup(title = VexioI18n.analyticsGroupTitle(lang), showDividerAfter = false) {
                                RibbonCommandBtn(
                                    icon = Icons.Default.CalendarMonth,
                                    label = VexioI18n.calendarLabel(lang),
                                    onClick = {
                                        viewModel.selectDomainWizardPreset("calendar")
                                        viewModel.setDomainWizardsDialogVisible(true)
                                    }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.PivotTableChart,
                                    label = "PivotDiagram",
                                    onClick = {
                                        viewModel.selectDomainWizardPreset("pivot_diagram")
                                        viewModel.setDomainWizardsDialogVisible(true)
                                    }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.Psychology,
                                    label = VexioI18n.mindMapLabel(lang),
                                    onClick = {
                                        viewModel.selectDomainWizardPreset("mind_map")
                                        viewModel.setDomainWizardsDialogVisible(true)
                                    }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.Add,
                                    label = VexioI18n.addTopicLabel(lang),
                                    onClick = { viewModel.addMindMapTopic("New Subtopic", false) }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.Analytics,
                                    label = "Lean VSM",
                                    onClick = {
                                        viewModel.selectDomainWizardPreset("vsm")
                                        viewModel.setDomainWizardsDialogVisible(true)
                                    }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.Hub,
                                    label = VexioI18n.faultTreeLabel(lang),
                                    onClick = {
                                        viewModel.selectDomainWizardPreset("fta")
                                        viewModel.setDomainWizardsDialogVisible(true)
                                    }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.Calculate,
                                    label = VexioI18n.recalcVsmFtaLabel(lang),
                                    onClick = { viewModel.recalculateVsmAndFta() }
                                )
                            }
                        }

                        "Review" -> {
                            RibbonCommandGroup(title = VexioI18n.markupInkGroupTitle(lang)) {
                                RibbonCommandBtn(
                                    icon = VexioIcons.MarkupPen,
                                    label = VexioI18n.markupPenPill(lang),
                                    selected = uiState.activeTool == VexioTool.STYLUS_INK,
                                    onClick = { viewModel.selectTool(VexioTool.STYLUS_INK) }
                                )
                                RibbonCommandBtn(
                                    icon = VexioIcons.Highlighter,
                                    label = VexioI18n.highlighterPill(lang),
                                    selected = uiState.activeTool == VexioTool.HIGHLIGHTER,
                                    onClick = { viewModel.selectTool(VexioTool.HIGHLIGHTER) }
                                )
                                RibbonCommandBtn(
                                    icon = VexioIcons.InkEraser,
                                    label = VexioI18n.toolName(VexioTool.INK_ERASER, lang),
                                    selected = uiState.activeTool == VexioTool.INK_ERASER,
                                    onClick = { viewModel.selectTool(VexioTool.INK_ERASER) }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.LayersClear,
                                    label = VexioI18n.clearInkLabel(lang),
                                    onClick = { viewModel.clearActivePageInk() }
                                )
                            }

                            RibbonCommandGroup(title = VexioI18n.reviewCompareGroupTitle(lang), showDividerAfter = false) {
                                RibbonCommandBtn(
                                    icon = Icons.Default.Comment,
                                    label = VexioI18n.commentsCountLabel(uiState.reviewComments.size, lang),
                                    selected = uiState.showCommentsDialog,
                                    onClick = { viewModel.setCommentsDialogVisible(true) }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.CompareArrows,
                                    label = VexioI18n.diagramComparePill(lang),
                                    onClick = { viewModel.compareWithBaseline() }
                                )
                            }
                        }

                        "View" -> {
                            RibbonCommandGroup(title = VexioI18n.panesGroupTitle(lang)) {
                                RibbonCommandBtn(
                                    icon = VexioIcons.SidebarLeft,
                                    label = VexioI18n.stencilsNavigatorPill(lang),
                                    selected = uiState.isStencilDrawerExpanded,
                                    onClick = viewModel::toggleStencilDrawer
                                )
                                RibbonCommandBtn(
                                    icon = VexioIcons.SidebarRight,
                                    label = VexioI18n.inspectorPanePill(lang),
                                    selected = uiState.isInspectorExpanded,
                                    onClick = viewModel::toggleInspectorPane
                                )
                                RibbonCommandBtn(
                                    icon = VexioIcons.BottomPanel,
                                    label = "ShapeSheet",
                                    tooltip = VexioI18n.toggleShapeSheetTooltip(lang),
                                    selected = uiState.isShapeSheetDrawerExpanded,
                                    onClick = viewModel::toggleShapeSheetDrawer
                                )
                            }

                            RibbonCommandGroup(title = VexioI18n.guidesSnapGroupTitle(lang)) {
                                RibbonCommandBtn(
                                    icon = VexioIcons.RulerCorner,
                                    label = VexioI18n.rulersLabel(lang),
                                    selected = uiState.showCanvasRulers,
                                    onClick = { viewModel.toggleCanvasRulers() }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.Grid4x4,
                                    label = VexioI18n.smartGuidesPill(lang),
                                    selected = uiState.smartGuidesEnabled,
                                    onClick = { viewModel.toggleSmartGuides() }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.HorizontalRule,
                                    label = VexioI18n.addHGuideLabel(lang),
                                    onClick = { viewModel.addRulerGuide(false, 4.0) }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.VerticalSplit,
                                    label = VexioI18n.addVGuideLabel(lang),
                                    onClick = { viewModel.addRulerGuide(true, 5.5) }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.GridOn,
                                    label = VexioI18n.snapGlueLabel(lang),
                                    selected = uiState.showSnapGlueDialog,
                                    onClick = { viewModel.setSnapGlueDialogVisible(true) }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.FormatListNumbered,
                                    label = VexioI18n.numberShapesLabel(lang),
                                    selected = uiState.showNumberShapesDialog,
                                    onClick = { viewModel.setNumberShapesDialogVisible(true) }
                                )
                            }

                            RibbonCommandGroup(title = VexioI18n.zoomPresentGroupTitle(lang), showDividerAfter = false) {
                                RibbonCommandBtn(
                                    icon = VexioIcons.FitToPage,
                                    label = VexioI18n.fitToScreenLabel(lang),
                                    selected = uiState.isAutoFitPage,
                                    onClick = { viewModel.fitPageToWindow() }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.CenterFocusStrong,
                                    label = VexioI18n.zoom100Pill(lang),
                                    selected = uiState.zoomPercent == 100 && !uiState.isAutoFitPage,
                                    onClick = { viewModel.setZoomPercent(100) }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.FilterFrames,
                                    label = VexioI18n.slidesCountLabel(uiState.slideSnippets.size, lang),
                                    selected = uiState.showSlideSnippetsDialog,
                                    onClick = { viewModel.setSlideSnippetsDialogVisible(true) }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.Slideshow,
                                    label = VexioI18n.presentModeLabel(uiState.isPresentationModeActive, lang),
                                    selected = uiState.isPresentationModeActive,
                                    onClick = { viewModel.setPresentationModeActive(!uiState.isPresentationModeActive) }
                                )
                            }
                        }

                        "Developer" -> {
                            var booleanMenuOpen by remember { mutableStateOf(false) }

                            RibbonCommandGroup(title = "ShapeSheet") {
                                RibbonCommandBtn(
                                    icon = VexioIcons.BottomPanel,
                                    label = "ShapeSheet",
                                    tooltip = VexioI18n.toggleShapeSheetTooltip(lang),
                                    selected = uiState.isShapeSheetDrawerExpanded,
                                    onClick = viewModel::toggleShapeSheetDrawer
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.Bolt,
                                    label = VexioI18n.actionsCountLabel(uiState.selectedShapeActions.size, lang),
                                    selected = uiState.showSmartActionsDialog,
                                    onClick = { viewModel.setSmartActionsDialogVisible(true) }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.TouchApp,
                                    label = VexioI18n.addControlHandleLabel(lang),
                                    onClick = { viewModel.ensureSelectedControlHandle() }
                                )
                                RibbonCommandBtn(
                                    icon = VexioIcons.ConnectorOrthogonal,
                                    label = VexioI18n.resetRouteLabel(lang),
                                    onClick = { viewModel.resetSelectedConnectorRouting() }
                                )
                            }

                            RibbonCommandGroup(title = VexioI18n.geometryToolsGroupTitle(lang)) {
                                RibbonCommandBtn(
                                    icon = VexioIcons.EditVertices,
                                    label = VexioI18n.toolName(VexioTool.EDIT_VERTICES, lang),
                                    selected = uiState.activeTool == VexioTool.EDIT_VERTICES,
                                    onClick = {
                                        viewModel.selectTool(
                                            if (uiState.activeTool == VexioTool.EDIT_VERTICES) VexioTool.POINTER else VexioTool.EDIT_VERTICES
                                        )
                                    }
                                )
                                RibbonCommandBtn(
                                    icon = VexioIcons.ConnectionPoint,
                                    label = VexioI18n.toolName(VexioTool.CONNECTION_POINT, lang),
                                    tooltip = "${VexioI18n.toolName(VexioTool.CONNECTION_POINT, lang)} (Ctrl+Shift+1)",
                                    selected = uiState.activeTool == VexioTool.CONNECTION_POINT,
                                    onClick = {
                                        viewModel.selectTool(
                                            if (uiState.activeTool == VexioTool.CONNECTION_POINT) VexioTool.POINTER else VexioTool.CONNECTION_POINT
                                        )
                                    }
                                )
                                RibbonCommandBtn(
                                    icon = VexioIcons.TextBlockTransform,
                                    label = VexioI18n.toolName(VexioTool.TEXT_BLOCK_TRANSFORM, lang),
                                    tooltip = "${VexioI18n.toolName(VexioTool.TEXT_BLOCK_TRANSFORM, lang)} (Ctrl+Shift+4)",
                                    selected = uiState.activeTool == VexioTool.TEXT_BLOCK_TRANSFORM,
                                    onClick = {
                                        viewModel.selectTool(
                                            if (uiState.activeTool == VexioTool.TEXT_BLOCK_TRANSFORM) VexioTool.POINTER else VexioTool.TEXT_BLOCK_TRANSFORM
                                        )
                                    }
                                )
                                Box {
                                    RibbonCommandBtn(
                                        icon = Icons.Default.JoinFull,
                                        label = VexioI18n.booleanGroupTitle(lang),
                                        hasDropdown = true,
                                        onClick = { booleanMenuOpen = true }
                                    )
                                    DropdownMenu(
                                        expanded = booleanMenuOpen,
                                        onDismissRequest = { booleanMenuOpen = false }
                                    ) {
                                        VexioBooleanOp.entries.forEach { op ->
                                            DropdownMenuItem(
                                                text = { Text(VexioI18n.booleanOpName(op, lang)) },
                                                leadingIcon = { Icon(Icons.Default.JoinFull, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                                onClick = {
                                                    booleanMenuOpen = false
                                                    viewModel.performBooleanOp(op)
                                                }
                                            )
                                        }
                                    }
                                }
                                RibbonCommandBtn(
                                    icon = Icons.Default.Search,
                                    label = VexioI18n.findLabel(lang),
                                    tooltip = VexioI18n.findReplaceTitle(lang),
                                    selected = uiState.showFindReplaceDialog,
                                    onClick = { viewModel.setFindReplaceDialogVisible(true) }
                                )
                            }

                            RibbonCommandGroup(title = VexioI18n.codeMacrosGroupTitle(lang), showDividerAfter = false) {
                                RibbonCommandBtn(
                                    icon = Icons.Default.Code,
                                    label = "draw.io / XML",
                                    selected = uiState.showMarkupStudioDialog,
                                    onClick = { viewModel.setMarkupStudioDialogVisible(true) }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.Terminal,
                                    label = "VBA Macros",
                                    tooltip = "Alt+F9",
                                    selected = uiState.showVbaMacroDialog,
                                    onClick = { viewModel.setVbaMacroDialogVisible(true) }
                                )
                                RibbonCommandBtn(
                                    icon = Icons.Default.AutoAwesome,
                                    label = VexioI18n.plan2StripPill(lang),
                                    selected = uiState.isPlan2RibbonExpanded,
                                    onClick = onTogglePlan2Strip
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchActionPill(
    label: String,
    swatchColor: Color,
    isTransparent: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(if (isTransparent) Color.Transparent else swatchColor)
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun InAppStartBackstageOverlay(
    uiState: WorkstationUiState,
    onClose: () -> Unit,
    onCreateNewBlank: () -> Unit,
    onLoadTemplate: (String) -> Unit,
    onOpenFile: () -> Unit,
    onSelectLanguage: (VexioAppLanguage) -> Unit,
    onToggleAutoUpdates: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit
) {
    val lang = uiState.language

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize()
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Focused Startup Rail (Open, New Blank, Continue, Updates — zero export/stencil/page clutter)
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .width(304.dp)
                    .fillMaxHeight()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp)
                ) {
                    FilledTonalButton(
                        onClick = onClose,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("← ${lang.continueCanvasLabel}", maxLines = 1, softWrap = false)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("VEXIO PROFESSIONAL", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Text(VexioI18n.suiteSubtitle(lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider()
                    Button(
                        onClick = onOpenFile,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(lang.openFileLabel, maxLines = 1, softWrap = false)
                    }
                    FilledTonalButton(
                        onClick = onCreateNewBlank,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(VexioI18n.blankIsoA4Short(lang), maxLines = 1, softWrap = false)
                    }
                    Spacer(Modifier.weight(1f))
                    HorizontalDivider()
                    OutlinedButton(onClick = onCheckUpdates, modifier = Modifier.fillMaxWidth()) {
                        Text(lang.checkUpdatesLabel, maxLines = 1, softWrap = false)
                    }
                }
            }

            // Main Startup Content: Hero + Single New Blank Card + Starter Templates + Language & Updates
            Column(
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Text(lang.startHeroTitle, style = MaterialTheme.typography.headlineSmall)
                Text(
                    VexioI18n.startHeroSubtitle(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onCreateNewBlank() }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                            Text(VexioI18n.blankIsoA4Short(lang), style = MaterialTheme.typography.titleMedium)
                            Text(
                                VexioI18n.suiteSubtitle(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text("→", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }

                Text(VexioI18n.starterTemplatesHeading(lang), style = MaterialTheme.typography.titleMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    val accentStroke = MaterialTheme.colorScheme.primary
                    listOf("flowchart", "bpmn", "network", "floorplan", "orgchart", "uml").forEach { slug ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .width(172.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onLoadTemplate(slug) }
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(10.dp)
                            ) {
                                // Crisp Miniature Vector Diagram Preview
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White,
                                    border = BorderStroke(0.75.dp, Color(0xFFCBD5E1)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(78.dp)
                                ) {
                                    androidx.compose.foundation.Canvas(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(8.dp)
                                    ) {
                                        val w = size.width
                                        val h = size.height
                                        val fillSoft = accentStroke.copy(alpha = 0.14f)
                                        val st = Stroke(width = 1.6.dp.toPx())
                                        when (slug) {
                                            "flowchart" -> {
                                                drawRoundRect(fillSoft, Offset(4f, h * 0.3f), androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.4f), CornerRadius(12f))
                                                drawRoundRect(accentStroke, Offset(4f, h * 0.3f), androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.4f), CornerRadius(12f), style = st)
                                                val dm = Path().apply {
                                                    moveTo(w * 0.56f, h * 0.16f); lineTo(w * 0.72f, h * 0.5f)
                                                    lineTo(w * 0.56f, h * 0.84f); lineTo(w * 0.40f, h * 0.5f); close()
                                                }
                                                drawPath(dm, fillSoft); drawPath(dm, accentStroke, style = st)
                                                drawRect(fillSoft, Offset(w * 0.78f, h * 0.28f), androidx.compose.ui.geometry.Size(w * 0.20f, h * 0.44f))
                                                drawRect(accentStroke, Offset(w * 0.78f, h * 0.28f), androidx.compose.ui.geometry.Size(w * 0.20f, h * 0.44f), style = st)
                                                drawLine(accentStroke, Offset(w * 0.32f, h * 0.5f), Offset(w * 0.40f, h * 0.5f), strokeWidth = st.width)
                                                drawLine(accentStroke, Offset(w * 0.72f, h * 0.5f), Offset(w * 0.78f, h * 0.5f), strokeWidth = st.width)
                                            }
                                            "bpmn" -> {
                                                drawRect(accentStroke.copy(alpha = 0.35f), Offset(0f, 2f), androidx.compose.ui.geometry.Size(w, h - 4f), style = Stroke(1.dp.toPx()))
                                                drawLine(accentStroke.copy(alpha = 0.35f), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), strokeWidth = 1.dp.toPx())
                                                drawCircle(Color(0xFF16A34A), radius = h * 0.14f, center = Offset(w * 0.16f, h * 0.28f), style = st)
                                                drawRoundRect(fillSoft, Offset(w * 0.36f, h * 0.12f), androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.3f), CornerRadius(6f))
                                                drawRoundRect(accentStroke, Offset(w * 0.36f, h * 0.12f), androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.3f), CornerRadius(6f), style = st)
                                                drawRoundRect(fillSoft, Offset(w * 0.56f, h * 0.58f), androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.3f), CornerRadius(6f))
                                                drawRoundRect(accentStroke, Offset(w * 0.56f, h * 0.58f), androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.3f), CornerRadius(6f), style = st)
                                                drawLine(accentStroke, Offset(w * 0.50f, h * 0.42f), Offset(w * 0.50f, h * 0.73f), strokeWidth = st.width)
                                                drawLine(accentStroke, Offset(w * 0.50f, h * 0.73f), Offset(w * 0.56f, h * 0.73f), strokeWidth = st.width)
                                            }
                                            "network" -> {
                                                drawCircle(fillSoft, radius = h * 0.22f, center = Offset(w * 0.22f, h * 0.5f))
                                                drawCircle(accentStroke, radius = h * 0.22f, center = Offset(w * 0.22f, h * 0.5f), style = st)
                                                drawRect(fillSoft, Offset(w * 0.58f, h * 0.12f), androidx.compose.ui.geometry.Size(w * 0.34f, h * 0.3f))
                                                drawRect(accentStroke, Offset(w * 0.58f, h * 0.12f), androidx.compose.ui.geometry.Size(w * 0.34f, h * 0.3f), style = st)
                                                drawRect(fillSoft, Offset(w * 0.58f, h * 0.58f), androidx.compose.ui.geometry.Size(w * 0.34f, h * 0.3f))
                                                drawRect(accentStroke, Offset(w * 0.58f, h * 0.58f), androidx.compose.ui.geometry.Size(w * 0.34f, h * 0.3f), style = st)
                                                drawLine(accentStroke, Offset(w * 0.36f, h * 0.44f), Offset(w * 0.58f, h * 0.27f), strokeWidth = st.width)
                                                drawLine(accentStroke, Offset(w * 0.36f, h * 0.56f), Offset(w * 0.58f, h * 0.73f), strokeWidth = st.width)
                                            }
                                            "floorplan" -> {
                                                val wallSt = Stroke(width = 2.6.dp.toPx())
                                                drawRect(Color(0xFF334155), Offset(w * 0.08f, h * 0.12f), androidx.compose.ui.geometry.Size(w * 0.84f, h * 0.76f), style = wallSt)
                                                drawLine(Color(0xFF334155), Offset(w * 0.52f, h * 0.12f), Offset(w * 0.52f, h * 0.58f), strokeWidth = wallSt.width)
                                                drawArc(accentStroke, startAngle = 270f, sweepAngle = 90f, useCenter = false, topLeft = Offset(w * 0.40f, h * 0.58f), size = androidx.compose.ui.geometry.Size(w * 0.24f, h * 0.30f), style = st)
                                            }
                                            "orgchart" -> {
                                                drawRoundRect(fillSoft, Offset(w * 0.34f, h * 0.08f), androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.28f), CornerRadius(5f))
                                                drawRoundRect(accentStroke, Offset(w * 0.34f, h * 0.08f), androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.28f), CornerRadius(5f), style = st)
                                                listOf(0.08f, 0.38f, 0.68f).forEach { lx ->
                                                    drawRoundRect(fillSoft, Offset(w * lx, h * 0.64f), androidx.compose.ui.geometry.Size(w * 0.24f, h * 0.26f), CornerRadius(4f))
                                                    drawRoundRect(accentStroke, Offset(w * lx, h * 0.64f), androidx.compose.ui.geometry.Size(w * 0.24f, h * 0.26f), CornerRadius(4f), style = st)
                                                    drawLine(accentStroke, Offset(w * (lx + 0.12f), h * 0.50f), Offset(w * (lx + 0.12f), h * 0.64f), strokeWidth = st.width)
                                                }
                                                drawLine(accentStroke, Offset(w * 0.50f, h * 0.36f), Offset(w * 0.50f, h * 0.50f), strokeWidth = st.width)
                                                drawLine(accentStroke, Offset(w * 0.20f, h * 0.50f), Offset(w * 0.80f, h * 0.50f), strokeWidth = st.width)
                                            }
                                            else -> {
                                                drawRect(fillSoft, Offset(w * 0.08f, h * 0.14f), androidx.compose.ui.geometry.Size(w * 0.36f, h * 0.72f))
                                                drawRect(accentStroke, Offset(w * 0.08f, h * 0.14f), androidx.compose.ui.geometry.Size(w * 0.36f, h * 0.72f), style = st)
                                                drawLine(accentStroke, Offset(w * 0.08f, h * 0.38f), Offset(w * 0.44f, h * 0.38f), strokeWidth = st.width)
                                                drawRect(fillSoft, Offset(w * 0.58f, h * 0.14f), androidx.compose.ui.geometry.Size(w * 0.36f, h * 0.72f))
                                                drawRect(accentStroke, Offset(w * 0.58f, h * 0.14f), androidx.compose.ui.geometry.Size(w * 0.36f, h * 0.72f), style = st)
                                                drawLine(accentStroke, Offset(w * 0.58f, h * 0.38f), Offset(w * 0.94f, h * 0.38f), strokeWidth = st.width)
                                                drawLine(accentStroke, Offset(w * 0.44f, h * 0.50f), Offset(w * 0.58f, h * 0.50f), strokeWidth = st.width)
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = VexioI18n.templateTitle(slug, lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(VexioI18n.languageAndUpdatesHeading(lang), style = MaterialTheme.typography.titleSmall)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            VexioAppLanguage.entries.forEach { l ->
                                ExpressivePlan2ActionPill(
                                    label = "${l.badge} • ${l.nativeName}",
                                    selected = uiState.language == l,
                                    onClick = { onSelectLanguage(l) }
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = uiState.autoCheckUpdates,
                                onCheckedChange = onToggleAutoUpdates
                            )
                            Text(VexioI18n.autoCheckUpdatesCheckbox(lang), style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = VexioI18n.localizeUpdateStatus(
                                    uiState.updateStatusMessage,
                                    uiState.availableUpdateTag,
                                    lang
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Material 3 Expressive Plan 2 Enterprise Control Strip surfacing:
 * - Constructive 2D Boolean Operations pill group (`Union`, `Combine`, `Fragment`, `Intersect`, `Subtract`, `Trim`, `Join`, `Offset`)
 * - `6×4` Themes & Variants selector + Visual Effects presets (`grad_linear`, `shadow_soft`, `bevel_3d`, `sketchy`)
 * - Subprocess Drill-Down & Diagram Compare actions
 * - Data Visualizer, Cloud Discovery, Entra/LDIF Org Chart, HLC CRDT sync, and `.pptx`/`.docx`/Power Automate/Power BI exports
 */
@Composable
private fun Plan2ExpressiveControlStrip(
    uiState: WorkstationUiState,
    onBooleanOp: (VexioBooleanOp) -> Unit,
    onSelectTheme: (String, Int) -> Unit,
    onToggleVisualPreset: (VexioVisualPreset) -> Unit,
    onCreateSubprocess: () -> Unit,
    onCompareDiagram: () -> Unit,
    onImportDataVisualizer: () -> Unit,
    onImportCloudDiscovery: () -> Unit,
    onImportEntraOrgChart: () -> Unit,
    onSyncCrdtPeerDelta: () -> Unit,
    onExportPlan2Format: (String) -> Unit
) {
    val lang = uiState.language
    var themeMenuExpanded by remember { mutableStateOf(false) }
    var exportMenuExpanded by remember { mutableStateOf(false) }
    val activeThemeDisplay = remember(uiState.activeThemeSlug, lang) {
        VexioThemePreset.fromSlug(uiState.activeThemeSlug)?.let { VexioI18n.themePresetName(it, lang) }
            ?: VexioI18n.themePresetName(VexioThemePreset.MODERN, lang)
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            // 1. Boolean Operations Pill Group
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = VexioI18n.booleanGroupTitle(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    VexioBooleanOp.entries.forEach { op ->
                        val active = uiState.lastBooleanOp == op.slug
                        ExpressivePlan2ActionPill(
                            label = VexioI18n.booleanOpName(op, lang),
                            selected = active,
                            onClick = { onBooleanOp(op) }
                        )
                    }
                }
            }

            // 2. 6×4 Theme & Effects Selector Group
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Box {
                        ExpressivePlan2ActionPill(
                            label = VexioI18n.themeLabelPrefix(activeThemeDisplay, lang),
                            selected = true,
                            onClick = { themeMenuExpanded = true }
                        )
                        DropdownMenu(
                            expanded = themeMenuExpanded,
                            onDismissRequest = { themeMenuExpanded = false }
                        ) {
                            VexioThemePreset.entries.forEach { preset ->
                                DropdownMenuItem(
                                    text = { Text("${VexioI18n.themePresetName(preset, lang)} (${VexioI18n.variantsSuffix(lang)})") },
                                    leadingIcon = {
                                        if (preset.slug == uiState.activeThemeSlug) {
                                            Icon(Icons.Default.Check, contentDescription = null)
                                        }
                                    },
                                    onClick = {
                                        themeMenuExpanded = false
                                        onSelectTheme(preset.slug, uiState.activeThemeVariant)
                                    }
                                )
                            }
                        }
                    }

                    (0..3).forEach { variantIdx ->
                        ExpressivePlan2ActionPill(
                            label = "V${variantIdx + 1}",
                            selected = uiState.activeThemeVariant == variantIdx,
                            onClick = { onSelectTheme(uiState.activeThemeSlug, variantIdx) }
                        )
                    }

                    VerticalDivider(
                        modifier = Modifier
                            .height(18.dp)
                            .padding(horizontal = 2.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    VexioVisualPreset.entries.forEach { preset ->
                        ExpressivePlan2ActionPill(
                            label = VexioI18n.visualPresetName(preset, lang),
                            selected = preset.slug in uiState.activeVisualPresets,
                            onClick = { onToggleVisualPreset(preset) }
                        )
                    }
                }
            }

            // 3. Subprocess Drill-Down & Diagram Compare Actions
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    val subLabel = if (uiState.subprocessLinks.isNotEmpty()) {
                        "Subprocess (+) [${uiState.subprocessLinks.size}]"
                    } else {
                        "Subprocess (+)"
                    }
                    ExpressivePlan2ActionPill(
                        label = subLabel,
                        selected = uiState.subprocessLinks.containsKey(uiState.selectedShapeId),
                        onClick = onCreateSubprocess
                    )

                    val compareSummary = uiState.lastCompareSummary
                    val compareLabel = if (compareSummary != null) {
                        "Compare +${compareSummary.addedCount}/~${compareSummary.modifiedCount}/-${compareSummary.removedCount}"
                    } else {
                        "Diagram Compare"
                    }
                    ExpressivePlan2ActionPill(
                        label = compareLabel,
                        selected = compareSummary != null,
                        onClick = onCompareDiagram
                    )
                }
            }

            // 4. Data Visualizer, Cloud Discovery, Entra/LDIF Org, CRDT Sync & Plan 2 Exports
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    ExpressivePlan2ActionPill(
                        label = "Data Visualizer",
                        selected = uiState.lastDataVisualizerShapeCount > 0,
                        onClick = onImportDataVisualizer
                    )
                    ExpressivePlan2ActionPill(
                        label = "Cloud Discovery",
                        selected = uiState.lastCloudDiscoveryShapeCount > 0,
                        onClick = onImportCloudDiscovery
                    )
                    ExpressivePlan2ActionPill(
                        label = "Entra / LDIF Org",
                        selected = uiState.lastOrgChartShapeCount > 0,
                        onClick = onImportEntraOrgChart
                    )
                    ExpressivePlan2ActionPill(
                        label = "CRDT Sync (L${uiState.crdtLogicalClock})",
                        selected = uiState.crdtAppliedOpsCount > 0,
                        onClick = onSyncCrdtPeerDelta
                    )

                    Box {
                        ExpressivePlan2ActionPill(
                            label = uiState.lastPlan2ExportFormat?.let { "Exported .$it" } ?: "Plan 2 Export ▾",
                            selected = uiState.lastPlan2ExportFormat != null,
                            onClick = { exportMenuExpanded = true }
                        )
                        DropdownMenu(
                            expanded = exportMenuExpanded,
                            onDismissRequest = { exportMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("PowerPoint Slide Deck (.pptx)") },
                                onClick = {
                                    exportMenuExpanded = false
                                    onExportPlan2Format("pptx")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Word Process Spec (.docx)") },
                                onClick = {
                                    exportMenuExpanded = false
                                    onExportPlan2Format("docx")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Power Automate Workflow (flow.json)") },
                                onClick = {
                                    exportMenuExpanded = false
                                    onExportPlan2Format("flow.json")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Power BI Visual Mapping (pbi.json)") },
                                onClick = {
                                    exportMenuExpanded = false
                                    onExportPlan2Format("pbi.json")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressivePlan2ActionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val pillShape = rememberExpressiveToolButtonShape(isSelected = selected)
    val scale by rememberExpressiveScaleState(emphasized = selected)
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        animationSpec = VexioExpressiveMotion.crispEffectsSpring(),
        label = "Plan2PillBg"
    )
    val fgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = VexioExpressiveMotion.crispEffectsSpring(),
        label = "Plan2PillFg"
    )

    Surface(
        shape = pillShape,
        color = bgColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .scale(scale)
            .clip(pillShape)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fgColor,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun ShapeSheetFormulaBar(
    uiState: WorkstationUiState,
    formulaFocusRequester: FocusRequester,
    onFormulaChanged: (String) -> Unit,
    onForceSetfToggled: (Boolean) -> Unit,
    onCommitFormula: () -> Unit
) {
    val semanticColors = LocalVexioSemanticColors.current
    val activeCell = uiState.shapeSheetCells.firstOrNull { it.cellName == uiState.activeCellName }
    val isGuarded = activeCell?.isGuarded == true
    val hasError = uiState.lastFormulaStatus != FormulaCommitStatus.OK

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            // Shape!Cell Reference Pill
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Functions,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = semanticColors.formulaSyntaxKeyword
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Sheet.${uiState.selectedShapeId}!${uiState.activeCellName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (isGuarded) {
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = semanticColors.guardBadgeContainer
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = semanticColors.guardBadgeForeground
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "GUARD",
                            style = MaterialTheme.typography.labelSmall,
                            color = semanticColors.guardBadgeForeground
                        )
                    }
                }
            }

            Spacer(Modifier.width(10.dp))
            Text(
                text = "=",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(8.dp))

            // Monospace Formula Input Field
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .border(
                        width = 1.dp,
                        color = if (hasError) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                BasicTextField(
                    value = uiState.formulaBarInput,
                    onValueChange = onFormulaChanged,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = FontFamily.Monospace
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(formulaFocusRequester)
                        .onPreviewKeyEvent { ev ->
                            if (ev.type == KeyEventType.KeyDown && ev.key == Key.Enter) {
                                onCommitFormula()
                                true
                            } else {
                                false
                            }
                        }
                )
            }

            Spacer(Modifier.width(8.dp))

            // SETF(GetRef(...)) Override Checkbox for GUARD() cells
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onForceSetfToggled(!uiState.forceSetfOverride) }
                    .padding(end = 6.dp)
            ) {
                Checkbox(
                    checked = uiState.forceSetfOverride,
                    onCheckedChange = onForceSetfToggled,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "SETF",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (uiState.forceSetfOverride) {
                        semanticColors.setfOverrideAccent
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            Spacer(Modifier.width(6.dp))

            FilledTonalButton(
                onClick = onCommitFormula,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Apply Formula",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(VexioI18n.applyButton(uiState.language), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

private fun resolveToolIcon(tool: VexioTool): ImageVector = when (tool) {
    VexioTool.POINTER -> VexioIcons.Pointer
    VexioTool.PAN_HAND -> VexioIcons.PanHand
    VexioTool.CONNECTOR -> VexioIcons.ConnectorOrthogonal
    VexioTool.LINE -> VexioIcons.LineSegment
    VexioTool.ARC -> VexioIcons.CircularArc
    VexioTool.FREEFORM -> VexioIcons.FreeformSpline
    VexioTool.RECTANGLE -> VexioIcons.Rectangle
    VexioTool.ROUNDED_RECT -> VexioIcons.RoundedRect
    VexioTool.ELLIPSE -> VexioIcons.Ellipse
    VexioTool.DIAMOND -> VexioIcons.Diamond
    VexioTool.TRIANGLE -> VexioIcons.Triangle
    VexioTool.HEXAGON -> VexioIcons.Hexagon
    VexioTool.STAR -> VexioIcons.Star
    VexioTool.TEXT_BLOCK -> VexioIcons.TextTool
    VexioTool.STYLUS_INK -> VexioIcons.MarkupPen
    VexioTool.HIGHLIGHTER -> VexioIcons.Highlighter
    VexioTool.EDIT_VERTICES -> VexioIcons.EditVertices
    VexioTool.INK_ERASER -> VexioIcons.InkEraser
    VexioTool.CONNECTION_POINT -> VexioIcons.ConnectionPoint
    VexioTool.TEXT_BLOCK_TRANSFORM -> VexioIcons.TextBlockTransform
    VexioTool.FORMAT_PAINTER -> VexioIcons.FormatPainter
    VexioTool.WALL -> VexioIcons.ArchitecturalWall
    VexioTool.DIMENSION -> VexioIcons.AssociativeDimension
}

/**
 * Clean, High-Density Visio Stencil Navigator with:
 * - Compact single-line header + `2-Column Visual Tile Grid` / `1-Column List` toggle + `+` Actions menu
 * - Integrated Search + Category Dropdown selector (zero duplicate horizontal chip bar!)
 * - Crisp 2-Column Visual Stencil Tiles showing 12–16 shapes at a glance with drag & drop and localized titles
 */
@Composable
private fun StencilMasterDrawerPane(
    uiState: WorkstationUiState,
    posture: AdaptiveWorkstationPosture,
    onSelectCategory: (String) -> Unit,
    onMasterSelected: (StencilMasterItem) -> Unit,
    onMasterDoubleClicked: (StencilMasterItem) -> Unit,
    onToggleGridView: () -> Unit = {},
    onImportStencilRequested: () -> Unit = {},
    onOpenOfficialCatalogRequested: () -> Unit = {},
    onAddToMyShapesRequested: () -> Unit = {},
    onExportMyShapesVssxRequested: () -> Unit = {},
    onOpenNewWindowRequested: () -> Unit
) {
    val lang = uiState.language
    var searchQuery by remember { mutableStateOf("") }
    var actionsMenuOpen by remember { mutableStateOf(false) }
    var categoryDropdownOpen by remember { mutableStateOf(false) }
    var expandedCategories by remember {
        mutableStateOf(
            setOf(
                "Basic Shapes",
                "Basic Flowchart",
                "Arrows & Connectors",
                "BPMN 2.0",
                "UML 2.5"
            )
        )
    }

    val drawerWidth = if (posture == AdaptiveWorkstationPosture.COMPACT_CONVERTIBLE) 224.dp else 258.dp
    val trimmedQuery = searchQuery.trim()
    val visibleCategories = remember(uiState.selectedStencilCategory, uiState.stencilCategories) {
        if (uiState.selectedStencilCategory != "All" &&
            uiState.selectedStencilCategory in uiState.stencilCategories
        ) {
            listOf(uiState.selectedStencilCategory)
        } else {
            uiState.stencilCategories
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .width(drawerWidth)
            .fillMaxHeight()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Sleek Single-Line Stencil Header (Title + 2-Col Grid Toggle + Expand/Collapse + '+' Stencil Menu)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .padding(horizontal = 10.dp)
            ) {
                Text(
                    text = "${lang.importStencilLabel.substringAfter(" ").substringBefore(" ").takeIf { false } ?: VexioI18n.shortImportStencil(lang)} (${uiState.stencilMasters.size})",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                CompactHeaderIconButton(
                    icon = if (uiState.isStencilGridMode) VexioIcons.Grid2Col else VexioIcons.ListView,
                    tooltip = if (uiState.isStencilGridMode) VexioI18n.listViewTooltip(lang) else VexioI18n.gridViewTooltip(lang),
                    active = uiState.isStencilGridMode,
                    onClick = onToggleGridView
                )

                val allExpanded = expandedCategories.size >= uiState.stencilCategories.size
                CompactHeaderIconButton(
                    icon = if (allExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    tooltip = if (allExpanded) VexioI18n.collapseLabel(lang) else VexioI18n.expandAllLabel(lang),
                    onClick = {
                        expandedCategories = if (allExpanded) {
                            setOf("Basic Shapes", "Basic Flowchart")
                        } else {
                            uiState.stencilCategories.toSet()
                        }
                    }
                )

                Box {
                    CompactHeaderIconButton(
                        icon = Icons.Default.LibraryAdd,
                        tooltip = VexioI18n.stencilActionsTooltip(lang),
                        active = actionsMenuOpen,
                        onClick = { actionsMenuOpen = true }
                    )
                    DropdownMenu(
                        expanded = actionsMenuOpen,
                        onDismissRequest = { actionsMenuOpen = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(lang.importStencilLabel) },
                            leadingIcon = { Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            onClick = {
                                actionsMenuOpen = false
                                onImportStencilRequested()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(VexioI18n.officialCatalogTitle(lang)) },
                            leadingIcon = { Icon(Icons.Default.LibraryAdd, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            onClick = {
                                actionsMenuOpen = false
                                onOpenOfficialCatalogRequested()
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text(VexioI18n.ctxAddToMyShapes(lang)) },
                            leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            onClick = {
                                actionsMenuOpen = false
                                onAddToMyShapesRequested()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(VexioI18n.exportMyShapesVssxMenu(lang)) },
                            leadingIcon = { Icon(Icons.Default.IosShare, contentDescription = null, modifier = Modifier.size(17.dp)) },
                            onClick = {
                                actionsMenuOpen = false
                                onExportMyShapesVssxRequested()
                            }
                        )
                    }
                }
            }

            // 2. Compact Search + Category Pack Selector Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .border(0.85.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(7.dp))
                        .padding(horizontal = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = VexioI18n.findLabel(lang) + "…",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { searchQuery = "" }
                        )
                    }
                }

                Box {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = if (uiState.selectedStencilCategory != "All") {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .height(28.dp)
                            .widthIn(max = 96.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .clickable { categoryDropdownOpen = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.padding(horizontal = 7.dp)
                        ) {
                            Text(
                                text = VexioI18n.localizeStencilCategory(uiState.selectedStencilCategory, lang),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (uiState.selectedStencilCategory != "All") {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                imageVector = Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = categoryDropdownOpen,
                        onDismissRequest = { categoryDropdownOpen = false },
                        modifier = Modifier
                            .width(260.dp)
                            .heightIn(max = 380.dp)
                    ) {
                        (listOf("All") + uiState.stencilCategories).forEach { cat ->
                            val selected = uiState.selectedStencilCategory == cat
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = VexioI18n.localizeStencilCategory(cat, lang),
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    if (selected) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                                    }
                                },
                                onClick = {
                                    categoryDropdownOpen = false
                                    onSelectCategory(cat)
                                    if (cat != "All") {
                                        expandedCategories = expandedCategories + cat
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 3. Stencil Packs Accordion + 2-Column Visual Icon Grid (or Compact 1-Column List)
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                visibleCategories.forEach { category ->
                    val localizedCat = VexioI18n.localizeStencilCategory(category, lang)
                    val mastersInCat = uiState.stencilMasters.filter { m ->
                        val locTitle = VexioI18n.localizeStencilTitle(m.title, lang)
                        m.category == category && (
                            trimmedQuery.isEmpty() ||
                                m.title.contains(trimmedQuery, ignoreCase = true) ||
                                locTitle.contains(trimmedQuery, ignoreCase = true) ||
                                m.category.contains(trimmedQuery, ignoreCase = true) ||
                                localizedCat.contains(trimmedQuery, ignoreCase = true) ||
                                m.prompt.contains(trimmedQuery, ignoreCase = true)
                            )
                    }
                    if (mastersInCat.isNotEmpty()) {
                        val isExpanded = trimmedQuery.isNotEmpty() ||
                            uiState.selectedStencilCategory == category ||
                            category in expandedCategories

                        item(key = "header::$category") {
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(7.dp))
                                    .clickable {
                                        if (isExpanded) {
                                            expandedCategories = expandedCategories - category
                                            if (uiState.selectedStencilCategory == category) {
                                                onSelectCategory("All")
                                            }
                                        } else {
                                            expandedCategories = expandedCategories + category
                                        }
                                    }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = localizedCat,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${mastersInCat.size}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(start = 4.dp)
                                    )
                                }
                            }
                        }

                        if (isExpanded) {
                            if (uiState.isStencilGridMode) {
                                val rows = mastersInCat.chunked(2)
                                items(rows, key = { pair -> "grid::${pair.first().masterId}" }) { rowPair ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        rowPair.forEach { master ->
                                            Box(modifier = Modifier.weight(1f)) {
                                                DraggableStencilMasterCard(
                                                    windowInstanceId = uiState.windowInstanceId,
                                                    master = master,
                                                    lang = lang,
                                                    compactGridTile = true,
                                                    isHighlighted = uiState.highlightedStencilMasterId == master.masterId,
                                                    onSelect = { onMasterSelected(master) },
                                                    onDoubleClickAdd = { onMasterDoubleClicked(master) },
                                                    onOpenNewWindowRequested = onOpenNewWindowRequested
                                                )
                                            }
                                        }
                                        if (rowPair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                items(mastersInCat, key = { "list::${it.masterId}" }) { master ->
                                    DraggableStencilMasterCard(
                                        windowInstanceId = uiState.windowInstanceId,
                                        master = master,
                                        lang = lang,
                                        compactGridTile = false,
                                        isHighlighted = uiState.highlightedStencilMasterId == master.masterId,
                                        onSelect = { onMasterSelected(master) },
                                        onDoubleClickAdd = { onMasterDoubleClicked(master) },
                                        onOpenNewWindowRequested = onOpenNewWindowRequested
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class ParsedComposeSvgPath(
    val path: Path,
    val fillColor: Color?,
    val strokeColor: Color?,
    val strokeWidthPx: Float
)

private data class ParsedComposeSvgDoc(
    val viewBoxW: Float,
    val viewBoxH: Float,
    val shapes: List<ParsedComposeSvgPath>
)

private fun extractSvgAttr(name: String, tagSlice: String): String? {
    val needle = "$name=\""
    val start = tagSlice.indexOf(needle)
    if (start < 0) return null
    val valStart = start + needle.length
    val valEnd = tagSlice.indexOf('"', valStart)
    if (valEnd < 0) return null
    return tagSlice.substring(valStart, valEnd)
}

private fun parseSvgHexColor(raw: String?, fallback: Color): Color? {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isEmpty() || trimmed == "none") return null
    if (trimmed.startsWith("url(")) return fallback.copy(alpha = 0.16f)
    val hex = trimmed.removePrefix("#")
    if (hex.length == 6) {
        val rgb = hex.toLongOrNull(16)
        if (rgb != null) {
            return Color(0xFF000000L or rgb)
        }
    }
    return fallback
}

private fun parseSvgPointsToPath(pointsStr: String, closePoly: Boolean): Path? {
    val nums = pointsStr.trim().split(Regex("[\\s,]+")).mapNotNull { it.toFloatOrNull() }
    if (nums.size < 4) return null
    return Path().apply {
        moveTo(nums[0], nums[1])
        var idx = 2
        while (idx + 1 < nums.size) {
            lineTo(nums[idx], nums[idx + 1])
            idx += 2
        }
        if (closePoly) close()
    }
}

private fun parseStencilSvgDoc(svg: String, defaultAccent: Color): ParsedComposeSvgDoc {
    if (svg.isBlank()) return ParsedComposeSvgDoc(144f, 96f, emptyList())

    var viewW = 144f
    var viewH = 96f
    val svgTagEnd = svg.indexOf('>')
    if (svgTagEnd > 0) {
        val header = svg.substring(0, svgTagEnd)
        val vb = extractSvgAttr("viewBox", header)
        if (!vb.isNullOrBlank()) {
            val parts = vb.trim().split(Regex("[\\s,]+")).mapNotNull { it.toFloatOrNull() }
            if (parts.size == 4 && parts[2] > 1f && parts[3] > 1f) {
                viewW = parts[2]
                viewH = parts[3]
            }
        }
    }

    val groupIdx = svg.indexOf("data-shape-id=")
    val defsEndIdx = svg.indexOf("</defs>")
    val startOffset = when {
        groupIdx >= 0 -> groupIdx
        defsEndIdx >= 0 -> defsEndIdx + 7
        svgTagEnd >= 0 -> svgTagEnd + 1
        else -> 0
    }
    val body = svg.substring(startOffset)
    val list = mutableListOf<ParsedComposeSvgPath>()
    val tagRegex = Regex("""<(path|polygon|polyline|rect|circle|ellipse|line)\b([^>]*)/?>""")

    for (m in tagRegex.findAll(body)) {
        val elemName = m.groupValues[1]
        val attrs = m.groupValues[2]
        val fillRaw = extractSvgAttr("fill", attrs)
        val strokeRaw = extractSvgAttr("stroke", attrs)

        if (elemName == "rect" && groupIdx < 0 &&
            fillRaw?.equals("#ffffff", ignoreCase = true) == true &&
            strokeRaw == null
        ) {
            continue
        }

        val parsedPath: Path? = when (elemName) {
            "path" -> {
                val d = extractSvgAttr("d", attrs)
                if (!d.isNullOrBlank()) {
                    runCatching { PathParser().parsePathString(d).toPath() }.getOrNull()
                } else {
                    null
                }
            }
            "polygon" -> extractSvgAttr("points", attrs)?.let { parseSvgPointsToPath(it, closePoly = true) }
            "polyline" -> extractSvgAttr("points", attrs)?.let { parseSvgPointsToPath(it, closePoly = false) }
            "rect" -> {
                val rx = extractSvgAttr("x", attrs)?.toFloatOrNull() ?: 0f
                val ry = extractSvgAttr("y", attrs)?.toFloatOrNull() ?: 0f
                val rw = extractSvgAttr("width", attrs)?.toFloatOrNull() ?: 0f
                val rh = extractSvgAttr("height", attrs)?.toFloatOrNull() ?: 0f
                if (rw > 0.1f && rh > 0.1f) {
                    Path().apply {
                        addRect(androidx.compose.ui.geometry.Rect(rx, ry, rx + rw, ry + rh))
                    }
                } else {
                    null
                }
            }
            "circle" -> {
                val cx = extractSvgAttr("cx", attrs)?.toFloatOrNull() ?: 0f
                val cy = extractSvgAttr("cy", attrs)?.toFloatOrNull() ?: 0f
                val r = extractSvgAttr("r", attrs)?.toFloatOrNull() ?: 0f
                if (r > 0.1f) {
                    Path().apply {
                        addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r))
                    }
                } else {
                    null
                }
            }
            "ellipse" -> {
                val cx = extractSvgAttr("cx", attrs)?.toFloatOrNull() ?: 0f
                val cy = extractSvgAttr("cy", attrs)?.toFloatOrNull() ?: 0f
                val rx = extractSvgAttr("rx", attrs)?.toFloatOrNull() ?: 0f
                val ry = extractSvgAttr("ry", attrs)?.toFloatOrNull() ?: 0f
                if (rx > 0.1f && ry > 0.1f) {
                    Path().apply {
                        addOval(androidx.compose.ui.geometry.Rect(cx - rx, cy - ry, cx + rx, cy + ry))
                    }
                } else {
                    null
                }
            }
            "line" -> {
                val x1 = extractSvgAttr("x1", attrs)?.toFloatOrNull() ?: 0f
                val y1 = extractSvgAttr("y1", attrs)?.toFloatOrNull() ?: 0f
                val x2 = extractSvgAttr("x2", attrs)?.toFloatOrNull() ?: 0f
                val y2 = extractSvgAttr("y2", attrs)?.toFloatOrNull() ?: 0f
                Path().apply {
                    moveTo(x1, y1)
                    lineTo(x2, y2)
                }
            }
            else -> null
        }

        if (parsedPath != null) {
            val fill = if (elemName == "line" || elemName == "polyline") {
                parseSvgHexColor(fillRaw ?: "none", defaultAccent)
            } else {
                parseSvgHexColor(fillRaw, defaultAccent)
            }
            val stroke = parseSvgHexColor(strokeRaw, defaultAccent)
            val sw = extractSvgAttr("stroke-width", attrs)?.toFloatOrNull() ?: 1.3f
            list.add(ParsedComposeSvgPath(parsedPath, fill, stroke, sw))
        }
    }
    return ParsedComposeSvgDoc(viewW, viewH, list)
}

private val stencilPreviewBitmapCache = LruCache<String, ImageBitmap>(512)

private class StencilCardDragShadowBuilder(
    private val density: Float,
    private val title: String,
    private val previewBitmap: Bitmap?
) : View.DragShadowBuilder() {
    private val widthPx = (196f * density.coerceAtLeast(1f)).toInt().coerceAtLeast(120)
    private val heightPx = (52f * density.coerceAtLeast(1f)).toInt().coerceAtLeast(40)

    override fun onProvideShadowMetrics(outShadowSize: Point, outShadowTouchPoint: Point) {
        outShadowSize.set(widthPx, heightPx)
        outShadowTouchPoint.set(widthPx / 3, heightPx / 2)
    }

    override fun onDrawShadow(canvas: android.graphics.Canvas) {
        val d = density.coerceAtLeast(1f)
        val rect = RectF(1.5f * d, 1.5f * d, widthPx - 1.5f * d, heightPx - 1.5f * d)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = android.graphics.Color.argb(244, 248, 250, 252)
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.8f * d
            color = android.graphics.Color.rgb(37, 99, 235)
        }
        canvas.drawRoundRect(rect, 11f * d, 11f * d, bgPaint)
        canvas.drawRoundRect(rect, 11f * d, 11f * d, borderPaint)

        val iconLeft = 8f * d
        val iconTop = 7f * d
        val iconW = 50f * d
        val iconH = heightPx - 14f * d
        val iconRect = RectF(iconLeft, iconTop, iconLeft + iconW, iconTop + iconH)
        val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = android.graphics.Color.WHITE
        }
        canvas.drawRoundRect(iconRect, 6f * d, 6f * d, whitePaint)

        val bmp = previewBitmap
        if (bmp != null && bmp.width > 0 && bmp.height > 0) {
            val pad = 3f * d
            val availW = (iconW - pad * 2f).coerceAtLeast(1f)
            val availH = (iconH - pad * 2f).coerceAtLeast(1f)
            val fit = minOf(availW / bmp.width.toFloat(), availH / bmp.height.toFloat())
            val dw = bmp.width * fit
            val dh = bmp.height * fit
            val dx = iconLeft + (iconW - dw) * 0.5f
            val dy = iconTop + (iconH - dh) * 0.5f
            canvas.drawBitmap(bmp, null, RectF(dx, dy, dx + dw, dy + dh), Paint(Paint.FILTER_BITMAP_FLAG))
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(15, 23, 42)
            textSize = 12.5f * d
            isFakeBoldText = true
        }
        val clippedTitle = if (title.length > 20) title.take(19) + "…" else title
        canvas.drawText(clippedTitle, iconLeft + iconW + 8f * d, heightPx * 0.57f, textPaint)
    }
}

private fun startStencilSystemDrag(
    hostView: View,
    masterTitle: String,
    jsonPayload: String,
    previewBitmap: Bitmap?,
    density: Float
): Boolean {
    val item = ClipData.Item(jsonPayload)
    val clipData = ClipData(
        masterTitle,
        arrayOf(VEXIO_MASTER_CLIP_MIME, ClipDescription.MIMETYPE_TEXT_PLAIN),
        item
    )
    val shadow = StencilCardDragShadowBuilder(density, masterTitle, previewBitmap)
    val startedGlobal = runCatching {
        hostView.startDragAndDrop(
            clipData,
            shadow,
            jsonPayload,
            View.DRAG_FLAG_GLOBAL or View.DRAG_FLAG_GLOBAL_URI_READ
        )
    }.getOrDefault(false)
    if (startedGlobal) return true
    return runCatching {
        hostView.startDragAndDrop(clipData, shadow, jsonPayload, 0)
    }.getOrDefault(false)
}

/**
 * Stencil Master card supporting:
 * - Single-click / tap: selects & highlights the master in the Stencil Navigator
 * - Double-click / double-tap: adds the stencil directly to the center of the visible diagram
 * - Immediate Mouse / Trackpad / Stylus / Touch Drag & Drop (`View.startDragAndDrop`) onto the canvas & across windows
 */
@Composable
private fun DraggableStencilMasterCard(
    windowInstanceId: String,
    master: StencilMasterItem,
    lang: VexioAppLanguage,
    compactGridTile: Boolean = true,
    isHighlighted: Boolean,
    onSelect: () -> Unit,
    onDoubleClickAdd: () -> Unit,
    onOpenNewWindowRequested: () -> Unit
) {
    var cardMenuExpanded by remember { mutableStateOf(false) }
    val hostView = LocalView.current
    val density = LocalDensity.current.density
    val primaryStroke = MaterialTheme.colorScheme.primary
    val localizedTitle = remember(master.title, lang) {
        VexioI18n.localizeStencilTitle(master.title, lang)
    }
    val decodedPngPreview = remember(master.masterId, master.pngDataUrl) {
        val prefix = "data:image/png;base64,"
        if (master.pngDataUrl.startsWith(prefix)) {
            val cacheKey = "${master.masterId}::${master.pngDataUrl.hashCode()}"
            stencilPreviewBitmapCache.get(cacheKey) ?: runCatching {
                val raw = Base64.decode(master.pngDataUrl.removePrefix(prefix), Base64.DEFAULT)
                BitmapFactory.decodeByteArray(raw, 0, raw.size)?.asImageBitmap()?.also { bmp ->
                    stencilPreviewBitmapCache.put(cacheKey, bmp)
                }
            }.getOrNull()
        } else {
            null
        }
    }
    val parsedSvgDoc = remember(master.svgPreview, primaryStroke, decodedPngPreview != null) {
        if (decodedPngPreview != null) {
            ParsedComposeSvgDoc(144f, 96f, emptyList())
        } else {
            parseStencilSvgDoc(master.svgPreview, primaryStroke)
        }
    }

    val jsonPayload = remember(windowInstanceId, master) {
        Json.encodeToString(
            CrossWindowShapePayload(
                sourceWindowId = windowInstanceId,
                masterId = master.masterId,
                title = master.title,
                widthFormula = master.defaultWidthFormula,
                heightFormula = master.defaultHeightFormula,
                fillFormula = master.fillFormula,
                category = master.category
            )
        )
    }

    @Composable
    fun StencilArtworkBox(boxModifier: Modifier) {
        Surface(
            shape = RoundedCornerShape(7.dp),
            color = Color(0xFFFFFFFF),
            border = BorderStroke(0.75.dp, Color(0xFFCBD5E1)),
            modifier = boxModifier
        ) {
            if (decodedPngPreview != null) {
                Image(
                    bitmap = decodedPngPreview,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                )
            } else {
                val fillTint = primaryStroke.copy(alpha = 0.14f)
                androidx.compose.foundation.Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    if (parsedSvgDoc.shapes.isNotEmpty()) {
                        val srcW = parsedSvgDoc.viewBoxW
                        val srcH = parsedSvgDoc.viewBoxH
                        val fitScale = minOf(w / srcW, h / srcH)
                        val offX = (w - srcW * fitScale) * 0.5f
                        val offY = (h - srcH * fitScale) * 0.5f
                        withTransform({
                            translate(left = offX, top = offY)
                            scale(scaleX = fitScale, scaleY = fitScale, pivot = Offset.Zero)
                        }) {
                            parsedSvgDoc.shapes.forEach { seg ->
                                if (seg.fillColor != null) {
                                    drawPath(seg.path, color = seg.fillColor)
                                }
                                if (seg.strokeColor != null) {
                                    drawPath(
                                        seg.path,
                                        color = seg.strokeColor,
                                        style = Stroke(
                                            width = seg.strokeWidthPx.coerceAtLeast(1.1f),
                                            cap = androidx.compose.ui.graphics.StrokeCap.Round,
                                            join = androidx.compose.ui.graphics.StrokeJoin.Round
                                        )
                                    )
                                }
                            }
                        }
                    } else {
                        val strokeStyle = Stroke(width = 1.7.dp.toPx())
                        val low = master.title.lowercase()
                        when {
                            master.shapeKind == "Circle" || "event" in low || "pump" in low -> {
                                val r = minOf(w, h) * 0.42f
                                drawCircle(color = fillTint, radius = r)
                                drawCircle(color = primaryStroke, radius = r, style = strokeStyle)
                            }
                            master.shapeKind == "Diamond" || "gateway" in low || "decision" in low -> {
                                val p = Path().apply {
                                    moveTo(w * 0.5f, 0f)
                                    lineTo(w, h * 0.5f)
                                    lineTo(w * 0.5f, h)
                                    lineTo(0f, h * 0.5f)
                                    close()
                                }
                                drawPath(p, color = fillTint)
                                drawPath(p, color = primaryStroke, style = strokeStyle)
                            }
                            master.shapeKind == "Hexagon" || "cluster" in low -> {
                                val p = Path().apply {
                                    moveTo(w * 0.22f, 0f)
                                    lineTo(w * 0.78f, 0f)
                                    lineTo(w, h * 0.5f)
                                    lineTo(w * 0.78f, h)
                                    lineTo(w * 0.22f, h)
                                    lineTo(0f, h * 0.5f)
                                    close()
                                }
                                drawPath(p, color = fillTint)
                                drawPath(p, color = primaryStroke, style = strokeStyle)
                            }
                            master.shapeKind == "Star" || "star" in low -> {
                                val p = Path().apply {
                                    moveTo(w * 0.5f, 0f)
                                    lineTo(w * 0.63f, h * 0.36f)
                                    lineTo(w, h * 0.38f)
                                    lineTo(w * 0.70f, h * 0.62f)
                                    lineTo(w * 0.81f, h)
                                    lineTo(w * 0.5f, h * 0.77f)
                                    lineTo(w * 0.19f, h)
                                    lineTo(w * 0.30f, h * 0.62f)
                                    lineTo(0f, h * 0.38f)
                                    lineTo(w * 0.37f, h * 0.36f)
                                    close()
                                }
                                drawPath(p, color = fillTint)
                                drawPath(p, color = primaryStroke, style = strokeStyle)
                            }
                            master.shapeKind == "Arrow" || "arrow" in low -> {
                                val p = Path().apply {
                                    moveTo(0f, h * 0.28f)
                                    lineTo(w * 0.62f, h * 0.28f)
                                    lineTo(w * 0.62f, 0f)
                                    lineTo(w, h * 0.5f)
                                    lineTo(w * 0.62f, h)
                                    lineTo(w * 0.62f, h * 0.72f)
                                    lineTo(0f, h * 0.72f)
                                    close()
                                }
                                drawPath(p, color = fillTint)
                                drawPath(p, color = primaryStroke, style = strokeStyle)
                            }
                            master.shapeKind == "ClassBox" || "class" in low || "entity" in low || "window" in low -> {
                                drawRect(color = fillTint)
                                drawRect(color = primaryStroke, style = strokeStyle)
                                drawLine(primaryStroke, Offset(0f, h * 0.32f), Offset(w, h * 0.32f), strokeWidth = strokeStyle.width * 0.8f)
                            }
                            master.shapeKind == "Cylinder" || "database" in low -> {
                                drawRoundRect(color = fillTint, cornerRadius = CornerRadius(6.dp.toPx()))
                                drawRoundRect(color = primaryStroke, cornerRadius = CornerRadius(6.dp.toPx()), style = strokeStyle)
                                drawLine(primaryStroke, Offset(0f, h * 0.28f), Offset(w, h * 0.28f), strokeWidth = strokeStyle.width * 0.8f)
                            }
                            else -> {
                                val cr = CornerRadius(if (master.shapeKind == "Pill" || "start" in low) h * 0.5f else 4.dp.toPx())
                                drawRoundRect(color = fillTint, cornerRadius = cr)
                                drawRoundRect(color = primaryStroke, cornerRadius = cr, style = strokeStyle)
                            }
                        }
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        VexioTooltip(text = "$localizedTitle (${master.defaultWidthFormula} × ${master.defaultHeightFormula})") {
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = if (isHighlighted) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLowest
                },
                border = BorderStroke(
                    width = if (isHighlighted) 1.5.dp else 0.75.dp,
                    color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(master.masterId) {
                        awaitPointerEventScope {
                            while (true) {
                                val ev = awaitPointerEvent(PointerEventPass.Initial)
                                if (ev.type == PointerEventType.Press && ev.buttons.isSecondaryPressed) {
                                    ev.changes.forEach { it.consume() }
                                    cardMenuExpanded = true
                                }
                            }
                        }
                    }
                    .pointerInput(master.masterId) {
                        detectTapGestures(
                            onTap = { onSelect() },
                            onDoubleTap = { onDoubleClickAdd() },
                            onLongPress = { cardMenuExpanded = true }
                        )
                    }
                    .pointerInput(master.masterId, jsonPayload) {
                        var dragLaunched = false
                        detectDragGestures(
                            onDragStart = {
                                onSelect()
                                dragLaunched = startStencilSystemDrag(
                                    hostView = hostView,
                                    masterTitle = localizedTitle,
                                    jsonPayload = jsonPayload,
                                    previewBitmap = runCatching { decodedPngPreview?.asAndroidBitmap() }.getOrNull(),
                                    density = density
                                )
                            },
                            onDragEnd = { dragLaunched = false },
                            onDragCancel = { dragLaunched = false },
                            onDrag = { change, _ ->
                                if (dragLaunched) {
                                    change.consume()
                                }
                            }
                        )
                    }
            ) {
                if (compactGridTile) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                    ) {
                        StencilArtworkBox(
                            boxModifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                        )
                        Text(
                            text = localizedTitle,
                            fontSize = 10.5.sp,
                            lineHeight = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 25.dp)
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        StencilArtworkBox(
                            boxModifier = Modifier.size(width = 44.dp, height = 32.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = localizedTitle,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        DropdownMenu(
            expanded = cardMenuExpanded,
            onDismissRequest = { cardMenuExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(VexioI18n.addMasterToPageMenu(master.title, lang)) },
                leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) },
                onClick = {
                    cardMenuExpanded = false
                    onDoubleClickAdd()
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.openSideBySideWindowMenu(lang)) },
                leadingIcon = { Icon(Icons.Default.OpenInNew, contentDescription = null) },
                onClick = {
                    cardMenuExpanded = false
                    onOpenNewWindowRequested()
                }
            )
        }
    }
}

/**
 * Sleek `44.dp` Left Vertical Tool Rail (replacing the redundant 23-icon horizontal bar).
 *
 * Groups all 23 Visio authoring tools into 8 clean primary buttons with smart flyout palettes
 * that remember the last-selected sub-tool in each group, plus Format Painter and Float/Dock toggle.
 */
@Composable
private fun VisioLeftToolRail(
    uiState: WorkstationUiState,
    isFloating: Boolean,
    onSelectTool: (VexioTool) -> Unit,
    onFormatPainterClick: () -> Unit,
    onToggleFloating: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.language
    var openFlyoutGroup by remember { mutableStateOf<String?>(null) }

    val connectorTools = remember {
        listOf(VexioTool.CONNECTOR, VexioTool.LINE, VexioTool.ARC, VexioTool.FREEFORM)
    }
    val shapeTools = remember {
        listOf(
            VexioTool.RECTANGLE,
            VexioTool.ROUNDED_RECT,
            VexioTool.ELLIPSE,
            VexioTool.DIAMOND,
            VexioTool.TRIANGLE,
            VexioTool.HEXAGON,
            VexioTool.STAR
        )
    }
    val textTools = remember { listOf(VexioTool.TEXT_BLOCK, VexioTool.TEXT_BLOCK_TRANSFORM) }
    val aecTools = remember { listOf(VexioTool.WALL, VexioTool.DIMENSION) }
    val geomTools = remember { listOf(VexioTool.CONNECTION_POINT, VexioTool.EDIT_VERTICES) }
    val inkTools = remember { listOf(VexioTool.STYLUS_INK, VexioTool.HIGHLIGHTER, VexioTool.INK_ERASER) }

    var lastConnectorTool by remember { mutableStateOf(VexioTool.CONNECTOR) }
    var lastShapeTool by remember { mutableStateOf(VexioTool.RECTANGLE) }
    var lastTextTool by remember { mutableStateOf(VexioTool.TEXT_BLOCK) }
    var lastAecTool by remember { mutableStateOf(VexioTool.WALL) }
    var lastGeomTool by remember { mutableStateOf(VexioTool.CONNECTION_POINT) }
    var lastInkTool by remember { mutableStateOf(VexioTool.STYLUS_INK) }

    LaunchedEffect(uiState.activeTool) {
        when (uiState.activeTool) {
            in connectorTools -> lastConnectorTool = uiState.activeTool
            in shapeTools -> lastShapeTool = uiState.activeTool
            in textTools -> lastTextTool = uiState.activeTool
            in aecTools -> lastAecTool = uiState.activeTool
            in geomTools -> lastGeomTool = uiState.activeTool
            in inkTools -> lastInkTool = uiState.activeTool
            else -> {}
        }
    }

    @Composable
    fun RailSingleBtn(
        tool: VexioTool,
        selected: Boolean = uiState.activeTool == tool,
        customClick: (() -> Unit)? = null
    ) {
        val tip = "${VexioI18n.toolName(tool, lang)} (${tool.shortcutHint})"
        val bg by animateColorAsState(
            targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
            animationSpec = VexioExpressiveMotion.crispEffectsSpring(),
            label = "RailSingleBg"
        )
        val fg by animateColorAsState(
            targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            animationSpec = VexioExpressiveMotion.crispEffectsSpring(),
            label = "RailSingleFg"
        )
        VexioTooltip(text = tip) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(bg)
                    .clickable {
                        openFlyoutGroup = null
                        if (customClick != null) customClick() else onSelectTool(tool)
                    }
            ) {
                Icon(
                    imageVector = resolveToolIcon(tool),
                    contentDescription = tip,
                    tint = fg,
                    modifier = Modifier.size(18.5.dp)
                )
            }
        }
    }

    @Composable
    fun RailGroupFlyoutBtn(
        groupId: String,
        groupTitle: String,
        activeOrLastTool: VexioTool,
        tools: List<VexioTool>
    ) {
        val isGroupSelected = uiState.activeTool in tools
        val bg by animateColorAsState(
            targetValue = if (isGroupSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
            animationSpec = VexioExpressiveMotion.crispEffectsSpring(),
            label = "RailGroupBg"
        )
        val fg by animateColorAsState(
            targetValue = if (isGroupSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            animationSpec = VexioExpressiveMotion.crispEffectsSpring(),
            label = "RailGroupFg"
        )
        val tip = "$groupTitle — ${VexioI18n.toolName(activeOrLastTool, lang)} (${activeOrLastTool.shortcutHint})"

        Box {
            VexioTooltip(text = tip) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(bg)
                        .pointerInput(groupId) {
                            awaitPointerEventScope {
                                while (true) {
                                    val ev = awaitPointerEvent(PointerEventPass.Initial)
                                    if (ev.type == PointerEventType.Press && ev.buttons.isSecondaryPressed) {
                                        ev.changes.forEach { it.consume() }
                                        openFlyoutGroup = if (openFlyoutGroup == groupId) null else groupId
                                    }
                                }
                            }
                        }
                        .combinedClickable(
                            onClick = {
                                if (isGroupSelected) {
                                    openFlyoutGroup = if (openFlyoutGroup == groupId) null else groupId
                                } else {
                                    openFlyoutGroup = null
                                    onSelectTool(activeOrLastTool)
                                }
                            },
                            onLongClick = {
                                openFlyoutGroup = if (openFlyoutGroup == groupId) null else groupId
                            }
                        )
                ) {
                    Icon(
                        imageVector = resolveToolIcon(activeOrLastTool),
                        contentDescription = tip,
                        tint = fg,
                        modifier = Modifier.size(18.5.dp)
                    )
                    // Crisp bottom-right corner flyout chevron indicator (like Adobe / Visio / Figma)
                    androidx.compose.foundation.Canvas(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(2.5.dp)
                            .size(5.dp)
                    ) {
                        val indicatorPath = Path().apply {
                            moveTo(size.width, 0f)
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(indicatorPath, color = fg.copy(alpha = 0.78f))
                    }
                }
            }

            DropdownMenu(
                expanded = openFlyoutGroup == groupId,
                onDismissRequest = { if (openFlyoutGroup == groupId) openFlyoutGroup = null },
                offset = DpOffset(x = 40.dp, y = (-28).dp)
            ) {
                Text(
                    text = groupTitle.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
                tools.forEach { t ->
                    val chosen = uiState.activeTool == t
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = VexioI18n.toolName(t, lang),
                                fontSize = 12.5.sp,
                                fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = resolveToolIcon(t),
                                contentDescription = null,
                                tint = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = { MenuShortcutBadge(t.shortcutHint) },
                        onClick = {
                            openFlyoutGroup = null
                            onSelectTool(t)
                        }
                    )
                }
            }
        }
    }

    val containerShape = if (isFloating) RoundedCornerShape(16.dp) else RoundedCornerShape(0.dp)
    Surface(
        shape = containerShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isFloating) 0.96f else 1f),
        shadowElevation = if (isFloating) 6.dp else 0.dp,
        border = if (isFloating) BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant) else null,
        modifier = if (isFloating) modifier.width(44.dp) else modifier.width(44.dp).fillMaxHeight()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp, horizontal = 5.dp)
        ) {
            RailSingleBtn(VexioTool.POINTER)
            RailSingleBtn(VexioTool.PAN_HAND)

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 3.dp, horizontal = 4.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            RailGroupFlyoutBtn(
                groupId = "connectors",
                groupTitle = VexioI18n.railConnectorsGroupTooltip(lang),
                activeOrLastTool = lastConnectorTool,
                tools = connectorTools
            )
            RailGroupFlyoutBtn(
                groupId = "shapes",
                groupTitle = VexioI18n.railShapesGroupTooltip(lang),
                activeOrLastTool = lastShapeTool,
                tools = shapeTools
            )
            RailGroupFlyoutBtn(
                groupId = "text",
                groupTitle = VexioI18n.typographySectionTitle(lang),
                activeOrLastTool = lastTextTool,
                tools = textTools
            )
            RailGroupFlyoutBtn(
                groupId = "aec",
                groupTitle = VexioI18n.railAecGroupTooltip(lang),
                activeOrLastTool = lastAecTool,
                tools = aecTools
            )
            RailGroupFlyoutBtn(
                groupId = "geometry",
                groupTitle = VexioI18n.railGeometryGroupTooltip(lang),
                activeOrLastTool = lastGeomTool,
                tools = geomTools
            )
            RailGroupFlyoutBtn(
                groupId = "ink",
                groupTitle = VexioI18n.railInkGroupTooltip(lang),
                activeOrLastTool = lastInkTool,
                tools = inkTools
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 3.dp, horizontal = 4.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            RailSingleBtn(
                tool = VexioTool.FORMAT_PAINTER,
                customClick = onFormatPainterClick
            )

            if (!isFloating) {
                Spacer(Modifier.height(4.dp))
            }
            CompactHeaderIconButton(
                icon = Icons.Default.DashboardCustomize,
                tooltip = VexioI18n.floatToolbarTooltip(isFloating, lang),
                active = isFloating,
                onClick = onToggleFloating
            )
        }
    }
}

/**
 * Calibrated Desktop Metric (`mm`) & Imperial (`in`) Top + Left Canvas Rulers (`20.dp`)
 * with live pointer/stylus hairlines, active sheet extent highlight, and click-to-place Ruler Guides.
 */
@Composable
private fun CanvasRulerFrame(
    uiState: WorkstationUiState,
    viewModel: VexioSessionViewModel,
    modifier: Modifier = Modifier,
    canvasContent: @Composable () -> Unit
) {
    if (!uiState.showCanvasRulers) {
        Box(modifier = modifier) {
            canvasContent()
        }
        return
    }

    val density = LocalDensity.current.density.coerceAtLeast(1f)
    var hoverCanvasPx by remember { mutableStateOf<Offset?>(null) }

    val rulerBg = MaterialTheme.colorScheme.surfaceContainer
    val rulerSheetBand = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
    val rulerBorder = MaterialTheme.colorScheme.outlineVariant
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant
    val accentHairline = MaterialTheme.colorScheme.primary
    val unitCode = if (uiState.metricUnits) "mm" else "in"

    fun niceMajorStep(rawStep: Double): Double {
        if (!rawStep.isFinite() || rawStep <= 0.0) return 10.0
        val exp = kotlin.math.floor(kotlin.math.log10(rawStep))
        val base = Math.pow(10.0, exp)
        val frac = rawStep / base
        val mult = when {
            frac <= 1.2 -> 1.0
            frac <= 2.5 -> 2.0
            frac <= 6.0 -> 5.0
            else -> 10.0
        }
        return (mult * base).coerceAtLeast(if (uiState.metricUnits) 1.0 else 0.1)
    }

    Column(modifier = modifier) {
        // Top Row: 20x20 Unit Origin Badge + Horizontal Ruler
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
                .background(rulerBg)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(20.dp)
                    .border(0.5.dp, rulerBorder)
                    .clickable { viewModel.toggleCanvasRulers() }
            ) {
                Text(
                    text = unitCode,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false
                )
            }

            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .pointerInput(uiState.activePageId, uiState.zoomPercent) {
                        detectTapGestures { tapOffset ->
                            val (_, yMidIn) = viewModel.screenPxToPageIn(tapOffset.x, 120f)
                            val (xIn, _) = viewModel.screenPxToPageIn(tapOffset.x, 0f)
                            if (xIn.isFinite()) {
                                viewModel.addRulerGuide(isVertical = true, coordIn = xIn.toDouble())
                            } else if (yMidIn.isFinite()) {
                                viewModel.addRulerGuide(isVertical = true, coordIn = 5.0)
                            }
                        }
                    }
            ) {
                val wPx = size.width
                val hPx = size.height
                if (wPx <= 4f) return@Canvas
                val (leftInF, _) = viewModel.screenPxToPageIn(0f, 0f)
                val (rightInF, _) = viewModel.screenPxToPageIn(wPx, 0f)
                val spanIn = (rightInF - leftInF).toDouble()
                val unitFactor = if (uiState.metricUnits) 25.4 else 1.0
                val startU = if (spanIn > 0.01 && spanIn.isFinite()) leftInF * unitFactor else -20.0 * (unitFactor / 25.4)
                val endU = if (spanIn > 0.01 && spanIn.isFinite()) rightInF * unitFactor else (uiState.pageWidthInches * unitFactor) + 40.0 * (unitFactor / 25.4)
                val pxPerU = (wPx / (endU - startU).coerceAtLeast(0.001)).toFloat()

                // Highlight physical sheet horizontal span [0 .. pageWidth]
                val sheetEndU = uiState.pageWidthInches * unitFactor
                val x0 = ((0.0 - startU) * pxPerU).toFloat().coerceIn(0f, wPx)
                val x1 = ((sheetEndU - startU) * pxPerU).toFloat().coerceIn(0f, wPx)
                if (x1 > x0) {
                    drawRect(
                        color = rulerSheetBand,
                        topLeft = Offset(x0, 0f),
                        size = androidx.compose.ui.geometry.Size(x1 - x0, hPx)
                    )
                }

                val majorU = niceMajorStep((58f * density) / pxPerU.coerceAtLeast(0.01f).toDouble())
                val minorU = majorU / 5.0
                val firstTickIdx = kotlin.math.floor(startU / minorU).toLong()
                val lastTickIdx = kotlin.math.ceil(endU / minorU).toLong().coerceAtMost(firstTickIdx + 400L)

                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.argb(
                        215,
                        (tickColor.red * 255).toInt(),
                        (tickColor.green * 255).toInt(),
                        (tickColor.blue * 255).toInt()
                    )
                    textSize = 8.5f * density
                }

                for (idx in firstTickIdx..lastTickIdx) {
                    val u = idx * minorU
                    val x = ((u - startU) * pxPerU).toFloat()
                    if (x < 0f || x > wPx) continue
                    val isMajor = (idx % 5L) == 0L
                    val tickTop = if (isMajor) hPx * 0.22f else hPx * 0.66f
                    drawLine(
                        color = tickColor.copy(alpha = if (isMajor) 0.7f else 0.38f),
                        start = Offset(x, tickTop),
                        end = Offset(x, hPx),
                        strokeWidth = if (isMajor) 1.1f else 0.8f
                    )
                    if (isMajor) {
                        val label = if (majorU >= 1.0) "${kotlin.math.round(u).toInt()}" else "%.1f".format(java.util.Locale.US, u)
                        drawContext.canvas.nativeCanvas.drawText(label, x + 2.5f * density, 9.5f * density, textPaint)
                    }
                }

                hoverCanvasPx?.let { hp ->
                    if (hp.x in 0f..wPx) {
                        drawLine(
                            color = accentHairline,
                            start = Offset(hp.x, 0f),
                            end = Offset(hp.x, hPx),
                            strokeWidth = 1.6f * density
                        )
                    }
                }

                drawLine(rulerBorder, Offset(0f, hPx - 0.5f), Offset(wPx, hPx - 0.5f), strokeWidth = 1f)
            }
        }

        // Bottom Row: 20dp Vertical Ruler + Main Canvas Content
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .width(20.dp)
                    .fillMaxHeight()
                    .background(rulerBg)
                    .pointerInput(uiState.activePageId, uiState.zoomPercent) {
                        detectTapGestures { tapOffset ->
                            val (_, yIn) = viewModel.screenPxToPageIn(0f, tapOffset.y)
                            if (yIn.isFinite()) {
                                viewModel.addRulerGuide(isVertical = false, coordIn = yIn.toDouble())
                            }
                        }
                    }
            ) {
                val wPx = size.width
                val hPx = size.height
                if (hPx <= 4f) return@Canvas
                val (_, topInF) = viewModel.screenPxToPageIn(0f, 0f)
                val (_, botInF) = viewModel.screenPxToPageIn(0f, hPx)
                val unitFactor = if (uiState.metricUnits) 25.4 else 1.0
                val minIn = minOf(topInF, botInF).toDouble()
                val maxIn = maxOf(topInF, botInF).toDouble()
                val validSpan = (maxIn - minIn) > 0.01 && minIn.isFinite() && maxIn.isFinite()
                val topU = if (validSpan) topInF * unitFactor else (uiState.pageHeightInches * unitFactor) + 20.0 * (unitFactor / 25.4)
                val botU = if (validSpan) botInF * unitFactor else -20.0 * (unitFactor / 25.4)
                val totalSignedU = botU - topU
                val absSpanU = kotlin.math.abs(totalSignedU).coerceAtLeast(0.001)
                val pxPerU = (hPx / absSpanU).toFloat()

                // Highlight physical sheet vertical span [0 .. pageHeight]
                val sheetTopY = ((0.0 - topU) / totalSignedU * hPx).toFloat()
                val sheetBotY = (((uiState.pageHeightInches * unitFactor) - topU) / totalSignedU * hPx).toFloat()
                val yMin = minOf(sheetTopY, sheetBotY).coerceIn(0f, hPx)
                val yMax = maxOf(sheetTopY, sheetBotY).coerceIn(0f, hPx)
                if (yMax > yMin) {
                    drawRect(
                        color = rulerSheetBand,
                        topLeft = Offset(0f, yMin),
                        size = androidx.compose.ui.geometry.Size(wPx, yMax - yMin)
                    )
                }

                val majorU = niceMajorStep((58f * density) / pxPerU.coerceAtLeast(0.01f).toDouble())
                val minorU = majorU / 5.0
                val lowU = minOf(topU, botU)
                val highU = maxOf(topU, botU)
                val firstTickIdx = kotlin.math.floor(lowU / minorU).toLong()
                val lastTickIdx = kotlin.math.ceil(highU / minorU).toLong().coerceAtMost(firstTickIdx + 400L)

                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.argb(
                        215,
                        (tickColor.red * 255).toInt(),
                        (tickColor.green * 255).toInt(),
                        (tickColor.blue * 255).toInt()
                    )
                    textSize = 8.0f * density
                }

                for (idx in firstTickIdx..lastTickIdx) {
                    val u = idx * minorU
                    val y = (((u - topU) / totalSignedU) * hPx).toFloat()
                    if (y < 0f || y > hPx) continue
                    val isMajor = (idx % 5L) == 0L
                    val tickLeft = if (isMajor) wPx * 0.25f else wPx * 0.66f
                    drawLine(
                        color = tickColor.copy(alpha = if (isMajor) 0.7f else 0.38f),
                        start = Offset(tickLeft, y),
                        end = Offset(wPx, y),
                        strokeWidth = if (isMajor) 1.1f else 0.8f
                    )
                    if (isMajor) {
                        val label = if (majorU >= 1.0) "${kotlin.math.round(u).toInt()}" else "%.1f".format(java.util.Locale.US, u)
                        val nc = drawContext.canvas.nativeCanvas
                        nc.save()
                        nc.translate(9.5f * density, y - 2.0f * density)
                        nc.rotate(-90f)
                        nc.drawText(label, 0f, 0f, textPaint)
                        nc.restore()
                    }
                }

                hoverCanvasPx?.let { hp ->
                    if (hp.y in 0f..hPx) {
                        drawLine(
                            color = accentHairline,
                            start = Offset(0f, hp.y),
                            end = Offset(wPx, hp.y),
                            strokeWidth = 1.6f * density
                        )
                    }
                }

                drawLine(rulerBorder, Offset(wPx - 0.5f, 0f), Offset(wPx - 0.5f, hPx), strokeWidth = 1f)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val ev = awaitPointerEvent(PointerEventPass.Initial)
                                when (ev.type) {
                                    PointerEventType.Exit -> hoverCanvasPx = null
                                    else -> ev.changes.firstOrNull()?.let { ch ->
                                        hoverCanvasPx = ch.position
                                    }
                                }
                            }
                        }
                    }
            ) {
                canvasContent()
            }
        }
    }
}

/**
 * Vulkan `SurfaceView` Canvas container equipped with:
 * - Zero-flicker `SurfaceHolder.Callback` (`nativeAttachVulkanSurface` / `nativeResizeViewport`)
 * - Software RGBA viewport fallback `Image` when Vulkan swapchain is absent
 * - Hardware mouse cursor binding (`PointerIcon.getSystemIcon`)
 * - Unbuffered low-latency USI active stylus dispatch + `MotionEventPredictor` + Palm Rejection
 * - Cross-Window Drag & Drop target accepting Vexio Master JSON payloads & `.vsdx`/`.vsd`/`.dwg`/`.dxf` URIs
 * - Full desktop hardware mouse secondary-button (right-click) context menu
 */
@Composable
private fun VulkanCanvasDropZone(
    uiState: WorkstationUiState,
    viewModel: VexioSessionViewModel,
    onExternalUriDropped: (Uri) -> Unit,
    onOpenNewWindowRequested: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current.density
    val semanticColors = LocalVexioSemanticColors.current

    val lang = uiState.language
    var isExternalFileDragHovering by remember { mutableStateOf(false) }
    var contextMenuVisible by remember { mutableStateOf(false) }
    var contextMenuOffsetDp by remember { mutableStateOf(DpOffset.Zero) }
    var lastRightClickPageIn by remember { mutableStateOf(5.5 to 4.25) }

    val hardwarePointerIcon = remember(uiState.activeCursor) {
        resolveHardwarePointerIcon(context, uiState.activeCursor)
    }

    fun isStencilPayloadDrag(dragEvent: DragEvent): Boolean {
        if (dragEvent.localState is String) return true
        val desc = dragEvent.clipDescription ?: return false
        return desc.hasMimeType(VEXIO_MASTER_CLIP_MIME)
    }

    fun isSupportedCanvasDrag(dragEvent: DragEvent): Boolean {
        if (dragEvent.localState is String) return true
        val desc = dragEvent.clipDescription ?: return true
        if (desc.mimeTypeCount == 0) return true
        if (desc.hasMimeType(VEXIO_MASTER_CLIP_MIME) ||
            desc.hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN)
        ) {
            return true
        }
        for (i in 0 until desc.mimeTypeCount) {
            val mime = desc.getMimeType(i)
            if (mime.startsWith("application/") || mime.startsWith("image/") || mime == "*/*") {
                return true
            }
        }
        return false
    }

    fun handleAndroidDragDrop(dragEvent: DragEvent): Boolean {
        isExternalFileDragHovering = false
        val localPayloadJson = dragEvent.localState as? String
        val clipData = dragEvent.clipData
        if ((clipData == null || clipData.itemCount == 0) && localPayloadJson.isNullOrBlank()) {
            return false
        }

        val activity = context as? Activity
        val dragPermissions = if (clipData != null && localPayloadJson == null) {
            activity?.requestDragAndDropPermissions(dragEvent)
        } else {
            null
        }

        try {
            val firstItem = if (clipData != null && clipData.itemCount > 0) clipData.getItemAt(0) else null

            // Case 1: Dropped .vsdx / .vsdm / .vssx / .vstx / .vsd / .dwg / .dxf file URI
            val droppedUri = firstItem?.uri
            if (droppedUri != null) {
                val lastSeg = droppedUri.lastPathSegment?.lowercase().orEmpty()
                val ext = lastSeg.substringAfterLast('.', "")
                if (ext in SUPPORTED_DIAGRAM_EXTENSIONS ||
                    clipData?.description?.hasMimeType("application/*") == true
                ) {
                    onExternalUriDropped(droppedUri)
                    return true
                }
            }

            // Case 2: Intra-window or Cross-window Vexio Stencil Master JSON payload
            val rawText = firstItem?.text?.toString()?.takeIf { it.isNotBlank() } ?: localPayloadJson
            if (!rawText.isNullOrBlank() && rawText.trimStart().startsWith("{")) {
                val payload = runCatching {
                    Json.decodeFromString<CrossWindowShapePayload>(rawText)
                }.getOrNull()
                if (payload != null) {
                    viewModel.dropStencilAtScreenPx(
                        title = payload.title,
                        widthFormula = payload.widthFormula,
                        heightFormula = payload.heightFormula,
                        fillFormula = payload.fillFormula,
                        category = payload.category,
                        screenXPx = dragEvent.x,
                        screenYPx = dragEvent.y
                    )
                    return true
                }
            }
        } finally {
            if (clipData == null || clipData.itemCount == 0 || clipData.getItemAt(0).uri == null) {
                dragPermissions?.release()
            }
        }
        return false
    }

    Box(
        modifier = modifier
            .pointerHoverIcon(PointerIcon(hardwarePointerIcon))
    ) {
        AndroidView(
            factory = { ctx ->
                SurfaceView(ctx).apply {
                    isFocusable = false
                    isFocusableInTouchMode = false
                    isSelected = false
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        defaultFocusHighlightEnabled = false
                    }
                    val predictor = MotionEventPredictor.newInstance(this)
                    val doubleTapDetector = GestureDetector(
                        ctx,
                        object : GestureDetector.SimpleOnGestureListener() {
                            override fun onDoubleTap(e: MotionEvent): Boolean {
                                viewModel.onCanvasDoubleTap(e.x, e.y)
                                return true
                            }
                        }
                    )

                    setOnDragListener { _, dragEvent ->
                        when (dragEvent.action) {
                            DragEvent.ACTION_DRAG_STARTED -> {
                                isExternalFileDragHovering = false
                                isSupportedCanvasDrag(dragEvent)
                            }
                            DragEvent.ACTION_DRAG_ENTERED -> {
                                isExternalFileDragHovering = !isStencilPayloadDrag(dragEvent)
                                true
                            }
                            DragEvent.ACTION_DRAG_LOCATION -> true
                            DragEvent.ACTION_DRAG_EXITED -> {
                                isExternalFileDragHovering = false
                                true
                            }
                            DragEvent.ACTION_DROP -> handleAndroidDragDrop(dragEvent)
                            DragEvent.ACTION_DRAG_ENDED -> {
                                isExternalFileDragHovering = false
                                true
                            }
                            else -> false
                        }
                    }

                    holder.addCallback(object : SurfaceHolder.Callback {
                        override fun surfaceCreated(surfaceHolder: SurfaceHolder) {
                            val frame = surfaceHolder.surfaceFrame
                            viewModel.attachVulkanSurface(
                                surface = surfaceHolder.surface,
                                width = frame.width(),
                                height = frame.height(),
                                density = ctx.resources.displayMetrics.density
                            )
                        }

                        override fun surfaceChanged(
                            surfaceHolder: SurfaceHolder,
                            format: Int,
                            width: Int,
                            height: Int
                        ) {
                            viewModel.resizeVulkanViewport(
                                width = width,
                                height = height,
                                density = ctx.resources.displayMetrics.density
                            )
                        }

                        override fun surfaceDestroyed(surfaceHolder: SurfaceHolder) {
                            viewModel.detachVulkanSurface()
                        }
                    })

                    fun showCanvasContextMenuAt(xPx: Float, yPx: Float) {
                        val pxToDp = ctx.resources.displayMetrics.density.coerceAtLeast(1f)
                        contextMenuOffsetDp = DpOffset(
                            x = (xPx / pxToDp).dp,
                            y = (yPx / pxToDp).dp
                        )
                        val (xIn, yIn) = viewModel.screenPxToPageIn(xPx, yPx)
                        lastRightClickPageIn = xIn.toDouble() to yIn.toDouble()
                        contextMenuVisible = true
                    }

                    setOnTouchListener { view, motionEvent ->
                        if (motionEvent.actionMasked == MotionEvent.ACTION_DOWN) {
                            viewModel.uiState.value.inlineTextEditor?.let { activeEd ->
                                viewModel.commitInlineTextEdit(activeEd.text)
                            }
                            val tool = motionEvent.getToolType(0)
                            if (tool == MotionEvent.TOOL_TYPE_STYLUS ||
                                tool == MotionEvent.TOOL_TYPE_ERASER
                            ) {
                                view.requestUnbufferedDispatch(motionEvent)
                            }
                            if ((motionEvent.buttonState and MotionEvent.BUTTON_SECONDARY) != 0) {
                                val activeToolNow = viewModel.uiState.value.activeTool
                                if (activeToolNow != VexioTool.EDIT_VERTICES &&
                                    activeToolNow != VexioTool.CONNECTION_POINT
                                ) {
                                    showCanvasContextMenuAt(motionEvent.x, motionEvent.y)
                                    return@setOnTouchListener true
                                }
                            }
                        }
                        if (doubleTapDetector.onTouchEvent(motionEvent)) {
                            return@setOnTouchListener true
                        }
                        val handled = viewModel.dispatchMotionEvent(motionEvent, predictor)
                        view.pointerIcon = resolveHardwarePointerIcon(
                            ctx,
                            viewModel.uiState.value.activeCursor
                        )
                        handled
                    }

                    setOnGenericMotionListener { view, motionEvent ->
                        if (motionEvent.actionMasked == MotionEvent.ACTION_BUTTON_PRESS &&
                            motionEvent.actionButton == MotionEvent.BUTTON_SECONDARY
                        ) {
                            val activeToolNow = viewModel.uiState.value.activeTool
                            if (activeToolNow != VexioTool.EDIT_VERTICES &&
                                activeToolNow != VexioTool.CONNECTION_POINT
                            ) {
                                showCanvasContextMenuAt(motionEvent.x, motionEvent.y)
                                return@setOnGenericMotionListener true
                            }
                        }
                        val handled = viewModel.dispatchMotionEvent(motionEvent, predictor)
                        view.pointerIcon = resolveHardwarePointerIcon(
                            ctx,
                            viewModel.uiState.value.activeCursor
                        )
                        handled
                    }
                }
            },
            update = { surfaceView ->
                surfaceView.pointerIcon = hardwarePointerIcon
            },
            modifier = Modifier.fillMaxSize()
        )

        // Software RGBA Viewport Fallback Overlay (active when device lacks Vulkan swapchain)
        val fallbackBitmap = uiState.canvasFallbackBitmap
        if (fallbackBitmap != null) {
            Image(
                bitmap = fallbackBitmap.asImageBitmap(),
                contentDescription = "Diagram Canvas",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Pure In-Place Stencil & Text-Box Label Editor (directly over shape or below-icon caption)
        val inlineEd = uiState.inlineTextEditor
        if (inlineEd != null) {
            val safeDensity = density.coerceAtLeast(1f)
            val offsetXDp = (inlineEd.xPx / safeDensity).coerceAtLeast(4f).dp
            val offsetYDp = (inlineEd.yPx / safeDensity).coerceAtLeast(4f).dp
            val boxWidthDp = (inlineEd.widthPx / safeDensity).coerceIn(132f, 480f).dp
            val boxHeightDp = (inlineEd.heightPx / safeDensity).coerceIn(26f, 96f).dp
            val inlineFocusRequester = remember(inlineEd.shapeId) { FocusRequester() }
            var inlineFieldValue by remember(inlineEd.shapeId) {
                mutableStateOf(
                    TextFieldValue(
                        text = inlineEd.text,
                        selection = TextRange(0, inlineEd.text.length)
                    )
                )
            }
            LaunchedEffect(inlineEd.shapeId) {
                runCatching { inlineFocusRequester.requestFocus() }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset(x = offsetXDp, y = offsetYDp)
                    .width(boxWidthDp)
                    .height(boxHeightDp)
                    .background(
                        if (uiState.textBgColorHex != "none") {
                            parseColorHexOrFallback(uiState.textBgColorHex, Color.White)
                        } else {
                            Color.White
                        },
                        RoundedCornerShape(2.dp)
                    )
                    .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                val combinedDecoration = when {
                    uiState.textUnderline && uiState.textStrikethrough ->
                        androidx.compose.ui.text.style.TextDecoration.combine(
                            listOf(
                                androidx.compose.ui.text.style.TextDecoration.Underline,
                                androidx.compose.ui.text.style.TextDecoration.LineThrough
                            )
                        )
                    uiState.textUnderline -> androidx.compose.ui.text.style.TextDecoration.Underline
                    uiState.textStrikethrough -> androidx.compose.ui.text.style.TextDecoration.LineThrough
                    else -> androidx.compose.ui.text.style.TextDecoration.None
                }
                BasicTextField(
                    value = inlineFieldValue,
                    onValueChange = { next ->
                        inlineFieldValue = next
                        viewModel.updateInlineTextDraft(next.text)
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = parseColorHexOrFallback(uiState.textColorHex, Color(0xFF0F172A)),
                        fontFamily = resolveComposeFontFamily(uiState.textFontFamily),
                        fontWeight = if (uiState.textBold) FontWeight.Bold else FontWeight.Normal,
                        fontStyle = if (uiState.textItalic) FontStyle.Italic else FontStyle.Normal,
                        textDecoration = combinedDecoration,
                        textAlign = when (uiState.textHorizAlign) {
                            0 -> androidx.compose.ui.text.style.TextAlign.Start
                            2 -> androidx.compose.ui.text.style.TextAlign.End
                            else -> androidx.compose.ui.text.style.TextAlign.Center
                        }
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(inlineFocusRequester)
                        .onPreviewKeyEvent { keyEv ->
                            if (keyEv.type == KeyEventType.KeyDown &&
                                keyEv.key == Key.Enter &&
                                !keyEv.isShiftPressed
                            ) {
                                viewModel.commitInlineTextEdit(inlineFieldValue.text)
                                true
                            } else if (keyEv.type == KeyEventType.KeyDown &&
                                keyEv.key == Key.Escape
                            ) {
                                viewModel.cancelInlineTextEdit()
                                true
                            } else {
                                false
                            }
                        }
                )
            }
        }

        // Subtle top pill ONLY when dragging an external file (.vsdx / .vsd / .dwg) from OS Files app;
        // never tint or cover the canvas during or after stencil drag-and-drop.
        if (isExternalFileDragHovering) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                border = BorderStroke(1.dp, semanticColors.dropZoneHighlightBorder),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
            ) {
                Text(
                    text = VexioI18n.dropOverlayBanner(lang),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // Full Desktop Right-Click Context Menu
        DropdownMenu(
            expanded = contextMenuVisible,
            onDismissRequest = { contextMenuVisible = false },
            offset = contextMenuOffsetDp
        ) {
            val visibleSmartActions = uiState.selectedShapeActions.filter { !it.invisible }
            if (visibleSmartActions.isNotEmpty()) {
                visibleSmartActions.forEachIndexed { idx, act ->
                    if (act.beginGroup && idx > 0) {
                        HorizontalDivider()
                    }
                    DropdownMenuItem(
                        text = { Text(if (act.checked) "✓ ${act.menu}" else act.menu) },
                        enabled = !act.disabled,
                        onClick = {
                            contextMenuVisible = false
                            viewModel.executeSmartAction(act.rowName)
                        }
                    )
                }
                HorizontalDivider()
            }
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxEditShapeLabel(lang)) },
                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.beginInlineTextEdit(uiState.selectedShapeId)
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxGroupSelected(lang)) },
                leadingIcon = { Icon(VexioIcons.GroupShapes, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.groupSelectedShapes()
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxUngroupSelected(lang)) },
                leadingIcon = { Icon(VexioIcons.UngroupShapes, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.ungroupSelectedShapes()
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxRotateLeft90(lang)) },
                leadingIcon = { Icon(VexioIcons.RotateLeft90, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.rotateOrFlipSelected(deltaAngleDeg = -90.0)
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxRotateRight90(lang)) },
                leadingIcon = { Icon(VexioIcons.RotateRight90, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.rotateOrFlipSelected(deltaAngleDeg = 90.0)
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxFlipHorizontal(lang)) },
                leadingIcon = { Icon(VexioIcons.FlipHorizontal, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.rotateOrFlipSelected(flipX = true)
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxFlipVertical(lang)) },
                leadingIcon = { Icon(VexioIcons.FlipVertical, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.rotateOrFlipSelected(flipY = true)
                }
            )
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxDuplicate(lang)) },
                leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.duplicateSelectedShapes()
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxDelete(lang)) },
                leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.deleteSelectedShape()
                }
            )
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxBringToFront(lang)) },
                leadingIcon = { Icon(VexioIcons.BringToFront, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.reorderSelectedShapes("front")
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxSendToBack(lang)) },
                leadingIcon = { Icon(VexioIcons.SendToBack, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.reorderSelectedShapes("back")
                }
            )
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxInsertPrimitive("rect", lang)) },
                leadingIcon = { Icon(VexioIcons.Rectangle, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.drawQuickPrimitive("rect", lastRightClickPageIn.first, lastRightClickPageIn.second)
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxInsertPrimitive("ellipse", lang)) },
                leadingIcon = { Icon(VexioIcons.Ellipse, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.drawQuickPrimitive("ellipse", lastRightClickPageIn.first, lastRightClickPageIn.second)
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxInsertPrimitive("diamond", lang)) },
                leadingIcon = { Icon(VexioIcons.Diamond, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.drawQuickPrimitive("diamond", lastRightClickPageIn.first, lastRightClickPageIn.second)
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxInsertPrimitive("hexagon", lang)) },
                leadingIcon = { Icon(VexioIcons.Hexagon, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.drawQuickPrimitive("hexagon", lastRightClickPageIn.first, lastRightClickPageIn.second)
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxInsertPrimitive("star", lang)) },
                leadingIcon = { Icon(VexioIcons.Star, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.drawQuickPrimitive("star", lastRightClickPageIn.first, lastRightClickPageIn.second)
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxInsertPrimitive("line", lang)) },
                leadingIcon = { Icon(VexioIcons.LineSegment, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.drawQuickPrimitive("line", lastRightClickPageIn.first, lastRightClickPageIn.second)
                }
            )
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxAutoLayoutPage(lang)) },
                leadingIcon = { Icon(Icons.Default.AccountTree, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.autoLayoutActivePage()
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxLinkSubprocess(lang)) },
                leadingIcon = { Icon(Icons.Default.AccountTree, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.createOrLinkSubprocess()
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxInspectShapeSheet(lang)) },
                leadingIcon = { Icon(VexioIcons.BottomPanel, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    if (!uiState.isShapeSheetDrawerExpanded) {
                        viewModel.toggleShapeSheetDrawer()
                    }
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxSmartActions(lang)) },
                leadingIcon = { Icon(Icons.Default.Bolt, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.setSmartActionsDialogVisible(true)
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxAddToMyShapes(lang)) },
                leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.addSelectionToMyShapes()
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxUpdateCustomMaster(lang)) },
                leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    viewModel.updateCustomMasterFromSelection()
                }
            )
            DropdownMenuItem(
                text = { Text(VexioI18n.ctxOpenNewWindow(lang)) },
                leadingIcon = { Icon(Icons.Default.OpenInNew, contentDescription = null) },
                onClick = {
                    contextMenuVisible = false
                    onOpenNewWindowRequested()
                }
            )
        }
    }
}

@Composable
private fun ShapeSheetSectionTablePane(
    uiState: WorkstationUiState,
    onCellSelected: (String) -> Unit
) {
    val semanticColors = LocalVexioSemanticColors.current

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.GridOn,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "ShapeSheet — ${uiState.selectedShapeName}",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = VexioI18n.shapeSheetSubtitle(uiState.language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.shapeSheetCells, key = { it.cellName }) { entry ->
                    val isSelected = entry.cellName == uiState.activeCellName
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    Color.Transparent
                                }
                            )
                            .clickable { onCellSelected(entry.cellName) }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = entry.section,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(140.dp)
                        )
                        Text(
                            text = entry.cellName,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = semanticColors.formulaSyntaxKeyword,
                            modifier = Modifier.width(120.dp)
                        )
                        Text(
                            text = "= ${entry.formula}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (entry.isGuarded) {
                            Text(
                                text = "GUARDED",
                                style = MaterialTheme.typography.labelSmall,
                                color = semanticColors.guardBadgeForeground
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VexioTooltip(
    text: String,
    preferAbove: Boolean = false,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    var anchorHeightPx by remember { mutableStateOf(28) }
    var visible by remember { mutableStateOf(false) }
    var hoverJob by remember { mutableStateOf<Job?>(null) }

    DisposableEffect(Unit) {
        onDispose { hoverJob?.cancel() }
    }

    Box(
        modifier = Modifier
            .onSizeChanged { anchorHeightPx = it.height }
            .pointerInput(text) {
                awaitPointerEventScope {
                    while (true) {
                        val ev = awaitPointerEvent(PointerEventPass.Initial)
                        when (ev.type) {
                            PointerEventType.Enter -> {
                                hoverJob?.cancel()
                                hoverJob = scope.launch {
                                    delay(420L)
                                    visible = true
                                }
                            }
                            PointerEventType.Exit,
                            PointerEventType.Press -> {
                                hoverJob?.cancel()
                                visible = false
                            }
                        }
                    }
                }
            }
    ) {
        content()
        if (visible && text.isNotBlank()) {
            val gapPx = with(density) { 5.dp.roundToPx() }
            Popup(
                alignment = if (preferAbove) Alignment.TopCenter else Alignment.BottomCenter,
                offset = IntOffset(0, if (preferAbove) -(anchorHeightPx + gapPx) else (anchorHeightPx + gapPx)),
                properties = PopupProperties(focusable = false)
            ) {
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = Color(0xEB1E293B),
                    border = BorderStroke(0.5.dp, Color(0x4094A3B8)),
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = text,
                        color = Color(0xFFF8FAFC),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun InspectorCard(
    title: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.padding(10.dp)
        ) {
            if (!title.isNullOrBlank() || trailing != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (!title.isNullOrBlank()) {
                        Text(
                            text = title.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    trailing?.invoke()
                }
            }
            content()
        }
    }
}

@Composable
private fun CompactPropertyField(
    label: String = "",
    value: String,
    onValueChange: (String) -> Unit,
    unit: String = "",
    placeholder: String = "",
    onCommit: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    var hadFocus by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(28.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(
                width = if (isFocused) 1.5.dp else 0.75.dp,
                color = if (isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 7.dp)
    ) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
            Spacer(Modifier.width(6.dp))
        }
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier.weight(1f)
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(
                    text = placeholder,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { fs ->
                        isFocused = fs.isFocused
                        if (fs.isFocused) {
                            hadFocus = true
                        } else if (hadFocus) {
                            hadFocus = false
                            onCommit()
                        }
                    }
                    .onPreviewKeyEvent { ev ->
                        if (ev.type == KeyEventType.KeyDown && ev.key == Key.Enter) {
                            onCommit()
                            true
                        } else {
                            false
                        }
                    }
            )
        }
        if (unit.isNotBlank()) {
            Spacer(Modifier.width(4.dp))
            Text(
                text = unit,
                fontSize = 10.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun CompactCheckRow(
    checked: Boolean,
    label: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .clip(RoundedCornerShape(5.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 2.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(15.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                    if (checked) MaterialTheme.colorScheme.primary else Color.Transparent
                )
                .border(
                    width = 1.25.dp,
                    color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(4.dp)
                )
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
        Text(
            text = label,
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CompactSegmentPill(
    label: String,
    selected: Boolean,
    tooltip: String = "",
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val pill: @Composable () -> Unit = {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            border = BorderStroke(
                width = 0.75.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = modifier
                .height(26.dp)
                .clip(RoundedCornerShape(6.dp))
                .clickable(onClick = onClick)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 7.dp)
            ) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
    if (tooltip.isNotBlank()) {
        VexioTooltip(text = tooltip) { pill() }
    } else {
        pill()
    }
}

@Composable
private fun ShapeInspectorPane(
    uiState: WorkstationUiState,
    viewModel: VexioSessionViewModel,
    onOpenColorPicker: (VexioColorPickerTarget) -> Unit,
    onLinkExternalDataClick: () -> Unit = {},
    onRefreshExternalDataClick: () -> Unit = {},
    onTwoWayWritebackClick: (Int) -> Unit = {},
    onExportBomReportClick: () -> Unit = {},
    onSelectCell: (String) -> Unit,
    onQuickGuardToggle: (ShapeSheetCellEntry) -> Unit
) {
    val lang = uiState.language
    var selectedTab by remember { mutableStateOf(0) }
    var inspectorFontMenuOpen by remember { mutableStateOf(false) }

    val obj: InspectedObjectUiState? = if (uiState.selectedShapeId > 0L) uiState.inspectedObject else null
    var nameDraft by remember(obj?.id, obj?.name) { mutableStateOf(obj?.name.orEmpty()) }
    var textDraft by remember(obj?.id, obj?.text) { mutableStateOf(obj?.text.orEmpty()) }
    var newPropName by remember { mutableStateOf("") }
    var newPropValue by remember { mutableStateOf("") }
    var newLayerName by remember { mutableStateOf("") }

    val unitSuffix = if (uiState.metricUnits) "mm" else "in"
    val widthShortTag = when (lang) {
        VexioAppLanguage.DE -> "B"
        VexioAppLanguage.IT, VexioAppLanguage.FR -> "L"
        VexioAppLanguage.ES -> "A"
        else -> "W"
    }
    fun formatInchesNumeric(v: Double): String =
        if (uiState.metricUnits) "%.1f".format(java.util.Locale.US, v * 25.4) else "%.2f".format(java.util.Locale.US, v)
    fun toEngineFormula(raw: String): String {
        val clean = raw.trim().replace(',', '.')
        if (clean.isEmpty()) return "0 $unitSuffix"
        if (clean.startsWith("=")) return clean
        return if (clean.toDoubleOrNull() != null) "$clean $unitSuffix" else clean
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .width(292.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. Sleek Object / Page Identity Header Card
            InspectorCard {
                if (obj != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sheet.${obj.id}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = obj.localizedTypeSubtitle(lang),
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        CompactHeaderIconButton(
                            icon = Icons.Default.Functions,
                            tooltip = VexioI18n.toggleShapeSheetTooltip(lang),
                            active = uiState.isShapeSheetDrawerExpanded,
                            onClick = { viewModel.toggleShapeSheetDrawer() }
                        )
                    }
                    CompactPropertyField(
                        label = VexioI18n.objectNameLabel(lang),
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        onCommit = {
                            if (nameDraft.isNotBlank() && nameDraft != obj.name) {
                                viewModel.renameSelectedShape(nameDraft)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    CompactPropertyField(
                        label = VexioI18n.objectCaptionLabel(lang),
                        value = textDraft,
                        onValueChange = { textDraft = it },
                        placeholder = "—",
                        onCommit = {
                            if (textDraft != obj.text) {
                                viewModel.setSelectedShapeLabelText(textDraft)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = VexioI18n.pagePropertiesTitle(lang),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${formatInchesNumeric(uiState.pageWidthInches)} × ${formatInchesNumeric(uiState.pageHeightInches)} $unitSuffix • ${VexioI18n.shapesCountSummary(uiState.pageShapeCount, lang)}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 2. Zero-Truncation 4-Tab Segmented Control (Format | Size | Data | Layers)
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(2.dp)
            ) {
                listOf(
                    Triple(0, lang.inspectorFormatTab, lang.inspectorFormatTab),
                    Triple(1, lang.inspectorSizePosTab, VexioI18n.transformSectionTitle(lang)),
                    Triple(2, lang.inspectorDataTab, VexioI18n.shapeDataSectionTitle(lang)),
                    Triple(3, lang.inspectorLayersTab, lang.inspectorLayersTab)
                ).forEach { (idx, shortLabel, tip) ->
                    val active = selectedTab == idx
                    Box(modifier = Modifier.weight(1f)) {
                        VexioTooltip(text = tip) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (active) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent,
                                shadowElevation = if (active) 1.dp else 0.dp,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { selectedTab = idx }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 2.dp)) {
                                    Text(
                                        text = shortLabel,
                                        fontSize = 11.sp,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false,
                                        color = if (active) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (obj == null && selectedTab != 2 && selectedTab != 3) {
                InspectorCard(title = VexioI18n.pagePropertiesTitle(lang)) {
                    CompactSegmentPill(
                        label = VexioI18n.fitToScreenLabel(lang),
                        selected = false,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { viewModel.fitPageToWindow() }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            VexioPagePresetSpec.A4_LANDSCAPE to "A4",
                            VexioPagePresetSpec.A3_LANDSCAPE to "A3",
                            VexioPagePresetSpec.LETTER_LANDSCAPE to "Letter"
                        ).forEach { (preset, code) ->
                            CompactSegmentPill(
                                label = code,
                                selected = uiState.activePagePreset == preset,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.applyPagePreset(preset) }
                            )
                        }
                    }
                }
            } else {
                when (selectedTab) {
                    0 -> {
                        val curObj = obj ?: return@Column
                        // TAB 0: FORMAT (Fill, Line & Arrows, Typography)
                        InspectorCard(title = VexioI18n.fillSectionTitle(lang)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                CompactSegmentPill(
                                    label = VexioI18n.noFillPill(lang),
                                    selected = curObj.fillPattern == 0,
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.setCellForSelection("FillPattern", "0") }
                                )
                                CompactSegmentPill(
                                    label = VexioI18n.solidPill(lang),
                                    selected = curObj.fillPattern == 1,
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.setCellForSelection("FillPattern", "1") }
                                )
                                CompactSegmentPill(
                                    label = VexioI18n.gradientPill(lang),
                                    selected = curObj.fillPattern >= 25,
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.applyVisualPreset("grad_linear") }
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                Box(modifier = Modifier.weight(1f)) {
                                    ColorSwatchActionPill(
                                        label = lang.fillColorLabel,
                                        swatchColor = parseColorHexOrFallback(uiState.shapeFillColorHex, Color(0xFFE8F0FE)),
                                        isTransparent = curObj.fillPattern == 0,
                                        onClick = { onOpenColorPicker(VexioColorPickerTarget.SHAPE_FILL) }
                                    )
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    ColorSwatchActionPill(
                                        label = lang.lineColorLabel,
                                        swatchColor = parseColorHexOrFallback(uiState.shapeLineColorHex, Color(0xFF1A73E8)),
                                        isTransparent = curObj.linePattern == 0,
                                        onClick = { onOpenColorPicker(VexioColorPickerTarget.SHAPE_LINE) }
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = VexioI18n.transparencyLabel(lang),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${curObj.fillTransPct}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Slider(
                                value = curObj.fillTransPct.toFloat(),
                                onValueChange = { pct ->
                                    viewModel.setCellForSelection("FillForegndTrans", "${pct.toInt()}%")
                                },
                                valueRange = 0f..100f,
                                steps = 9,
                                modifier = Modifier.height(24.dp)
                            )
                        }

                        InspectorCard(title = VexioI18n.lineArrowsSectionTitle(lang)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = VexioI18n.lineWeightLabel(lang),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${"%.2f".format(java.util.Locale.US, curObj.lineWeightPt)} pt",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf("0.5 pt", "1 pt", "1.5 pt", "2.5 pt").forEach { wt ->
                                    CompactSegmentPill(
                                        label = wt,
                                        selected = kotlin.math.abs(curObj.lineWeightPt - wt.substringBefore(" ").toDouble()) < 0.08,
                                        modifier = Modifier.weight(1f),
                                        onClick = { viewModel.setCellForSelection("LineWeight", wt) }
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf(
                                    0 to VexioI18n.noFillPill(lang),
                                    1 to VexioI18n.solidPill(lang),
                                    2 to VexioI18n.dashedPill(lang),
                                    3 to VexioI18n.dottedPill(lang)
                                ).forEach { (pat, lbl) ->
                                    CompactSegmentPill(
                                        label = lbl,
                                        selected = curObj.linePattern == pat,
                                        modifier = Modifier.weight(1f),
                                        onClick = { viewModel.setCellForSelection("LinePattern", "$pat") }
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf(
                                    0 to VexioIcons.ArrowEndNone,
                                    1 to VexioIcons.ArrowEndOpen,
                                    4 to VexioIcons.ArrowEndTriangle,
                                    11 to VexioIcons.ArrowEndDiamond,
                                    27 to VexioIcons.ArrowEndCrowsFoot
                                ).forEach { (arr, arrIcon) ->
                                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                        RibbonIconBtn(
                                            icon = arrIcon,
                                            tooltip = VexioI18n.arrowheadOptionLabel(arr, lang),
                                            selected = curObj.endArrow == arr,
                                            onClick = { viewModel.setCellForSelection("EndArrow", "$arr") }
                                        )
                                    }
                                }
                            }
                        }

                        InspectorCard(title = VexioI18n.typographySectionTitle(lang)) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                CompactSegmentPill(
                                    label = "${uiState.textFontFamily} • ${uiState.textFontSizePt} pt ▾",
                                    selected = false,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { inspectorFontMenuOpen = true }
                                )
                                DropdownMenu(
                                    expanded = inspectorFontMenuOpen,
                                    onDismissRequest = { inspectorFontMenuOpen = false },
                                    modifier = Modifier
                                        .width(248.dp)
                                        .heightIn(max = 300.dp)
                                ) {
                                    uiState.availableFontFamilies.forEach { f ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = f,
                                                    fontFamily = resolveComposeFontFamily(f),
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            },
                                            leadingIcon = {
                                                if (f.equals(uiState.textFontFamily, ignoreCase = true)) {
                                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                                                }
                                            },
                                            onClick = {
                                                inspectorFontMenuOpen = false
                                                viewModel.applyRichTextStyle(fontFamily = f)
                                            }
                                        )
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                Box(modifier = Modifier.weight(1f)) {
                                    ColorSwatchActionPill(
                                        label = lang.textColorLabel,
                                        swatchColor = parseColorHexOrFallback(uiState.textColorHex, Color(0xFF0F172A)),
                                        isTransparent = false,
                                        onClick = { onOpenColorPicker(VexioColorPickerTarget.TEXT_FG) }
                                    )
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    ColorSwatchActionPill(
                                        label = lang.highlightColorLabel,
                                        swatchColor = parseColorHexOrFallback(uiState.textBgColorHex, Color(0xFFFEF08A)),
                                        isTransparent = uiState.textBgColorHex == "none",
                                        onClick = { onOpenColorPicker(VexioColorPickerTarget.TEXT_BG) }
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        val curObj = obj ?: return@Column
                        // TAB 1: POSITION & SIZE + ARRANGE + PROTECTION (Polished Desktop 2x2 Grid!)
                        var xDraft by remember(curObj.id, curObj.pinXIn, uiState.metricUnits) { mutableStateOf(formatInchesNumeric(curObj.pinXIn)) }
                        var yDraft by remember(curObj.id, curObj.pinYIn, uiState.metricUnits) { mutableStateOf(formatInchesNumeric(curObj.pinYIn)) }
                        var wDraft by remember(curObj.id, curObj.widthIn, uiState.metricUnits) { mutableStateOf(formatInchesNumeric(curObj.widthIn)) }
                        var hDraft by remember(curObj.id, curObj.heightIn, uiState.metricUnits) { mutableStateOf(formatInchesNumeric(curObj.heightIn)) }
                        var angDraft by remember(curObj.id, curObj.angleDeg) { mutableStateOf("%.1f".format(java.util.Locale.US, curObj.angleDeg)) }

                        InspectorCard(title = VexioI18n.transformSectionTitle(lang)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                CompactPropertyField(
                                    label = "X",
                                    value = xDraft,
                                    onValueChange = { xDraft = it },
                                    unit = unitSuffix,
                                    onCommit = { viewModel.setCellForSelection("PinX", toEngineFormula(xDraft)) },
                                    modifier = Modifier.weight(1f)
                                )
                                CompactPropertyField(
                                    label = "Y",
                                    value = yDraft,
                                    onValueChange = { yDraft = it },
                                    unit = unitSuffix,
                                    onCommit = { viewModel.setCellForSelection("PinY", toEngineFormula(yDraft)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                CompactPropertyField(
                                    label = widthShortTag,
                                    value = wDraft,
                                    onValueChange = { wDraft = it },
                                    unit = unitSuffix,
                                    onCommit = { viewModel.setCellForSelection("Width", toEngineFormula(wDraft)) },
                                    modifier = Modifier.weight(1f)
                                )
                                CompactPropertyField(
                                    label = "H",
                                    value = hDraft,
                                    onValueChange = { hDraft = it },
                                    unit = unitSuffix,
                                    onCommit = { viewModel.setCellForSelection("Height", toEngineFormula(hDraft)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            CompactPropertyField(
                                label = "∠",
                                value = angDraft,
                                onValueChange = { angDraft = it },
                                unit = "°",
                                onCommit = {
                                    val cleanAng = angDraft.trim().replace(',', '.').ifEmpty { "0" }
                                    viewModel.setCellForSelection(
                                        "Angle",
                                        if (cleanAng.contains("deg") || cleanAng.startsWith("=")) cleanAng else "$cleanAng deg"
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        InspectorCard(title = VexioI18n.arrangeSectionTitle(lang)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                RibbonIconBtn(
                                    icon = VexioIcons.RotateLeft90,
                                    tooltip = VexioI18n.rotateLeftTooltip(lang),
                                    onClick = { viewModel.rotateOrFlipSelected(deltaAngleDeg = -90.0) }
                                )
                                RibbonIconBtn(
                                    icon = VexioIcons.RotateRight90,
                                    tooltip = VexioI18n.rotateRightTooltip(lang),
                                    onClick = { viewModel.rotateOrFlipSelected(deltaAngleDeg = 90.0) }
                                )
                                RibbonIconBtn(
                                    icon = VexioIcons.FlipHorizontal,
                                    tooltip = VexioI18n.flipHorizTooltip(lang),
                                    selected = curObj.flipX,
                                    onClick = { viewModel.rotateOrFlipSelected(flipX = true) }
                                )
                                RibbonIconBtn(
                                    icon = VexioIcons.FlipVertical,
                                    tooltip = VexioI18n.flipVertTooltip(lang),
                                    selected = curObj.flipY,
                                    onClick = { viewModel.rotateOrFlipSelected(flipY = true) }
                                )
                                RibbonIconBtn(
                                    icon = VexioIcons.BringToFront,
                                    tooltip = VexioI18n.bringToFrontTooltip(lang),
                                    onClick = { viewModel.reorderSelectedShapes("front") }
                                )
                                RibbonIconBtn(
                                    icon = VexioIcons.SendToBack,
                                    tooltip = VexioI18n.sendToBackTooltip(lang),
                                    onClick = { viewModel.reorderSelectedShapes("back") }
                                )
                            }
                        }

                        InspectorCard(title = VexioI18n.protectionTitle(lang)) {
                            CompactCheckRow(
                                checked = curObj.lockAspect,
                                label = VexioI18n.lockAspectLabel(lang),
                                onCheckedChange = { v -> viewModel.setCellForSelection("LockAspect", if (v) "TRUE" else "FALSE", forceSetf = true) }
                            )
                            CompactCheckRow(
                                checked = curObj.lockSize,
                                label = VexioI18n.lockSizeLabel(lang),
                                onCheckedChange = { v ->
                                    val f = if (v) "TRUE" else "FALSE"
                                    viewModel.setCellForSelection("LockWidth", f, forceSetf = true)
                                    viewModel.setCellForSelection("LockHeight", f, forceSetf = true)
                                }
                            )
                            CompactCheckRow(
                                checked = curObj.lockPosition,
                                label = VexioI18n.lockPositionLabel(lang),
                                onCheckedChange = { v ->
                                    val f = if (v) "TRUE" else "FALSE"
                                    viewModel.setCellForSelection("LockMoveX", f, forceSetf = true)
                                    viewModel.setCellForSelection("LockMoveY", f, forceSetf = true)
                                }
                            )
                            CompactCheckRow(
                                checked = curObj.lockRotate,
                                label = VexioI18n.lockRotateLabel(lang),
                                onCheckedChange = { v ->
                                    viewModel.setCellForSelection("LockRotate", if (v) "TRUE" else "FALSE", forceSetf = true)
                                }
                            )
                        }
                    }

                    2 -> {
                        // TAB 2: SHAPE DATA (Prop.*) + LIVE DATA GRAPHICS & TWO-WAY EXTERNAL DATA
                        if (obj != null) {
                            InspectorCard(title = VexioI18n.shapeDataSectionTitle(lang)) {
                                if (uiState.shapeDataItems.isEmpty()) {
                                    Text(
                                        text = "—",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    uiState.shapeDataItems.forEach { sd: ShapeDataUiItem ->
                                        var sdValDraft by remember(sd.rowName, sd.value) { mutableStateOf(sd.value) }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            CompactPropertyField(
                                                label = sd.label,
                                                value = sdValDraft,
                                                onValueChange = { sdValDraft = it },
                                                onCommit = {
                                                    if (sdValDraft != sd.value) {
                                                        viewModel.upsertSelectedShapeData(sd.rowName, sd.label, sd.dataTypeCode, sdValDraft)
                                                    }
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                            CompactHeaderIconButton(
                                                icon = Icons.Default.DeleteOutline,
                                                tooltip = "Prop.${sd.rowName}",
                                                onClick = { viewModel.deleteSelectedShapeData(sd.rowName) }
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                                CompactPropertyField(
                                    label = VexioI18n.objectNameLabel(lang),
                                    value = newPropName,
                                    onValueChange = { newPropName = it },
                                    placeholder = "Owner / Status",
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    CompactPropertyField(
                                        label = "=",
                                        value = newPropValue,
                                        onValueChange = { newPropValue = it },
                                        placeholder = "…",
                                        onCommit = {
                                            if (newPropName.isNotBlank()) {
                                                viewModel.upsertSelectedShapeData(newPropName, newPropName, 0, newPropValue)
                                                newPropName = ""
                                                newPropValue = ""
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    CompactHeaderIconButton(
                                        icon = Icons.Default.Add,
                                        tooltip = VexioI18n.addFieldLabel(lang),
                                        active = newPropName.isNotBlank(),
                                        onClick = {
                                            if (newPropName.isNotBlank()) {
                                                viewModel.upsertSelectedShapeData(newPropName, newPropName, 0, newPropValue)
                                                newPropName = ""
                                                newPropValue = ""
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        val dg: DataGraphicUiState = uiState.dataGraphics
                        var iconFieldDraft by remember(dg.iconSetField) { mutableStateOf(dg.iconSetField) }
                        var barFieldDraft by remember(dg.dataBarField) { mutableStateOf(dg.dataBarField) }
                        var calloutFieldDraft by remember(dg.textCalloutField) { mutableStateOf(dg.textCalloutField) }
                        var colorFieldDraft by remember(dg.colorByValueField) { mutableStateOf(dg.colorByValueField) }

                        fun commitDg(enabled: Boolean = true, cbv: Boolean = dg.colorByValueEnabled) {
                            viewModel.updatePageDataGraphics(
                                dg.copy(
                                    enabled = enabled,
                                    colorByValueEnabled = cbv,
                                    iconSetField = iconFieldDraft,
                                    dataBarField = barFieldDraft,
                                    textCalloutField = calloutFieldDraft,
                                    colorByValueField = colorFieldDraft,
                                    legendField = colorFieldDraft.ifBlank { iconFieldDraft }
                                )
                            )
                        }

                        InspectorCard(title = VexioI18n.dataGraphicsLabel(lang)) {
                            CompactCheckRow(
                                checked = dg.enabled,
                                label = VexioI18n.liveDataGraphicsLabel(lang),
                                onCheckedChange = { checked -> commitDg(enabled = checked) }
                            )
                            CompactPropertyField(
                                label = VexioI18n.iconFieldShort(lang),
                                value = iconFieldDraft,
                                onValueChange = { iconFieldDraft = it },
                                placeholder = "Status",
                                onCommit = { if (dg.enabled) commitDg(enabled = true) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            CompactPropertyField(
                                label = VexioI18n.barFieldShort(lang),
                                value = barFieldDraft,
                                onValueChange = { barFieldDraft = it },
                                placeholder = "CompletionPct",
                                onCommit = { if (dg.enabled) commitDg(enabled = true) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            CompactPropertyField(
                                label = VexioI18n.calloutFieldShort(lang),
                                value = calloutFieldDraft,
                                onValueChange = { calloutFieldDraft = it },
                                placeholder = "Owner",
                                onCommit = { if (dg.enabled) commitDg(enabled = true) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            CompactCheckRow(
                                checked = dg.colorByValueEnabled,
                                label = VexioI18n.colorByValueLabel(lang),
                                onCheckedChange = { cbv -> commitDg(enabled = true, cbv = cbv) }
                            )
                            CompactPropertyField(
                                label = VexioI18n.colorFieldShort(lang),
                                value = colorFieldDraft,
                                onValueChange = { colorFieldDraft = it },
                                placeholder = "Status",
                                onCommit = { if (dg.enabled) commitDg(enabled = true) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                CompactSegmentPill(
                                    label = VexioI18n.applyButton(lang),
                                    selected = dg.enabled,
                                    modifier = Modifier.weight(1f),
                                    onClick = { commitDg(enabled = true) }
                                )
                                CompactSegmentPill(
                                    label = VexioI18n.legendLabel(lang),
                                    selected = dg.legendVisible,
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.insertOrUpdateDataLegend(colorFieldDraft.ifBlank { iconFieldDraft }) }
                                )
                            }
                        }

                        InspectorCard(title = VexioI18n.externalDataGroupTitle(lang)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                CompactSegmentPill(
                                    label = VexioI18n.linkDataLabel(lang),
                                    selected = false,
                                    modifier = Modifier.weight(1f),
                                    onClick = onLinkExternalDataClick
                                )
                                CompactSegmentPill(
                                    label = "BOM .xlsx",
                                    selected = false,
                                    modifier = Modifier.weight(1f),
                                    onClick = onExportBomReportClick
                                )
                            }
                            uiState.externalRecordsets.forEach { rs: ExternalRecordsetUiItem ->
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                                        .padding(6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rs.name, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                text = "${rs.sourceKind.uppercase()} • ${rs.rows.size}",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        CompactHeaderIconButton(
                                            icon = Icons.Default.Refresh,
                                            tooltip = VexioI18n.refreshLabel(lang),
                                            onClick = onRefreshExternalDataClick
                                        )
                                        CompactHeaderIconButton(
                                            icon = Icons.Default.Sync,
                                            tooltip = VexioI18n.writebackLabel(lang),
                                            onClick = { onTwoWayWritebackClick(rs.id) }
                                        )
                                        CompactHeaderIconButton(
                                            icon = Icons.Default.DeleteOutline,
                                            tooltip = VexioI18n.ctxDelete(lang),
                                            onClick = { viewModel.deleteExternalRecordset(rs.id) }
                                        )
                                    }
                                    rs.rows.take(25).forEachIndexed { rIdx, rowMap ->
                                        val keyVal = rowMap[rs.keyColumn]?.takeIf { it.isNotEmpty() }
                                            ?: rowMap.values.firstOrNull().orEmpty()
                                        val linkedIds = rs.boundShapeIdsByRow[rIdx].orEmpty()
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (linkedIds.isNotEmpty()) {
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerLow
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { viewModel.bindExternalRecordsetRow(rs.id, rIdx) }
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = keyVal.ifEmpty { "#${rIdx + 1}" },
                                                    fontSize = 11.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = if (linkedIds.isNotEmpty()) "${linkedIds.size}✓" else "+",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // TAB 3: LAYERS (Crisp Eye Visibility & Lock Vector Icons)
                        InspectorCard(title = lang.inspectorLayersTab) {
                            uiState.pageLayers.forEach { layer: DiagramLayerUiItem ->
                                val isMember = obj?.layerIndices?.contains(layer.ix) == true
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(28.dp)
                                ) {
                                    if (obj != null) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            CompactCheckRow(
                                                checked = isMember,
                                                label = "${layer.name} (${layer.memberCount})",
                                                onCheckedChange = { checked ->
                                                    viewModel.setSelectedShapeLayerMembership(layer.ix, checked)
                                                }
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "${layer.name} (${layer.memberCount})",
                                            fontSize = 11.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    CompactHeaderIconButton(
                                        icon = if (layer.visible) VexioIcons.EyeVisible else VexioIcons.EyeHidden,
                                        tooltip = VexioI18n.showLayerTooltip(layer.visible, lang),
                                        active = layer.visible,
                                        onClick = {
                                            viewModel.updatePageLayerFlags(layer.ix, !layer.visible, layer.lock, layer.print, layer.snapGlue)
                                        }
                                    )
                                    CompactHeaderIconButton(
                                        icon = Icons.Default.Lock,
                                        tooltip = VexioI18n.lockLayerTooltip(layer.lock, lang),
                                        active = layer.lock,
                                        onClick = {
                                            viewModel.updatePageLayerFlags(layer.ix, layer.visible, !layer.lock, layer.print, layer.snapGlue)
                                        }
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                CompactPropertyField(
                                    value = newLayerName,
                                    onValueChange = { newLayerName = it },
                                    placeholder = VexioI18n.addLayerLabel(lang),
                                    onCommit = {
                                        if (newLayerName.isNotBlank()) {
                                            viewModel.addPageLayer(newLayerName)
                                            newLayerName = ""
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                CompactHeaderIconButton(
                                    icon = Icons.Default.Add,
                                    tooltip = VexioI18n.addLayerLabel(lang),
                                    active = newLayerName.isNotBlank(),
                                    onClick = {
                                        viewModel.addPageLayer(newLayerName)
                                        newLayerName = ""
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkstationBottomStatusBar(
    uiState: WorkstationUiState,
    posture: AdaptiveWorkstationPosture,
    onSelectPage: (Int) -> Unit,
    onRenamePage: (Int, String) -> Boolean,
    onAddPage: () -> Unit,
    onDuplicatePage: (Int) -> Unit = {},
    onDeletePage: (Int) -> Unit = {},
    onSetPageBackground: (Int, Boolean, Int?, String) -> Unit = { _, _, _, _ -> },
    onAddBackgroundPage: (Int) -> Unit = {},
    onOpenPageSetup: (Int) -> Unit = {},
    onCreateSubprocess: () -> Unit,
    onAutoLayoutPage: () -> Unit,
    onToggleRulers: () -> Unit = {},
    onToggleSmartGuides: () -> Unit = {},
    onZoomDelta: (Int) -> Unit = {},
    onSetZoomPercent: (Int) -> Unit = {},
    onFitPage: () -> Unit = {},
    onZoomReset: () -> Unit
) {
    val lang = uiState.language
    var editingPageId by remember { mutableStateOf<Int?>(null) }
    var editingPageDraft by remember { mutableStateOf(TextFieldValue("")) }
    val pageRenameFocusRequester = remember { FocusRequester() }
    val backgroundPages = remember(uiState.pages) { uiState.pages.filter { it.isBackground } }
    val quickPaperSwatches = remember {
        listOf("#FFFFFF", "#FAF8F5", "#F1F5F9", "#EFF6FF", "#ECFDF5", "#FEFCE8")
    }

    LaunchedEffect(editingPageId) {
        if (editingPageId != null) {
            runCatching { pageRenameFocusRequester.requestFocus() }
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .height(30.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp)
        ) {
            // Single-line Horizontally Scrollable Page Tabs with Right-Click & Long-Press Context Menu
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())
            ) {
                uiState.pages.forEach { tab ->
                    val active = tab.pageId == uiState.activePageId
                    var pageMenuExpanded by remember(tab.pageId) { mutableStateOf(false) }
                    val remainingForegroundCount = uiState.pages.count {
                        !it.isBackground && it.pageId != tab.pageId
                    }
                    val canRemoveFromForeground = tab.isBackground || remainingForegroundCount > 0

                    Box {
                        if (editingPageId == tab.pageId) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .height(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                    .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp)
                            ) {
                                BasicTextField(
                                    value = editingPageDraft,
                                    onValueChange = { editingPageDraft = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .width(136.dp)
                                        .focusRequester(pageRenameFocusRequester)
                                        .onPreviewKeyEvent { ev ->
                                            if (ev.type == KeyEventType.KeyDown && ev.key == Key.Enter) {
                                                onRenamePage(tab.pageId, editingPageDraft.text)
                                                editingPageId = null
                                                true
                                            } else if (ev.type == KeyEventType.KeyDown && ev.key == Key.Escape) {
                                                editingPageId = null
                                                true
                                            } else {
                                                false
                                            }
                                        }
                                )
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Commit Page Name",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable {
                                            onRenamePage(tab.pageId, editingPageDraft.text)
                                            editingPageId = null
                                        }
                                )
                            }
                        } else {
                            VexioTooltip(
                                text = "${tab.name} (${tab.scaleLabel})",
                                preferAbove = true
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (active) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    border = if (tab.isBackground) {
                                        BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
                                    } else {
                                        null
                                    },
                                    modifier = Modifier
                                        .height(23.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .pointerInput(tab.pageId) {
                                            awaitPointerEventScope {
                                                while (true) {
                                                    val ev = awaitPointerEvent(PointerEventPass.Initial)
                                                    if (ev.type == PointerEventType.Press && ev.buttons.isSecondaryPressed) {
                                                        ev.changes.forEach { it.consume() }
                                                        pageMenuExpanded = true
                                                    }
                                                }
                                            }
                                        }
                                        .combinedClickable(
                                            onClick = { onSelectPage(tab.pageId) },
                                            onDoubleClick = {
                                                editingPageDraft = TextFieldValue(
                                                    text = tab.name,
                                                    selection = TextRange(0, tab.name.length)
                                                )
                                                editingPageId = tab.pageId
                                            },
                                            onLongClick = { pageMenuExpanded = true }
                                        )
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    ) {
                                        if (!tab.pageColorHex.equals("#FFFFFF", ignoreCase = true)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        parseColorHexOrFallback(tab.pageColorHex, Color.White)
                                                    )
                                                    .border(
                                                        0.5.dp,
                                                        MaterialTheme.colorScheme.outline,
                                                        CircleShape
                                                    )
                                            )
                                        }
                                        Text(
                                            text = tab.name,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false,
                                            color = if (active) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                        if (tab.isBackground) {
                                            Text(
                                                text = "BG",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.tertiary,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        DropdownMenu(
                            expanded = pageMenuExpanded,
                            onDismissRequest = { pageMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(VexioI18n.pageSetupMenuLabel(lang), fontSize = 12.5.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Tune,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = {
                                    pageMenuExpanded = false
                                    onOpenPageSetup(tab.pageId)
                                }
                            )

                            HorizontalDivider()

                            // Page Background & Quick Paper Color Swatches
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = VexioI18n.pageBackgroundTitle(lang).uppercase(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    quickPaperSwatches.forEach { swHex ->
                                        val isSelectedColor = tab.pageColorHex.equals(swHex, ignoreCase = true)
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(parseColorHexOrFallback(swHex, Color.White))
                                                .border(
                                                    width = if (isSelectedColor) 2.dp else 1.dp,
                                                    color = if (isSelectedColor) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.outlineVariant
                                                    },
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    pageMenuExpanded = false
                                                    onSetPageBackground(
                                                        tab.pageId,
                                                        tab.isBackground,
                                                        tab.backPageId,
                                                        swHex
                                                    )
                                                }
                                        )
                                    }
                                }
                            }

                            if (!tab.isBackground && backgroundPages.isNotEmpty()) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "${VexioI18n.linkedBackgroundLabel(lang)}: ${VexioI18n.noneLabel(lang)}",
                                            fontSize = 12.sp
                                        )
                                    },
                                    leadingIcon = {
                                        if (tab.backPageId == null) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        } else {
                                            Spacer(Modifier.size(15.dp))
                                        }
                                    },
                                    onClick = {
                                        pageMenuExpanded = false
                                        onSetPageBackground(tab.pageId, false, null, "")
                                    }
                                )
                                backgroundPages.filter { it.pageId != tab.pageId }.forEach { bgPage ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "${VexioI18n.pageBackgroundTitle(lang)}: ${bgPage.name}",
                                                fontSize = 12.sp
                                            )
                                        },
                                        leadingIcon = {
                                            if (tab.backPageId == bgPage.pageId) {
                                                Icon(
                                                    Icons.Default.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            } else {
                                                Spacer(Modifier.size(15.dp))
                                            }
                                        },
                                        onClick = {
                                            pageMenuExpanded = false
                                            onSetPageBackground(tab.pageId, false, bgPage.pageId, "")
                                        }
                                    )
                                }
                            }

                            DropdownMenuItem(
                                text = { Text(VexioI18n.markAsBackgroundLabel(lang), fontSize = 12.5.sp) },
                                enabled = canRemoveFromForeground,
                                leadingIcon = {
                                    if (tab.isBackground) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Spacer(Modifier.size(16.dp))
                                    }
                                },
                                onClick = {
                                    pageMenuExpanded = false
                                    onSetPageBackground(
                                        tab.pageId,
                                        !tab.isBackground,
                                        if (!tab.isBackground) null else tab.backPageId,
                                        ""
                                    )
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(VexioI18n.newBackgroundPageLabel(lang), fontSize = 12.5.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.FlipToBack,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = {
                                    pageMenuExpanded = false
                                    onAddBackgroundPage(tab.pageId)
                                }
                            )

                            HorizontalDivider()

                            DropdownMenuItem(
                                text = { Text(VexioI18n.newPagePill(lang), fontSize = 12.5.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = {
                                    pageMenuExpanded = false
                                    onAddPage()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(VexioI18n.duplicatePageMenuLabel(lang), fontSize = 12.5.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = {
                                    pageMenuExpanded = false
                                    onDuplicatePage(tab.pageId)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(lang.renamePageLabel, fontSize = 12.5.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = {
                                    pageMenuExpanded = false
                                    editingPageDraft = TextFieldValue(
                                        text = tab.name,
                                        selection = TextRange(0, tab.name.length)
                                    )
                                    editingPageId = tab.pageId
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = VexioI18n.deletePageMenuLabel(lang),
                                        fontSize = 12.5.sp,
                                        color = if (canRemoveFromForeground) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                        }
                                    )
                                },
                                enabled = canRemoveFromForeground,
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = null,
                                        tint = if (canRemoveFromForeground) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                        },
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = {
                                    pageMenuExpanded = false
                                    onDeletePage(tab.pageId)
                                }
                            )

                            HorizontalDivider()

                            DropdownMenuItem(
                                text = { Text(VexioI18n.createSubprocessDrillDown(lang), fontSize = 12.5.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.AccountTree,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = {
                                    pageMenuExpanded = false
                                    onCreateSubprocess()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(VexioI18n.ctxAutoLayoutPage(lang), fontSize = 12.5.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Schema,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = {
                                    pageMenuExpanded = false
                                    onAutoLayoutPage()
                                }
                            )
                        }
                    }
                }
                VexioTooltip(
                    text = VexioI18n.newPagePill(lang),
                    preferAbove = true
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .size(23.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onAddPage() }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = VexioI18n.newPagePill(lang),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            if (posture != AdaptiveWorkstationPosture.COMPACT_CONVERTIBLE) {
                val unitFactor = if (uiState.metricUnits) 25.4 else 1.0
                val unitStr = if (uiState.metricUnits) "mm" else "in"
                val fmtPattern = if (uiState.metricUnits) "%.0f" else "%.2f"
                val selObj = if (uiState.selectedShapeId > 0L) uiState.inspectedObject else null
                val telemetryText = when {
                    uiState.selectedShapeIds.size >= 2 ->
                        "${VexioI18n.shapesCountSummary(uiState.selectedShapeIds.size, lang)} • ${VexioI18n.toolName(uiState.activeTool, lang)}"
                    selObj != null -> {
                        val wStr = fmtPattern.format(java.util.Locale.US, selObj.widthIn * unitFactor)
                        val hStr = fmtPattern.format(java.util.Locale.US, selObj.heightIn * unitFactor)
                        "Sheet.${selObj.id} • $wStr × $hStr $unitStr • ${VexioI18n.toolName(uiState.activeTool, lang)}"
                    }
                    else -> {
                        val pwStr = fmtPattern.format(java.util.Locale.US, uiState.pageWidthInches * unitFactor)
                        val phStr = fmtPattern.format(java.util.Locale.US, uiState.pageHeightInches * unitFactor)
                        "$pwStr × $phStr $unitStr • ${VexioI18n.shapesCountSummary(uiState.pageShapeCount, lang)}"
                    }
                }
                Text(
                    text = telemetryText,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                VerticalDivider(
                    modifier = Modifier
                        .height(16.dp)
                        .padding(horizontal = 2.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                CompactHeaderIconButton(
                    icon = VexioIcons.RulerCorner,
                    tooltip = VexioI18n.toggleRulersTooltip(lang),
                    active = uiState.showCanvasRulers,
                    onClick = onToggleRulers
                )
                CompactHeaderIconButton(
                    icon = Icons.Default.Grid4x4,
                    tooltip = VexioI18n.smartGuidesPill(lang),
                    active = uiState.smartGuidesEnabled,
                    onClick = onToggleSmartGuides
                )

                VerticalDivider(
                    modifier = Modifier
                        .height(16.dp)
                        .padding(horizontal = 2.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }

            // Interactive Visio Bottom-Right Zoom Bar: [-] [Slider] [+] [100%] [Fit Page]
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                CompactHeaderIconButton(
                    icon = Icons.Default.ZoomOut,
                    tooltip = VexioI18n.zoomOutTooltip(lang),
                    onClick = { onZoomDelta(-15) }
                )

                if (posture == AdaptiveWorkstationPosture.ULTRAWIDE_DESKTOP) {
                    val clampedSliderZoom = uiState.zoomPercent.coerceIn(25, 400).toFloat()
                    androidx.compose.foundation.Canvas(
                        modifier = Modifier
                            .width(82.dp)
                            .height(20.dp)
                            .pointerInput(Unit) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val ev = awaitPointerEvent()
                                        val ch = ev.changes.firstOrNull()
                                        if (ch != null && ch.pressed && size.width > 0) {
                                            val frac = (ch.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                                            val nextPct = if (frac <= 0.5f) {
                                                (25f + (frac / 0.5f) * 75f).toInt()
                                            } else {
                                                (100f + ((frac - 0.5f) / 0.5f) * 300f).toInt()
                                            }
                                            onSetZoomPercent(nextPct)
                                        }
                                    }
                                }
                            }
                    ) {
                        val cy = size.height * 0.5f
                        val frac = if (clampedSliderZoom <= 100f) {
                            ((clampedSliderZoom - 25f) / 75f) * 0.5f
                        } else {
                            0.5f + ((clampedSliderZoom - 100f) / 300f) * 0.5f
                        }
                        val thumbX = (frac.coerceIn(0f, 1f) * (size.width - 10f)) + 5f
                        val trackMuted = Color(0xFF94A3B8).copy(alpha = 0.45f)
                        val trackActive = Color(0xFF2563EB)
                        drawLine(trackMuted, Offset(4f, cy), Offset(size.width - 4f, cy), strokeWidth = 2.dp.toPx())
                        drawLine(trackActive, Offset(4f, cy), Offset(thumbX, cy), strokeWidth = 2.dp.toPx())
                        // 100% center notch
                        drawLine(trackMuted, Offset(size.width * 0.5f, cy - 4.dp.toPx()), Offset(size.width * 0.5f, cy + 4.dp.toPx()), strokeWidth = 1.dp.toPx())
                        drawCircle(trackActive, radius = 4.5.dp.toPx(), center = Offset(thumbX, cy))
                    }
                }

                CompactHeaderIconButton(
                    icon = Icons.Default.ZoomIn,
                    tooltip = VexioI18n.zoomInTooltip(lang),
                    onClick = { onZoomDelta(15) }
                )

                VexioTooltip(
                    text = VexioI18n.zoomResetTooltip(lang),
                    preferAbove = true
                ) {
                    Text(
                        text = "${uiState.zoomPercent}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .clickable { onZoomReset() }
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }

                CompactHeaderIconButton(
                    icon = VexioIcons.FitToPage,
                    tooltip = VexioI18n.fitToScreenLabel(lang),
                    active = uiState.isAutoFitPage,
                    onClick = onFitPage
                )
            }
        }
    }
}

@Composable
private fun PageSetupDialog(
    pageTab: DiagramPageTab,
    allPages: List<DiagramPageTab>,
    metricUnits: Boolean,
    lang: VexioAppLanguage,
    onDismiss: () -> Unit,
    onApply: (
        widthInches: Double,
        heightInches: Double,
        metricUnits: Boolean,
        isBackground: Boolean,
        backPageId: Int?,
        pageColorHex: String
    ) -> Unit
) {
    var useMetric by remember(pageTab.pageId, metricUnits) { mutableStateOf(metricUnits) }
    var widthDraft by remember(pageTab.pageId, metricUnits) {
        val v = if (metricUnits) pageTab.widthInches * 25.4 else pageTab.widthInches
        mutableStateOf(
            if (metricUnits) "%.1f".format(java.util.Locale.US, v)
            else "%.2f".format(java.util.Locale.US, v)
        )
    }
    var heightDraft by remember(pageTab.pageId, metricUnits) {
        val v = if (metricUnits) pageTab.heightInches * 25.4 else pageTab.heightInches
        mutableStateOf(
            if (metricUnits) "%.1f".format(java.util.Locale.US, v)
            else "%.2f".format(java.util.Locale.US, v)
        )
    }
    var isBgDraft by remember(pageTab.pageId) { mutableStateOf(pageTab.isBackground) }
    var backPageIdDraft by remember(pageTab.pageId) { mutableStateOf(pageTab.backPageId) }
    var colorHexDraft by remember(pageTab.pageId) { mutableStateOf(pageTab.pageColorHex) }

    val availableBgPages = remember(allPages, pageTab.pageId) {
        allPages.filter { it.isBackground && it.pageId != pageTab.pageId }
    }
    val canMarkAsBackground = pageTab.isBackground || allPages.count {
        !it.isBackground && it.pageId != pageTab.pageId
    } > 0

    fun currentInchesPair(): Pair<Double, Double> {
        val rawW = widthDraft.replace(',', '.').toDoubleOrNull()
        val rawH = heightDraft.replace(',', '.').toDoubleOrNull()
        val wIn = if (rawW != null && rawW > 0.0) {
            if (useMetric) rawW / 25.4 else rawW
        } else {
            pageTab.widthInches
        }
        val hIn = if (rawH != null && rawH > 0.0) {
            if (useMetric) rawH / 25.4 else rawH
        } else {
            pageTab.heightInches
        }
        return wIn.coerceIn(1.0, 200.0) to hIn.coerceIn(1.0, 200.0)
    }

    fun setFromInches(wIn: Double, hIn: Double, metric: Boolean) {
        useMetric = metric
        if (metric) {
            widthDraft = "%.1f".format(java.util.Locale.US, wIn * 25.4)
            heightDraft = "%.1f".format(java.util.Locale.US, hIn * 25.4)
        } else {
            widthDraft = "%.2f".format(java.util.Locale.US, wIn)
            heightDraft = "%.2f".format(java.util.Locale.US, hIn)
        }
    }

    val (curWIn, curHIn) = currentInchesPair()
    val isLandscape = curWIn >= curHIn
    val unitSuffix = if (useMetric) "mm" else "in"
    val paperSwatches = remember {
        listOf("#FFFFFF", "#FAF8F5", "#F1F5F9", "#EFF6FF", "#ECFDF5", "#FEFCE8")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${VexioI18n.pagePropertiesTitle(lang)} — ${pageTab.name}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .width(380.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // 1. Paper Size & Units
                InspectorCard(
                    title = VexioI18n.paperSizeLabel(lang),
                    trailing = {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            CompactSegmentPill(
                                label = "mm",
                                selected = useMetric,
                                onClick = {
                                    val (w, h) = currentInchesPair()
                                    setFromInches(w, h, metric = true)
                                }
                            )
                            CompactSegmentPill(
                                label = "in",
                                selected = !useMetric,
                                onClick = {
                                    val (w, h) = currentInchesPair()
                                    setFromInches(w, h, metric = false)
                                }
                            )
                        }
                    }
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val presets = listOf(
                            Triple("A4", 297.0 / 25.4 to 210.0 / 25.4, true),
                            Triple("A3", 420.0 / 25.4 to 297.0 / 25.4, true),
                            Triple("A5", 210.0 / 25.4 to 148.0 / 25.4, true),
                            Triple("Letter", 11.0 to 8.5, false)
                        )
                        presets.forEach { (pName, dims, pMetric) ->
                            val targetW = if (isLandscape) dims.first else dims.second
                            val targetH = if (isLandscape) dims.second else dims.first
                            val matchesPreset = kotlin.math.abs(curWIn - targetW) < 0.08 &&
                                kotlin.math.abs(curHIn - targetH) < 0.08
                            CompactSegmentPill(
                                label = pName,
                                selected = matchesPreset,
                                modifier = Modifier.weight(1f),
                                onClick = { setFromInches(targetW, targetH, pMetric) }
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompactPropertyField(
                            label = "W",
                            value = widthDraft,
                            onValueChange = { widthDraft = it },
                            unit = unitSuffix,
                            modifier = Modifier.weight(1f)
                        )
                        CompactPropertyField(
                            label = "H",
                            value = heightDraft,
                            onValueChange = { heightDraft = it },
                            unit = unitSuffix,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 2. Orientation
                InspectorCard(title = VexioI18n.orientationLabel(lang)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompactSegmentPill(
                            label = VexioI18n.landscapeLabel(lang),
                            selected = isLandscape,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val (w, h) = currentInchesPair()
                                val maxSide = kotlin.math.max(w, h)
                                val minSide = kotlin.math.min(w, h)
                                setFromInches(maxSide, minSide, useMetric)
                            }
                        )
                        CompactSegmentPill(
                            label = VexioI18n.portraitLabel(lang),
                            selected = !isLandscape,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val (w, h) = currentInchesPair()
                                val maxSide = kotlin.math.max(w, h)
                                val minSide = kotlin.math.min(w, h)
                                setFromInches(minSide, maxSide, useMetric)
                            }
                        )
                    }
                }

                // 3. Page Color & Background Assignment
                InspectorCard(title = VexioI18n.pageBackgroundTitle(lang)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = VexioI18n.paperColorLabel(lang),
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        paperSwatches.forEach { swHex ->
                            val selected = colorHexDraft.equals(swHex, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(parseColorHexOrFallback(swHex, Color.White))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                        shape = CircleShape
                                    )
                                    .clickable { colorHexDraft = swHex }
                            )
                        }
                    }

                    if (canMarkAsBackground) {
                        CompactCheckRow(
                            checked = isBgDraft,
                            label = VexioI18n.markAsBackgroundLabel(lang),
                            onCheckedChange = { checked ->
                                isBgDraft = checked
                                if (checked) backPageIdDraft = null
                            }
                        )
                    }

                    if (!isBgDraft && availableBgPages.isNotEmpty()) {
                        Text(
                            text = VexioI18n.linkedBackgroundLabel(lang),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            CompactSegmentPill(
                                label = VexioI18n.noneLabel(lang),
                                selected = backPageIdDraft == null,
                                onClick = { backPageIdDraft = null }
                            )
                            availableBgPages.forEach { bgPage ->
                                CompactSegmentPill(
                                    label = bgPage.name,
                                    selected = backPageIdDraft == bgPage.pageId,
                                    onClick = { backPageIdDraft = bgPage.pageId }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            FilledTonalButton(
                onClick = {
                    val (finalWIn, finalHIn) = currentInchesPair()
                    onApply(
                        finalWIn,
                        finalHIn,
                        useMetric,
                        isBgDraft,
                        if (isBgDraft) null else backPageIdDraft,
                        colorHexDraft
                    )
                }
            ) {
                Text(VexioI18n.applyButton(lang))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(VexioI18n.cancelButton(lang))
            }
        }
    )
}

@Composable
private fun FullSpectrumColorPickerDialog(
    title: String,
    initialHex: String,
    allowClearNone: Boolean,
    clearLabel: String,
    lang: VexioAppLanguage,
    onDismiss: () -> Unit,
    onClearNone: () -> Unit,
    onColorSelected: (String) -> Unit
) {
    val startColor = remember(initialHex) {
        parseColorHexOrFallback(initialHex, Color(0xFF1D4ED8))
    }
    val initialHsv = remember(initialHex) {
        val arr = FloatArray(3)
        android.graphics.Color.RGBToHSV(
            (startColor.red * 255f).toInt().coerceIn(0, 255),
            (startColor.green * 255f).toInt().coerceIn(0, 255),
            (startColor.blue * 255f).toInt().coerceIn(0, 255),
            arr
        )
        arr
    }
    var hueDeg by remember(initialHex) { mutableStateOf(initialHsv[0]) }
    var satFrac by remember(initialHex) { mutableStateOf(initialHsv[1]) }
    var valFrac by remember(initialHex) { mutableStateOf(initialHsv[2]) }
    var red by remember(initialHex) { mutableStateOf((startColor.red * 255f).toInt().coerceIn(0, 255)) }
    var green by remember(initialHex) { mutableStateOf((startColor.green * 255f).toInt().coerceIn(0, 255)) }
    var blue by remember(initialHex) { mutableStateOf((startColor.blue * 255f).toInt().coerceIn(0, 255)) }
    var hexInput by remember(initialHex) {
        mutableStateOf("#%02X%02X%02X".format(java.util.Locale.US, red, green, blue))
    }

    fun syncFromRgb(r: Int, g: Int, b: Int, updateHsv: Boolean = true) {
        red = r.coerceIn(0, 255)
        green = g.coerceIn(0, 255)
        blue = b.coerceIn(0, 255)
        hexInput = "#%02X%02X%02X".format(java.util.Locale.US, red, green, blue)
        if (updateHsv) {
            val hsv = FloatArray(3)
            android.graphics.Color.RGBToHSV(red, green, blue, hsv)
            hueDeg = hsv[0]
            satFrac = hsv[1]
            valFrac = hsv[2]
        }
    }

    fun syncFromHsv(h: Float, s: Float, v: Float) {
        hueDeg = h.coerceIn(0f, 360f)
        satFrac = s.coerceIn(0f, 1f)
        valFrac = v.coerceIn(0f, 1f)
        val c = Color.hsv(hueDeg, satFrac, valFrac)
        syncFromRgb(
            (c.red * 255f).toInt(),
            (c.green * 255f).toInt(),
            (c.blue * 255f).toInt(),
            updateHsv = false
        )
    }

    val liveColor = Color(red / 255f, green / 255f, blue / 255f, 1f)

    // 8 columns × 5 rows Visio Office Theme Matrix (Neutrals, Blues, Teals, Greens, Ambers, Reds, Purples, Slates)
    val themeMatrixRows = remember {
        listOf(
            listOf("#FFFFFF", "#EFF6FF", "#ECFEFF", "#ECFDF5", "#FEFCE8", "#FEF2F2", "#FAF5FF", "#F8FAFC"),
            listOf("#E2E8F0", "#BFDBFE", "#A5F3FC", "#BBF7D0", "#FEF08A", "#FECACA", "#E9D5FF", "#CBD5E1"),
            listOf("#94A3B8", "#60A5FA", "#22D3EE", "#4ADE80", "#FACC15", "#F87171", "#C084FC", "#64748B"),
            listOf("#475569", "#2563EB", "#0891B2", "#16A34A", "#D97706", "#DC2626", "#9333EA", "#334155"),
            listOf("#0F172A", "#1E3A8A", "#164E63", "#14532D", "#78350F", "#7F1D1D", "#581C87", "#020617")
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .width(316.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // 1. Visio Theme & Standard Swatch Matrix FIRST (1-Click Selection!)
                Text(
                    text = VexioI18n.themePaletteHeading(lang).uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    themeMatrixRows.forEach { rowHexes ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowHexes.forEach { swHex ->
                                val swColor = parseColorHexOrFallback(swHex, Color.Black)
                                val isCurrent = swHex.equals(hexInput, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(24.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(swColor)
                                        .border(
                                            width = if (isCurrent) 2.dp else 0.75.dp,
                                            color = if (isCurrent) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            },
                                            shape = RoundedCornerShape(5.dp)
                                        )
                                        .clickable {
                                            val normalized = swHex.uppercase(java.util.Locale.US)
                                            onColorSelected(normalized)
                                        }
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                // 2. Interactive 2D Saturation / Brightness Square + Hue Bar
                Text(
                    text = VexioI18n.customColorHeading(lang).uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                androidx.compose.foundation.Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(0.85.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                        .pointerInput(hueDeg) {
                            awaitPointerEventScope {
                                while (true) {
                                    val ev = awaitPointerEvent()
                                    val ch = ev.changes.firstOrNull()
                                    if (ch != null && ch.pressed && size.width > 0 && size.height > 0) {
                                        val s = (ch.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                                        val v = (1f - (ch.position.y / size.height.toFloat())).coerceIn(0f, 1f)
                                        syncFromHsv(hueDeg, s, v)
                                    }
                                }
                            }
                        }
                ) {
                    val cols = 20
                    val rows = 12
                    val cw = size.width / cols
                    val ch = size.height / rows
                    for (r in 0 until rows) {
                        val v = 1f - (r + 0.5f) / rows
                        for (c in 0 until cols) {
                            val s = (c + 0.5f) / cols
                            drawRect(
                                color = Color.hsv(hueDeg, s, v),
                                topLeft = Offset(c * cw, r * ch),
                                size = androidx.compose.ui.geometry.Size(cw + 1f, ch + 1f)
                            )
                        }
                    }
                    val cx = satFrac * size.width
                    val cy = (1f - valFrac) * size.height
                    drawCircle(Color.White, radius = 6.dp.toPx(), center = Offset(cx, cy), style = Stroke(2.dp.toPx()))
                    drawCircle(Color.Black.copy(alpha = 0.5f), radius = 7.dp.toPx(), center = Offset(cx, cy), style = Stroke(1.dp.toPx()))
                }

                // 360° Hue Strip
                androidx.compose.foundation.Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .border(0.85.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp))
                        .pointerInput(satFrac, valFrac) {
                            awaitPointerEventScope {
                                while (true) {
                                    val ev = awaitPointerEvent()
                                    val change = ev.changes.firstOrNull()
                                    if (change != null && change.pressed && size.width > 0) {
                                        val h = ((change.position.x / size.width.toFloat()).coerceIn(0f, 1f)) * 360f
                                        syncFromHsv(h, satFrac.coerceAtLeast(0.15f), valFrac.coerceAtLeast(0.2f))
                                    }
                                }
                            }
                        }
                ) {
                    val steps = 36
                    val segW = size.width / steps
                    for (i in 0 until steps) {
                        drawRect(
                            color = Color.hsv(i * (360f / steps), 0.9f, 0.95f),
                            topLeft = Offset(i * segW, 0f),
                            size = androidx.compose.ui.geometry.Size(segW + 1f, size.height)
                        )
                    }
                    val hx = (hueDeg / 360f).coerceIn(0f, 1f) * size.width
                    drawLine(Color.White, Offset(hx, 0f), Offset(hx, size.height), strokeWidth = 2.5.dp.toPx())
                }

                // 3. Compact Live Preview Swatch + HEX Input
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(liveColor)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                    )
                    CompactPropertyField(
                        label = "HEX",
                        value = hexInput,
                        onValueChange = { raw ->
                            hexInput = raw
                            val clean = raw.trim().removePrefix("#")
                            if (clean.length == 6) {
                                val parsed = clean.toIntOrNull(16)
                                if (parsed != null) {
                                    syncFromRgb(
                                        (parsed shr 16) and 0xFF,
                                        (parsed shr 8) and 0xFF,
                                        parsed and 0xFF
                                    )
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            FilledTonalButton(
                onClick = {
                    val normalized = "#%02X%02X%02X".format(java.util.Locale.US, red, green, blue)
                    onColorSelected(normalized)
                }
            ) {
                Text(VexioI18n.applyColorButton(lang))
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (allowClearNone) {
                    TextButton(onClick = onClearNone) {
                        Text(clearLabel)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(VexioI18n.cancelButton(lang))
                }
            }
        }
    )
}

