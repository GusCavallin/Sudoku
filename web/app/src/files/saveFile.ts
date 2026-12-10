/**
 * Saving a file from the browser: a real "Save as" dialog where the browser has one (Chrome,
 * Edge), otherwise a download into the browser's download folder.
 */

interface SaveFilePickerOptions {
  suggestedName?: string;
  types?: { description: string; accept: Record<string, string[]> }[];
}

interface WritableFile {
  write(data: Blob): Promise<void>;
  close(): Promise<void>;
}

type SaveFilePicker = (options: SaveFilePickerOptions) => Promise<{ name: string; createWritable(): Promise<WritableFile> }>;

export type SaveResult = { saved: 'picked'; name: string } | { saved: 'downloaded'; name: string } | { saved: 'cancelled' };

export async function saveFile(suggestedName: string, content: string, description: string): Promise<SaveResult> {
  const blob = new Blob([content], { type: 'application/xml' });
  const picker = (window as unknown as { showSaveFilePicker?: SaveFilePicker }).showSaveFilePicker;

  if (picker) {
    const extension = suggestedName.slice(suggestedName.lastIndexOf('.'));
    try {
      const handle = await picker({ suggestedName, types: [{ description, accept: { 'application/xml': [extension] } }] });
      const writable = await handle.createWritable();
      await writable.write(blob);
      await writable.close();
      return { saved: 'picked', name: handle.name };
    } catch (e) {
      if ((e as Error).name === 'AbortError') return { saved: 'cancelled' };
      if ((e as Error).name !== 'SecurityError') throw e;
      // Not allowed here (e.g. inside a frame): fall back to a download.
    }
  }

  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = suggestedName;
  link.click();
  setTimeout(() => URL.revokeObjectURL(url), 10_000);
  return { saved: 'downloaded', name: suggestedName };
}
