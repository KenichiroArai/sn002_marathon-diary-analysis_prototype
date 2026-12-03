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
 * 最新タイプを基準に、差があるタイプを一覧化する。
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
  const diffTypes = sortedTypes.filter((type) => type.id !== baselineTypeId);
  const matchTypeCount = baselineTypeId === null ? 0 : 1;
  const diffTypeCount =
    baselineTypeId === null ? data.types.length : Math.max(0, data.types.length - 1);
  const matchFileCount = baselineType?.fileCount ?? 0;
  const diffFileCount = diffTypes.reduce((sum, type) => sum + type.fileCount, 0);
  const baselineYearLabel =
    baseline === null || baseline.year === null ? "-" : String(baseline.year);

  return (
    <section>
      <p className={styles.goal}>
        ゴール: すべてのファイルを最新タイプのフォーマットへ揃える
      </p>

      <div className={styles.tableWrap}>
        <table className={styles.summaryTable}>
          <caption className={styles.caption}>洗い出し概要</caption>
          <tbody>
            <tr>
              <th scope="row">ルート</th>
              <td>{data.rootDir || "(未設定)"}</td>
            </tr>
            <tr>
              <th scope="row">最新ファイル（基準）</th>
              <td>{baseline === null ? "(なし)" : baseline.path}</td>
            </tr>
          </tbody>
        </table>
        <table className={styles.summaryTable}>
          <thead>
            <tr>
              <th>ファイル数</th>
              <th>タイプ数</th>
              <th>エラー数</th>
              <th>最新の年</th>
              <th>最新タイプ</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td>{data.fileCount}</td>
              <td>{data.typeCount}</td>
              <td>{data.errorCount}</td>
              <td>{baselineYearLabel}</td>
              <td>{baselineTypeId ?? "(なし)"}</td>
            </tr>
          </tbody>
        </table>
        <table className={styles.summaryTable}>
          <thead>
            <tr>
              <th>一致（タイプ数）</th>
              <th>差分（タイプ数）</th>
              <th>一致（ファイル数）</th>
              <th>差分（ファイル数）</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td>{matchTypeCount}</td>
              <td>{diffTypeCount}</td>
              <td>{matchFileCount}</td>
              <td>{diffFileCount}</td>
            </tr>
          </tbody>
        </table>
      </div>

      {baselineType !== null ? (
        <section className={styles.block}>
          <h2 className={styles.heading}>最新タイプ（基準）</h2>
          <div className={styles.scrollTableWrap}>
            <table className={styles.table}>
              <thead>
                <tr>
                  <th>状態</th>
                  <th>ID</th>
                  <th>日シート名</th>
                  <th>ヘッダ</th>
                  <th>件数</th>
                  <th>年</th>
                  <th>拡張子</th>
                </tr>
              </thead>
              <tbody>
                <tr className={styles.baselineRow}>
                  <td>
                    <span className={styles.statusKeep}>最新（現状維持）</span>
                  </td>
                  <td>{baselineType.id}</td>
                  <td>{baselineType.daySheetNaming}</td>
                  <td>
                    <ol className={styles.headers}>
                      {baselineType.headers.map((header, index) => (
                        <li key={`${String(index)}-${header}`}>{header}</li>
                      ))}
                    </ol>
                  </td>
                  <td>{baselineType.fileCount}</td>
                  <td>{formatYearRange(baselineType.yearFrom, baselineType.yearTo)}</td>
                  <td>{formatExtensions(baselineType.extensions)}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
      ) : null}

      <section className={styles.block}>
        <h2 className={styles.heading}>
          差があるタイプ一覧（{String(diffTypeCount)} タイプ / {String(diffFileCount)}{" "}
          ファイル）
        </h2>
        {diffTypes.length === 0 ? (
          <p className={styles.status}>差があるタイプはありません。すべて最新タイプと一致しています。</p>
        ) : (
          <div className={styles.scrollTableWrap}>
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
                {diffTypes.map((type) => {
                  const yearLabel = formatYearRange(type.yearFrom, type.yearTo);
                  const extensionLabel = formatExtensions(type.extensions);
                  const comparison = compareToBaseline(type, baselineType, baselineTypeId);
                  const namingGuidance =
                    baselineTypeId === null
                      ? ""
                      : buildNamingGuidance(type, baselineType, comparison.namingSame);
                  const headerGuidance =
                    baselineTypeId === null ? [] : buildHeaderGuidance(comparison);
                  const baselineHeaders = baselineType?.headers ?? [];

                  return (
                    <tr key={type.id}>
                      <td>
                        <span className={styles.statusDiff}>差あり</span>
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
                        <ul className={styles.samples}>
                          {type.sampleFiles.map((sample) => (
                            <li key={sample}>{sample}</li>
                          ))}
                        </ul>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </section>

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
      lines.push("並び替えが必要（列の順序を最新タイプに合わせる）");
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
