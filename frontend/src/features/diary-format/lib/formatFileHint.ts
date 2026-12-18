import type { DiaryTypeError, DiaryTypeFileHint } from "../model/diaryTypes";

/**
 * Excel の列番号（1 始まり）を列記号にする。
 */
export function excelColumnLetter(column: number): string {
  let result = "";
  let current = column;

  while (current > 0) {
    const remainder = (current - 1) % 26;
    result = `${String.fromCharCode(65 + remainder)}${result}`;
    current = Math.floor((current - 1) / 26);
  }

  return result;
}

/**
 * 確認位置の短い文言を作る。理由は含めない。
 */
export function formatFileHintLocation(hint: DiaryTypeFileHint): string {
  let result = "";
  const parts: string[] = [];

  /* シート名があるか */
  if (hint.sheetName !== null && hint.sheetName !== "") {
    // ある場合

    // シートを足す
    parts.push(`シート「${hint.sheetName}」`);
  }

  /* 行があるか */
  if (hint.row !== null) {
    // ある場合

    // 行を足す
    parts.push(`行${String(hint.row)}`);
  }

  /* 列があるか */
  if (hint.column !== null) {
    // ある場合

    // 列記号と見出しを足す
    const letter = excelColumnLetter(hint.column);
    /* 見出しがあるか */
    if (hint.columnLabel !== null && hint.columnLabel !== "") {
      // ある場合

      // 見出し付き
      parts.push(`列${letter}（${hint.columnLabel}）`);
    } else {
      // 無い場合

      // 列記号だけ
      parts.push(`列${letter}`);
    }
  } else if (hint.columnLabel !== null && hint.columnLabel !== "") {
    // 列番号が無く見出しだけある場合

    // 見出しを足す
    parts.push(hint.columnLabel);
  }

  result = parts.join(" ");
  return result;
}

/**
 * ホバー用の確認文言を作る。
 */
export function formatFileHint(hint: DiaryTypeFileHint): string {
  let result: string;
  const location = formatFileHintLocation(hint);

  /* 位置があるか */
  if (location !== "") {
    // ある場合

    // 位置と理由
    result = `${location}: ${hint.reason}`;
  } else {
    // 無い場合

    // 理由だけ
    result = hint.reason;
  }

  return result;
}

/**
 * パスに対応する確認位置を探す。
 */
export function findFileHint(
  hints: DiaryTypeFileHint[] | undefined,
  path: string,
): DiaryTypeFileHint | null {
  let result: DiaryTypeFileHint | null = null;

  /* 一覧があるか */
  if (hints === undefined) {
    // 無い場合

    // 見つからない
    return result;
  }

  for (const hint of hints) {
    /* 同じパスか */
    if (hint.path === path) {
      // 同じ場合

      // その確認位置を返す
      result = hint;
      return result;
    }
  }

  return result;
}

/**
 * エラー行のホバー文言を作る。
 */
export function formatErrorHint(error: DiaryTypeError): string {
  let result = error.message;
  const sheetNames = error.sheetNames ?? [];

  /* シート名があるか */
  if (sheetNames.length > 0) {
    // ある場合

    // シート一覧を添える
    result = `${error.message}（シート: ${sheetNames.join("、")}）`;
  }

  return result;
}

/**
 * CSV のファイル列向けに、パスへ確認位置を付ける。
 */
export function formatFilePathWithHint(path: string, hint: DiaryTypeFileHint | null): string {
  let result = path;

  /* 確認位置があるか */
  if (hint !== null) {
    // ある場合

    // 位置を括弧で足す
    const location = formatFileHintLocation(hint);
    /* 位置文言があるか */
    if (location !== "") {
      // ある場合

      // パスの後ろへ
      result = `${path}（${location}）`;
    }
  }

  return result;
}
