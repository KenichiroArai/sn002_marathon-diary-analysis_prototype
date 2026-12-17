import type { DiaryTypeItem } from "../model/diaryTypes";

import type { BaselineComparison } from "./compareToBaseline";

/**
 * 日シート名の補助文言を作る。
 */
export function buildNamingGuidance(
  type: DiaryTypeItem,
  baselineType: DiaryTypeItem | null,
  namingSame: boolean,
): string {
  let result: string;

  /* 基準が無いか */
  if (baselineType === null) {
    // 無い場合

    // 空
    result = "";
  } else if (namingSame) {
    // 一致の場合

    // 現状維持
    result = "現状維持";
  } else {
    // 差がある場合

    // 変更先を示す
    result = `${type.daySheetNaming} → ${baselineType.daySheetNaming}（変更が必要）`;
  }

  return result;
}

/**
 * ヘッダ差分の補助文言一覧を作る。
 */
export function buildHeaderGuidance(comparison: BaselineComparison): string[] {
  let result: string[];

  /* 基準そのものか */
  if (comparison.isBaseline && !comparison.sequenceFormulaMissing) {
    // 基準で、連番数式も揃っている場合

    // 現状維持だけ
    result = ["現状維持（直し不要）"];
    return result;
  }

  const lines: string[] = [];

  /* ヘッダが完全一致か */
  if (comparison.headersSame) {
    // 一致の場合

    // 現状維持
    lines.push("ヘッダ: 現状維持");
  } else {
    // 差がある場合

    /* 追加が必要か */
    if (comparison.headersMissing.length > 0) {
      // ある場合

      // 列挙する
      lines.push(`追加が必要: ${comparison.headersMissing.join(", ")}`);
    }

    /* 削除が必要か */
    if (comparison.headersExtra.length > 0) {
      // ある場合

      // 列挙する
      lines.push(`削除が必要: ${comparison.headersExtra.join(", ")}`);
    }

    /* 並び替えが必要か */
    if (comparison.headersOrderDiffers) {
      // ある場合

      // 注意を出す
      lines.push("並び替えが必要（列の順序を最新タイプに合わせる）");
    }
  }

  /* 連番数式が欠けているか */
  if (comparison.sequenceFormulaMissing) {
    // 欠けている場合

    // 数式の欠落を出す
    lines.push("連番の数式が無い");
  }

  /* 命名もヘッダも連番も差が無いか */
  if (lines.length === 0 && comparison.namingSame) {
    // 差が無い場合

    // フォールバック
    lines.push("差分の詳細は各列を確認");
  }

  result = lines;
  return result;
}
