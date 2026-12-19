# 04. モジュール設計

[設計書の目次へ戻る](../backend.md)

層ごとのクラスと役割です。パッケージ `kmg.sn.sn002.diary` 配下は、`diary.` を省いて記載します。

## presentation

```mermaid
classDiagram
  class DiaryFormatController {
    getTypes(boolean refresh) DiaryTypesResponse
    plan(DiaryFormatAlignRequest) DiaryFormatAlignResponse
    backup() DiaryFormatBackupResponse
    apply(DiaryFormatAlignRequest) DiaryFormatAlignResponse
  }
  class DiaryTypeService {
    <<interface>>
    clearCache()
    getTypes() DiaryTypesResponse
    getTypes(boolean refresh) DiaryTypesResponse
  }
  class DiaryFormatService {
    <<interface>>
    plan(DiaryFormatAlignRequest) DiaryFormatAlignResponse
    backup() DiaryFormatBackupResponse
    apply(DiaryFormatAlignRequest) DiaryFormatAlignResponse
  }
  class DiaryPropertiesModel {
    getRootDir() Path
    getRootDirText() String
    getParallelism() int
    getParallelismSetting() int
  }
  DiaryFormatController --> DiaryTypeService
  DiaryFormatController --> DiaryFormatService
```

| クラス                       | パッケージ                  | 役割                                                                         |
| ---------------------------- | --------------------------- | ---------------------------------------------------------------------------- |
| `DiaryFormatController`      | `presentation.controller`   | フォーマット揃え画面の REST コントローラ。サービスを呼んで結果をそのまま返す |
| `DiaryTypeService`           | `presentation.service`      | タイプ洗い出しのサービス（application に求めるインタフェース）               |
| `DiaryFormatService`         | `presentation.service`      | フォーマット揃えのサービス（同上）                                           |
| `DiaryPropertiesModel`       | `presentation.model`        | `sn002.diary.*` の設定。パスと並列度の変換を持つ                             |
| `DiaryTypesResponse` など    | `presentation.dto`          | API の JSON の形（[02. データ設計](02-data.md)）                             |

## application

```mermaid
classDiagram
  class DiaryTypeServiceImpl {
    -DiaryPropertiesModel properties
    -DiaryTypeSurveyLogic surveyLogic
    -DiaryTypesResponse cachedResponse
    clearCache()
    getTypes(boolean refresh) DiaryTypesResponse
  }
  class DiaryFormatServiceImpl {
    -DiaryPropertiesModel properties
    -DiaryTypeService diaryTypeService
    -DiaryFormatAlignLogic alignLogic
    plan(request) DiaryFormatAlignResponse
    apply(request) DiaryFormatAlignResponse
    backup() DiaryFormatBackupResponse
  }
  class DiaryTypeSurveyLogic {
    <<interface>>
    survey(Path rootDir, int parallelism) DiaryTypeSurveyModel
  }
  class DiaryFormatAlignLogic {
    <<interface>>
    align(rootDir, relativePaths, targetHeaders, targetColumnWidths, dryRun, parallelism) DiaryFormatAlignResultModel
    backupRoot(Path rootDir) Path
    readDaySheetColumnWidths(Path absolutePath, int columnCount) List
  }
  DiaryTypeService <|.. DiaryTypeServiceImpl
  DiaryFormatService <|.. DiaryFormatServiceImpl
  DiaryTypeServiceImpl --> DiaryTypeSurveyLogic
  DiaryFormatServiceImpl --> DiaryFormatAlignLogic
  DiaryFormatServiceImpl --> DiaryTypeService
```

| クラス                          | パッケージ                         | 役割                                                                                       |
| ------------------------------- | ---------------------------------- | ------------------------------------------------------------------------------------------ |
| `DiaryTypeServiceImpl`          | `application.service.impl`         | ルートの確認、キャッシュ、判別ロジックの呼び出し、レスポンスへの変換、開始・完了のログ     |
| `DiaryFormatServiceImpl`        | `application.service.impl`         | 目標ヘッダと列幅の解決、揃えロジックの呼び出し、適用後のキャッシュ破棄、バックアップ       |
| `DiaryTypeSurveyLogic`          | `application.logic`                | 判別のロジック（domain に求めるインタフェース）                                            |
| `DiaryFormatAlignLogic`         | `application.logic`                | 揃え・バックアップ・列幅の読み取りのロジック（同上）                                       |
| 業務モデル                      | `application.model`                | 判別と揃えの結果（[02. データ設計](02-data.md)）                                           |
| `DaySheetNamingTypes`           | `application.types`                | 日シート名パターン（`Number`、`NumberDay`、`DaiNumberDay`、`Mixed`）                       |
| `DiaryTypeFileHintReasonTypes`  | `application.types`                | 確認位置の理由（`Naming`、`Header`、`Sequence`）。表示名を `reason` に使う                 |

## domain

```mermaid
classDiagram
  class DiaryTypeSurveyLogicImpl {
    survey(Path rootDir, int parallelism) DiaryTypeSurveyModel
  }
  class DiaryFormatAlignLogicImpl {
    align(...) DiaryFormatAlignResultModel
    backupRoot(Path rootDir) Path
    readDaySheetColumnWidths(Path, int) List
  }
  class DiaryTypeClassifyLogic {
    isTargetExcelFileName(String) boolean
    normalizeSheetName(String) String
    isDaySheet(String) boolean
    isIgnoredSheet(String) boolean
    resolveNaming(List) DaySheetNamingTypes
    filterHeaderLabels(List) List
    canonicalizeFormulaHeader(String) String
    createFingerprint(List, DaySheetNamingTypes) String
    extractYear(String) Integer
  }
  class DiaryFormatHeaderRules {
    isFormulaHeader(String) boolean
    isIgnoredMappingLabel(String) boolean
    normalizeLabel(String) String
    toNumberSheetName(String) String
  }
  class DiaryTypeFileSurveyTask {
    call() DiaryTypeFileSurveyOutcome
  }
  class DiaryFormatAlignFileTask {
    call() DiaryFormatAlignFileResultModel
  }
  class DiaryTypeAccumulator {
    add(relativePath, extension, year, sequenceFormulaMissing, snapshot)
    getSnapshots() List
    toGroup(String id) DiaryTypeGroupModel
  }
  class DiaryTypeLatestFileCandidate {
    offer(relativePath, year, fingerprint)
    hasValue() boolean
  }
  class DiaryExcelDao {
    <<interface>>
    listExcelFiles(Path rootDir) List
    readExcelFile(Path rootDir, Path file) DiaryExcelFileDto
  }
  class DiaryFormatExcelDao {
    <<interface>>
    alignFile(absolutePath, relativePath, targetHeaders, targetColumnWidths, dryRun) DiaryFormatAlignFileResultDto
    backupRoot(Path rootDir) Path
    readDaySheetColumnWidths(Path, int) List
  }
  DiaryTypeSurveyLogic <|.. DiaryTypeSurveyLogicImpl
  DiaryFormatAlignLogic <|.. DiaryFormatAlignLogicImpl
  DiaryTypeSurveyLogicImpl --> DiaryExcelDao
  DiaryTypeSurveyLogicImpl --> DiaryTypeClassifyLogic
  DiaryTypeSurveyLogicImpl ..> DiaryTypeFileSurveyTask : new
  DiaryTypeSurveyLogicImpl ..> DiaryTypeAccumulator : new
  DiaryTypeSurveyLogicImpl ..> DiaryTypeLatestFileCandidate : new
  DiaryFormatAlignLogicImpl --> DiaryFormatExcelDao
  DiaryFormatAlignLogicImpl ..> DiaryFormatAlignFileTask : new
```

| クラス                           | パッケージ                      | 役割                                                                                           |
| -------------------------------- | ------------------------------- | ---------------------------------------------------------------------------------------------- |
| `DiaryTypeSurveyLogicImpl`       | `domain.logic.impl`             | 判別の全体。並列実行、集計、ID の付与、基準、確認位置                                          |
| `DiaryFormatAlignLogicImpl`      | `domain.logic.impl`             | 揃えの並列実行と状態ごとの件数集計。バックアップと列幅の読み取りは DAO へ委ねる               |
| `DiaryTypeFileSurveyTask`        | `domain.logic.impl`             | 1 ファイルの判別（読み取り、日シート名パターン、ヘッダ、指紋、年）                             |
| `DiaryTypeFileSurveyOutcome`     | `domain.logic.impl`             | 1 ファイルの判別結果（成功またはエラー）                                                       |
| `DiaryTypeAccumulator`           | `domain.logic.impl`             | 1 タイプ分の集計（件数、年の範囲、拡張子、所属ファイル、連番の欠落、確認位置用の控え）         |
| `DiaryTypeLatestFileCandidate`   | `domain.logic.impl`             | 最新ファイルの候補（年が大きい、同年ならパスが後）                                             |
| `DiaryFormatAlignFileTask`       | `domain.logic.impl`             | 1 ファイルの揃えを DAO に依頼し、結果をモデルにする                                            |
| `DiaryTypeClassifyLogic`         | `domain.logic`                  | 対象ファイル・日シートの判定、パターン、ヘッダの抽出、指紋、年。repository からも使う部品      |
| `DiaryFormatHeaderRules`         | `domain.logic`                  | 揃えのヘッダの読み替え、削除する見出し、数式見出し、シート名の数字化。repository から使う部品 |
| `DiaryExcelDao`                  | `domain.repository.excel.dao`   | 判別用の Excel 読み取り（repository に求めるインタフェース）                                   |
| `DiaryFormatExcelDao`            | `domain.repository.excel.dao`   | 揃え用の Excel 読み書きとバックアップ（同上）                                                  |
| `DiaryFileNameTypes`             | `domain.types`                  | 固定のファイル名・接頭辞・拡張子・シート名（`管理.xlsx`、`マラソン日記_`、`リスト` など）       |
| `DiarySheetPatternTypes`         | `domain.types`                  | シート名と年の正規表現。`getCompiled()` でコンパイル済みの `Pattern` を返す                    |

`DiaryTypeClassifyLogic` と `DiaryFormatHeaderRules` は、自層の中だけで使う部品なのでインタフェースを作らず、`domain.logic` に具象クラスとして置いています。

## repository

```mermaid
classDiagram
  class DiaryExcelDaoImpl {
    listExcelFiles(Path rootDir) List
    readExcelFile(Path rootDir, Path file) DiaryExcelFileDto
  }
  class DiaryFormatExcelDaoImpl {
    alignFile(...) DiaryFormatAlignFileResultDto
    backupRoot(Path rootDir) Path
    readDaySheetColumnWidths(Path, int) List
  }
  class DiaryFormatCellSnapshotDto {
    CellType type
    String stringValue
    double numericValue
    boolean booleanValue
    String formula
    isBlankLike() boolean
  }
  class DiaryFormatCanonicalStylesDto {
    CellStyle header
    CellStyle headerTotalTime
    CellStyle dataLeft
    CellStyle dataCenter
    CellStyle dataCenterTime
  }
  class DiaryFormatAlignOutcomeDto {
    String status
    String message
  }
  DiaryExcelDao <|.. DiaryExcelDaoImpl
  DiaryFormatExcelDao <|.. DiaryFormatExcelDaoImpl
  DiaryExcelDaoImpl --> DiaryTypeClassifyLogic
  DiaryFormatExcelDaoImpl --> DiaryTypeClassifyLogic
  DiaryFormatExcelDaoImpl --> DiaryFormatHeaderRules
  DiaryFormatExcelDaoImpl ..> DiaryFormatCellSnapshotDto
  DiaryFormatExcelDaoImpl ..> DiaryFormatCanonicalStylesDto
  DiaryFormatExcelDaoImpl ..> DiaryFormatAlignOutcomeDto
```

| クラス                            | パッケージ                 | 役割                                                                                                   |
| --------------------------------- | -------------------------- | ------------------------------------------------------------------------------------------------------ |
| `DiaryExcelDaoImpl`               | `repository.excel.dao`     | 対象ファイルの列挙、シート名・日シートの見出し・連番の数式の欠落の読み取り（POI、読み取り専用）       |
| `DiaryFormatExcelDaoImpl`         | `repository.excel.dao`     | 日シートの揃え（シート名、列の再構成、数式、書式、AutoFilter、列幅）、保存、バックアップ、列幅の読み取り |
| `DiaryFormatCellSnapshotDto`      | `repository.excel.dto`     | 列を組み直す前のセルの値（型、文字列、数値、真偽、エラー、数式）                                       |
| `DiaryFormatCanonicalStylesDto`   | `repository.excel.dto`     | 1 つの Workbook に作る正規のセルスタイル一式                                                           |
| `DiaryFormatAlignOutcomeDto`      | `repository.excel.dto`     | 1 ファイルの処理結果（状態とメッセージ）                                                               |

どちらの DAO も、POI の Zip bomb 判定の下限比率を static 初期化子で `0.001` に緩めています。

## infrastructure

| クラス               | パッケージ                      | 役割                                                                                             |
| -------------------- | ------------------------------- | ------------------------------------------------------------------------------------------------ |
| `EnvFileLoader`      | `infrastructure.env`            | `.env` を探して、未設定のキーだけ system property に載せる。起動クラスから static に呼ぶ        |
| `Sn002MessageSource` | `infrastructure.context`        | kmg-fund の `KmgMessageSource` を継承したメッセージソース（追加のロジックは持たない）           |
| `Sn002GenMsgTypes`   | `infrastructure.types.msg`      | 一般メッセージ（使い方、例外）の種類。コードは `SN002_GEN` + 5 桁                               |
| `Sn002LogMsgTypes`   | `infrastructure.types.msg`      | ログメッセージの種類。コードは `SN002_LOG` + 5 桁                                               |
| `Sn002ValMsgTypes`   | `infrastructure.types.msg`      | バリデーションメッセージの種類。コードは `SN002_VAL` + 5 桁                                     |

メッセージの種類は、現状 `NONE` だけを定義しています（[05. 品質・運用](05-quality.md)）。

## 列挙型

列挙型は `KmgCmnTypes<String>` を実装し、先頭に `NONE`（指定無し）を置きます。コンストラクタの引数は `displayName`、`key`、`detail` の順で、実際に使う文字列がある場合はその後ろに置きます。

| 列挙型                          | 実際に使う値          | 主な定数                                                                      |
| ------------------------------- | --------------------- | ----------------------------------------------------------------------------- |
| `DaySheetNamingTypes`           | `key`                 | `NUMBER`、`NUMBER_DAY`、`DAI_NUMBER_DAY`、`MIXED`                             |
| `DiaryTypeFileHintReasonTypes`  | `displayName`         | `NAMING`、`HEADER`、`SEQUENCE`                                                |
| `DiaryFileNameTypes`            | `fileName`            | `MANAGEMENT`、`DIARY_FILE_PREFIX`、`LIST_SHEET`、`EXT_XLSX`、`EXT_XLSM`       |
| `DiarySheetPatternTypes`        | `pattern`（`getCompiled`） | `DAY_NUMBER`、`DAY_NUMBER_DAY`、`DAY_DAI_NUMBER_DAY`、`MONTH`、`YEAR_IN_PATH` |
