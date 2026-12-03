/**
 * テキストファイルをブラウザでダウンロードする。
 */
export function downloadTextFile(fileName: string, content: string, mimeType: string): void {
  const blob = new Blob([content], { type: mimeType });
  const objectUrl = URL.createObjectURL(blob);
  const anchor = document.createElement("a");

  // ダウンロード属性を付ける
  anchor.href = objectUrl;
  anchor.download = fileName;
  anchor.click();

  // 一時 URL を解放する
  URL.revokeObjectURL(objectUrl);
}
