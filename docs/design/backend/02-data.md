# 02. データ設計

[設計書の目次へ戻る](../backend.md)

## 入出力

| 種類       | 場所                                              | 読み書き       | 内容                                                                 |
| ---------- | ------------------------------------------------- | -------------- | -------------------------------------------------------------------- |
| 設定       | `src/main/resources/application.yml`              | 読み取り       | ポート、メッセージ、`sn002.diary.*`                                  |
| 環境       | `.env`、環境変数、system property                 | 読み取り       | `MARATHON_DIARY_ROOT_DIR`                                            |
| 日記 Excel | `<ルート>/**/マラソン日記_*.xlsx`、`*.xlsm`       | 読み取り・上書き | 判別で読み、適用で日シートを揃えて上書き保存する                     |
| バックアップ | `<ルートの親>/<ルート名>_backup_yyyyMMdd_HHmmss/` | 書き込み       | ルート配下の全フォルダ・全ファイルのコピー                           |
| リクエスト | HTTP（JSON）                                      | 読み取り       | 揃える対象の相対パス、再走査の指定                                   |
| レスポンス | HTTP（JSON）                                      | 書き込み       | 判別結果、揃えの結果、バックアップ先                                 |

データベースは使いません。判別結果は `DiaryTypeServiceImpl` のメモリ上にだけキャッシュします（再起動で消えます）。
Excel の判別・揃えのルールと JSON の項目は [日記 Excel の判別と揃えの仕様](../../diary-format-spec.md) を参照してください。

## 設定の引き継ぎ

設定ファイルは presentation だけが読みます。[DiaryPropertiesModel](../../../src/main/java/kmg/sn/sn002/diary/presentation/model/DiaryPropertiesModel.java) が `sn002.diary.*` をコンストラクタでバインドし、型の変換をコンストラクタで 1 回だけ行います。サービスはこのモデルから値を取り、下の層へはメソッドの引数（`Path rootDir`、`int parallelism`）で渡します。

| 設定キー                  | オリジナル（フィールド） | 変換後（ゲッター）                                    |
| ------------------------- | ------------------------ | ----------------------------------------------------- |
| `sn002.diary.root-dir`    | `rootDir`（`String`。`null` は空文字） | `getRootDir()`: `Path`。空白だけのときは `null`（未設定） |
| `sn002.diary.parallelism` | `parallelism`（`int`）   | `getParallelism()`: 0 以下なら CPU 数（最低 1）       |

```mermaid
flowchart LR
  yml["application.yml / .env"] --> model["DiaryPropertiesModel"]
  model -->|"getRootDir / getParallelism"| typeService["DiaryTypeServiceImpl"]
  model -->|"getRootDir / getParallelism"| formatService["DiaryFormatServiceImpl"]
  typeService -->|"survey(rootDir, parallelism)"| surveyLogic["DiaryTypeSurveyLogic"]
  formatService -->|"align(rootDir, ..., parallelism)"| alignLogic["DiaryFormatAlignLogic"]
```

## 層ごとのデータの型

| 層           | パッケージ                   | 型                                                                                                                                                                         |
| ------------ | ---------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| presentation | `presentation/dto/`          | `DiaryTypesResponse`、`DiaryTypeItemDto`、`DiaryTypeFileHintDto`、`DiaryTypeErrorDto`、`DiaryTypeBaselineDto`、`DiaryFormatAlignRequest`、`DiaryFormatAlignResponse`、`DiaryFormatAlignFileResultDto`、`DiaryFormatBackupResponse` |
| presentation | `presentation/model/`        | `DiaryPropertiesModel`                                                                                                                                                     |
| application  | `application/model/`         | `DiaryTypeSurveyModel`、`DiaryTypeGroupModel`、`DiaryTypeFileHintModel`、`DiaryTypeErrorModel`、`DiaryTypeBaselineModel`、`DiaryTypeFileSnapshotModel`、`DiaryExcelFileModel`、`DiaryExcelDaySheetModel`、`DiaryFormatAlignResultModel`、`DiaryFormatAlignFileResultModel` |
| application  | `application/types/`         | `DaySheetNamingTypes`、`DiaryTypeFileHintReasonTypes`                                                                                                                      |
| domain       | `domain/dto/`                | `DiaryExcelFileDto`、`DiaryExcelDaySheetDto`、`DiaryFormatAlignFileResultDto`                                                                                              |
| domain       | `domain/types/`              | `DiaryFileNameTypes`、`DiarySheetPatternTypes`                                                                                                                             |
| domain       | `domain/logic/impl/`（内部） | `DiaryTypeFileSurveyOutcome`、`DiaryTypeAccumulator`、`DiaryTypeLatestFileCandidate`                                                                                       |
| repository   | `repository/excel/dto/`      | `DiaryFormatCellSnapshotDto`、`DiaryFormatCanonicalStylesDto`、`DiaryFormatAlignOutcomeDto`                                                                                |

- `record` は使わず、`private final` のフィールドとゲッターを持つ通常のクラスにしています
- Jackson のアノテーションは、リクエストの `DiaryFormatAlignRequest`（`@JsonCreator`、`@JsonProperty`）だけが持ちます。レスポンスはゲッター名がそのまま JSON の項目名になります（`isDryRun` は `dryRun`、`isFromCache` は `fromCache`）
- パスは、ルートの `Path` と各ファイルの絶対パスを `Path` で持ちます。API とモデルでやり取りする相対パスは、区切りを `/` にした文字列です

### 判別のクラス図

```mermaid
classDiagram
  class DiaryTypesResponse {
    String rootDir
    int fileCount
    int typeCount
    int errorCount
    List~DiaryTypeItemDto~ types
    List~DiaryTypeErrorDto~ errors
    DiaryTypeBaselineDto baseline
    boolean fromCache
    withFromCache(boolean) DiaryTypesResponse
  }
  class DiaryTypeItemDto {
    String id
    String daySheetNaming
    List~String~ headers
    int fileCount
    Integer yearFrom
    Integer yearTo
    Map extensions
    List~String~ sampleFiles
    int sequenceFormulaMissingCount
    List~String~ sequenceFormulaMissingFiles
    List~DiaryTypeFileHintDto~ fileHints
  }
  class DiaryTypeFileHintDto {
    String path
    String reason
    String sheetName
    Integer row
    Integer column
    String columnLabel
  }
  class DiaryTypeErrorDto {
    String path
    String message
    List~String~ sheetNames
  }
  class DiaryTypeBaselineDto {
    String path
    Integer year
    String typeId
  }
  DiaryTypesResponse --> DiaryTypeItemDto
  DiaryTypesResponse --> DiaryTypeErrorDto
  DiaryTypesResponse --> DiaryTypeBaselineDto
  DiaryTypeItemDto --> DiaryTypeFileHintDto

  class DiaryTypeSurveyModel {
    String rootDir
    int fileCount
    List~DiaryTypeGroupModel~ types
    List~DiaryTypeErrorModel~ errors
    DiaryTypeBaselineModel baseline
  }
  class DiaryTypeGroupModel {
    String id
    DaySheetNamingTypes daySheetNaming
    List~String~ headers
    List~DiaryTypeFileHintModel~ fileHints
  }
  DiaryTypeSurveyModel --> DiaryTypeGroupModel
  DiaryTypeSurveyModel --> DiaryTypeErrorModel
  DiaryTypeSurveyModel --> DiaryTypeBaselineModel
  DiaryTypeGroupModel --> DiaryTypeFileHintModel
```

`DiaryTypeGroupModel` の他の項目（件数、年、拡張子、所属ファイル、連番の欠落）は `DiaryTypeItemDto` と同じです。`daySheetNaming` はモデルでは列挙型、DTO では列挙型の `key`（`Number` など）です。

### Excel 読み取りのクラス図

```mermaid
classDiagram
  class DiaryExcelFileDto {
    Path absolutePath
    String relativePath
    String extension
    List~String~ sheetNames
    List~String~ rawHeaders
    boolean sequenceFormulaMissing
    List~DiaryExcelDaySheetDto~ daySheets
    String sequenceFormulaMissingSheetName
    Integer sequenceFormulaMissingRow
    Integer sequenceFormulaMissingColumn
    toModel() DiaryExcelFileModel
  }
  class DiaryExcelDaySheetDto {
    String sheetName
    List~String~ rawHeaders
    List~Integer~ headerColumns
    toModel() DiaryExcelDaySheetModel
  }
  class DiaryTypeFileSurveyOutcome {
    String relativePath
    String fingerprint
    DaySheetNamingTypes naming
    Integer year
    String errorMessage
    isSuccess() boolean
  }
  class DiaryTypeFileSnapshotModel {
    String relativePath
    List~String~ sheetNames
    List~DiaryExcelDaySheetModel~ daySheets
    DaySheetNamingTypes naming
    boolean sequenceFormulaMissing
  }
  DiaryExcelFileDto --> DiaryExcelDaySheetDto
  DiaryExcelFileDto ..> DiaryExcelFileModel : toModel
  DiaryTypeFileSurveyOutcome ..> DiaryTypeFileSnapshotModel : 集計時に作る
```

- `rawHeaders` は先頭日シートの 1 行目の見出し（タイプの指紋に使う）、`daySheets` は全日シートの見出しと列番号（確認位置の算出に使う）です
- `DiaryTypeFileSurveyOutcome` は 1 ファイル分の判別結果（成功またはエラー）で、domain の内部だけで使います

### 揃えのクラス図

```mermaid
classDiagram
  class DiaryFormatAlignRequest {
    List~String~ paths
  }
  class DiaryFormatAlignResponse {
    boolean dryRun
    List~DiaryFormatAlignFileResultDto~ results
    int plannedCount
    int successCount
    int skippedCount
    int failedCount
  }
  class DiaryFormatBackupResponse {
    String backupPath
    String message
  }
  class DiaryFormatAlignResultModel {
    boolean dryRun
    String backupPath
    List~DiaryFormatAlignFileResultModel~ fileResults
    int plannedCount
    int successCount
    int skippedCount
    int failedCount
  }
  class DiaryFormatAlignFileResultModel {
    String path
    String status
    String message
  }
  DiaryFormatAlignResponse --> DiaryFormatAlignFileResultDto
  DiaryFormatAlignResultModel --> DiaryFormatAlignFileResultModel
```

- domain の `DiaryFormatAlignFileResultDto` と repository の `DiaryFormatAlignOutcomeDto` も、状態（`planned` / `success` / `skipped` / `failed`）とメッセージを持つ同じ形です
- `DiaryFormatAlignResultModel.backupPath` は現状使っておらず、常に `null` です（バックアップは別の API で行うため）
- 状態は現状、各実装クラスの文字列定数（`STATUS_PLANNED` など）です

## データの変換

境界では、呼ぶ側の層の型へ変換してから渡します。

```mermaid
flowchart RL
  poi["POI の Workbook"] -->|"DiaryExcelDaoImpl"| fileDto["DiaryExcelFileDto（domain）"]
  fileDto -->|"toModel"| fileModel["DiaryExcelFileModel（application）"]
  fileModel -->|"DiaryTypeSurveyLogicImpl で集計"| surveyModel["DiaryTypeSurveyModel（application）"]
  surveyModel -->|"DiaryTypeServiceImpl.toResponse"| response["DiaryTypesResponse（presentation）"]
```

```mermaid
flowchart RL
  outcome["DiaryFormatAlignOutcomeDto（repository）"] -->|"DiaryFormatExcelDaoImpl"| alignDto["DiaryFormatAlignFileResultDto（domain）"]
  alignDto -->|"DiaryFormatAlignFileTask"| alignModel["DiaryFormatAlignFileResultModel（application）"]
  alignModel -->|"DiaryFormatAlignLogicImpl で件数集計"| resultModel["DiaryFormatAlignResultModel（application）"]
  resultModel -->|"DiaryFormatServiceImpl.toResponse"| alignResponse["DiaryFormatAlignResponse（presentation）"]
```

| 変換                                   | 行う場所                                     |
| -------------------------------------- | -------------------------------------------- |
| POI のセル・シートから domain の DTO   | `DiaryExcelDaoImpl.readExcelFile`            |
| domain の DTO から application のモデル | `DiaryExcelFileDto.toModel`、`DiaryExcelDaySheetDto.toModel` |
| 揃えの 1 ファイル結果を application のモデルへ | `DiaryFormatAlignFileTask.call`      |
| application のモデルから API の DTO    | `DiaryTypeServiceImpl.toResponse`、`DiaryFormatServiceImpl.toResponse` |
| `DaySheetNamingTypes` から文字列       | `DaySheetNamingTypes.get()`（`key` を返す）  |
