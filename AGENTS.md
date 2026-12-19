# AGENTS.md — marathon-diary-analysis（バックエンド）

AI コーディングエージェント向けの作業ガイド。
Cursor / Codex / Claude Code など複数ツールで共通利用する。

本ドキュメントは Java / Spring Boot（バックエンド / REST API）のルールをまとめる。
画面（Next.js + TypeScript）のルールは [frontend/AGENTS.md](./frontend/AGENTS.md) にまとめているので、あわせて守る。

## プロジェクト概要

- **役割**: マラソン日記分析のプロトタイプ（Web システム）の REST API。Spring Boot が API と、同梱した静的画面を配信する
- **構成**: Spring Boot（バックエンド）と Next.js（フロントエンド）を 1 つの Maven プロジェクトで管理する
- **GAV**: `kmg.sn.sn002` : `sn002_marathon-diary-analysis_prototype`
- **ルートパッケージ**: `kmg.sn.sn002`
- **画面**: 同リポジトリの `frontend/`（詳細は [frontend/AGENTS.md](./frontend/AGENTS.md)）

## 技術スタック

- 言語: Java 25（Temurin）
- フレームワーク: Spring Boot 4.1.1（`spring-boot-starter-parent`。Spring MVC による REST API。DI・設定ファイルのバインド・メッセージ・ログ）
- ビルド / パッケージ管理: Maven（spring-boot-maven-plugin で実行可能 jar を作成。frontend-maven-plugin で Node 24 を取得して Next.js をビルド）
- ライブラリ: kmg-fund 0.3.1（共通型。kmg-core 0.3.1 は kmg-fund が依存し、kmg-fund に無い型だけ直接使う）、SLF4J + Logback（ログ）
- テスト: JUnit 5 / MockMvc（`spring-boot-starter-webmvc-test`）/ JaCoCo（行・分岐 100%）/ ArchUnit（層間のルールの検査。目標）
- 共通型は kmg-fund を優先し、kmg-fund に無いものだけ kmg-core から import する

## ディレクトリ構成

新規・改修は目標の 5 層 + DIP に従う。

```text
pom.xml
.project / .classpath / .settings/  # Eclipse の設定（m2e の生成内容に合わせる。.settings/ と bin/ は Git で管理しない）
eclipse/                     # Eclipse の起動構成（.launch）
src/main/java/kmg/sn/sn002/
  Sn002Application.java      # 起動クラス（Spring Boot を起動するだけ）
  infrastructure/            # 共通（業務を知らない汎用ユーティリティ。全機能で共有）
    types/msg/               # メッセージの種類（Sn002GenMsgTypes、Sn002LogMsgTypes、Sn002ValMsgTypes）
    context/                 # メッセージリソース（KmgMessageSource を継承した Sn002MessageSource）
  diary/                     # 機能パッケージ（日記の Excel 全般。タイプ洗い出し、フォーマット揃え。新規機能も同じ 5 層に追加）
    presentation/            # Web や REST API などの入出力層
      controller/            # REST コントローラ
      service/               # application に求めるサービス（実装は application）
      model/                 # 設定や層の間で受け渡すモデル（@ConfigurationProperties もここ）
      dto/                   # リクエスト / レスポンスなど API 境界の形
      types/                 # 列挙型
    application/             # ユースケースや業務ロジック層
      service/impl/          # presentation のサービスの実装
      service/               # 役割ごとのサービス（必要なら）
      logic/                 # domain に求めるロジック（実装は domain）
      model/                 # 業務モデル
      types/                 # 列挙型
    domain/                  # 共通ロジック層
      logic/impl/            # application のロジックの実装
      repository/api/        # repository に求める外部 API（実装は repository/api）
      repository/<用途>/dao/ # repository に求める DAO（実装は repository/<用途>/dao）
      dto/                   # repository と受け渡す DTO
      types/                 # 列挙型
    repository/              # 機能固有のデータアクセス
      api/<提供元>/          # 外部 API の実装
      <用途>/dao/            # DAO の実装（Excel 操作など）
      <用途>/dto/            # 用途内のデータ中心の DTO（Excel セル値など）
      dto/                   # ファイルや API の形など（Jackson のアノテーションはここ）
      types/                 # 列挙型
src/main/resources/
  application.yml            # 設定値
  messages.properties        # 一般メッセージ（使い方、例外）。キーは Sn002GenMsgTypes の key（導入時）
  messages-log.properties    # ログメッセージ。キーは Sn002LogMsgTypes の key（導入時）
  logback-spring.xml         # ログ設定（導入時）
src/test/java/kmg/sn/sn002/  # main と同じ構成
frontend/                    # Next.js（App Router）+ TypeScript。詳細は frontend/AGENTS.md
vba/                         # ローカル Excel 用マクロ（ビルド対象外。詳細は vba/README.md）
  organize/                  # 日・月シート整理（OrganizeFolderExcels.bas）
  convert/                   # xls/xlsx → xlsm（ConvertXlsToXlsm.bas）
```

`vba/` は `frontend/` と同様にプロジェクト直下の付属ディレクトリであり、Maven / jar / 画面配信の対象外である。Excel 上で手動インポートして使う。Java のフォーマット揃え（`diary` の `DiaryFormat*`。一括揃え）と役割は並存する。

機能に閉じた汎用処理だけなら、その機能パッケージ内に `infrastructure/` を置いてもよい。全機能で共有するものはルート直下の `infrastructure/` に置く。

## パッケージ構成のルール

- `kmg.sn.sn002` の直下に、共通の `infrastructure/` と機能パッケージ（日記関連は `diary` に集約する）を置く。画面・ユースケースの違いは、クラス名の接頭辞（`DiaryType*`、`DiaryFormat*`、将来の `DiaryFile*`、`DiaryAnalysis*`、`DiaryCheck*`）で分ける。コントローラは画面ごとに 1 つとし、画面名に合わせて命名する（例: フォーマット揃え画面は `DiaryFormatController`）。1 つの画面で複数のユースケースを扱うときは、コントローラは統合したまま、サービスをユースケースごとに分ける（例: `DiaryTypeService`、`DiaryFormatService`）。新しい画面を追加するときは、新しいコントローラを追加する。日記とは別の業務領域ができたときだけ、新しい機能パッケージを足す
- 各機能パッケージは次の 5 層で構成する（機能固有の `repository/` は機能パッケージ内に置く）

| 層 | 役割 |
| --- | --- |
| `presentation/` | Web や REST API などの入出力層（controller、API 境界の dto など） |
| `application/` | ユースケースや業務ロジック層（service、logic、業務モデルなど） |
| `domain/` | 共通ロジック層（application のロジックの実装。データの取得・保存、変換など） |
| `infrastructure/` | 業務やドメインを知らない、他の層に依存しない汎用のユーティリティ（メッセージの取得など） |
| `repository/` | 外部 API とファイル・DB へのアクセス（DAO）のデータアクセス層 |

- 新しい業務機能は `diary/` と同じ 5 層パターンで追加する
- 各層の処理を受け持つクラスは、後述の「サービスとロジック」に従って `service/` か `logic/` にまとめる。データ系の型は後述の「データ系の型」に従って `model/`、`dto/`、`types/` にまとめる。データアクセスは後述の「外部 API と DAO」に従って `api/` か `dao/` にまとめる
- `controller/` のように、フレームワーク（Spring など）に固有のものや、各層で使わない種類のものは、役割の分かるパッケージ名でそのまま置く
- 中身のないパッケージには、Git で消えないように Javadoc 付きの `package-info.java` を置く
- テストのパッケージは main と同じ構成にする

### データ系の型

| 種類 | パッケージ | 名前 | 置く層 | 内容 |
| --- | --- | --- | --- | --- |
| モデル | `model/` | `XxxModel` | repository 以外（presentation、application） | 層の中や層の間で受け渡すデータ。設定ファイルの値もモデルとする |
| DTO | `dto/` | `XxxDto`（JSON の形は `XxxJsonDto`） | presentation の API 境界、repository とやり取りするもの（domain の `dto/`）、repository の内部 | API の入出力や repository との受け渡し、ファイルの形のデータ |
| 列挙型 | `types/` | `XxxTypes` | 各層 | 値の種類を表す列挙型。`KmgCmnTypes<String>` を実装する |

- 名前の末尾は、置くパッケージに合わせて `Model`、`Dto`、`Types` とする
- domain の `dto/` は、domain が repository に求めるインタフェースの受け渡しの型として domain に置く（呼ぶ側の層が型を持つため）
- repository の `dto/` には、JSON のように決まった形のものをサブパッケージ（例: `dto/json/`）に分けて置く。決まった形でないものは `dto/` の直下に置く
- 列挙型は `model/` や `dto/` に混ぜず、その層の `types/` に置く
- 列挙型は kmg-core の `KmgTemplateTypes` を見本にする。コンストラクタの引数は `displayName`、`key`、`detail` の順で、この 3 つは必須とする。種類ごとの個別の値がある場合は、この 3 つの後ろに置く。フィールドも同じ順にする
- `NONE` は列挙型の必須定数であり、予約語とする。すべての列挙型の先頭に 1 つだけ置く。意味は常に「指定無し」で、`displayName` と `detail` は `"指定無し"`、`key` は `"None"` とする。メッセージの列挙型では、その後ろの文面も `"指定無し"` とする。別の意味の定数に `NONE` という名前を使わない
- `key` は列挙定数名を先頭大文字のラクダケースにしたものとする。例: `ISSUES_DIR` の `key` は `"IssuesDir"`。`NONE` の `key` は `"None"` とする
- `get`、`getKey`、`toString` が返すのは `key` だけである。呼び出し側でキーが必要なときは `getKey()` ではなく `get()` を使う。`KmgCmnTypes<T>` と `Supplier<T>` が扱う型 `T` は、この `key` の型である。`displayName` と `detail` は `String` のままとする
- `key` と実際に使う文字列が異なる場合は、`displayName`、`key`、`detail` の後ろに、その列挙型に合う名前の値を置く（例: `format`、`pattern`、`fileName`）。実際に使う文字列は、その値のゲッターで返す。`key` と同じ文字列は値に重複して持たない
- `getDefault`、`getEnum`（不明なキーは `NONE`）、`getInitValue`、`getDisplayName`、`getDetail` を持つ。kmg-fund に値の種類用の独自インタフェースはないので、kmg-core の `KmgCmnTypes<String>` を実装する
- 閉じた集合の文字列は、クラス内の文字列定数にせず、使う層の `XxxTypes` にする
- HTTP ステータスコード、タイムアウト、1 ページの件数のように文字列でない固定値は、それを使う実装クラスの定数にする

### 外部 API と DAO

repository 層のデータアクセスは、取得元によって次の 2 つに分ける。

| 種類 | インタフェース（domain） | 実装（repository） | 名前 | 内容 |
| --- | --- | --- | --- | --- |
| 外部 API | `domain/repository/api/` | `repository/api/<提供元>/` | `XxxApi` / `XxxApiImpl` | 外部のサービス |
| DAO | `domain/repository/<用途>/dao/` | `repository/<用途>/dao/` | `XxxDao` / `XxxDaoImpl` | ファイル（Excel・JSON など）や DB への操作 |

- `<提供元>` は API の提供元ごと、`<用途>` はデータの用途ごとのパッケージにする（例: `excel`）
- Excel のように実体へ読み書きするクラスは `XxxDao` / `XxxDaoImpl` に置く。セル値や処理結果などデータを中心に持つクラスは同じ用途の `dto/` に `XxxDto` として置く（例: `repository/excel/dao/` と `repository/excel/dto/`）
- DB へのアクセスもファイルと同じく DAO として `repository/<用途>/dao/` に置く
- 実装には `@Repository` を付ける

### サービスとロジック

| 種類 | パッケージ | 名前 | Bean | 内容 |
| --- | --- | --- | --- | --- |
| サービス | `service/` | `XxxService` / `XxxServiceImpl` | `@Service` | 一連の流れを行う |
| ロジック | `logic/` | `XxxLogic` / `XxxLogicImpl` | `@Component` | 個々の処理を行い、何度も呼ばれる |

- **サービス**: サービス・ロジック・ユーティリティ・モデルなどを使い、一連の流れを行う。初期化、主処理、サブ処理、終了処理のように、処理（メソッド）の流れがはっきりしている。役割が複数あるときは統合サービスを残し、役割ごとのサービスに分ける。呼び出し元（コントローラ）が呼ぶのは役割までとする
- **ロジック**: ロジック・ユーティリティ・モデルなどを使うが、サービスは呼ばない。メソッドごとに論理のまとまりになっており、各メソッドは基本的に互いに依存せず、サービス・ロジック・ユーティリティなどから何度も呼ばれる（例: get、read、write、exists、変換）。メソッド同士の依存は薄く、共通のパラメータだけをフィールドで共有する。インスタンス変数を共有する点がユーティリティとは異なる
- インタフェースと実装に分ける場合は、ほかの型と同じく、インタフェースを呼ぶ側の層の `logic/`、実装を呼ばれる側の層の `logic/impl/` に置く。自層の中だけで使う部品（変換など）は、インタフェースを作らずに `logic/` に具象クラスを置いてよい
- 名前に `Parser`、`Aggregator`、`Converter`、`Provider` などは使わず、`XxxLogic` とする
- ロジックは役割ごとに分ける。同じモデルや同じ設定を受け取ることではまとめない

## 層間のルール

依存性逆転の原則（DIP）に従う。目的は、各層（infrastructure を除く）を独立させ、下の層を別の実装に差し替えやすくすることである。例えば repository を JSON ファイルから DB に切り替えても、domain から上の層は変更しない。

処理の流れ（呼び出し）は上から下へ一本で追えるようにし、依存（import）はその逆向きにする。参照できる先を制限し、飛び越しをさせない。

処理の流れ:

```mermaid
flowchart LR
    entryPoint[Sn002Application] -.->|起動| presentation
    presentation -->|呼び出し| application
    application -->|呼び出し| domain
    domain -->|呼び出し| repository
```

依存の向き（import）:

```mermaid
flowchart LR
    repository -->|"domain のインタフェースを実装"| domain
    domain -->|"application のインタフェースを実装"| application
    application -->|"presentation のインタフェースを実装"| presentation
    infrastructure["infrastructure（全層から利用可）"]
```

### 参照の向き

- 依存（import）は処理の流れの逆向きに「すぐ上の層」だけにする。処理の流れと同じ向きの参照と飛び越しは禁止する
  - 許可: application → presentation、domain → application、repository → domain
  - 禁止の例: presentation → application、application → domain、domain → repository、repository → application、domain → presentation、エントリポイント → presentation
- infrastructure は全層から参照してよい。infrastructure から他の層は参照しない
- infrastructure には業務やドメインを知らない汎用のユーティリティだけを置く。機能固有の値や業務の判断は置かない

### 公開するものと実装

- 呼ぶ側の層は、下の層に求めるインタフェースと受け渡しの型を、自層の種類ごとのパッケージに置く（モデルは `model/`、サービスは `service/`、ロジックは `logic/` など）
  - presentation: application に求めるサービス（`service/XxxService`）と設定・API 境界の型（`model/`、`dto/`）
  - application: domain に求めるロジック（`logic/XxxLogic`）と業務モデル（`model/`）
  - domain: repository に求める外部 API（`repository/api/XxxApi`）と DAO（`repository/<用途>/dao/XxxDao`）と DTO（`dto/`）
- 呼ばれる側の層は、すぐ上の層のインタフェースを `impl/` で実装する（例: `application/service/impl/XxxServiceImpl` は `presentation/service/XxxService` を実装する）
- 依存する側（下の層）が何を参照するかは制御しない。下の層は、すぐ上の層のどのクラス（`impl/` を含む）を参照してもよい。制限するのは層の向きと飛び越しだけとする
- 下の層を差し替えるときは、上の層のインタフェースを実装した別の `impl/` を用意する。上の層のコードは変更しない

### DI（依存性の注入）

- 実装クラスは Spring の Bean として登録し、生成と組み立ては Spring に任せる。自分で `new` して下の層の実装を生成しない
  - presentation のコントローラ・各層のロジック（`logic/`、`logic/impl/`）: `@Component`（コントローラは `@RestController`）
  - サービス（`service/impl/`）: `@Service`
  - repository の外部 API と DAO の実装: `@Repository`
- 注入はコンストラクタの引数で行う。コンストラクタが1つのときは `@Autowired` を付けない。コンストラクタが2つ以上あるときは、Spring が使うコンストラクタにだけ `@Autowired` を付ける。フィールドには `@Autowired` を付けない
- 注入するインスタンス変数は `private final` とし、コンストラクタで代入する。Lombok の `@RequiredArgsConstructor` は使わない。ブレークポイントを置けるようにするためである
- 受け取るのは「自層のインタフェース」（と自層の部品、infrastructure のインタフェース、フレームワークの部品）とする。実装は Spring が下の層から注入する
- Spring が注入しないインスタンス変数のうち、生成時に決まるものは、同じコンストラクタで初期化する。テストからフィールドを差し替える。列挙型からの取得はフィールドの初期値にしてよい
- インスタンスの生存期間で共通な情報（複数メソッドで同じ値を使う値、そのオブジェクトが何に対する処理かを決める値）は、`initialize` で受け取りフィールドに保持する。コンストラクタでは受け取らない。依存の注入はコンストラクタのままとする。`initialize` の戻り値は `void` とし、失敗は例外で表す
  - 共同作業者（ロジック、DAO、API、メッセージソース）はコンストラクタの引数とし、`initialize` の引数にしない
  - メソッドごとに変わる入力はメソッドの引数のままにする
  - 1 メソッドの中だけで使う計算結果はローカル変数のままにする
- 状態を持つ Bean（`initialize` でフィールドを持つサービス、ロジック、外部 API、DAO）は `@Scope("prototype")` にする。シングルトンのままフィールドへ書くと、次の実行が前の設定を上書きする
- シングルトンが prototype を使うときは `ObjectProvider` で実行のたびに新しいインスタンスを取り、`initialize` してから処理する。`ObjectProvider` 自体はコンストラクタの引数とする。prototype を prototype のコンストラクタ引数にする場合は、親が生成されるときに子も 1 つ作られるので、`ObjectProvider` にしない
- 呼び出し元が持っている情報は `initialize` で渡す。処理の途中で得て以降の呼び出しで共通になる情報は、その時点で下位の `initialize` に渡す
- 起動クラスは `SpringApplication.run` を呼ぶだけとする

### データの受け渡しと変換

- 境界で受け渡すデータ型は、呼ぶ側の層が持つもの（`model/`、`dto/`）を使う。変換は呼ぶ側の層で、自層の型に行ってから渡す。呼ばれる側の層は、受け取った型を必要に応じて自層の内部の型に変換する
  - presentation はリクエスト／設定の値を application に渡し、application からは業務結果を受け取り、API レスポンス（`presentation/dto/`）へ変換する
  - application は業務モデル（`application/model/`）を使って処理の流れを組み立てる。domain はこのモデルを使って処理する
  - domain は application のモデルを自層の DTO（`domain/dto/`）に、変換先のコンストラクタで変換して repository とやり取りする。DTO からモデルへ戻すときは DTO のメソッドで行う
  - repository は domain の DTO を入出力に使い、ファイルや外部 API の形へは変換先のコンストラクタで変換する
- JSON の形（Jackson のアノテーション）は repository の `dto/`（必要なら `dto/json/`）と、presentation の API レスポンス／リクエスト DTO に限定する。domain の DTO には付けない
- 日付・日時・パスなど意味のある値は、JSON／設定の入り口・出口以外では本来の型で保持する
  - 日付のみは `LocalDate`、日時は `Instant` など用途に合う型、パスは `Path`
  - 文字列への変換・パースは境界（API 実装、repository の JSON 用 DTO、設定コンストラクタ、presentation の API DTO）に閉じる。Model と domain の DTO では文字列のまま日付・日時を持たない

### 設定値の引き継ぎ

- 設定値も業務データと同じく、上の層から下の層へ引き継ぎ、境界ごとに呼ぶ側の層の型に変換して渡す。どこからでも参照できる共有の設定（infrastructure の設定クラスなど）は作らない。引き継ぎは `initialize` で行い、受け取った側はフィールドに保持する。メソッドごとの対象は引数で渡す
- 値の出どころは入力の窓口である presentation（HTTP リクエスト・設定ファイル `src/main/resources/application.yml`）とする。設定ファイルは presentation だけが読み込む
  - 設定は `presentation/model/` の `@ConfigurationProperties`（コンストラクタでバインド）で受け取る。`@ConfigurationProperties` のクラスは presentation にだけ置く
  - 型の変換（文字列から `Path`・日付・日時など）は境界のコンストラクタ／API 実装で 1 回だけ行い、オリジナルの値と変換後の値をコメントで分けてフィールドに持つ。ゲッターは変換後の型で値を返すだけにする
  - `@Value` で設定値を個別に取得しない。`Environment` を各層から参照しない
- 業務の設定ではない技術的な固定文字列は、それを使う層の `XxxTypes` にする。文字列でない固定値は、それを使う実装クラスの定数にする
- シークレットは設定型の `toString` に含めない

### 文字列（メッセージ）の管理

- 使い方と例外の文面は `src/main/resources/messages.properties`、ログの文面は `src/main/resources/messages-log.properties` に置く。プロパティのキーは列挙型の `key` とする。コード付きのメッセージでは `key` を列挙定数名のパスカルケースにする。`NONE` の `key` は `"None"` とする
- メッセージの種類は `infrastructure/types/msg` に置く。全層から参照する
  - 一般（使い方、例外）: `Sn002GenMsgTypes` は `KmgFundCmnGenMsgTypes` と `KmgFundCmnExcMsgTypes` を実装する。コードは `SN002_GEN` + 5桁
  - ログ: `Sn002LogMsgTypes` は `KmgFundCmnLogMsgTypes` を実装する。コードは `SN002_LOG` + 5桁
  - バリデーション: `Sn002ValMsgTypes` は `KmgFundCmnValMsgTypes` と `KmgFundCmnExcMsgTypes` を実装する。コードは `SN002_VAL` + 5桁。該当がなければ `NONE` だけ置く
- 5桁の採番規則（種別はプレフィックスのみ）:
  - 1桁目（層）: `0` 共通 / `1` domain / `2` infrastructure / `3` application / `4` presentation / `5` repository
  - 2桁目（層内）:
    - domain: `0` 共通 / `1` dto / `2` logic / `3` types
    - infrastructure: `0` 共通 / `1` context / `2` types.msg
    - application: `0` 共通 / `1` service / `2` logic / `3` model / `4` types
    - presentation: `0` 共通 / `1` controller / `2` model / `3` service / `4` types / `5` dto
    - repository: `0` 共通 / `1` api / `2` dao / `3` dto / `4` types
  - 3〜5桁目: 区分内の連番 `000`〜`999`
  - 番号の帰属は呼び出し側の実装パッケージ。空きにした旧番号は再利用しない
- メッセージの列挙型も `displayName`、`key`、`detail` の順で受け、その後ろにメッセージの値（文面）を置く。`key` はプロパティのキーであり、`get` と `getCode` は `key` を返す。文面はプロパティと列挙型のメッセージの値の両方に書く
- 取得はインスタンス変数に注入した `infrastructure/context/Sn002MessageSource` を使う。`Sn002MessageSource` は kmg-fund の `KmgMessageSource` を継承し、追加ロジックは持たない
  - ログ: `getLogMessage(KmgCmnLogMsgTypes)`。先頭に `[キー] ` を付ける（例: `[Sn002Log31000] ...`）
  - 例外: `getExcMessage(KmgCmnExcMsgTypes)`。先頭に `[キー] ` を付ける
  - 一般（使い方など）: `getGenMessage(KmgCmnGenMsgTypes)`。コードは埋め込まない
  - 引数なしで取得するため、メッセージ中の `{}` や `%s` / `%d` はそのまま返る
- ログは SLF4J の `{}`、例外は `String.format` の `%s` / `%d` を埋め込み位置に使う。取得したメッセージはいったん変数に入れてから渡す
- 新しいメッセージは区分内の空き番号を採番し、同じ番号を再利用しない
- ログは出力箇所ごとに固有の `Sn002LogMsgTypes` を割り当て、ユニークにする。メッセージ ID を見ればどの場所のログか分かるようにする
- ログの出力は、ログ専用のメソッドやクラスにまとめず、該当する処理の箇所（行）で `getLogMessage` と `LOGGER.*` を書く。共通化してよいのは、ログ行そのものではない文面の断片に限る

### ルールの検査

- 層間のルール（依存はすぐ上の層だけ。飛び越しと処理の流れと同じ向きの参照の禁止）、フィールドへの `@Autowired` の禁止、コンストラクタが1つのときは `@Autowired` を付けないこと、コンストラクタが2つ以上あるときは使うコンストラクタにだけ `@Autowired` があること、`@Value` の禁止、`@ConfigurationProperties` を presentation にだけ置くこと、Jackson のアノテーションを repository の `dto/` と presentation の API DTO にだけ置くこと、ロジック（`logic/`）がサービス（`service/`）を参照しないことは `ArchitectureTest`（ArchUnit）で検査する。違反があると `mvn test` は失敗する（導入後）

## フロントエンドとバックエンドの連携

- 本番: Next.js を静的エクスポート（`output: "export"`）し、`frontend/out` を `target/classes/static` にコピーして jar に同梱する
- 開発: Next.js の開発サーバー（3000）から `/api/**` を Spring Boot（8080）に転送する（`frontend/next.config.ts` の rewrites）。CORS 設定は不要
- API のパスは `/api/{機能名}/...` とする（例: `/api/diary/types`）
- フロントエンドの `src/features/` 配下のフォルダ名は、API パス `/api/diary/<画面>` の画面名と対応させる（例: `features/diary-format` と `/api/diary/format/...`）
- 画面側のルール・構成の詳細は [frontend/AGENTS.md](./frontend/AGENTS.md) に従う
- 静的エクスポートのため、Next.js のサーバー機能（API Routes、Server Actions、動的なサーバーサイドレンダリングなど）は使わない

## ビルド・テスト

```bash
# フロントエンドのビルド + テスト（JaCoCo 100% チェック）+ 実行可能 jar の作成:
mvn clean package

# フロントエンドのビルドを省略してテストのみ実行:
mvn test -Dskip.frontend=true

# 起動:
java -jar target/sn002_marathon-diary-analysis_prototype-0.1.0.jar

# フロントエンドの開発サーバー / lint（詳細は frontend/AGENTS.md）:
cd frontend && npm run dev
cd frontend && npm run lint
```

- カバレッジレポート: `target/site/jacoco/index.html`
- Eclipse 共有用実行データ: `target/jacoco.exec`
- 行 / 分岐カバレッジが 100% 未満だと `mvn test` は失敗する

## Eclipse

- 「ファイル」→「インポート」→「Maven」→「既存 Maven プロジェクト」でリポジトリのルート（`pom.xml`）を読み込む
- Java 25 に対応した Eclipse（2025-09 以降）を使い、JDK 25 をインストール済み JRE に登録して実行環境 `JavaSE-25` に割り当てる
- Eclipse のビルド・パス（`.classpath`）は Git で管理している。手で編集せず、`pom.xml` の変更は「Maven」→「プロジェクトの更新」で反映し、差分を確認してからコミットする（`.settings/` と `bin/` は管理しない）
- `.classpath` と `.settings/` は m2e が `pom.xml` から生成する内容に合わせる。`pom.xml` を変更したら「Maven」→「プロジェクトの更新」で反映し、差分が出たらあわせてコミットする
- `bin/` と `.factorypath` は Git で管理しない
- 実行の構成は `eclipse/` に置く。実行の構成にシークレットを書かない（Eclipse を起動した環境から引き継ぐ）
- 初回は「実行」→「Maven ビルド...」でゴール `package` を実行し、フロントエンドのビルド結果を `target/classes/static` に配置する（Eclipse の自動ビルドでは npm は実行されない）

## 作業時の原則

- エラーレスポンスの形を統一する
- 認証・認可・入力検証をエンドポイント境界で忘れない
- 本ドキュメントのパッケージ構成ルール・コーディングルール・テストルール・Javadoc ルールに従う
- `frontend/node/`、`frontend/node_modules/`、`frontend/.next/`、`frontend/out/`、`target/` はビルド生成物であり、Git で管理しない

## Java のコーディングルール

### メソッドの戻り値

- メソッドの戻り値は変数 `result` で定義する
- メソッドの戻り値の変数は、メソッドの最初の文で宣言する。コンストラクタと `void` は対象外とする
- `result` はメソッドの戻り値だけに使う。例外判定や別の意味の中間値には使わず、意味が分かる別名にする
- 代入した値をその後読まないときは、その代入を書かない
- 初期値をガード節などで返すときだけ、初期値を置く
- 初期値を置かないときは、宣言だけ先に書いて後で代入する。各経路の代入が 1 回なら `final` にする
- return 文は `return result;` に統一する
- メソッドの戻り値を、そのまま次のメソッドの呼び出し先にしない。いったん変数に受ける。引数としての単独の呼び出しは分けない。コンストラクタの `this(...)` で連鎖している引数は、private な static メソッドへ切り出す
- 定型（`Stream`、Builder、`Comparator` の連結、`replaceAll().strip()` など）はそのままにしてよい。ストリームを始める前の自前メソッドの戻り値は変数に受ける
- このルールは画面（`frontend/` の TypeScript）にも共通する。画面側の詳細は [frontend/AGENTS.md](./frontend/AGENTS.md) を参照する

```java
// 望ましくない形式（読まれない初期化）:
boolean result = false;
result = this.hasNext();
return result;

// 望ましい形式:
boolean result = this.hasNext();
return result;
```

```java
// 望ましくない形式（戻り値ではない判定に result を使い回す）:
boolean result = this.hasNext();
if (result) {
    throw new IllegalStateException(message);
}
result = this.hasNext();
return result;

// 望ましい形式（判定は別名、戻り値だけ result）:
final boolean result;
final boolean remaining = this.hasNext();
if (remaining) {
    throw new IllegalStateException(message);
}
result = this.hasNext();
return result;
```

ガード節で初期値を返す場合は、現行どおり初期化してよい（例: `int result = 0;` のあと早期 return）。

### ローカル変数

- `result` 以外のローカル変数は、使う直前で宣言する
- 使用するブロック（分岐・try など）の内側に限り定義し、外側へ広げない
- 代入した初期値をその後読まないときは、初期化しない
- 例外として、戻り値 `result` は「メソッドの戻り値」のとおりメソッドの先頭で宣言する

### ボックス化

- 可変長引数（SLF4J の `{}`、`String.format` の `%d` など）へ `int` を渡すとき、`Integer.valueOf(int)` は書かない。オートボックスに任せる
- `Integer.valueOf(String)` のような文字列からの変換は対象外とする

```java
// 望ましくない形式:
LOGGER.debug(message, Integer.valueOf(issueNumber), reason);

// 望ましい形式:
LOGGER.debug(message, issueNumber, reason);
```

### 文字列の結合

- 実行時に結合する文字列は、2 つでも、kmg-core の `KmgString.concat(String...)` を使う。`StringBuilder` では結合しない
- 文字列リテラル同士、または文字列リテラルと定数（`static final` で定数式により初期化した `String`）の `+` は、コンパイル時に 1 つの文字列になる。実行時の結合は起きないので、`KmgString.concat` は使わない
- kmg-fund に同じメソッドはないので、`kmg.core.infrastructure.type.KmgString` を import する。kmg-fund を優先し、無いものだけ kmg-core を使う既存の方針に合う
- `String` 以外（`int`、`Path` など）は `String.valueOf` または `toString()` で文字列にしてから渡す
- 引数が単独のメソッド呼び出しなら、前述の「メソッドの戻り値」のとおり変数には切り出さない
- 対象外は次のとおり。上記のコンパイル時の文字列、数値の `+` / `++` / `+=`、`String.format`、文字列リテラルの中の `+` という文字、言語仕様で定数式が必要な箇所（アノテーション値、case ラベル）

```java
// 望ましくない形式（実行時の結合）:
json = writer.writeValueAsString(value) + "\n";

// 望ましい形式（実行時の結合）:
json = KmgString.concat(writer.writeValueAsString(value), "\n");

// 望ましい形式（コンパイル時に 1 つの文字列になる）:
final String expected = "prefix "
    + "suffix";
```

### kmg-core / kmg-fund のユーティリティ

- 共通型は kmg-fund を優先し、kmg-fund に無いものだけ kmg-core から import する（既存方針）
- 文字列の空・空白判定は `KmgString.isEmpty` / `isBlank` / `isNotEmpty` / `isNotBlank` を使う。`String.isEmpty` / `isBlank` は使わない。null 判定と blank 判定を分けている場合は `KmgString.isBlank` にまとめる
- 文字列の比較は `KmgString.equals` / `equalsIgnoreCase` を使う（両方 null のときは false）
- 実行時の文字列結合は前述の「文字列の結合」のとおり `KmgString.concat` を使う
- `List` / `Map` / 配列の空判定は `KmgListUtils` / `KmgMapUtils` / `KmgArrayUtils` の `isEmpty` / `isNotEmpty` を使う。`list.isEmpty()` や `map.isEmpty()` は使わない
- 日付・日時の書式変換は、対応する API があるときだけ `KmgLocalDateUtils` / `KmgLocalDateTimeUtils` を使う。対応 API がない書式は JDK の API を使い、独自ラッパーは作らない
- 対象外は次のとおり。`strip` / `replaceAll`、URL・ファイル名・例外文面の埋め込み用の `String.format`、ドメインの `XxxTypes` が持つ空文字定数（`KmgString.EMPTY` へ機械置換しない）

```java
// 望ましくない形式:
if (text == null) {
    return result;
}
if (text.isBlank()) {
    return result;
}

// 望ましい形式:
if (KmgString.isBlank(text)) {
    return result;
}
```

```java
// 望ましくない形式:
final boolean empty = refs.isEmpty();

// 望ましい形式:
final boolean empty = KmgListUtils.isEmpty(refs);
```

### 初期化

- 生成時に決まるインスタンス変数の初期化はコンストラクタで行う。ブレークポイントを置いてデバッグしやすくするためである。依存も同じコンストラクタの引数で受け、`private final` のフィールドへ代入する。コンストラクタが1つのときは `@Autowired` を付けない。フィールドには `@Autowired` を付けない
- インスタンスの生存期間で共通な情報は `initialize` でフィールドに代入する。コンストラクタではこの情報を受け取らない
- ロガー（`LoggerFactory.getLogger`）はフィールドの初期値にしてよい
- 値が変動しないクラス変数（リテラル、`Duration.ofSeconds`、`Pattern.compile`、列挙型からの取得など）はフィールドの初期値にしてよい。クラス変数へインスタンスを入れるだけのもの（列挙型の `VALUES_MAP = new HashMap<>()` など）もフィールドの初期値にしてよい。ハッシュ値の算出のように計算結果を求めるものは static 初期化子で代入する

### 処理コメント

- 機能ごと、処理のまとまり単位に `/* コメント */` で記載する
- 通常コメントは `//` で記載する
- if、else if、else の直前に、何を判定するかを `/* コメント */` で書く。分岐の中では、先に判定結果（`// 〜の場合`）、続けて処理内容（`// 〜する`）を書く

### Javadoc

- 修飾子に限らず必須。対象は package-info、クラス、インタフェース、enum、フィールド（インスタンス変数・クラス変数）、enum 定数、メソッド、コンストラクタ
- 必須タグは次のとおり
  - クラス、インタフェース、enum、package-info: `@author`、`@since`、`@version`
  - フィールド、enum 定数、メソッド、コンストラクタ: `@since`
  - メソッドとコンストラクタは、シグネチャに応じて `@param`（引数ごと）、`@return`（void 以外）、`@throws`（throws 句があるとき）も必須
- `@since` は追加したときのバージョン、`@version` は型を更新したときのバージョンとする。Javadoc の追加だけでは `@version` を上げない
- パッケージを変更した場合（型の移動・パッケージ宣言の変更）は、その型と移したメンバーの `@since` を新しいバージョンにする。`@version` も同じバージョンに上げる
- タグの間は空行で区切る。メソッドとコンストラクタのタグ順は `@since`、`@param`、`@return`、`@throws`、`@see`
- `{@inheritDoc}` は使わない。オーバーライドやインタフェースの実装でも、メソッドの説明と必須タグをそのメソッドに書く。説明は、実装するインタフェースの Javadoc に合わせる
- 後述の「Javadoc のフォーマットルール」に従う

### 対応（Map）

- 意味のある対応を公開の引数や戻り値にするときは、モデルまたは DTO が管理する。`Map` はクラス内の索引に留める
- メソッド内で Jackson が返す `Map` を受け、すぐ専用の型へ移すのは許す。理由をコメントする
- 列挙型の `VALUES_MAP` は、定数名から定数を引くクラス内の索引として残す

```java
// 望ましくない形式:
public Map<String, Double> load() {

    final Map<String, Double> result = Map.of();
    return result;

}

// 望ましい形式:
public DefaultMinutesDto load() {

    final DefaultMinutesDto result = new DefaultMinutesDto();
    return result;

}
```

### アクセス修飾子

- 外部に公開しないもの、サブクラスも使わないもの（フィールド・メソッド・コンストラクタ）は `private` にする
- 修飾子なし（パッケージプライベート）は原則として禁止する。例外として、enum のコンストラクタは言語仕様で暗黙に private なので修飾子を付けない
- テストから呼び出すためだけにパッケージプライベートにしない。テストでは `kmg.core.infrastructure.model.impl.KmgReflectionModelImpl`（標準のリフレクションのラッパ）で private のメソッド・フィールドにアクセスする
- 例外: JUnit の `@TempDir` フィールドなど、フレームワークの制約で `private` にできないもの。インタフェースのメソッドは暗黙的に `public` なので修飾子を付けなくてよい

### 内部クラス（入れ子クラス）の禁止

- `src/main/java` では内部クラス（非 static の内部クラス、static な入れ子クラス、ローカルクラス、匿名クラス）を作らない
- 補助型が必要なら、同じパッケージ（または役割に合うパッケージ）のトップレベル `class` に切り出す
- 理由: 入れ子だと参照・デバッグ・テスト・カバレッジの単位が親クラスに埋もれ、依存と公開境界が分かりにくくなる
- `src/test/java` のテスト専用ヘルパはこの制限の対象外とする

### record の禁止

- `record` は使用しない。DTO や値オブジェクトも通常の `class` で定義する
- 理由: アクセサ・コンストラクタ・`equals` / `hashCode` / `toString` が自動生成されソース上に行が存在しないため、ブレークポイントを設定できず、どこで参照されたかのトレースやデバッグができない
- 代わりに次の形で実装する
  - フィールドは `private`（変更不要なら `final`）で定義する
  - 値はコンストラクタ（またはセッター）で設定する
  - 値の取得は `getXxx()` 形式のゲッターを明示的に定義する（JSON 変換時もゲッターが呼ばれるため、ブレークポイントで参照箇所を追える）
  - `equals` / `hashCode` / `toString` が必要な場合は明示的に実装する

```java
// 望ましくない形式:
public record HelloResponse(String message) {
}

// 望ましい形式:
public class HelloResponse {

    private final String message;

    public HelloResponse(final String message) {

        this.message = message;

    }

    public String getMessage() {

        final String result = this.message;
        return result;

    }

}
```

### 早期リターンパターン

- 早期リターン（ガード節）を使用し、不要なネストを避ける
- 条件が満たされない場合は早期に `return` する
- if-else の代わりにガード節を使い、インデントの深さを最小限に抑える

```java
// 望ましくない形式:
if (condition) {
    // 処理A
    // 処理B
}

// 望ましい形式:
if (!condition) {
    return result;
}
// 処理A
// 処理B
```

```java
public boolean someMethod(String input) {
    boolean result = false;  // 先頭で戻り値変数を宣言

    // 早期リターン（ガード節）
    if (input == null) {
        return result;
    }

    // メインの処理
    result = true;

    return result;  // 統一された形式で return
}
```

### 列挙型の分岐

- 分岐の材料が列挙型の定数だけなら、if の連続ではなく switch を使う
- switch は式にする。文にすると、列挙型の全定数を case にしてもコンパイラが到達不能な default を足し、分岐網羅が 100% にならない。式ではその default が `MatchException` になり、計測から除かれる。定数を足したときはコンパイルエラーになる
- 同じ処理になる定数は統合せず、1 つの case に並べる
- 列挙型の `isXxx()` と if でまとめるのは、switch の case では表せない判定のときだけとする

```java
this.help = switch (option) {

    case FULL -> {

        this.full = true;
        yield this.help;

    }

    case HELP, HELP_SHORT -> {

        yield true;

    }

    case NONE -> {

        throw new IllegalArgumentException(arg);

    }

};
```

## テストのコーディングルール

### テスト単位

- メソッド単位で行い、`private` / `protected` / デフォルト / `public` すべて対象とする
- private メソッド・private 変数へのアクセスは `kmg.core.infrastructure.model.impl.KmgReflectionModelImpl` を使用する

### テストクラスのアノテーション

```java
@SuppressWarnings({
    "nls", "static-method"
})
```

### テストメソッド名

- `testXxx_パターンYyy` の形式とする
- 「Xxx」の先頭は大文字で対象メソッド名を入れる
- 「パターン」は正常系 `normal`、準正常系 `semi`、異常系 `error` とする
- 「Yyy」の先頭は大文字でテスト項目を入れる
- 例: `testXxx_normalYyy` / `testXxx_semiYyy` / `testXxx_errorYyy`

### テストメソッドのアクセス修飾子

- `testXXX` メソッドのアクセス修飾子はすべて `public` にする

### テストメソッドの中身

- 対象メソッドごとに行い、1 つのテストメソッドに 1 つのテストを実装する
- 正常系・準正常系・異常系に分けて実装する
  - 正常系: 正常処理が完了するパターン（正常に return され、throw されない）
  - 準正常系: 処理が正しく完了しないパターン（引数不正などにより return または throw）
  - 異常系: 正常系・準正常系以外の想定外パターン（DB 接続エラー・外部 API 通信エラーなどにより throw）
- 外部 API への実通信はテストで行わない（クライアントをモック化するか、テスト用のレスポンスを使う）

### テストメソッドの Javadoc

- フォーマット: `対象メソッド名 メソッドのテスト - パターン:テスト内容`
- パターンには正常系・準正常系・異常系を入れる

```java
/**
 * targetMethod メソッドのテスト - 正常系:引数が1文字の場合
 *
 * @since 0.1.0
 */
```

### テストコードの実装順序

1. **期待値の定義** — `/* 期待値の定義 */`、`expected` で始まる変数
2. **準備** — `/* 準備 */`、`test` で始まる変数
3. **テスト対象の実行** — `/* テスト対象の実行 */`、`test` で始まる変数
4. **検証の準備** — `/* 検証の準備 */`、`actual` で始まる変数
5. **検証の実施** — `/* 検証の実施 */`
   - `Assertions.assertTrue` / `assertFalse` / `assertEquals` は `actualXXX` と説明を記載する
   - `Assertions.assertEquals` は `expectedXXX` と `actualXXX` と説明を記載する

### 検証方法の指定

- 1 行ずつ検証する
- `Assertions.assertTrue` / `assertFalse` は、`Assertions.assertEquals` で代行できる場合は代行する。ただし `condition` が `boolean` なら `assertTrue` / `assertFalse` を使用する
- 例外の検証は `Assertions.assertThrows` を使い、例外の型とメッセージを検証する
- `KmgMsgException` とその継承クラスは `kmg.core.infrastructure.test#verifyKmgMsgException(KmgMsgException, Class<?>, String, KmgComGenMsgTypes)` を使える場合は利用する
- `isInstance` / `instanceof` の比較は `Assertions.assertInstanceOf` を使用する
- null チェックは `Assertions.assertNull` を使用する
- それ以外は `Assertions.assertEquals` を使用し、期待値は「期待値の定義」の値を使う

### メッセージの検証

- ログメッセージは Logback の `ListAppender` で取得し、1 行ずつ検証する

```java
@Test
public void testMethod() {

    /* 期待値の定義 */
    final String[] expectedMsgs = {
            "メッセージ1",
            "メッセージ2",
            "メッセージ3",
    };
    /* 準備 */

    /* テスト対象の実行 */

    /* 検証の準備 */
    final String[] actualMsgs = this.listAppender.list.stream().map(ILoggingEvent::getFormattedMessage)
        .toArray(String[]::new);

    /* 検証の実施 */

    // ログのチェック
    final int verMsgLength = Math.min(expectedMsgs.length, actualMsgs.length);

    for (int i = 0; i < verMsgLength; i++) {

        Assertions.assertEquals(expectedMsgs[i], actualMsgs[i],
            String.format("メッセージが一致しません: %s", expectedMsgs[i]));

    }

    // ログの数のチェック
    Assertions.assertEquals(expectedMsgs.length, actualMsgs.length);

}
```

## Javadoc のフォーマットルール

### 基本形式

```java
/**
 * クラスの説明をここに書きます。
 * 複数行の説明の場合は、このように記述します。
 *
 * @author 作成者名
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class SampleClass {

    /**
     * フィールドの説明をここに書きます。
     *
     * @since 0.1.0
     */
    private String field;

    /**
     * メソッドの説明をここに書きます。
     * 処理の詳細や目的を記述します。
     *
     * @since 0.1.0
     *
     * @param param1
     *                最初のパラメータの説明
     * @param param2
     *                2番目のパラメータの説明
     *
     * @return 戻り値の説明
     *
     * @throws Exception1
     *                    例外が発生する条件の説明
     * @throws Exception2
     *                    別の例外が発生する条件の説明
     *
     * @see 関連するクラスやメソッドへの参照
     */
    public String sampleMethod(String param1, int param2) throws Exception {
        // メソッドの実装
    }
}
```

### 主要なタグ

| タグ | 用途 |
| --- | --- |
| `@param` | メソッドのパラメータの説明 |
| `@return` | 戻り値の説明 |
| `@throws` | 発生する可能性のある例外の説明 |
| `@author` | 作成者 |
| `@version` | バージョン情報 |
| `@since` | 導入されたバージョン（パッケージ変更時は新しいバージョン） |
| `@see` | 関連する他のクラスやメソッドへの参照 |
| `@deprecated` | 非推奨であることを示す |
| `@link` | 他のクラスやメソッドへのリンク |
| `@code` | コードの例を示す |
| `@value` | 定数値を参照する |
| `@serial` | シリアライズに関する情報 |

### 記述ガイドライン

- 最初の文は要約文として簡潔に書く
- フィールド（インスタンス変数・クラス変数）と enum 定数の Javadoc は複数行にし、説明と `@since` を書く。`@version` は付けない
- `@since` にはそのメンバーを追加したバージョンを書く。型の `@version` は、その型の実装を更新したバージョンに上げる
- パッケージを変更した場合は、その型と移したメンバーの `@since` を新しいバージョンにする。`@version` も同じバージョンに上げる
- 完全な文章で、技術的に正確に記述する
- 必要な情報を漏れなく記載し、HTML タグを適切に使う

コード例:

```java
/**
 * サンプルコードの使用例：
 * <pre>
 * {@code
 *     String result = obj.sampleMethod("test", 123);
 * }
 * </pre>
 */
```

リンク:

```java
/**
 * 詳細は{@link OtherClass#otherMethod()}を参照してください。
 */
```

箇条書き:

```java
/**
 * このメソッドは以下の処理を行います：
 * <ul>
 * <li>データの検証</li>
 * <li>データの変換</li>
 * <li>結果の保存</li>
 * </ul>
 */
```

### チーム統一フォーマット例

クラス、インタフェース、enum、package-info:

```java
/**
 * [型の名前]の説明
 *
 * 詳細な説明（必要な場合）
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
```

フィールド、enum 定数:

```java
/**
 * [フィールドの説明]
 *
 * @since 0.1.0
 */
```

メソッド、コンストラクタ:

```java
/**
 * [メソッドの説明]
 *
 * 詳細な説明（必要な場合）
 *
 * @since 0.1.0
 *
 * @param [引数名]
 *                [引数の説明]
 *
 * @return [戻り値の説明]
 *
 * @throws [例外クラス名]
 *                        [例外の発生条件]
 *
 * @see [参照すべき他のクラスやメソッド]
 */
```

## 変更時のチェックリスト

- [ ] パッケージ構成ルール（機能パッケージ + 5 層）の順守
- [ ] サービス（一連の流れ。`service/`）とロジック（個々の処理。`logic/`、サービスを呼ばない）の区分の順守
- [ ] データ系の型（`model/`、`dto/`、`types/`）と、データアクセス（外部 API は `api/<提供元>/`、ファイル・DB・Excel 操作は `<用途>/dao/`、用途内のデータは `<用途>/dto/`）の置き場所の順守。値の種類は `KmgCmnTypes`、メッセージは `KmgFundCmn*MsgTypes` を実装していること。列挙型は予約語の `NONE` を先頭に持つこと
- [ ] 層間のルール（依存性逆転：依存はすぐ上の層だけ、飛び越し・処理の流れと同じ向きの参照なし、データ・設定値は呼ぶ側の層で自層の型に変換）の順守（`ArchitectureTest` 導入後はそれが通ること）
- [ ] 下の層を差し替える場合、上の層のインタフェースを実装した `impl/` を追加し、上の層のコードを変更していないこと
- [ ] DI のルール（Bean として登録、コンストラクタで依存を受け `private final` に代入する、コンストラクタが1つのときは `@Autowired` を付けない、2つ以上あるときは使うコンストラクタにだけ付ける、フィールドには `@Autowired` を付けない、共通の情報は `initialize` でフィールドに保持し状態を持つ Bean は prototype、メソッドごとの対象は引数）の順守
- [ ] 後方互換の確認（破壊的変更時は移行方針）
- [ ] テストの追加 / 更新（命名・実装順序・検証方法を含む）
- [ ] `mvn test` で JaCoCo カバレッジ 100% を維持
- [ ] コーディングルール（戻り値 `result`、`result` は戻り値以外に使わない、読まれない初期代入は書かない、ローカル変数は直前・最小スコープで未使用初期化なし（`result` は先頭）、不要な `Integer.valueOf(int)` は書かない、早期リターン、処理コメント、`record` 禁止、`src/main/java` で内部クラス禁止、実行時の文字列結合は `KmgString.concat`、文字列・コレクションの空判定は `KmgString` / `KmgListUtils` / `KmgMapUtils` / `KmgArrayUtils`、日付・日時は対応 API があるときだけ `KmgLocalDateUtils` / `KmgLocalDateTimeUtils`、生成時の初期化はコンストラクタまたは static 初期化子、共通の情報は `initialize`）の順守
- [ ] アクセス修飾子の順守（公開しないものは `private`、修飾子なしは原則禁止）
- [ ] Javadoc の追加 / 更新（`{@inheritDoc}` は使わない。パッケージ変更時は `@since` を新バージョンにする）
- [ ] フロントエンドを変更した場合、[frontend/AGENTS.md](./frontend/AGENTS.md) のチェックリストと `npm run lint` / `mvn package`（静的エクスポート）の成功
- [ ] `pom.xml` を変更した場合、`.classpath` の差分の確認
- [ ] README のエンドポイント一覧の更新

## やってはいけないこと

- 機能パッケージの外（`kmg.sn.sn002` 直下など。起動クラスと共通 `infrastructure/` を除く）に業務クラスを置くこと
- 層を飛び越して参照すること（例: repository → application、domain → presentation、エントリポイント → presentation）
- 処理の流れと同じ向き（上の層から下の層）に参照すること（例: presentation → application、application → domain、domain → repository）
- 呼ぶ側の層のインタフェースや受け渡しの型に、呼ばれる側の層の都合（repository 内部の JSON の形の Jackson のアノテーションなど）を持ち込むこと
- フィールドへ `@Autowired` すること、コンストラクタが1つのときに `@Autowired` を付けること、コンストラクタが2つ以上あるときに使うコンストラクタへ `@Autowired` を付けないこと、コンストラクタ以外で依存を注入すること、`@Value` での設定値の個別取得、インスタンスの文脈をメソッド引数で渡し続けること、状態を持つ Bean をシングルトンのままにすること
- infrastructure に機能固有の値や業務の判断を置くこと、infrastructure から他の層を参照すること
- kmg-fund にある型を使わずに、同じ役割の型を kmg-core から import すること。kmg-fund に無い型を kmg-core から import することは許す
- 列挙型から `NONE` を省くこと、`NONE` を「指定無し」以外の意味で使うこと
- シークレットをコード・ログに出すこと
- テストで外部 API に実通信すること
- フロントエンドから Spring Boot の URL（`http://localhost:8080` など）を直接指定すること
- 静的エクスポートで使えない Next.js のサーバー機能を使うこと
- `record` を使うこと（ブレークポイントを設定できずデバッグ・トレースの妨げになるため。通常の `class` とゲッターで実装する）
- `src/main/java` で内部クラス（非 static・static 入れ子・ローカル・匿名）を作ること（トップレベル `class` に切り出す）
- Javadoc に `{@inheritDoc}` を使うこと。オーバーライドしたメソッドにも説明と必須タグを書く
- 外部に公開しないメンバーを修飾子なし（パッケージプライベート）にすること（テストのためだけに公開範囲を広げない）
- 深いネストのままガード節を使わずに実装すること
- テストメソッドに複数ケースを詰め込むこと
- 実行時の文字列結合を `+` や `StringBuilder` で行うこと（`KmgString.concat` を使う。数値演算、`String.format`、リテラル内の `+`、コンパイル時に 1 つの文字列になる定数式は除く）
- 文字列の空・空白判定を `String.isEmpty` / `isBlank` で行うこと、コレクションの空判定を `List.isEmpty` / `Map.isEmpty` で行うこと（`KmgString` / `KmgListUtils` / `KmgMapUtils` / `KmgArrayUtils` を使う）
- kmg-core に対応する日付・日時 API があるのに使わず、同じ書式の変換を独自に書くこと。対応 API がない書式で独自ラッパーを作ること

## 関連リポジトリ

- 基盤: `kmg-core` / `kmg-fund`

## 参考リンク

- README: `./README.md`
- 画面のルール: `./frontend/AGENTS.md`
- 設計書: `./docs/design.md`（ルールの正は AGENTS.md。設計を変えたら設計書も更新する）

## 順守

以上の内容を順守し、タスクを遂行してください。
