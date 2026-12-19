# 03. 処理設計

[設計書の目次へ戻る](../backend.md)

## REST API

すべて [DiaryFormatController](../../../src/main/java/kmg/sn/sn002/diary/presentation/controller/DiaryFormatController.java)（`@RequestMapping("/api/diary")`）が受け付けます。コントローラは画面ごとに 1 つとし、フォーマット揃え画面のユースケース（タイプ洗い出しとフォーマット揃え）ごとにサービスを分けています。

| メソッド | パス                       | コントローラのメソッド | サービス                      | 内容                                                      |
| -------- | -------------------------- | ---------------------- | ----------------------------- | --------------------------------------------------------- |
| GET      | `/api/diary/types`         | `getTypes(refresh)`    | `DiaryTypeService.getTypes`   | タイプ洗い出し。`?refresh=true` でキャッシュを捨てて再走査 |
| POST     | `/api/diary/format/plan`   | `plan(request)`        | `DiaryFormatService.plan`     | 揃えの予定（dry-run）。原本は書き換えない                 |
| POST     | `/api/diary/format/backup` | `backup()`             | `DiaryFormatService.backup`   | ルート一式のバックアップ                                  |
| POST     | `/api/diary/format/apply`  | `apply(request)`       | `DiaryFormatService.apply`    | 揃えを原本へ適用                                          |

JSON の形式は [日記 Excel の判別と揃えの仕様](../../diary-format-spec.md#api-の-json-形式) を参照してください。

### エラーの返し方

業務上のエラーは HTTP 200 の JSON で返し、画面はその内容を表示します。

| 状況                             | 返し方                                                                       |
| -------------------------------- | ---------------------------------------------------------------------------- |
| ルートが未設定                   | 判別は `errors` に 1 件、揃えは `failed` の 1 件、バックアップは `message`   |
| ルートの走査に失敗               | 判別の `errors` に 1 件（`path` はルート）                                   |
| 1 ファイルの読み取り・揃えに失敗 | そのファイルだけ `errors` または `failed` にし、他のファイルの処理は続ける   |
| バックアップのコピーに失敗       | `backupPath` を `null`、`message` に例外のメッセージ                         |

想定外の例外は Spring Boot の既定のエラー応答になります。画面の API クライアントは HTTP エラーを例外にして表示します。

## タイプ洗い出し

```mermaid
sequenceDiagram
  participant screen as 画面
  participant controller as DiaryFormatController
  participant service as DiaryTypeServiceImpl
  participant logic as DiaryTypeSurveyLogicImpl
  participant task as DiaryTypeFileSurveyTask
  participant dao as DiaryExcelDaoImpl

  screen->>controller: GET /api/diary/types?refresh
  controller->>service: getTypes(refresh)
  alt ルートが未設定
    service-->>controller: errors に 1 件
  else キャッシュあり（refresh=false）
    service-->>controller: キャッシュ（fromCache=true）
  else キャッシュなし
    service->>logic: survey(rootDir, parallelism)
    logic->>dao: listExcelFiles(rootDir)
    loop ファイルごと（固定スレッドプールで並列）
      logic->>task: submit
      task->>dao: readExcelFile(rootDir, file)
      dao-->>task: DiaryExcelFileDto
      task-->>logic: DiaryTypeFileSurveyOutcome
    end
    logic->>logic: 指紋ごとに集計、基準、確認位置
    logic-->>service: DiaryTypeSurveyModel
    service->>service: toResponse、キャッシュに保存
    service-->>controller: DiaryTypesResponse（fromCache=false）
  end
  controller-->>screen: JSON
```

[DiaryTypeSurveyLogicImpl.survey](../../../src/main/java/kmg/sn/sn002/diary/domain/logic/impl/DiaryTypeSurveyLogicImpl.java) の手順は次のとおりです。

1. `DiaryExcelDao.listExcelFiles` で対象ファイルを列挙する。失敗したらエラーだけの結果を返す
2. ファイルごとに `DiaryTypeFileSurveyTask` を作り、並列に実行する。タスクは Excel を読み、日シート名パターン、ヘッダ、指紋、年を求める。日シートが無いファイルや読めないファイルはエラーの結果にする
3. 結果を入力順（パスの昇順）に受け取り、指紋ごとに `DiaryTypeAccumulator` で件数・年・拡張子・所属ファイル・連番の欠落を集計する。同時に `DiaryTypeLatestFileCandidate` で最新ファイルを更新する
4. 集計の初出順に `T1`、`T2`… の ID を振り、`DiaryTypeGroupModel` にする
5. 最新ファイルから基準（`DiaryTypeBaselineModel`）を作る
6. 基準タイプと比べて、タイプごとに確認位置（`DiaryTypeFileHintModel`）を付ける

判別・基準・確認位置のルールは [日記 Excel の判別と揃えの仕様](../../diary-format-spec.md) を参照してください。

### キャッシュ

- `DiaryTypeServiceImpl` は最後の判別結果を 1 つだけ保持します。ルートは起動時に固定なので、ルートごとのキーは持ちません
- `refresh=true` のとき、または揃えを適用したとき（`DiaryFormatService.apply`）にキャッシュを捨てます
- キャッシュから返すときは `withFromCache(true)` で `fromCache` だけを変えた複製を返します
- 揃えの予定確認・適用は、目標を決めるためにキャッシュ（無ければ判別を実行）を使います

## 揃え（予定確認と適用）

`plan` と `apply` は、`dryRun` だけが違う同じ処理（`DiaryFormatServiceImpl.align`）です。

```mermaid
sequenceDiagram
  participant screen as 画面
  participant controller as DiaryFormatController
  participant service as DiaryFormatServiceImpl
  participant typeService as DiaryTypeServiceImpl
  participant logic as DiaryFormatAlignLogicImpl
  participant task as DiaryFormatAlignFileTask
  participant dao as DiaryFormatExcelDaoImpl

  screen->>controller: POST plan または apply（paths）
  controller->>service: plan(request) または apply(request)
  service->>typeService: getTypes()
  typeService-->>service: 基準タイプのヘッダ
  service->>logic: readDaySheetColumnWidths(基準ファイル, 列数)
  logic->>dao: readDaySheetColumnWidths
  dao-->>service: 基準の列幅
  service->>logic: align(rootDir, paths, headers, widths, dryRun, parallelism)
  loop ファイルごと（固定スレッドプールで並列）
    logic->>task: submit
    task->>dao: alignFile(absolutePath, relativePath, headers, widths, dryRun)
    dao-->>task: DiaryFormatAlignFileResultDto
    task-->>logic: DiaryFormatAlignFileResultModel
  end
  logic-->>service: DiaryFormatAlignResultModel（状態ごとの件数）
  opt 適用（dryRun=false）
    service->>typeService: clearCache()
  end
  service-->>controller: DiaryFormatAlignResponse
  controller-->>screen: JSON
```

- 対象パスは、リクエストの順序を保ったまま重複を除きます
- 目標ヘッダは、判別結果の基準タイプの `headers` です。基準が無いときは空で、各ファイルは `基準タイプのヘッダが解決できません` の `failed` になります
- 目標の列幅は、基準ファイルの最初の日シートの列幅（目標ヘッダの列数分）です。読めないときは空で、列幅は変えません
- 画面は 1 ファイルずつ API を呼んで進捗を表示します（[フロントエンド設計書](../frontend.md)）。API 自体は複数のパスを受け付けます

### 1 ファイルの処理

[DiaryFormatExcelDaoImpl.alignFile](../../../src/main/java/kmg/sn/sn002/diary/repository/excel/dao/DiaryFormatExcelDaoImpl.java) は次の順に処理します。

```mermaid
flowchart TB
  start["alignFile"] --> exists{"ファイルがあるか"}
  exists -->|"無い"| failedNoFile["failed: ファイルがありません"]
  exists --> headersCheck{"目標ヘッダがあるか"}
  headersCheck -->|"無い"| failedNoHeader["failed: 基準タイプのヘッダが解決できません"]
  headersCheck --> read["Workbook を読む、正規スタイルを作る"]
  read --> sheets["日シートごとに: シート名の変更、列の再構成、数式の補完、書式、列幅"]
  sheets --> dryRunCheck{"dryRun か"}
  dryRunCheck -->|"はい"| planned["変更あり: planned / 無し: skipped"]
  dryRunCheck -->|"いいえ"| changed{"変更があるか"}
  changed -->|"無い"| skipped["skipped: 変更なし（保存しない）"]
  changed -->|"ある"| save["上書き保存して success"]
  read -->|"例外"| failedEx["failed: 例外のメッセージ"]
```

- 予定確認も同じ変更をメモリ上の Workbook に行い、変更の有無と内容（`changeNotes`）だけを返します
- 列の再構成では、行ごとに書き込み前のセルをスナップショット（`DiaryFormatCellSnapshotDto`）してから、目標の列へ書き戻します。列の入れ替えで値を上書きしないためです
- 揃えの内容（シート名、ヘッダの読み替え、数式、書式）は [日記 Excel の判別と揃えの仕様](../../diary-format-spec.md#揃え) を参照してください

## バックアップ

```mermaid
sequenceDiagram
  participant screen as 画面
  participant service as DiaryFormatServiceImpl
  participant logic as DiaryFormatAlignLogicImpl
  participant dao as DiaryFormatExcelDaoImpl

  screen->>service: POST /api/diary/format/backup
  alt ルートが未設定
    service-->>screen: backupPath=null、message
  else
    service->>logic: backupRoot(rootDir)
    logic->>dao: backupRoot(rootDir)
    dao->>dao: 親に ルート名_backup_日時 を作り、Files.walk で全件コピー
    dao-->>service: バックアップ先の Path
    service-->>screen: backupPath
  end
```

コピー中の `IOException` はサービスで受け、`message` に入れて返します。

## 並列処理

判別と揃えは、どちらもファイル単位に並列で処理します。

| 項目           | 判別                                         | 揃え                                       |
| -------------- | -------------------------------------------- | ------------------------------------------ |
| ロジック       | `DiaryTypeSurveyLogicImpl`                   | `DiaryFormatAlignLogicImpl`                |
| タスク         | `DiaryTypeFileSurveyTask`（`Callable`）       | `DiaryFormatAlignFileTask`（`Callable`）    |
| スレッドプール | `Executors.newFixedThreadPool(parallelism)`  | 同左                                       |
| 結果の順序     | 入力（ファイル一覧）の順                     | 入力（パス一覧）の順                       |
| タスクの失敗   | そのファイルをエラーにする                   | そのファイルを `failed` にする             |
| 割り込み       | 割り込み状態を戻し、残りのタスクをキャンセル | 同左                                       |

- 並列度は `sn002.diary.parallelism` です。0 以下なら CPU 数を使います
- スレッドプールは try-with-resources で閉じ、呼び出しのたびに作ります
- タスクは共有の状態を持たず、POI の `DataFormatter` も呼び出しごとに作ります
