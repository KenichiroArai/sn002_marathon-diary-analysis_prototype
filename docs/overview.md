# 全体構成

[設計書の入口へ戻る](design.md)

マラソン日記分析のプロトタイプの全体像です。
マラソン日記（1 日 1 シートの Excel を年フォルダごとに保存したもの）は、年代によってシート名やヘッダ列の形式が異なります。本システムは、その形式（フォーマットタイプ）を洗い出し、最新の形式へ揃えることを目的とします。

## 構成要素

| 構成要素                 | 場所                    | 役割                                                                                  |
| ------------------------ | ----------------------- | ------------------------------------------------------------------------------------- |
| バックエンド             | `src/main/java`         | Spring Boot の REST API（`/api/**`）。Excel の走査・分類・揃え・バックアップを行う    |
| フロントエンド           | `frontend/`             | Next.js の画面。静的エクスポートして jar に同梱する                                   |
| VBA マクロ               | `vba/`                  | 手元の Excel 上でフォルダ単位に整理・変換するマクロ。ビルド・配信の対象外            |
| マラソン日記のルート     | `.env` で指定           | 年フォルダ（`2006年` など）の親ディレクトリ。読み取りと揃えの対象（原本）           |
| バックアップ             | ルートの兄弟フォルダ    | 揃えの前に作るルート一式のコピー（`<ルート名>_backup_yyyyMMdd_HHmmss`）             |

## 配信構成

本番は Spring Boot 1 プロセスで、画面（静的ファイル）と REST API の両方を配信します。開発時は Next.js の開発サーバーから `/api/**` を Spring Boot へ転送します。どちらも画面から見た API は同一オリジンの相対パス（`/api/...`）なので、CORS の設定は不要です。

```mermaid
flowchart LR
  subgraph prod [本番]
    browserProd["ブラウザ"] --> boot["Spring Boot :8080"]
    boot --> staticDir["static/（Next.js の静的エクスポート）"]
    boot --> api["/api/**（REST API）"]
  end
```

```mermaid
flowchart LR
  subgraph dev [開発]
    browserDev["ブラウザ"] --> nextDev["Next.js dev :3000"]
    nextDev -->|"/api/** を転送（rewrites）"| bootDev["Spring Boot :8080"]
  end
```

- 本番: `mvn package` が Next.js をビルドし、`frontend/out` を `target/classes/static` へコピーして jar に同梱します（[05. 品質・運用（フロントエンド）](design/frontend/05-quality.md)）
- 開発: Spring Boot を Eclipse からデバッグ起動し、`frontend/` で `npm run dev` を実行します。転送先は環境変数 `BACKEND_URL`（既定値 `http://localhost:8080`）です

## データの流れ

```mermaid
flowchart LR
  envFile[".env の MARATHON_DIARY_ROOT_DIR"] --> boot["Spring Boot"]
  diaryRoot["マラソン日記のルート（年フォルダ / Excel）"] -->|"読み取り（判別）"| boot
  boot -->|"書き込み（適用）"| diaryRoot
  boot -->|"コピー（バックアップ）"| backupDir["ルート名_backup_日時"]
  boot -->|"JSON"| screen["画面（/diary/format/）"]
  screen -->|"対象ファイルの相対パス"| boot
```

- 判別（`GET /api/diary/types`）: ルート配下の対象 Excel を読み、タイプ別に集計した JSON を返します。結果は再起動まで Spring Boot のメモリにキャッシュします
- 予定確認（`POST /api/diary/format/plan`）: 選んだファイルを揃えた場合の変更内容を返します。原本は書き換えません
- バックアップ（`POST /api/diary/format/backup`）: ルート一式を兄弟フォルダへコピーします
- 適用（`POST /api/diary/format/apply`）: 選んだファイルを最新タイプへ揃え、原本へ保存します。適用後は判別のキャッシュを捨てます

判別と揃えのルールは [日記 Excel の判別と揃えの仕様](diary-format-spec.md) を参照してください。

## ローカルの配置

```text
sn002_marathon-diary-analysis_prototype/
  pom.xml
  .env                       # Git 管理しない（.env.example をコピーして作る）
  src/main/java/             # バックエンド
  src/main/resources/        # application.yml、メッセージ、ログ設定
  frontend/                  # フロントエンド（Next.js）
  vba/                       # ローカル Excel 用マクロ
  eclipse/                   # Eclipse の起動構成
  docs/                      # 設計書（本ディレクトリ）

D:\...\マラソン日記\         # MARATHON_DIARY_ROOT_DIR（例）
  2006年\マラソン日記_xxx.xlsx
  ...
  管理.xlsx                  # 対象外
D:\...\マラソン日記_backup_20261219_194500\   # バックアップ（兄弟フォルダ）
```

### `.env`

起動クラスは Spring Boot を起動する前に、カレントディレクトリから親へ最大 6 階層まで `.env` を探します（[EnvFileLoader](../src/main/java/kmg/sn/sn002/infrastructure/env/EnvFileLoader.java)）。見つかった `.env` のキーのうち、system property にも環境変数にもないものだけを system property に載せます。

| キー                      | 用途                                                                 |
| ------------------------- | -------------------------------------------------------------------- |
| `MARATHON_DIARY_ROOT_DIR` | マラソン日記のルート。`application.yml` の `sn002.diary.root-dir` に入る |

未設定のときは、各 API が「`MARATHON_DIARY_ROOT_DIR` が未設定です」というエラーを JSON で返します。

## VBA との役割分担

| 手段                   | 向き                                     | 入口                         |
| ---------------------- | ---------------------------------------- | ---------------------------- |
| Java のフォーマット揃え | 一括で再現性のある揃え。バックアップ付き | 画面の `/diary/format/`      |
| VBA マクロ             | 手元の Excel 上でのフォルダ単位の処理    | VBE へインポートして実行     |

ヘッダの正規化や時間・連番の数式などは双方で近い動きを目指しますが、実装は別々です。大規模な揃えは Java 側を優先します。VBA が書く `IFERROR(SUM(...),...)` の数式ヘッダは、判別時に Java 側の `SUM(D:D)` と同じものとして扱います（[日記 Excel の判別と揃えの仕様](diary-format-spec.md)）。詳細は [vba/README.md](../vba/README.md) を参照してください。
