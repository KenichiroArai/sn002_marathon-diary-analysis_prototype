# フロントエンド設計書

[設計書の入口へ戻る](../design.md)

マラソン日記分析のプロトタイプの画面（Next.js）の設計書です。
内容は `frontend/src/` の現状の実装を正として記述しています。実装を変更した場合は、関係する章もあわせて更新してください。

## 目的

マラソン日記の Excel のフォーマットタイプを判別した結果を表で確認し、最新タイプへ揃える手順（判別、対象選択、予定確認、バックアップ、適用、再判別）を画面から実行できるようにします。

- ルートは `/`（機能ハブ）と `/diary/format/`（日記フォーマット揃え）です
- 表示するデータは REST API（`/api/diary/...`）のレスポンスです。Excel の読み書きはすべてバックエンドが行います
- 静的エクスポートした画面を Spring Boot の jar に同梱し、API と同じオリジンで配信します

## 対象範囲

| 対象                         | 説明                                                         |
| ---------------------------- | ------------------------------------------------------------ |
| `frontend/src/`              | 画面のソースコード（ルーティング、機能、共通部品）           |
| `frontend/` 直下の設定ファイル | Next.js、TypeScript、ESLint の設定、npm スクリプト         |

REST API と Excel の処理は対象外です。[バックエンド設計書](backend.md) と [日記 Excel の判別と揃えの仕様](../diary-format-spec.md) を参照してください。

## 技術スタック

| 分類           | 採用技術                                                                          |
| -------------- | --------------------------------------------------------------------------------- |
| フレームワーク | Next.js 16.3.8（App Router。本番は `output: "export"` の静的エクスポート）        |
| 言語・UI       | TypeScript 5、React 19.3.0                                                        |
| スタイル       | CSS Modules、`app/globals.css`                                                    |
| 静的解析       | ESLint 9（`eslint-config-next` の core-web-vitals と typescript）                 |
| テスト         | 未導入（導入するときは Vitest と Testing Library）                                |
| 実行環境       | Node.js 24（Maven ビルドは `frontend/node/` に v24.21.0 を取得）                  |
| 公開           | Spring Boot の jar の `static/`                                                   |

## 設計書の構成

| 章                                           | 内容                                                                          |
| -------------------------------------------- | ----------------------------------------------------------------------------- |
| [01. 全体構成](frontend/01-architecture.md)  | ディレクトリ構成、依存の向き、静的エクスポートと開発時の転送                  |
| [02. データ設計](frontend/02-data.md)        | API の呼び出し、レスポンスの型、エラーの表示                                  |
| [03. 画面設計](frontend/03-screen.md)        | 画面一覧、ワークフローの手順と状態遷移、各手順の表示と操作                    |
| [04. モジュール設計](frontend/04-modules.md) | コンポーネント、フック、`lib/` の純粋関数、状態                               |
| [05. 品質・運用](frontend/05-quality.md)     | 静的解析、コーディングルール、npm スクリプト、ビルド、機能の追加手順          |

## 全体像

```mermaid
flowchart LR
  browser["ブラウザ"] --> home["/（HomeMenu）"]
  home --> formatPage["/diary/format/（DiaryFormatWorkflow）"]
  formatPage -->|"GET /api/diary/types"| api["Spring Boot の REST API"]
  formatPage -->|"POST /api/diary/format/plan・backup・apply"| api
  api --> excel["マラソン日記の Excel"]
```

## 関連ドキュメント

- [設計書の入口](../design.md): フロントエンド設計書とバックエンド設計書の案内
- [全体構成](../overview.md): 配信構成、データの流れ
- [日記 Excel の判別と揃えの仕様](../diary-format-spec.md): 画面が表示する項目の意味と JSON の形式
- [frontend/AGENTS.md](../../frontend/AGENTS.md): 画面の構成ルールと TypeScript のコーディングルール
- [バックエンド設計書](backend.md): REST API の設計
