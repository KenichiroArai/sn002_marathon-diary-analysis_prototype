# marathon-diary-analysis prototype

マラソン日記分析のプロトタイプ（Web システム）である。

## 概要

Spring Boot（バックエンド）と Next.js（フロントエンド）を 1 つのリポジトリで管理する。

- 本番: Next.js を静的エクスポートし、Spring Boot の jar に同梱する。Spring Boot 1 プロセスで画面と REST API を配信する
- 開発: Spring Boot（8080）を Eclipse からデバッグ起動し、Next.js の開発サーバー（3000）から `/api/**` を Spring Boot に転送する（CORS 設定は不要）

```text
[本番]  Browser ──> Spring Boot :8080 ──> static/（Next.js の静的エクスポート）
                                    └──> /api/**（REST API）

[開発]  Browser ──> Next.js dev :3000 ──(/api/** を転送)──> Spring Boot :8080
```

技術スタック:

- Java 25 / Spring Boot 4.1.1（Spring MVC）
- Maven（frontend-maven-plugin で Next.js のビルドも実行）
- Next.js 16 / React 19 / TypeScript
- Apache POI（Excel 読取）
- 基盤ライブラリ: kmg-core / kmg-fund
- テスト: JUnit 5 / MockMvc / JaCoCo（行・分岐カバレッジ 100%）

設計書: [docs/design.md](./docs/design.md)（全体構成、日記 Excel の判別と揃えの仕様、バックエンド・フロントエンドの設計）

## 必要環境

- JDK 25
- Maven 3.9 以降
- kmg-core / kmg-fund（GitHub Packages から取得するため `~/.m2/settings.xml` に認証情報が必要）
- Node.js は不要（Maven がプロジェクト内の `frontend/node/` に Node 24 を取得する）。`npm run dev` を手動で使う場合はローカルの Node 24 などを使う

## マラソン日記パスの設定（.env）

1. プロジェクト直下の `.env.example` をコピーして `.env` を作る
2. `MARATHON_DIARY_ROOT_DIR` に、年フォルダ（`2006年` など）の親ディレクトリを書く

```text
MARATHON_DIARY_ROOT_DIR=D:\SVN\日常作業\trunk\記録\マラソン日記
```

- `.env` は Git 管理しない
- 起動時に `.env` を読み、未設定のキーだけ system property へ載せる
- 配下を再帰的に走査し、`.xlsx` / `.xlsm` を対象にする（ルートの `管理.xlsx` は除外）

## ビルド

```bash
# フロントエンドのビルド + テスト（JaCoCo 100% チェック）+ 実行可能 jar の作成
mvn clean package

# フロントエンドのビルドを省略してテストのみ実行
mvn test -Dskip.frontend=true
```

- 成果物: `target/sn002_marathon-diary-analysis_prototype-0.1.0.jar`（実行可能 jar）
- カバレッジレポート: `target/site/jacoco/index.html`（`target/jacoco.exec` は Eclipse のカバレッジ表示と共有できる）

## 起動

### 本番構成（jar）

```bash
java -jar target/sn002_marathon-diary-analysis_prototype-0.1.0.jar
```

`http://localhost:8080/` を開くとフォーマットタイプ洗い出し画面が表示される。

### 開発構成

1. プロジェクト直下に `.env` を置く（上記）
2. Spring Boot を起動する（Eclipse からデバッグ起動、または `mvn spring-boot:run -Dskip.frontend=true`）
3. Next.js の開発サーバーを起動する

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

4. `http://localhost:3000/` を開く（画面はホットリロード、`/api/**` は 8080 に転送される）

転送先は環境変数 `BACKEND_URL` で変更できる（既定値: `http://localhost:8080`）。

初回の `/api/diary/types` は Excel 件数によって数十秒かかることがある。開発時の Next.js rewrite は `experimental.proxyTimeout` を 5 分に延ばしてあるため、`next.config.ts` を変えたあとは `npm run dev` の再起動が必要。

## エンドポイント

| メソッド | パス | 内容 |
| --- | --- | --- |
| GET | `/api/diary/types` | マラソン日記 Excel のフォーマットタイプ洗い出し（`?refresh=true` で再走査） |
| POST | `/api/diary/format/plan` | 最新タイプへ揃える予定を返す（dry-run。原本は書き換えない） |
| POST | `/api/diary/format/backup` | 揃え前にルート一式をバックアップする |
| POST | `/api/diary/format/apply` | 最新タイプへ Excel を揃えて原本へ適用する |
### 画面ルート

| パス | 内容 |
| --- | --- |
| `/` | トップ（機能ハブ。今後の入口をここに足す） |
| `/diary/format/` | 日記フォーマット揃え（判別〜対象選択〜dry-run〜バックアップ〜適用〜再判別の手順画面） |

揃えは原本直書きのため、手順上のバックアップが必須。適用はタイプ単位・ファイル単位・一括を画面から選べる。

## VBA（ローカル）

手元の Excel でフォルダ単位の整理・変換を行うマクロを `vba/` に置いている（jar / 画面からは配信しない）。

- `vba/organize/OrganizeFolderExcels.bas` — 日・月シートの整理と数式補完
- `vba/convert/ConvertXlsToXlsm.bas` — `.xls` / `.xlsx` → `.xlsm`

一括で再現性のある揃えは Java（`/diary/format/`）を優先する。取り込み手順と役割分担は [vba/README.md](./vba/README.md) を参照。

### `/api/diary/types` の見方

- `typeCount` / `types`: 見つかったタイプ数と一覧
- 各タイプ: 日シート名パターン（`Number` / `NumberDay` / `DaiNumberDay` / `Mixed`）、ヘッダ列、件数、年範囲、拡張子内訳、所属ファイルの相対パス一覧、連番数式が欠けている件数とファイル一覧、問題ファイルの確認位置 `fileHints`
- `fileHints`: `path` / `reason` / `sheetName` / `row` / `column` / `columnLabel`。分からない項目は `null`。判別画面ではファイル名にカーソルを置くとこの位置を出す。一覧と `sampleFiles` はパスのまま
- `baseline`: 最新ファイルを基準にした情報（`path` / `year` / `typeId`）。分類できたファイルが無いときは `null`
- `errors`: 読めなかったファイルや日シートが無いファイル。日シートが無いときは `sheetNames` にブック内のシート名を載せる

タイプの同一性は **日シートのヘッダ列の並び ＋ 日シート名パターン** である。同一性は先頭日シートのヘッダ並びを使う。月シートと `リスト` は無視する。

ヘッダに `連番` と `カテゴリ` がある形式では、全日シートの日記データ行（番号・開始・終了・内容のいずれかが非空）の連番が数式かを見る。1 セルでも数式でなければ、タイプの同一性とは別にそのファイルを差ありとする。確認位置は最初に欠落したシート・行・連番列。基準タイプでも、基準ファイル自身に欠落があれば現状維持にしない。

差ありファイルの確認位置は、基準との最初の食い違い（日シート名、またはヘッダの行1と最初に違う列）か、基準タイプの連番欠落位置。後続日シートだけヘッダが違うファイルは、先頭シートが一致していれば今までどおり一致ファイルのままにする。

**基準ファイル（`baseline`）の決め方**

- パス中の `([0-9]{4})年` が最大のファイルを最新とする
- 同年なら相対パスの辞書順で後のものを採用する
- 画面では基準タイプを先頭に出し、他タイプとの差分（現状維持 / 差あり、追加・削除・並び替えの案内）を表示する

## Eclipse の設定

1. 「ファイル」→「インポート」→「Maven」→「既存 Maven プロジェクト」で本フォルダをインポートする
2. 初回は「実行」→「Maven ビルド...」でゴール `package` を実行し、フロントエンドのビルド結果を `target/classes/static` に配置する（Eclipse の自動ビルドでは npm は実行されない）
3. 「デバッグ」→「sn002_marathon-diary-analysis_prototype」で Spring Boot を起動する（起動構成は `eclipse/sn002_marathon-diary-analysis_prototype.launch`）。または `Sn002Application` を右クリック→「デバッグ」→「Java アプリケーション」
4. 画面を修正しながら確認する場合は、上記「開発構成」の手順で `npm run dev` を併用する

Eclipse のビルド・パス（`.classpath`）は Git で管理している。
内容は m2e が `pom.xml` から生成する標準の構成（JRE は `JavaSE-25`、出力先は `target/classes` / `target/test-classes`）で、PC 固有の絶対パスは含まない。
`.settings/` と `bin/` は Git で管理しない。

- `.classpath` は手で編集しない。`pom.xml` を変更した場合は「Maven」→「プロジェクトの更新」で反映する
- 「プロジェクトの更新」の実行後は `.classpath` に差分が出ていないことを確認する（差分が出た場合は意図した変更か確認してからコミットする）

## ディレクトリ構成

```text
pom.xml
.env.example
src/main/java/kmg/sn/sn002/
  Sn002Application.java
  diary/                     # 日記の Excel 全般（タイプ洗い出し、最新タイプへの Excel 揃え）
  infrastructure/            # 共通（.env 読込、メッセージ）
src/main/resources/
  application.yml
frontend/                    # Next.js（App Router）+ TypeScript
  src/app/
  src/features/home/         # トップ
  src/features/diary-format/ # 判別＋揃えワークフロー
vba/                         # ローカル Excel 用マクロ（ビルド対象外）
  organize/                  # フォルダ整理
  convert/                   # xls/xlsx → xlsm
eclipse/                     # Eclipse の起動構成
```

## ライセンス

[MIT License](./LICENSE)
