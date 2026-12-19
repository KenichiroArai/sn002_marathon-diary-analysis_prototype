# 01. 全体構成

[設計書の目次へ戻る](../backend.md)

## ディレクトリ構成

ルートパッケージは `kmg.sn.sn002` です。起動クラス、`infrastructure`（共通）、機能パッケージ `diary` を直下に置きます。

```text
sn002_marathon-diary-analysis_prototype/
  pom.xml
  .env.example                    # .env の見本（.env は Git 管理しない）
  eclipse/                        # Eclipse の起動構成
  src/main/java/kmg/sn/sn002/
    Sn002Application.java         # 起動クラス（.env を読んで Spring Boot を起動する）
    infrastructure/               # 共通（業務を知らない）
      env/                        # EnvFileLoader（.env を system property へ）
      context/                    # Sn002MessageSource
      types/msg/                  # Sn002GenMsgTypes、Sn002LogMsgTypes、Sn002ValMsgTypes
    diary/                        # 機能パッケージ（日記の Excel 全般）
      presentation/               # REST API の入出力層
        controller/               # DiaryFormatController
        service/                  # DiaryTypeService、DiaryFormatService（実装は application）
        model/                    # DiaryPropertiesModel（@ConfigurationProperties）
        dto/                      # リクエスト・レスポンス（API 境界の JSON の形）
      application/                # ユースケース
        service/impl/             # DiaryTypeServiceImpl、DiaryFormatServiceImpl
        logic/                    # DiaryTypeSurveyLogic、DiaryFormatAlignLogic（実装は domain）
        model/                    # 業務モデル（判別結果、揃えの結果など）
        types/                    # DaySheetNamingTypes、DiaryTypeFileHintReasonTypes
      domain/                     # 共通ロジック
        logic/                    # DiaryTypeClassifyLogic、DiaryFormatHeaderRules（自層の部品）
        logic/impl/               # 判別・揃えのロジックの実装と、並列処理のタスク
        repository/excel/dao/     # DiaryExcelDao、DiaryFormatExcelDao（実装は repository）
        dto/                      # repository と受け渡す DTO
        types/                    # DiaryFileNameTypes、DiarySheetPatternTypes
      repository/                 # データアクセス
        excel/dao/                # DiaryExcelDaoImpl、DiaryFormatExcelDaoImpl（POI）
        excel/dto/                # セルのスナップショット、正規スタイル、1 ファイルの処理結果
  src/main/resources/
    application.yml
    messages.properties
    messages-log.properties
    logback-spring.xml
  frontend/                       # 画面（フロントエンド設計書を参照）
  vba/                            # ローカル Excel 用マクロ（ビルド対象外）
```

各層の役割は次のとおりです。

| 層                | 役割                                                                                                |
| ----------------- | --------------------------------------------------------------------------------------------------- |
| `presentation/`   | HTTP リクエストと設定ファイルを受け取り、サービスを呼ぶ。業務結果を API レスポンスへ変換する        |
| `application/`    | 判別・揃え・バックアップの一連の流れを組み立てる。判別結果のキャッシュを持つ                        |
| `domain/`         | ファイルの分類、タイプの集計、基準と確認位置の算出、並列実行。repository に求めるインタフェースを持つ |
| `infrastructure/` | `.env` の読み込みとメッセージの取得。業務の判断や機能固有の設定値は持たない                         |
| `repository/`     | POI による Excel の読み取り・書き込みと、ルートのコピー                                             |

## 処理の流れと依存の向き

処理の呼び出しは上から下へ進みます。依存（import）はその逆で、すぐ上の層だけを参照します（依存性逆転）。下の層を差し替えても、上の層のコードは変えません。

```mermaid
flowchart LR
  entryPoint["Sn002Application"] -.->|"起動"| presentation
  presentation -->|"呼び出し"| application
  application -->|"呼び出し"| domain
  domain -->|"呼び出し"| repository
```

```mermaid
flowchart LR
  repository -->|"domain のインタフェースを実装"| domain
  domain -->|"application のインタフェースを実装"| application
  application -->|"presentation のインタフェースを実装"| presentation
  infrastructureNode["infrastructure（全層から利用可）"]
```

| 呼ぶ側       | 自層に置くもの                                                            | 実装する層  |
| ------------ | ------------------------------------------------------------------------- | ----------- |
| presentation | `DiaryTypeService`、`DiaryFormatService`、`DiaryPropertiesModel`、API の DTO | application |
| application  | `DiaryTypeSurveyLogic`、`DiaryFormatAlignLogic`、業務モデル               | domain      |
| domain       | `DiaryExcelDao`、`DiaryFormatExcelDao`、DTO                               | repository  |

- infrastructure は全層から参照してよい。infrastructure から他の層は参照しない
- 層の飛び越しと、処理の流れと同じ向きの参照は禁止する
- これらの制限は [ArchitectureTest](../../../src/test/java/kmg/sn/sn002/ArchitectureTest.java) で検査する（[05. 品質・運用](05-quality.md)）
- repository の DAO 実装は、シート名の判定などに domain の `DiaryTypeClassifyLogic` と `DiaryFormatHeaderRules` を使う（repository から domain への参照なので許可される）

### コンポーネント

層をコンポーネントとし、矢印はインタフェースを要求する側から、その実装へ向かいます。ラベルは要求するインタフェースまたは部品です。

```mermaid
flowchart TB
  subgraph presentationLayer [presentation]
    controller["DiaryFormatController"]
    props["DiaryPropertiesModel"]
  end
  subgraph applicationLayer [application]
    typeService["DiaryTypeServiceImpl"]
    formatService["DiaryFormatServiceImpl"]
  end
  subgraph domainLayer [domain]
    surveyLogic["DiaryTypeSurveyLogicImpl"]
    alignLogic["DiaryFormatAlignLogicImpl"]
    classifyLogic["DiaryTypeClassifyLogic"]
    headerRules["DiaryFormatHeaderRules"]
  end
  subgraph repositoryLayer [repository]
    excelDao["DiaryExcelDaoImpl"]
    formatDao["DiaryFormatExcelDaoImpl"]
  end
  diaryFiles["マラソン日記の Excel"]
  backupDir["バックアップ先"]

  controller -->|"DiaryTypeService"| typeService
  controller -->|"DiaryFormatService"| formatService
  typeService -->|"DiaryPropertiesModel"| props
  formatService -->|"DiaryPropertiesModel"| props
  formatService -->|"DiaryTypeService（基準タイプの取得、キャッシュ破棄）"| typeService
  typeService -->|"DiaryTypeSurveyLogic"| surveyLogic
  formatService -->|"DiaryFormatAlignLogic"| alignLogic
  surveyLogic -->|"DiaryExcelDao"| excelDao
  surveyLogic --> classifyLogic
  alignLogic -->|"DiaryFormatExcelDao"| formatDao
  excelDao --> classifyLogic
  formatDao --> classifyLogic
  formatDao --> headerRules
  excelDao -->|"読み取り"| diaryFiles
  formatDao -->|"読み取り・上書き"| diaryFiles
  formatDao -->|"コピー"| backupDir
```

`DiaryFormatServiceImpl` は、揃えの目標（基準タイプのヘッダと基準ファイルの列幅）を得るために、同じ層の `DiaryTypeService` を使います。適用後は `DiaryTypeService.clearCache` で判別のキャッシュを捨てます。

## 起動

[Sn002Application](../../../src/main/java/kmg/sn/sn002/Sn002Application.java) の `main` は、次の 2 つだけを行います。`@ConfigurationPropertiesScan` で presentation の設定クラスを読み込みます。

1. `EnvFileLoader.load()` で `.env` を system property に載せる（[全体構成](../../overview.md)）
2. `SpringApplication.run` で Spring Boot を起動する

[application.yml](../../../src/main/resources/application.yml) の主な設定は次のとおりです。

| 設定                                                                     | 値                                       |
| ------------------------------------------------------------------------ | ---------------------------------------- |
| `server.port`                                                            | `8080`                                   |
| `spring.messages.basename`                                               | `messages,messages-log`                  |
| `spring.messages.encoding`                                               | `UTF-8`                                  |
| `sn002.diary.root-dir`                                                   | `${MARATHON_DIARY_ROOT_DIR:}`（未設定は空） |
| `sn002.diary.parallelism`                                                | `0`（0 以下は CPU 数）                   |
| `logging.level.org.apache.poi.openxml4j.opc.PackageRelationshipCollection` | `OFF`（不正なハイパーリンクの POI のエラーを抑える） |

画面の静的ファイルは `target/classes/static`（jar の `static/`）にあり、Spring Boot の既定の静的リソース配信で返します。

## DI

実装クラスは Spring の Bean として登録し、コンストラクタの引数で受け取ります。コンストラクタが 1 つのときは `@Autowired` を付けず、フィールドにも付けません。注入するフィールドは `private final` にします。

| 種類                                                         | アノテーション    | クラス                                                                     |
| ------------------------------------------------------------ | ----------------- | -------------------------------------------------------------------------- |
| コントローラ                                                 | `@RestController` | `DiaryFormatController`                                                    |
| サービス（`service/impl/`）                                  | `@Service`        | `DiaryTypeServiceImpl`、`DiaryFormatServiceImpl`                           |
| ロジック                                                     | `@Component`      | `DiaryTypeSurveyLogicImpl`、`DiaryFormatAlignLogicImpl`、`DiaryTypeClassifyLogic`、`DiaryFormatHeaderRules` |
| DAO の実装                                                   | `@Repository`     | `DiaryExcelDaoImpl`、`DiaryFormatExcelDaoImpl`                             |
| メッセージ                                                   | `@Component`      | `Sn002MessageSource`                                                       |

- 現状の Bean はすべてシングルトンです。`initialize` で状態を持つ Bean（prototype）はまだありません。状態を持たせるときは [AGENTS.md](../../../AGENTS.md) の DI のルール（`initialize`、`@Scope("prototype")`、`ObjectProvider`）に従います
- 例外として `DiaryTypeServiceImpl` は判別結果のキャッシュ（`volatile` のフィールド）を持ちます。ルートは起動時に固定なので、アプリケーション全体で 1 つのキャッシュを共有します
- 並列処理の 1 ファイル分のタスク（`DiaryTypeFileSurveyTask`、`DiaryFormatAlignFileTask`）は Bean ではなく、ロジックが実行のたびに `new` で作ります（[03. 処理設計](03-processing.md)）
