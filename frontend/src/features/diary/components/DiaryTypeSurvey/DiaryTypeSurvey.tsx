"use client";

import { useDiaryTypes } from "../../hooks/useDiaryTypes";
import { formatExtensions } from "../../lib/formatExtensions";
import { formatYearRange } from "../../lib/formatYearRange";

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
      </dl>

      <table className={styles.table}>
        <thead>
          <tr>
            <th>ID</th>
            <th>日シート名</th>
            <th>ヘッダ</th>
            <th>件数</th>
            <th>年</th>
            <th>拡張子</th>
            <th>サンプル</th>
          </tr>
        </thead>
        <tbody>
          {data.types.map((type) => {
            const yearLabel = formatYearRange(type.yearFrom, type.yearTo);
            const extensionLabel = formatExtensions(type.extensions);

            return (
              <tr key={type.id}>
                <td>{type.id}</td>
                <td>{type.daySheetNaming}</td>
                <td>
                  <ol className={styles.headers}>
                    {type.headers.map((header, index) => (
                      <li key={`${String(index)}-${header}`}>{header}</li>
                    ))}
                  </ol>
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
