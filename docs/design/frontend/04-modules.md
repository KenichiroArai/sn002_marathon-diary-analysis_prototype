# 04. モジュール設計

[設計書の目次へ戻る](../frontend.md)

## 公開窓口

機能の外（`app/`）からは、各機能の `index.ts` だけを import します。

| ファイル                                                                        | 公開するもの            |
| ------------------------------------------------------------------------------- | ----------------------- |
| [features/home/index.ts](../../../frontend/src/features/home/index.ts)          | `HomeMenu`              |
| [features/diary-format/index.ts](../../../frontend/src/features/diary-format/index.ts) | `DiaryFormatWorkflow` |

## コンポーネント

| コンポーネント        | 場所                                                     | 役割                                                                                 | `"use client"` |
| --------------------- | -------------------------------------------------------- | ------------------------------------------------------------------------------------ | -------------- |
| `HomeMenu`            | `features/home/components/HomeMenu/`                     | 機能メニュー（`next/link` のリンクと説明）                                           | なし           |
| `DiaryFormatWorkflow` | `features/diary-format/components/DiaryFormatWorkflow/`  | 手順の表示、手順ごとの操作、API の呼び出し、手順をまたぐ状態の管理                   | あり           |
| `DiaryTypeSurvey`     | `features/diary-format/components/DiaryTypeSurvey/`      | 判別結果の表示（概要、基準タイプ、差があるタイプ一覧、CSV ダウンロード、エラー一覧） | あり           |
| `FileHintPopup`       | `features/diary-format/components/FileHintPopup/`        | パスに確認位置の吹き出しを付ける                                                     | あり           |

`DiaryTypeSurvey` は `data`（`DiaryTypesResponse`）だけを受け取り、状態を持ちません。`FileHintPopup` は `path` と `hintText`（`null` なら吹き出しなし）を受け取ります。

## フック

[useDiaryTypes](../../../frontend/src/features/diary-format/hooks/useDiaryTypes.ts) は判別結果の読み込みを担います。

| 返す値                 | 内容                                                                      |
| ---------------------- | ------------------------------------------------------------------------- |
| `data`                 | 最後に取得した `DiaryTypesResponse`。失敗したら `null`                    |
| `error`                | 失敗したときの文言。実行のたびに `null` に戻す                            |
| `loading`              | 取得中か                                                                  |
| `runSurvey(refresh)`   | `fetchDiaryTypes(refresh)` を呼んで上の 3 つを更新する（`useCallback`）   |

## DiaryFormatWorkflow の状態

| 状態                                | 型                               | 内容                                                       |
| ----------------------------------- | -------------------------------- | ---------------------------------------------------------- |
| `stepId`                            | `WorkflowStepId`                 | 今の手順。初期値 `"survey"`                                |
| `useCache`                          | `boolean`                        | 判別でキャッシュを使うか。初期値 `true`                    |
| `selectedPaths`                     | `string[]`                       | 選択したファイルのパス                                     |
| `dryRunResults`、`applyResults`     | `DiaryFormatAlignFileResult[]`   | 予定確認と適用の結果                                       |
| `backupPath`、`backupDone`          | `string \| null`、`boolean`      | バックアップ先と、バックアップ済みか                       |
| `busy`                              | `boolean`                        | 予定確認、バックアップ、適用の実行中か                     |
| `progressDone`、`progressTotal`、`currentPath` | `number`、`number`、`string` | 進捗の件数と処理中のパス                            |
| `actionError`                       | `string \| null`                 | 予定確認、バックアップ、適用のエラー                       |
| `abortRef`                          | `useRef<boolean>`                | 中断の印。チャンクを送る前に確認する                       |

`useMemo` で、差があるタイプ（`diffTypes`）と選択の集合（`selectedSet`）を作ります。

| 関数                     | 内容                                                                               |
| ------------------------ | ---------------------------------------------------------------------------------- |
| `handleSurvey(refresh)`  | 判別する。再判別の手順なら選択を消す                                               |
| `toggleTypeFiles`、`toggleFile` | タイプ単位、ファイル単位で選択を切り替える                                  |
| `selectAllDiffFiles`、`clearSelection` | 差があるファイルをすべて選択する、選択を消す                         |
| `runAlignChunks(dryRun)` | 選択したパスを 1 件ずつ予定確認または適用の API に送り、結果と進捗を更新する       |
| `goBack`、`goNext`       | 隣の手順へ移る。進捗を消し、適用の手順へ進むときは前回の適用結果を消す             |
| `returnToSurvey`         | 手順をまたぐ状態をすべて消して手順 1 に戻る                                        |

## lib の純粋関数

計算と文言づくりは `features/diary-format/lib/` の純粋関数にし、コンポーネントから切り離します（`downloadTextFile` だけはブラウザの API を使います）。

```mermaid
flowchart LR
  survey["DiaryTypeSurvey"] --> compare["compareToBaseline"]
  survey --> guidance["buildDiffGuidance"]
  survey --> csv["buildDiffTypesCsv"]
  survey --> hint["formatFileHint"]
  survey --> year["formatYearRange"]
  survey --> ext["formatExtensions"]
  survey --> download["downloadTextFile"]
  workflow["DiaryFormatWorkflow"] --> compare
  workflow --> hint
  workflow --> steps["workflowSteps"]
  workflow --> chunk["chunkPaths"]
  csv --> compare
  csv --> guidance
  csv --> hint
  csv --> year
  csv --> ext
  guidance --> compare
```

| ファイル                                                                                     | 関数                                     | 内容                                                                                       |
| -------------------------------------------------------------------------------------------- | ---------------------------------------- | ------------------------------------------------------------------------------------------ |
| [compareToBaseline.ts](../../../frontend/src/features/diary-format/lib/compareToBaseline.ts) | `compareToBaseline`                      | 基準タイプと比べ、`BaselineComparison`（基準か、命名が同じか、不足・余剰のヘッダ、並び順の違い、ヘッダが同じか、連番数式の欠落）を返す。基準が無ければ差なしとして返す |
|                                                                                              | `isDiffType`                             | 差があるタイプか。基準が無ければすべて、基準と違うタイプは常に、基準タイプは連番数式の欠落があるときだけ真 |
|                                                                                              | `listDiffFiles`                          | 差があるファイル。基準タイプは `sequenceFormulaMissingFiles`、それ以外は `sampleFiles`     |
|                                                                                              | `sortTypesForDisplay`                    | 基準タイプを先頭に、その他を `yearTo` の昇順（年が無いものは後ろ、どちらも無ければ ID 順）に並べる |
|                                                                                              | `isExtraHeader`                          | 基準のヘッダに無い項目か                                                                   |
| [buildDiffGuidance.ts](../../../frontend/src/features/diary-format/lib/buildDiffGuidance.ts) | `buildNamingGuidance`                    | 日シート名の直しどころ（「現状維持」または「`現在` → `基準`（変更が必要）」）              |
|                                                                                              | `buildHeaderGuidance`                    | ヘッダの直しどころの一覧（「追加が必要」「削除が必要」「並び替えが必要」「連番の数式が無い」など） |
| [buildDiffTypesCsv.ts](../../../frontend/src/features/diary-format/lib/buildDiffTypesCsv.ts) | `buildDiffTypesCsv`                      | 差があるタイプ一覧の CSV。11 列、複数値は ` \| ` で連結、BOM 付き、改行 CRLF。`,`、`"`、改行を含むセルは二重引用符で囲む |
| [formatFileHint.ts](../../../frontend/src/features/diary-format/lib/formatFileHint.ts)       | `excelColumnLetter`                      | 1 始まりの列番号を Excel の列記号にする（1 → A、27 → AA）                                   |
|                                                                                              | `formatFileHintLocation`                 | `シート「<名前>」 行<番号> 列<記号>（<見出し>）` の位置の文言                              |
|                                                                                              | `formatFileHint`                         | 位置と理由をつないだ吹き出しの文言                                                         |
|                                                                                              | `findFileHint`                           | `fileHints` からパスが同じ最初の 1 件を探す                                                |
|                                                                                              | `formatErrorHint`                        | エラーのメッセージに、読めたシート名を添える                                               |
|                                                                                              | `formatFilePathWithHint`                 | CSV のファイル列向けに、パスの後ろに位置を括弧で付ける                                     |
| [formatYearRange.ts](../../../frontend/src/features/diary-format/lib/formatYearRange.ts)     | `formatYearRange`                        | `2015-2020`、片方だけなら 1 つの年、無ければ `-`                                           |
| [formatExtensions.ts](../../../frontend/src/features/diary-format/lib/formatExtensions.ts)   | `formatExtensions`                       | `xlsx:3, xlsm:1` の形。空なら `-`                                                          |
| [workflowSteps.ts](../../../frontend/src/features/diary-format/lib/workflowSteps.ts)         | `WORKFLOW_STEPS`、`findWorkflowStep`、`adjacentWorkflowStep` | 手順の定義と、手順 ID から定義・前後の手順を返す（端なら `null`）      |
| [chunkPaths.ts](../../../frontend/src/features/diary-format/lib/chunkPaths.ts)               | `chunkPaths`                             | パスの一覧を指定件数ずつに分ける（件数が 0 以下なら空）                                    |
| [downloadTextFile.ts](../../../frontend/src/features/diary-format/lib/downloadTextFile.ts)   | `downloadTextFile`                       | 文字列を Blob にし、一時 URL と `<a download>` でダウンロードさせる                         |

## shared

| ファイル                                                                  | 内容                                                         |
| ------------------------------------------------------------------------- | ------------------------------------------------------------ |
| [shared/lib/apiClient.ts](../../../frontend/src/shared/lib/apiClient.ts)  | `apiGet`、`apiPost`（[02. データ設計](02-data.md#api-の呼び出し)） |
| `shared/components/`、`shared/types/`                                     | 置き場所だけ用意している（`.gitkeep`）                       |

## スタイル

- 各コンポーネントの `Xxx.module.css` に CSS Modules で書きます
- [app/globals.css](../../../frontend/src/app/globals.css) には、`body` のフォントと色、`main` の余白と最大幅（1600px）、`h1` の大きさだけを置きます
