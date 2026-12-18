import type { DiaryTypeItem } from "../model/diaryTypes";

import { buildHeaderGuidance, buildNamingGuidance } from "./buildDiffGuidance";
import { compareToBaseline, listDiffFiles } from "./compareToBaseline";
import { findFileHint, formatFilePathWithHint } from "./formatFileHint";
import { formatExtensions } from "./formatExtensions";
import { formatYearRange } from "./formatYearRange";

/** CSV の列見出し */
const CSV_HEADERS = [
  "状態",
  "ID",
  "日シート名",
  "日シート名の直しどころ",
  "ヘッダ",
  "追加が必要なヘッダ",
  "直しどころ",
  "件数",
  "年",
  "拡張子",
  "ファイル",
] as const;

/** 差があるタイプ一覧 CSV の入力 */
export type DiffTypesCsvInput = {
  diffTypes: DiaryTypeItem[];
  baselineType: DiaryTypeItem | null;
  baselineTypeId: string | null;
};

/**
 * 差があるタイプ一覧を CSV 文字列にする。
 */
export function buildDiffTypesCsv(input: DiffTypesCsvInput): string {
  let result: string;
  const rows: string[] = [CSV_HEADERS.map(escapeCsvField).join(",")];

  for (const type of input.diffTypes) {
    const comparison = compareToBaseline(type, input.baselineType, input.baselineTypeId);
    const namingGuidance =
      input.baselineTypeId === null
        ? ""
        : buildNamingGuidance(type, input.baselineType, comparison.namingSame);
    const headerGuidance =
      input.baselineTypeId === null ? [] : buildHeaderGuidance(comparison);
    const yearLabel = formatYearRange(type.yearFrom, type.yearTo);
    const extensionLabel = formatExtensions(type.extensions);
    const headerLabel = type.headers.join(" | ");
    const missingHeaderLabel = comparison.headersMissing.join(" | ");
    const guidanceLabel = headerGuidance.join(" | ");
    const sampleLabel = listDiffFiles(type, input.baselineTypeId)
      .map((path) => formatFilePathWithHint(path, findFileHint(type.fileHints, path)))
      .join(" | ");
    const cells = [
      "差あり",
      type.id,
      type.daySheetNaming,
      namingGuidance,
      headerLabel,
      missingHeaderLabel,
      guidanceLabel,
      String(type.fileCount),
      yearLabel,
      extensionLabel,
      sampleLabel,
    ];

    // 1 行分を追加する
    rows.push(cells.map(escapeCsvField).join(","));
  }

  // Excel 向けに BOM を付ける
  result = `\uFEFF${rows.join("\r\n")}\r\n`;
  return result;
}

/**
 * CSV の 1 セルをエスケープする。
 */
function escapeCsvField(value: string): string {
  let result: string;
  const needsQuote =
    value.includes(",") || value.includes('"') || value.includes("\n") || value.includes("\r");

  /* 引用が必要か */
  if (needsQuote) {
    // 必要な場合

    // 二重引用符で囲む
    result = `"${value.replaceAll('"', '""')}"`;
  } else {
    // 不要な場合

    // そのまま
    result = value;
  }

  return result;
}
