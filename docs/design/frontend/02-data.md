# 02. データ設計

[設計書の目次へ戻る](../frontend.md)

画面が扱うデータは、すべて REST API のレスポンスです。画面は Excel を直接読まず、ブラウザに保存もしません（状態はページを開いている間だけメモリに持ちます）。
各項目の意味と JSON の例は [日記 Excel の判別と揃えの仕様](../../diary-format-spec.md#api-の-json-形式) を参照してください。

## API の呼び出し

API は [shared/lib/apiClient.ts](../../../frontend/src/shared/lib/apiClient.ts) を経由し、同一オリジンの相対パスで呼びます。

| 関数                   | 内容                                                                                                  |
| ---------------------- | ----------------------------------------------------------------------------------------------------- |
| `apiGet<T>(path)`      | `Accept: application/json` で GET し、JSON を `T` として返す                                          |
| `apiPost<T>(path, body)` | `body` を JSON にして POST し、JSON を `T` として返す                                               |

- HTTP の状態が成功（`response.ok`）でないときは、`API の呼び出しに失敗しました: <状態コード> <パス>` の `Error` を投げます
- レスポンスは `as T` で型を付けるだけで、形式の検証はしていません。AGENTS.md の目標（`model/` の型や zod で検証し、想定と違えばエラーを表示する）とは差があります

機能ごとの API 呼び出しは `features/diary-format/api/` に 1 関数 1 ファイルで置きます。

| 関数                                                                                       | API                                | 入力                         | 戻り値                      |
| ------------------------------------------------------------------------------------------ | ---------------------------------- | ---------------------------- | --------------------------- |
| [fetchDiaryTypes](../../../frontend/src/features/diary-format/api/fetchDiaryTypes.ts)      | `GET /api/diary/types`             | `refresh`（`true` なら `?refresh=true` を付ける） | `DiaryTypesResponse`        |
| [postDiaryFormatPlan](../../../frontend/src/features/diary-format/api/postDiaryFormatPlan.ts) | `POST /api/diary/format/plan`    | `DiaryFormatAlignRequest`    | `DiaryFormatAlignResponse`  |
| [postDiaryFormatBackup](../../../frontend/src/features/diary-format/api/postDiaryFormatBackup.ts) | `POST /api/diary/format/backup` | なし（本文は `{}`）       | `DiaryFormatBackupResponse` |
| [postDiaryFormatApply](../../../frontend/src/features/diary-format/api/postDiaryFormatApply.ts) | `POST /api/diary/format/apply`   | `DiaryFormatAlignRequest`    | `DiaryFormatAlignResponse`  |

`fetchDiaryTypes` は、`fromCache` を持たない古いサーバのレスポンスに備えて、`fromCache` を `fromCache === true` の真偽値に補います。

## レスポンスとリクエストの型

型は `features/diary-format/model/` に置きます。バックエンドの DTO（`DiaryTypesResponse` など）と同じ形です。

```mermaid
classDiagram
  class DiaryTypesResponse {
    rootDir: string
    fileCount: number
    typeCount: number
    errorCount: number
    types: DiaryTypeItem[]
    errors: DiaryTypeError[]
    baseline: DiaryTypeBaseline or null
    fromCache: boolean
  }
  class DiaryTypeItem {
    id: string
    daySheetNaming: string
    headers: string[]
    fileCount: number
    yearFrom: number or null
    yearTo: number or null
    extensions: Record
    sampleFiles: string[]
    sequenceFormulaMissingCount: number
    sequenceFormulaMissingFiles: string[]
    fileHints: DiaryTypeFileHint[]
  }
  class DiaryTypeFileHint {
    path: string
    reason: string
    sheetName: string or null
    row: number or null
    column: number or null
    columnLabel: string or null
  }
  class DiaryTypeError {
    path: string
    message: string
    sheetNames: string[]
  }
  class DiaryTypeBaseline {
    path: string
    year: number or null
    typeId: string
  }
  DiaryTypesResponse "1" --> "*" DiaryTypeItem
  DiaryTypesResponse "1" --> "*" DiaryTypeError
  DiaryTypesResponse "1" --> "0..1" DiaryTypeBaseline
  DiaryTypeItem "1" --> "*" DiaryTypeFileHint
```

[diaryTypes.ts](../../../frontend/src/features/diary-format/model/diaryTypes.ts) では、`DiaryTypeItem.fileHints` と `DiaryTypeError.sheetNames` は省略可能（`?`）です。

```mermaid
classDiagram
  class DiaryFormatAlignRequest {
    paths: string[]
  }
  class DiaryFormatAlignResponse {
    dryRun: boolean
    results: DiaryFormatAlignFileResult[]
    plannedCount: number
    successCount: number
    skippedCount: number
    failedCount: number
  }
  class DiaryFormatAlignFileResult {
    path: string
    status: DiaryFormatAlignStatus
    message: string
  }
  class DiaryFormatBackupResponse {
    backupPath: string or null
    message: string or null
  }
  DiaryFormatAlignResponse "1" --> "*" DiaryFormatAlignFileResult
```

[diaryFormatAlign.ts](../../../frontend/src/features/diary-format/model/diaryFormatAlign.ts) の `DiaryFormatAlignStatus` は `"planned" | "success" | "skipped" | "failed"` です。

## 画面で作るデータ

レスポンスから、表示や操作のためのデータを `lib/` の純粋関数で作ります。詳細は [04. モジュール設計](04-modules.md) を参照してください。

| データ                     | 作り方                                                                                            |
| -------------------------- | ------------------------------------------------------------------------------------------------- |
| 基準タイプ                 | `baseline.typeId` と同じ `id` の `DiaryTypeItem`                                                  |
| 差があるタイプ             | `isDiffType` が真のタイプ（基準と違うタイプ、または連番数式が欠けている基準タイプ）               |
| 差があるファイル           | `listDiffFiles`（基準タイプは `sequenceFormulaMissingFiles`、それ以外は `sampleFiles`）           |
| 基準との比較               | `compareToBaseline`（命名の一致、追加・削除が必要なヘッダ、並び順の違い、連番数式の欠落）         |
| 直しどころの文言           | `buildNamingGuidance`、`buildHeaderGuidance`                                                      |
| 確認位置の文言             | `findFileHint` で `fileHints` からパスに合うものを探し、`formatFileHint` で文言にする             |
| 差があるタイプ一覧の CSV   | `buildDiffTypesCsv`                                                                               |

## エラーの表示

| 発生箇所                         | 表示                                                                                   |
| -------------------------------- | -------------------------------------------------------------------------------------- |
| 判別（`useDiaryTypes`）          | 投げられた `Error` の文言を `error` に入れ、判別の手順の中に表示する。`data` は `null` に戻す |
| 予定確認・適用（チャンク実行）   | 文言を `actionError` に入れ、手順表示の下に表示する。それまでに集めた結果は残す        |
| バックアップ                     | 例外、または `backupPath` が `null` のときの `message` を `actionError` に表示する     |
| 1 ファイルの失敗（揃え）         | API は成功で返り、結果一覧の `[failed]` の行とメッセージで表示する                      |
| 走査中に読めなかったファイル     | 判別結果の `errors` を「エラー一覧」に表示する                                         |
