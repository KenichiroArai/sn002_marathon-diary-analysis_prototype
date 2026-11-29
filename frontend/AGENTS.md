<!-- BEGIN:nextjs-agent-rules -->

# This is NOT the Next.js you know

This version has breaking changes — APIs, conventions, and file structure may all differ from your training data. Read the relevant guide in `node_modules/next/dist/docs/` (resolved from this file's directory; in monorepos the `next` package may not be visible from the repo root) before writing any code. Heed deprecation notices.

This block is written and re-added by `next dev` — verify at `node_modules/next/dist/server/lib/generate-agent-files.js`. Removing it from a diff only re-creates the uncommitted change; committing it with your work keeps the tree clean.

<!-- END:nextjs-agent-rules -->

# AGENTS.md — marathon-diary-analysis（画面）

AI コーディングエージェント向けの作業ガイド。
Cursor / Codex / Claude Code など複数ツールで共通利用する。

本ドキュメントは画面（Next.js + TypeScript）のルールをまとめる。
バックエンド（Spring Boot / REST API）のルールはリポジトリルートの [AGENTS.md](../AGENTS.md) にまとめているので、あわせて守る。

## プロジェクト概要

- **役割**: マラソン日記分析のプロトタイプの画面。Next.js の静的エクスポートを Spring Boot の jar に同梱して配信する
- **ルート**: `/`（現状はサンプルの Hello）。機能追加時は `app/<ルート>/page.tsx` と `features/<機能名>/` を対で作る
- **バックエンド**: 同じリポジトリの Spring Boot（REST API。パスは `/api/{機能名}/...`）
- **データ**: 画面は REST API の読み取りが中心。API の呼び出しは同一オリジンの相対パス（`/api/...`）で行い、Spring Boot の絶対 URL は書かない
- **公開**: 本番は `output: "export"` の静的ファイルを jar の `static/` に同梱。開発時は Next.js（3000）が `/api/**` を Spring Boot（8080、または環境変数 `BACKEND_URL`）へ転送する

## 技術スタック

- Next.js 16（App Router。本番ビルドは `output: "export"` の静的エクスポート）+ TypeScript + React 19
- スタイリング: 目標は CSS Modules。全体に効くものだけ `app/globals.css`（または将来の `styles/globals.css`）に置く
- テスト: 現状は未導入。追加するときは Vitest + Testing Library とし、テストファイルは `tests/` に `src/` と同じ相対パスで置く
- Node.js: Maven ビルドはプロジェクト内の Node 24（`frontend/node/`）。手動の `npm run dev` も Node 24 系を想定
- 現状の npm scripts: `dev` / `build` / `lint`（`typecheck` / `test` は未整備。追加時に揃える）

## 構成ルール

バックエンドの「機能パッケージ + 層」に合わせ、`src/` も機能（feature）単位で構成する。

現行の `src/components/`・`src/lib/api/`・`src/types/`・`src/features/sample/HelloMessage.tsx` などは簡素な暫定構成である。新規追加・改修は次の目標構成に寄せる。

```text
src/
  app/                       # ルーティング専用（layout.tsx / page.tsx / not-found.tsx）。ロジックを置かない
    page.tsx                 # /
    globals.css              # CSS 変数と要素の共通スタイル（全体に効くものだけ）
  features/
    sample/                  # 機能名はバックエンドの機能パッケージ名と揃える
      index.ts               # 機能の公開窓口。機能の外からはここだけを import する
      api/                   # データ取得（apiClient 経由。例: fetchHello）
      model/                 # 型と（必要なら）zod スキーマ、表示条件の型
      constants/             # ラベル、色などの定数
      lib/                   # 純粋関数。関連するものはサブフォルダにまとめてよい
      hooks/                 # 状態管理やデータ読み込みのフック（フック専用の reducer も置く。外へは公開しない）
      components/            # 機能の画面部品（Xxx.tsx / Xxx.module.css / index.ts）
  shared/
    components/ui/           # 汎用 UI 部品
    components/layout/       # Header、Footer、PageContainer など
    lib/                     # apiClient、数値の書式化など
    hooks/                   # 汎用フック
    types/                   # 汎用の型
  config/                    # サイト名などの設定（必要になったら追加）
tests/                       # Vitest テスト（導入後。src/ をミラー）
  features/sample/
    api/
    components/
    hooks/
    lib/
    fixtures.ts
  shared/
```

- 依存の向きは `app` → `features` → `shared` の一方向だけにする。`shared/`・`config/` から `features/` を import しない
- 機能の内部（`@/features/<機能名>/xxx`）を機能の外から import しない。`@/features/<機能名>` の `index.ts` を経由する。同じ機能の中では相対パスを使う
- 上の 2 つは、導入後は `eslint.config.mjs` の `no-restricted-imports` でチェックする（`src/` 向け。`tests/` からは `@/` で対象モジュールを import してよい）
- 機能の外のファイルは `@/`（`src/` を指す）のパスエイリアスで import する
- コンポーネントは 1 フォルダにまとめる（`Xxx.tsx`、`Xxx.module.css`、`index.ts`）。スタイルは CSS Modules にし、全体に効くものだけグローバル CSS に置く
- 計算ロジックは `lib/` の純粋関数にしてコンポーネントから切り離し、Vitest でテストする（導入後）。コンポーネントは Testing Library でテストする。フィクスチャは `tests/features/<機能名>/fixtures.ts` に置く
- 純粋関数の置き場所は使われ方で決める。複数の場所から使う React 非依存の計算は `lib/` に置く。特定のフック専用で外へ公開しないものは、そのフックと同じ `hooks/` に置き、`hooks/index.ts` では公開しない
- API レスポンスの形は `model/` の型（必要なら zod）で検証し、形式が想定と違う場合は画面にエラーを表示する
- データの更新・永続化はバックエンド（Spring Boot）だけで行い、画面は読み取りを基本とする（将来の入力画面でも、永続化の正は API 側）
- 静的エクスポートのため、サーバー機能（API Routes、`cookies()` などの動的機能、画像最適化）は使わない。`next.config.ts` は開発時だけ rewrites、本番ビルドは `output: "export"` と `images.unoptimized`
- API の呼び出しは `shared/lib`（現状の暫定では `@/lib/api/apiClient`）のクライアントを経由し、同一オリジンの相対パス（`/api/...`）で行う
- 新しい画面は `features/<機能名>/` を上記と同じ構成で作り、`app/<ルート>/page.tsx` から呼び出す
- `node_modules/`、`.next/`、`out/`、`node/` は Git で管理しない

## TypeScript のコーディングルール

### 対応（Map / Record）

- 公開する対応には型エイリアスを付ける。クラスにはしない
- 中身の `Map` や `Record` は、JSON の動的キー、関数内の一時集計、モジュール内のラベル索引なら理由をコメントして残してよい

```ts
/** 項目名と色の対応。項目名は可変なので Record のままにする。 */
export type ItemColors = Record<string, string>;
```

### 関数の戻り値・ローカル変数・処理コメント・分岐

- 処理の見出し・大別は `/* コメント */`、個別の処理は `// コメント` で書く。既に `/* */` がある関数では他の大別にも付け、短い関数でコメントがないものはそのままでよい
- if、else if、else の直前に、何を判定するかを `/* コメント */` で書く。分岐の中では、先に判定結果（`// 〜の場合`）、続けて処理内容（`// 〜する`）を書く
- 条件がメソッド呼び出し、または比較の片側がメソッドの戻り値のときは、その戻り値を判定の直前の変数へ入れる。変数やフィールドの直接比較、`instanceof`、変数だけの複合条件は切り出さない
- メソッドの戻り値を、そのまま次のメソッドの呼び出し先にしない。いったん変数に受ける。配列の `map` / `filter` / `join` / `reduce`、`Promise.then`、zod のスキーマ連鎖、テストの `expect(...).toBe()` や Testing Library のマッチャーは定型として残してよい
- `result` 以外のローカル変数は使う直前で宣言し、使うブロックの内側に限り定義する。代入した初期値をその後読まないときは初期化しない。戻り値 `result` は先頭宣言の例外とする

- 対象: `function` 宣言と、本体が `{ }` のアロー関数（`lib/`・`hooks/`・`api/`・reducer・テスト用の関数、`scripts/` を含む）
  - 関数の戻り値は変数 `result` で定義する
  - 関数の戻り値の変数は先頭で宣言する。代入した値をその後読まないときは、その代入を書かない。初期値をガード節などで返すときだけ、初期値を置く。初期値を置かないときは先頭で `let result` を宣言し、値が決まったところで代入する。分かりやすさのため中間変数を置き、`const result` に無理にまとめない
  - return 文は `return result;` に統一する
  - ガード節（早期リターン）では `result` の初期値を返す
  - `switch` の分岐では `result` に代入して `break` し、最後に `return result;` で返す
- 対象外（そのままでよい）
  - 式だけを返す短いアロー関数（`.map((x) => ...)`、`onChange={() => ...}`、`useMemo(() => ...)` / `useCallback(() => ...)` の中身）
  - React コンポーネントが JSX を返す `return (...)`。表示しない場合の `return null;` や、読み込み中・エラー表示の早期 `return <... />` も対象外
  - `useEffect` の後片付け関数を返す `return () => { ... };`
- コンポーネントの `return` には描画に必要な最低限だけを書く。値の計算（`lib/` の関数の呼び出し、書式化など）は `return` の前で変数にしておく。一覧の描画のための `.map(...)`、条件による表示の切り替え、イベントハンドラーは JSX の中に書いてよい
- カスタムフック（JSX を返さない関数）は対象にする

```ts
// 望ましくない形式:
export function statValue(stat: Stat | undefined, metric: Metric): number {
  if (!stat) {
    return 0;
  }
  return metric === "count" ? stat.count : stat.minutes;
}

// 望ましい形式:
export function statValue(stat: Stat | undefined, metric: Metric): number {
  let result = 0;
  if (!stat) {
    return result;
  }
  result = metric === "count" ? stat.count : stat.minutes;
  return result;
}
```

```tsx
// 望ましくない形式:
return <HelloMessage title={buildTitle(options)} />;

// 望ましい形式:
const title = buildTitle(options);
return <HelloMessage title={title} />;
```

## ビルド・テスト

```bash
# 本ディレクトリ（frontend/）で実行:
npm install
npm run dev           # 開発サーバー（http://localhost:3000/）。/api/** は Spring Boot へ転送
npm run lint          # ESLint
npm run build         # 静的エクスポート（out/）

# リポジトリルートでは Maven がフロントもビルドする:
# mvn clean package
# mvn test -Dskip.frontend=true   # フロントのビルドを省略
```

- 開発時の転送先は環境変数 `BACKEND_URL`（未指定時は `http://localhost:8080`）
- Vitest / typecheck を追加したら、対応する npm script と本節を更新する

## 変更時のチェックリスト

- [ ] `npm run lint` / `npm run build` が通り、変更した画面の表示を確認
- [ ] 構成ルール（`features/` 単位、依存の向き、コンポーネントのフォルダ構成）の順守。新規・改修は目標構成に寄せていること
- [ ] TypeScript のコーディングルール（戻り値 `result`、読まれない初期代入は書かない、ローカル変数は直前・最小スコープで未使用初期化なし（`result` は先頭）、コンポーネントの `return` は描画だけ）の順守
- [ ] API は相対パス `/api/...` と共有クライアント経由であること
- [ ] バックエンドの機能パッケージ名・API パスとの対応を確認
- [ ] ルートの [AGENTS.md](../AGENTS.md) と README への影響を確認

## やってはいけないこと

- `shared/` から `features/` に依存したり、機能の内部を機能の外から直接 import したりすること
- Spring Boot の URL（`http://localhost:8080` など）を画面から直接指定すること
- サーバー機能（API Routes、動的機能、画像最適化）を使うこと
- コンポーネントの `return` の中で値の計算（`lib/` の関数の呼び出し、書式化など）を行うこと
- 本ディレクトリに Java のコードを置くこと（バックエンドはリポジトリルートの `src/main/java`）

## 順守

以上の内容を順守し、タスクを遂行してください。
