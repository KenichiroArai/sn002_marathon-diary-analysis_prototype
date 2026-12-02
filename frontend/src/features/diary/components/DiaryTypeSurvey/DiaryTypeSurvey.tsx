"use client";

import { useDiaryTypes } from "../../hooks/useDiaryTypes";
import {
  compareToBaseline,
  isExtraHeader,
  sortTypesForDisplay,
} from "../../lib/compareToBaseline";
import { formatExtensions } from "../../lib/formatExtensions";
import { formatYearRange } from "../../lib/formatYearRange";
import type { DiaryTypeItem } from "../../model/diaryTypes";

import styles from "./DiaryTypeSurvey.module.css";

/**
 * フォーマットタイプ洗い出しの画面部品。
 */
export function DiaryTypeSurvey() {
  const { data, error, loading } = useDiaryTypes();

  /* 読み込み中か */
  if (loading) {
    // 読み込み中の場合

    // 待ち文言を出す
    return (
      <p className={styles.status}>
        読み込み中...（Excel が多い場合は初回に1分程度かかることがあります）
      </p>
    );
  }

  /* エラーか */
  if (error !== null) {
    // エラーの場合

    // エラーを出す
    return <p className={styles.status}>{error}</p>;
  }

  /* データが無いか */
  if (data === null) {
    // 無い場合

    // フォールバック
    return <p className={styles.status}>データがありません</p>;
  }

  const baseline = data.baseline;
  const baselineTypeId = baseline?.typeId ?? null;
  const baselineType =
    baselineTypeId === null
      ? null
      : (data.types.find((type) => type.id === baselineTypeId) ?? null);
  const sortedTypes = sortTypesForDisplay(data.types, baselineTypeId);
  const matchCount = baselineTypeId === null ? 0 : 1;
  const diffCount =
    baselineTypeId === null ? data.types.length : Math.max(0, data.types.length - 1);
  const baselineYearLabel =
    baseline === null || baseline.year === null ? "-" : String(baseline.year);

  return (
    <section>
      <dl className={styles.summary}>
        <dt>ルート</dt>
        <dd>{data.rootDir || "(未設定)"}</dd>
        <dt>ファイル数</dt>
        <dd>{data.fileCount}</dd>
        <dt>タイプ数</dt>
        <dd>{data.typeCount}</dd>
        <dt>エラー数</dt>
        <dd>{data.errorCount}</dd>
        <dt>基準ファイル</dt>
        <dd>{baseline === null ? "(なし)" : baseline.path}</dd>
        <dt>基準の年</dt>
        <dd>{baselineYearLabel}</dd>
        <dt>基準タイプ</dt>
        <dd>{baselineTypeId ?? "(なし)"}</dd>
        <dt>一致 / 差分</dt>
        <dd>
          {String(matchCount)} / {String(diffCount)}
        </dd>
      </dl>

      <div className={styles.tableWrap}>
        <table className={styles.table}>
          <thead>
            <tr>
              <th>状態</th>
              <th>ID</th>
              <th>日シート名</th>
              <th>ヘッダ</th>
              <th>直しどころ</th>
              <th>件数</th>
              <th>年</th>
              <th>拡張子</th>
              <th>ファイル</th>
            </tr>
          </thead>
          <tbody>
            {sortedTypes.map((type) => {
              const yearLabel = formatYearRange(type.yearFrom, type.yearTo);
              const extensionLabel = formatExtensions(type.extensions);
              const comparison = compareToBaseline(type, baselineType, baselineTypeId);
              const statusLabel =
                baselineTypeId === null
                  ? "-"
                  : comparison.isBaseline
                    ? "基準（現状維持）"
                    : "差あり";
              const statusClass =
                baselineTypeId === null
                  ? undefined
                  : comparison.isBaseline
                    ? styles.statusKeep
                    : styles.statusDiff;
              const namingGuidance =
                baselineTypeId === null
                  ? ""
                  : buildNamingGuidance(type, baselineType, comparison.namingSame);
              const headerGuidance =
                baselineTypeId === null ? [] : buildHeaderGuidance(comparison);
              const baselineHeaders = baselineType?.headers ?? [];
              const showFiles = !comparison.isBaseline;

              return (
                <tr key={type.id} className={comparison.isBaseline ? styles.baselineRow : undefined}>
                  <td>
                    <span className={statusClass}>{statusLabel}</span>
                  </td>
                  <td>{type.id}</td>
                  <td>
                    <div>{type.daySheetNaming}</div>
                    {namingGuidance !== "" ? (
                      <div className={styles.hint}>{namingGuidance}</div>
                    ) : null}
                  </td>
                  <td>
                    <ol className={styles.headers}>
                      {type.headers.map((header, index) => {
                        const extra = isExtraHeader(header, baselineHeaders);
                        const itemClass = extra ? styles.headerExtra : styles.headerSame;

                        return (
                          <li key={`${String(index)}-${header}`} className={itemClass}>
                            {header}
                          </li>
                        );
                      })}
                    </ol>
                    {comparison.headersMissing.length > 0 ? (
                      <ul className={styles.headersMissing}>
                        {comparison.headersMissing.map((header) => (
                          <li key={`missing-${header}`}>{header}（追加が必要）</li>
                        ))}
                      </ul>
                    ) : null}
                  </td>
                  <td>
                    <ul className={styles.guidance}>
                      {headerGuidance.map((line) => (
                        <li key={line}>{line}</li>
                      ))}
                    </ul>
                  </td>
                  <td>{type.fileCount}</td>
                  <td>{yearLabel}</td>
                  <td>{extensionLabel}</td>
                  <td>
                    {showFiles ? (
                      <ul className={styles.samples}>
                        {type.sampleFiles.map((sample) => (
                          <li key={sample}>{sample}</li>
                        ))}
                      </ul>
                    ) : (
                      "-"
                    )}
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>

      {data.errors.length > 0 ? (
        <ul className={styles.errorList}>
          {data.errors.map((item) => (
            <li key={`${item.path}:${item.message}`}>
              {item.path}: {item.message}
            </li>
          ))}
        </ul>
      ) : null}
    </section>
  );
}

/**
 * 日シート名の補助文言を作る。
 */
function buildNamingGuidance(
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
function buildHeaderGuidance(comparison: ReturnType<typeof compareToBaseline>): string[] {
  let result: string[];

  /* 基準そのものか */
  if (comparison.isBaseline) {
    // 基準の場合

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
      lines.push("並び替えが必要（列の順序を基準に合わせる）");
    }
  }

  /* 命名もヘッダも差が無いか */
  if (lines.length === 0 && comparison.namingSame) {
    // 差が無い場合

    // フォールバック
    lines.push("差分の詳細は各列を確認");
  }

  result = lines;
  return result;
}
