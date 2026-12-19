# 01. 全体構成

[設計書の目次へ戻る](../frontend.md)

## ディレクトリ構成

`src/` は、バックエンドの「機能パッケージ + 層」に合わせて、機能（feature）単位に構成します。機能のフォルダ名は API パス `/api/diary/<画面>` の画面名と対応させます（`features/diary-format` と `/api/diary/format/...`）。

```text
frontend/
  package.json
  next.config.ts               # 開発時は rewrites、本番は output: "export"
  eslint.config.mjs            # 依存の向きを no-restricted-imports で検査
  tsconfig.json                # パスエイリアス @/* -> src/*
  node/                        # Maven が取得する Node（Git 管理しない）
  out/                         # 静的エクスポートの出力（Git 管理しない）
  src/
    app/                       # ルーティング専用（ロジックを置かない）
      layout.tsx               # html / body と metadata
      globals.css              # 全体に効くスタイル
      page.tsx                 # /
      diary/format/page.tsx    # /diary/format/
    features/
      home/                    # トップの機能メニュー
        index.ts               # 公開窓口（HomeMenu）
        components/HomeMenu/
      diary-format/            # 判別とフォーマット揃え
        index.ts               # 公開窓口（DiaryFormatWorkflow）
        api/                   # API 呼び出し（fetchDiaryTypes、postDiaryFormatPlan など）
        model/                 # レスポンスとリクエストの型
        hooks/                 # useDiaryTypes
        lib/                   # 純粋関数（比較、文言、CSV、手順の定義など）
        components/            # DiaryFormatWorkflow、DiaryTypeSurvey、FileHintPopup
    shared/
      lib/apiClient.ts         # apiGet、apiPost
      components/              # 汎用 UI 部品（現状は空）
      types/                   # 汎用の型（現状は空）
```

| フォルダ          | 役割                                                                            |
| ----------------- | ------------------------------------------------------------------------------- |
| `app/`            | ルートごとの `page.tsx` と共通レイアウト。機能の公開窓口を呼ぶだけ              |
| `features/<機能>/` | 機能の画面部品、状態、API 呼び出し、型、純粋関数                               |
| `shared/`         | 機能をまたいで使うもの（API クライアントなど）                                  |

コンポーネントは 1 フォルダに `Xxx.tsx`、`Xxx.module.css`、`index.ts` をまとめます。

## 依存の向き

依存（import）は `app` から `features`、`features` から `shared` の一方向だけです。

```mermaid
flowchart LR
  appDir["app/"] -->|"@/features/機能名（index.ts）"| features["features/"]
  features -->|"@/shared/..."| shared["shared/"]
```

- 機能の内部（`@/features/<機能名>/xxx`）を機能の外から import しません。`@/features/<機能名>` の `index.ts` を経由します
- 同じ機能の中は相対パスで import します。機能の外のファイルは `@/`（`src/`）のエイリアスを使います
- `shared/` から `features/` と `app/` は import しません

これらは [eslint.config.mjs](../../../frontend/eslint.config.mjs) の `no-restricted-imports` で検査します。

| 対象ファイル                         | 禁止する import                                     |
| ------------------------------------ | --------------------------------------------------- |
| `src/app/**`                         | `@/features/*/*`（機能の内部）                      |
| `src/features/**`                    | `@/app`、`@/features/*/*`                           |
| `src/shared/**`、`src/config/**`     | `@/app`、`@/features`                               |

### コンポーネント

```mermaid
flowchart TB
  subgraph appLayer [app]
    rootLayout["RootLayout"]
    homePage["HomePage（/）"]
    formatPage["DiaryFormatPage（/diary/format/）"]
  end
  subgraph homeFeature [features/home]
    homeMenu["HomeMenu"]
  end
  subgraph formatFeature [features/diary-format]
    workflow["DiaryFormatWorkflow"]
    survey["DiaryTypeSurvey"]
    popup["FileHintPopup"]
    hook["useDiaryTypes"]
    apiFns["api/*"]
    libFns["lib/*"]
  end
  subgraph sharedLayer [shared]
    apiClient["apiClient"]
  end

  rootLayout --> homePage
  rootLayout --> formatPage
  homePage --> homeMenu
  formatPage --> workflow
  workflow --> survey
  workflow --> popup
  survey --> popup
  workflow --> hook
  workflow --> apiFns
  hook --> apiFns
  workflow --> libFns
  survey --> libFns
  apiFns --> apiClient
```

## 静的エクスポートと開発時の転送

[next.config.ts](../../../frontend/next.config.ts) は、`rewrites` と `output: "export"` を同時に使えないため、`NODE_ENV` で設定を切り替えます。

| 環境                         | 設定                                                                                          |
| ---------------------------- | --------------------------------------------------------------------------------------------- |
| 開発（`npm run dev`）        | `/api/:path*` を `${BACKEND_URL}/api/:path*`（既定 `http://localhost:8080`）へ転送する。`experimental.proxyTimeout` を 300,000 ミリ秒にする |
| 本番（`npm run build`）      | `output: "export"`、`trailingSlash: true`、`images.unoptimized: true`                         |

- Excel の全件走査は 30 秒を超えることがあるため、開発時の転送の切断時間を 5 分に延ばしています。`next.config.ts` を変えたら `npm run dev` を再起動します
- `trailingSlash: true` により、`/diary/format/` は `out/diary/format/index.html` に出力されます。Spring Boot の静的リソース配信でそのまま返せる形です
- 静的エクスポートのため、API Routes、Server Actions、`cookies()` などの動的機能、画像最適化は使いません。画面はすべてクライアントで API を呼びます（API を呼ぶコンポーネントとフックは `"use client"`）
- API は同一オリジンの相対パス（`/api/...`）で呼び、Spring Boot の URL を画面に書きません
