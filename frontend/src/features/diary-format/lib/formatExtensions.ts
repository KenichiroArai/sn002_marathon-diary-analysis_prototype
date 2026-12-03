/**
 * 拡張子別件数を表示用文字列にする。
 */
export function formatExtensions(extensions: Record<string, number>): string {
  let result: string;

  /* キーの一覧 */
  const keys = Object.keys(extensions);

  /* 空か */
  if (keys.length === 0) {
    // 空の場合

    // ハイフンにする
    result = "-";
  } else {
    // 値がある場合

    // ext:件数 を並べる
    result = keys.map((key) => `${key}:${String(extensions[key])}`).join(", ");
  }

  return result;
}
