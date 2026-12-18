"use client";

import { buildHeaderGuidance, buildNamingGuidance } from "../../lib/buildDiffGuidance";
import { buildDiffTypesCsv } from "../../lib/buildDiffTypesCsv";
import {
  compareToBaseline,
  isDiffType,
  isExtraHeader,
  listDiffFiles,
  sortTypesForDisplay,
} from "../../lib/compareToBaseline";
import { downloadTextFile } from "../../lib/downloadTextFile";
import { formatExtensions } from "../../lib/formatExtensions";
import {
  findFileHint,
  formatErrorHint,
  formatFileHint,
} from "../../lib/formatFileHint";
import { formatYearRange } from "../../lib/formatYearRange";
import type { DiaryTypesResponse } from "../../model/diaryTypes";
import { FileHintPopup } from "../FileHintPopup";

import styles from "./DiaryTypeSurvey.module.css";

type DiaryTypeSurveyProps = {
  data: DiaryTypesResponse;
};

/**
 * フォーマットタイプ洗い出しの画面部品。
 * 最新タイプを基準に、差があるタイプを一覧化する。
 */
export function DiaryTypeSurvey(props: DiaryTypeSurveyProps) {
  const { data } = props;
  const baseline = data.baseline;
  const baselineTypeId = baseline?.typeId ?? null;
  const baselineType =
    baselineTypeId === null
      ? null
      : (data.types.find((type) => type.id === baselineTypeId) ?? null);
  const sortedTypes = sortTypesForDisplay(data.types, baselineTypeId);
  const diffTypes = sortedTypes.filter((type) => isDiffType(type, baselineTypeId));
  const baselineMissingCount = baselineType?.sequenceFormulaMissingCount ?? 0;
  const matchTypeCount =
    baselineTypeId === null || baselineMissingCount > 0 ? 0 : 1;
  const diffTypeCount = diffTypes.length;
  const baselineFileCount = baselineType?.fileCount ?? 0;
  const matchFileCount = Math.max(0, baselineFileCount - baselineMissingCount);
  const diffFileCount = diffTypes.reduce(
    (sum, type) => sum + listDiffFiles(type, baselineTypeId).length,
    0,
  );
  const baselineHasDiff = baselineMissingCount > 0;
  const baselineYearLabel =
    baseline === null || baseline.year === null ? "-" : String(baseline.year);
  const canDownloadDiffCsv = diffTypes.length > 0;

  /**
   * 差があるタイプ一覧を CSV でダウンロードする。
   */
  const handleDownloadDiffCsv = () => {
    /* 差分が無いか */
    if (!canDownloadDiffCsv) {
      // 無い場合

      // 何もしない
      return;
    }

    const csv = buildDiffTypesCsv({
      diffTypes,
      baselineType,
      baselineTypeId,
    });

    // CSV を保存する
    downloadTextFile("差があるタイプ一覧.csv", csv, "text/csv;charset=utf-8");
  };

  return (
    <section>
      <p className={styles.goal}>
        ゴール: すべてのファイルを最新タイプのフォーマットへ揃える
      </p>

      <div className={styles.summaryBlock}>
        <h2 className={styles.caption}>洗い出し概要</h2>
        <dl className={styles.infoList}>
          <div className={styles.infoItem}>
            <dt>ルート</dt>
            <dd>{data.rootDir || "(未設定)"}</dd>
          </div>
          <div className={styles.infoItem}>
            <dt>最新ファイル（基準）</dt>
            <dd>{baseline === null ? "(なし)" : baseline.path}</dd>
          </div>
        </dl>
        <div className={styles.metricGrid}>
          <div className={styles.metricCard}>
            <span className={styles.metricLabel}>ファイル数</span>
            <span className={styles.metricValue}>{data.fileCount}</span>
          </div>
          <div className={styles.metricCard}>
            <span className={styles.metricLabel}>タイプ数</span>
            <span className={styles.metricValue}>{data.typeCount}</span>
          </div>
          <div className={styles.metricCard}>
            <span className={styles.metricLabel}>エラー数</span>
            <span className={styles.metricValue}>{data.errorCount}</span>
          </div>
          <div className={styles.metricCard}>
            <span className={styles.metricLabel}>最新の年</span>
            <span className={styles.metricValue}>{baselineYearLabel}</span>
          </div>
          <div className={styles.metricCard}>
            <span className={styles.metricLabel}>最新タイプ</span>
            <span className={styles.metricValue}>{baselineTypeId ?? "(なし)"}</span>
          </div>
          <div className={styles.metricCard}>
            <span className={styles.metricLabel}>一致タイプ</span>
            <span className={styles.metricValue}>{matchTypeCount}</span>
          </div>
          <div className={`${styles.metricCard} ${styles.metricCardAccent}`}>
            <span className={styles.metricLabel}>差分タイプ</span>
            <span className={styles.metricValue}>{diffTypeCount}</span>
          </div>
          <div className={styles.metricCard}>
            <span className={styles.metricLabel}>一致ファイル</span>
            <span className={styles.metricValue}>{matchFileCount}</span>
          </div>
          <div className={`${styles.metricCard} ${styles.metricCardAccent}`}>
            <span className={styles.metricLabel}>差分ファイル</span>
            <span className={styles.metricValue}>{diffFileCount}</span>
          </div>
        </div>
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
                    {baselineHasDiff ? (
                      <span className={styles.statusDiff}>差あり</span>
                    ) : (
                      <span className={styles.statusKeep}>最新（現状維持）</span>
                    )}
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
        <div className={styles.headingRow}>
          <h2 className={styles.heading}>
            差があるタイプ一覧（{String(diffTypeCount)} タイプ / {String(diffFileCount)}{" "}
            ファイル）
          </h2>
          <button
            type="button"
            className={styles.downloadButton}
            onClick={handleDownloadDiffCsv}
            disabled={!canDownloadDiffCsv}
          >
            CSVダウンロード
          </button>
        </div>
        <p className={styles.hint}>ファイル名にカーソルを置くと確認シートが出ます</p>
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
                  const filePaths = listDiffFiles(type, baselineTypeId);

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
                          {filePaths.map((sample) => {
                            const hint = findFileHint(type.fileHints, sample);
                            const hintText = hint === null ? null : formatFileHint(hint);

                            return (
                              <li key={sample}>
                                <FileHintPopup path={sample} hintText={hintText} />
                              </li>
                            );
                          })}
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
        <section className={styles.block}>
          <h2 className={styles.heading}>エラー一覧</h2>
          <p className={styles.hint}>ファイル名にカーソルを置くと確認シートが出ます</p>
          <ul className={styles.errorList}>
            {data.errors.map((item) => {
              const hintText = formatErrorHint(item);

              return (
                <li key={`${item.path}:${item.message}`}>
                  <FileHintPopup path={item.path} hintText={hintText} />
                  {`: ${item.message}`}
                </li>
              );
            })}
          </ul>
        </section>
      ) : null}
    </section>
  );
}
