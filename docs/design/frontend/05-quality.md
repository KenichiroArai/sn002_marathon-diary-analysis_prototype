# 05. 品質・運用

[設計書の目次へ戻る](../frontend.md)

## 静的解析

[eslint.config.mjs](../../../frontend/eslint.config.mjs) で次を設定します。`npm run lint`（`eslint .`）で実行します。

| 設定                                   | 内容                                                                                         |
| -------------------------------------- | -------------------------------------------------------------------------------------------- |
| `eslint-config-next/core-web-vitals`   | Next.js と React の推奨ルール                                                                |
| `eslint-config-next/typescript`        | TypeScript の推奨ルール                                                                      |
| `prefer-const: off`                    | 戻り値の `result` を先頭で `let` 宣言するコーディングルールと衝突するため無効にする          |
| `no-restricted-imports`                | 依存の向き（[01. 全体構成](01-architecture.md#依存の向き)）                                  |
| 対象外                                 | `.next/`、`out/`、`node/`、`next-env.d.ts`                                                   |

TypeScript は `strict: true` です（[tsconfig.json](../../../frontend/tsconfig.json)）。型の検査は `npm run build` の中で行います。`typecheck` の npm スクリプトはまだありません。

## テスト

テストは未導入です。導入するときの方針は [frontend/AGENTS.md](../../../frontend/AGENTS.md) のとおりです。

- Vitest と Testing Library を使い、テストは `tests/` に `src/` と同じ相対パスで置きます
- まず `lib/` の純粋関数（`compareToBaseline`、`buildDiffGuidance`、`buildDiffTypesCsv`、`formatFileHint` など）をテストします
- フィクスチャは `tests/features/<機能名>/fixtures.ts` に置きます
- 導入したら `test` の npm スクリプトと AGENTS.md の「ビルド・テスト」を更新します

## コーディングルール

TypeScript のコーディングルールの正は [frontend/AGENTS.md](../../../frontend/AGENTS.md) です。要点は [コーディングルールの要約](../../coding-rules.md) にまとめています。

- 関数の戻り値は `result` に入れ、`return result;` で返します（JSX を返すコンポーネントの `return (...)` は対象外です）
- 分岐の前に `/* 何を判定するか */`、分岐の中に `// 〜の場合` と `// 〜する` を書きます
- コンポーネントの `return` には描画に必要なものだけを書き、`lib/` の関数の呼び出しや書式化は `return` の前で変数にします

### AGENTS.md の目標との差

| 項目                         | 目標                                                     | 現状                                                                 |
| ---------------------------- | -------------------------------------------------------- | -------------------------------------------------------------------- |
| レスポンスの検証             | `model/` の型や zod で検証し、想定と違えば画面にエラー   | `as T` で型を付けるだけ                                              |
| テスト                       | Vitest と Testing Library                                | 未導入                                                               |
| npm スクリプト               | `typecheck`、`test` も揃える                             | `dev`、`build`、`lint` だけ                                          |
| `constants/`                 | ラベルや色などの定数を置く                               | 無い（手順の定義は `lib/workflowSteps.ts`、CSV の列見出しは `lib/buildDiffTypesCsv.ts` の中） |
| コンポーネントの `return`    | 描画だけを書く                                           | `DiaryTypeSurvey` は表の行ごとの `.map(...)` の中で比較や書式化の関数を呼んでいる（一覧の描画のための `.map` の中なので許容の範囲） |

## npm スクリプトとビルド

[package.json](../../../frontend/package.json) の npm スクリプトは次の 3 つです。

| スクリプト        | 内容                                                                                       |
| ----------------- | ------------------------------------------------------------------------------------------ |
| `npm run dev`     | 開発サーバー（`http://localhost:3000/`）。`/api/**` は `BACKEND_URL`（既定 `http://localhost:8080`）へ転送 |
| `npm run build`   | 静的エクスポート（`out/`）                                                                 |
| `npm run lint`    | ESLint                                                                                     |

Maven（リポジトリルートの [pom.xml](../../../pom.xml)）は、フロントエンドを次の順でビルドして jar に同梱します。

```mermaid
flowchart LR
  installNode["install-node-and-npm（frontend/node に Node v24.21.0）"] --> npmCi["npm ci"]
  npmCi --> npmBuild["npm run build（frontend/out）"]
  npmBuild --> copy["copy-frontend（out を classes/static へコピー）"]
  copy --> jar["jar に同梱"]
```

- 前の 3 つは `generate-resources`、コピーは `process-resources` のフェーズで動きます
- `mvn test -Dskip.frontend=true` で、フロントエンドのビルドを省略できます（コピーは動きますが、`out/` が無ければ何も入りません）

## 開発の進め方

1. Spring Boot を起動します（8080）
2. `frontend/` で `npm install` と `npm run dev` を実行します
3. `http://localhost:3000/` を開きます。API は Next.js が Spring Boot へ転送します

`next.config.ts` を変えたときは `npm run dev` を再起動します。

## 機能の追加手順

1. バックエンドに `/api/<機能名>/...` の API を追加します（[バックエンドの機能の追加手順](../backend/05-quality.md)）
2. `src/features/<機能名>/` を作り、`api/`、`model/`、`lib/`、`hooks/`、`components/`、`index.ts` を置きます。機能名は API パスの画面名と対応させます
3. `src/app/<ルート>/page.tsx` を作り、`@/features/<機能名>` の公開窓口を呼びます
4. `features/home/components/HomeMenu/HomeMenu.tsx` にリンクを足します
5. `npm run lint` と `npm run build` が通ることと、画面の表示を確認します
6. この設計書（画面一覧、モジュール）と AGENTS.md、README への影響を確認します

## 変更時のチェックリスト

変更時のチェックリストの正は [frontend/AGENTS.md](../../../frontend/AGENTS.md) の「変更時のチェックリスト」です。
