/**
 * Native ChromeOS OS-Level Integrations:
 * 1. Window Controls Overlay (`navigator.windowControlsOverlay`) titlebar geometry sync
 * 2. Launch Queue API (`window.launchQueue.setConsumer`) for double-clicking `.vsdx`/`.vsd`/`.dwg` in ChromeOS Files
 * 3. File System Access API (`showOpenFilePicker`, `showSaveFilePicker`, `createWritable`) for direct in-place disk save
 * 4. Local Font Access API (`window.queryLocalFonts`) for 1:1 system typography parity
 * 5. Async Clipboard API (`navigator.clipboard`) for rich SVG + PNG + Vexio ShapeSheet clipboard transfer
 */

export interface OpenedLocalFile {
  name: string;
  ext: string;
  bytes: Uint8Array;
  handle: FileSystemFileHandle | null;
}

interface LaunchParams {
  files: readonly FileSystemFileHandle[];
  targetURL?: string;
}

interface LaunchQueue {
  setConsumer(consumer: (launchParams: LaunchParams) => void | Promise<void>): void;
}

interface LocalFontData {
  family: string;
  fullName: string;
  postscriptName: string;
  style: string;
  blob?: () => Promise<Blob>;
}

declare global {
  interface Window {
    launchQueue?: LaunchQueue;
    queryLocalFonts?: () => Promise<LocalFontData[]>;
    showOpenFilePicker?: (opts?: unknown) => Promise<FileSystemFileHandle[]>;
    showSaveFilePicker?: (opts?: unknown) => Promise<FileSystemFileHandle>;
  }
  interface Navigator {
    windowControlsOverlay?: {
      visible: boolean;
      getTitlebarAreaRect(): DOMRect;
      addEventListener(type: 'geometrychange', listener: () => void): void;
    };
  }
}

const VISIO_FILE_PICKER_TYPES = [
  {
    description: 'Visio, draw.io, XML, Stencil Archives & CAD Drawings (.vsdx, .drawio, .xml, .vsd, .vssx, .zip, .svg, .png, .dwg, .dxf)',
    accept: {
      'application/vnd.ms-visio.drawing.main+xml': ['.vsdx'],
      'application/vnd.ms-visio.drawing.macroEnabled.main+xml': ['.vsdm'],
      'application/vnd.ms-visio.stencil.main+xml': ['.vssx', '.vssm'],
      'application/vnd.ms-visio.template.main+xml': ['.vstx', '.vstm'],
      'application/vnd.visio': ['.vsd', '.vss', '.vst', '.vdx', '.vdw'],
      'application/vnd.jgraph.mxfile': ['.drawio', '.dio'],
      'application/xml': ['.xml'],
      'application/zip': ['.zip'],
      'image/svg+xml': ['.svg'],
      'image/png': ['.png'],
      'application/acad': ['.dwg'],
      'image/vnd.dxf': ['.dxf'],
      'image/x-emf': ['.emf'],
      'image/x-wmf': ['.wmf'],
      'text/x-ldif': ['.ldif'],
    },
  },
];

export function extractExtension(filename: string): string {
  const low = filename.toLowerCase();
  if (low.endsWith('.drawio.svg')) return 'drawio.svg';
  if (low.endsWith('.drawio.png')) return 'drawio.png';
  if (low.endsWith('.drawio.xml')) return 'drawio.xml';
  const idx = filename.lastIndexOf('.');
  return idx >= 0 ? filename.slice(idx + 1).toLowerCase() : 'vsdx';
}

/**
 * Bind ChromeOS Launch Queue consumer so opening `.vsdx`, `.vsd`, `.vssx`, `.vstx`, `.vsdm`, or `.dwg`
 * directly from the ChromeOS Files app streams bytes and preserves the writable `FileSystemFileHandle`.
 */
export function registerChromeOsFileLaunchHandler(
  onFileLaunched: (opened: OpenedLocalFile) => void
): void {
  if (!window.launchQueue) return;
  window.launchQueue.setConsumer(async (launchParams) => {
    if (!launchParams.files || launchParams.files.length === 0) return;
    for (const handle of launchParams.files) {
      const file = await handle.getFile();
      const buf = await file.arrayBuffer();
      onFileLaunched({
        name: file.name,
        ext: extractExtension(file.name),
        bytes: new Uint8Array(buf),
        handle,
      });
    }
  });
}

/**
 * Open a Visio or CAD file from local disk using ChromeOS File System Access API (with `<input type="file">` fallback).
 */
export async function openLocalDiagramFile(): Promise<OpenedLocalFile | null> {
  if (window.showOpenFilePicker) {
    try {
      const [handle] = await window.showOpenFilePicker({
        types: VISIO_FILE_PICKER_TYPES,
        multiple: false,
      });
      const file = await handle.getFile();
      const bytes = new Uint8Array(await file.arrayBuffer());
      return {
        name: file.name,
        ext: extractExtension(file.name),
        bytes,
        handle,
      };
    } catch {
      return null;
    }
  }

  return new Promise((resolve) => {
    const input = document.createElement('input');
    input.type = 'file';
    input.accept = '.vsdx,.vsdm,.vssx,.vssm,.vstx,.vstm,.vsd,.vss,.vst,.vdx,.vdw,.drawio,.dio,.xml,.zip,.svg,.png,.dwg,.dxf,.emf,.wmf,.ldif';
    input.onchange = async () => {
      const file = input.files?.[0];
      if (!file) {
        resolve(null);
        return;
      }
      resolve({
        name: file.name,
        ext: extractExtension(file.name),
        bytes: new Uint8Array(await file.arrayBuffer()),
        handle: null,
      });
    };
    input.click();
  });
}

/**
 * Pick an arbitrary local binary file (e.g. PNG/JPEG image or `.sqlite`/`.db`/`.xlsx`/`.csv`) for embedding or binding.
 */
export async function pickLocalBinaryFile(accept: string): Promise<OpenedLocalFile | null> {
  return new Promise((resolve) => {
    const input = document.createElement('input');
    input.type = 'file';
    input.accept = accept;
    input.onchange = async () => {
      const file = input.files?.[0];
      if (!file) {
        resolve(null);
        return;
      }
      resolve({
        name: file.name,
        ext: extractExtension(file.name),
        bytes: new Uint8Array(await file.arrayBuffer()),
        handle: null,
      });
    };
    input.click();
  });
}

function pickerSpecForExtension(ext: string): { mime: string; pickerTypes: unknown[] } {
  switch (ext) {
    case 'jpg':
    case 'jpeg':
      return {
        mime: 'image/jpeg',
        pickerTypes: [{ description: 'JPEG Image (.jpg)', accept: { 'image/jpeg': ['.jpg', '.jpeg'] } }],
      };
    case 'png':
      return {
        mime: 'image/png',
        pickerTypes: [{ description: 'PNG Image (.png)', accept: { 'image/png': ['.png'] } }],
      };
    case 'pdf':
      return {
        mime: 'application/pdf',
        pickerTypes: [{ description: 'PDF Document (.pdf)', accept: { 'application/pdf': ['.pdf'] } }],
      };
    case 'svg':
      return {
        mime: 'image/svg+xml',
        pickerTypes: [{ description: 'SVG Vector Drawing (.svg)', accept: { 'image/svg+xml': ['.svg'] } }],
      };
    case 'pptx':
      return {
        mime: 'application/vnd.openxmlformats-officedocument.presentationml.presentation',
        pickerTypes: [
          {
            description: 'PowerPoint Presentation (.pptx)',
            accept: { 'application/vnd.openxmlformats-officedocument.presentationml.presentation': ['.pptx'] },
          },
        ],
      };
    case 'docx':
      return {
        mime: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
        pickerTypes: [
          {
            description: 'Word Specification (.docx)',
            accept: { 'application/vnd.openxmlformats-officedocument.wordprocessingml.document': ['.docx'] },
          },
        ],
      };
    case 'xlsx':
      return {
        mime: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
        pickerTypes: [
          {
            description: 'Excel Workbook (.xlsx)',
            accept: { 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet': ['.xlsx'] },
          },
        ],
      };
    case 'dxf':
      return {
        mime: 'image/vnd.dxf',
        pickerTypes: [{ description: 'AutoCAD DXF (.dxf)', accept: { 'image/vnd.dxf': ['.dxf'] } }],
      };
    case 'json':
      return {
        mime: 'application/json',
        pickerTypes: [{ description: 'JSON Definition (.json)', accept: { 'application/json': ['.json'] } }],
      };
    default:
      return {
        mime: 'application/vnd.ms-visio.drawing.main+xml',
        pickerTypes: VISIO_FILE_PICKER_TYPES,
      };
  }
}

/**
 * Save directly in-place on ChromeOS local disk if an existing `FileSystemFileHandle` is held,
 * or prompt via `showSaveFilePicker` to acquire one!
 */
export async function saveLocalDiagramInPlace(
  existingHandle: FileSystemFileHandle | null,
  suggestedName: string,
  bytes: Uint8Array
): Promise<FileSystemFileHandle | null> {
  const ext = extractExtension(suggestedName);
  const { mime, pickerTypes } = pickerSpecForExtension(ext);
  let handle = existingHandle;
  if (!handle && window.showSaveFilePicker) {
    try {
      handle = await window.showSaveFilePicker({
        suggestedName,
        types: pickerTypes,
      });
    } catch (err) {
      if (err instanceof DOMException && err.name === 'AbortError') {
        return null;
      }
      handle = null;
    }
  }

  const standardBytes = new Uint8Array(bytes.byteLength);
  standardBytes.set(bytes);

  if (handle && 'createWritable' in handle) {
    const writable = await handle.createWritable();
    await writable.write(standardBytes);
    await writable.close();
    return handle;
  }

  // Fallback download anchor if browser doesn't expose File System Access API
  const blob = new Blob([standardBytes], { type: mime });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = suggestedName;
  a.click();
  URL.revokeObjectURL(url);
  return null;
}

/**
 * Sync ChromeOS `window-controls-overlay` titlebar metrics to CSS custom properties.
 */
export function bindWindowControlsOverlay(onChange?: (visible: boolean) => void): void {
  const wco = navigator.windowControlsOverlay;
  if (!wco) {
    document.documentElement.style.setProperty('--wco-x', '0px');
    document.documentElement.style.setProperty('--wco-width', '100%');
    document.documentElement.style.setProperty('--wco-height', '40px');
    onChange?.(false);
    return;
  }
  const sync = () => {
    if (!wco.visible) {
      document.documentElement.style.setProperty('--wco-x', '0px');
      document.documentElement.style.setProperty('--wco-width', '100%');
      document.documentElement.style.setProperty('--wco-height', '40px');
      document.documentElement.dataset.wcoVisible = 'false';
      onChange?.(false);
      return;
    }
    const rect = wco.getTitlebarAreaRect();
    document.documentElement.style.setProperty('--wco-x', `${Math.max(0, rect.x)}px`);
    document.documentElement.style.setProperty(
      '--wco-width',
      rect.width > 120 ? `${rect.width}px` : '100%'
    );
    document.documentElement.style.setProperty('--wco-height', `${Math.max(rect.height, 38)}px`);
    document.documentElement.dataset.wcoVisible = 'true';
    onChange?.(true);
  };
  sync();
  wco.addEventListener('geometrychange', sync);
}

let cachedLocalFonts: LocalFontData[] | null = null;
const registeredLocalFontFamilies = new Set<string>();

/**
 * Enumerate installed ChromeOS system fonts via Local Font Access API for 1:1 Visio typography parity.
 */
export async function enumerateChromeOsSystemFonts(): Promise<string[]> {
  const defaults = ['Roboto', 'Segoe UI', 'Liberation Sans', 'Noto Sans', 'JetBrains Mono', 'Arial'];
  if (!window.queryLocalFonts) return defaults;
  try {
    const fonts = await window.queryLocalFonts();
    cachedLocalFonts = fonts;
    const families = Array.from(new Set([...defaults, ...fonts.map((f) => f.family)])).sort();
    return families;
  } catch {
    return defaults;
  }
}

/**
 * Stream raw `.ttf` / `.otf` TrueType/OpenType bytes from ChromeOS Local Font Access API (`LocalFontData.blob()`)
 * once per font family so the Rust WASM `ttf-parser` shaper & PDF contour exporter render exact OS glyphs.
 */
export async function loadChromeOsFontBytes(family: string): Promise<Uint8Array | null> {
  const clean = family.trim();
  if (!clean || registeredLocalFontFamilies.has(clean.toLowerCase())) return null;
  if (!window.queryLocalFonts) return null;
  try {
    const fonts = cachedLocalFonts ?? (await window.queryLocalFonts());
    cachedLocalFonts = fonts;
    const targetLower = clean.toLowerCase();
    const candidates = fonts.filter((f) => f.family.toLowerCase() === targetLower);
    const chosen =
      candidates.find((f) => /regular|normal|book|roman/i.test(f.style)) ?? candidates[0];
    if (!chosen || typeof chosen.blob !== 'function') return null;
    const blob = await chosen.blob();
    const bytes = new Uint8Array(await blob.arrayBuffer());
    if (bytes.byteLength > 0) {
      registeredLocalFontFamilies.add(targetLower);
      return bytes;
    }
    return null;
  } catch {
    return null;
  }
}

/**
 * Copy rich vector SVG + plain text ShapeSheet representation to ChromeOS Async Clipboard.
 */
export async function copyDiagramVectorToClipboard(svgMarkup: string, summaryText: string): Promise<boolean> {
  if (!navigator.clipboard?.write) return false;
  try {
    const item = new ClipboardItem({
      'text/plain': new Blob([summaryText], { type: 'text/plain' }),
      'image/svg+xml': new Blob([svgMarkup], { type: 'image/svg+xml' }),
    });
    await navigator.clipboard.write([item]);
    return true;
  } catch {
    await navigator.clipboard.writeText(summaryText);
    return true;
  }
}
