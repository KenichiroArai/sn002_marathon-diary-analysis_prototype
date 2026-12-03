import type { DiaryTypeItem } from "../model/diaryTypes";

/** 基準タイプとの比較結果 */
export type BaselineComparison = {
  isBaseline: boolean;
  namingSame: boolean;
  headersMissing: string[];
  headersExtra: string[];
  headersOrderDiffers: boolean;
  headersSame: boolean;
};

/**
 * タイプを基準タイプと比較する。
 */
export function compareToBaseline(
  type: DiaryTypeItem,
  baselineType: DiaryTypeItem | null,
  baselineTypeId: string | null,
): BaselineComparison {
  let result: BaselineComparison;

  /* 基準タイプが無いか */
  if (baselineType === null || baselineTypeId === null) {
    // 無い場合

    // 差分なし扱い
    result = {
      isBaseline: false,
      namingSame: true,
      headersMissing: [],
      headersExtra: [],
      headersOrderDiffers: false,
      headersSame: true,
    };
    return result;
  }

  /* 基準そのものか */
  if (type.id === baselineTypeId) {
    // 基準の場合

    // 現状維持
    result = {
      isBaseline: true,
      namingSame: true,
      headersMissing: [],
      headersExtra: [],
      headersOrderDiffers: false,
      headersSame: true,
    };
    return result;
  }

  const namingSame = type.daySheetNaming === baselineType.daySheetNaming;
  const headersMissing = baselineType.headers.filter((header) => !type.headers.includes(header));
  const headersExtra = type.headers.filter((header) => !baselineType.headers.includes(header));
  const sameSet = headersMissing.length === 0 && headersExtra.length === 0;
  const sameSequence =
    type.headers.length === baselineType.headers.length &&
    type.headers.every((header, index) => header === baselineType.headers[index]);
  const headersOrderDiffers = sameSet && !sameSequence;
  const headersSame = sameSequence;

  result = {
    isBaseline: false,
    namingSame,
    headersMissing,
    headersExtra,
    headersOrderDiffers,
    headersSame,
  };
  return result;
}

/**
 * 表示用にタイプを並べ替える（基準を先頭、その他は yearTo 昇順）。
 */
export function sortTypesForDisplay(
  types: DiaryTypeItem[],
  baselineTypeId: string | null,
): DiaryTypeItem[] {
  let result: DiaryTypeItem[];

  /* 基準が無いか */
  if (baselineTypeId === null) {
    // 無い場合

    // 元の順のまま
    result = [...types];
    return result;
  }

  const baselineRows: DiaryTypeItem[] = [];
  const otherRows: DiaryTypeItem[] = [];

  for (const type of types) {
    /* 基準タイプか */
    if (type.id === baselineTypeId) {
      // 基準の場合

      // 先頭側へ
      baselineRows.push(type);
    } else {
      // それ以外の場合

      // 差分側へ
      otherRows.push(type);
    }
  }

  otherRows.sort((left, right) => {
    let compareResult = 0;
    const leftYear = left.yearTo;
    const rightYear = right.yearTo;

    /* 両方年があるか */
    if (leftYear !== null && rightYear !== null) {
      // 両方ある場合

      // 昇順
      compareResult = leftYear - rightYear;
    } else if (leftYear === null && rightYear !== null) {
      // 左だけ無い場合

      // 左を後ろへ
      compareResult = 1;
    } else if (leftYear !== null && rightYear === null) {
      // 右だけ無い場合

      // 右を後ろへ
      compareResult = -1;
    } else {
      // どちらも無い場合

      // ID で安定化
      compareResult = left.id.localeCompare(right.id);
    }

    return compareResult;
  });

  result = [...baselineRows, ...otherRows];
  return result;
}

/**
 * 現在ヘッダの各項目が基準に対して余剰かどうかを返す。
 */
export function isExtraHeader(header: string, baselineHeaders: string[]): boolean {
  let result: boolean;

  /* 基準に含まれるか */
  if (baselineHeaders.includes(header)) {
    // 含まれる場合

    // 余剰ではない
    result = false;
  } else {
    // 含まれない場合

    // 余剰
    result = true;
  }

  return result;
}
