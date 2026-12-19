# Java と TypeScript に共通するコーディングルール

[設計書の入口へ戻る](design.md)

バックエンド（Java）とフロントエンド（TypeScript）に共通するルールの要点です。
ルールの本文と例は [AGENTS.md](../AGENTS.md)（Java）と [frontend/AGENTS.md](../frontend/AGENTS.md)（TypeScript）を正とします。ルールを変えるときは、まず `AGENTS.md` を更新し、必要なら本書の要点を合わせてください。

## 戻り値

- 戻り値は変数 `result` で定義し、メソッドまたは関数の最初の文で宣言する。コンストラクタ、`void`、テストメソッドは対象外とする
- `result` は戻り値だけに使う。判定や別の意味の中間値には、意味の分かる別名を付ける
- 代入した値をその後読まないときは、その代入を書かない。初期値はガード節で返すときだけ置く
- return 文は `return result;` に統一する
- TypeScript では、初期値を置かないときは先頭で `let result` を宣言する。式だけを返す短いアロー関数、JSX を返すコンポーネントの `return` は対象外とする

```ts
// 望ましくない形式:
export function statValue(stat: Stat | undefined): number {
  if (!stat) {
    return 0;
  }
  return stat.count;
}

// 望ましい形式:
export function statValue(stat: Stat | undefined): number {
  let result = 0;
  if (!stat) {
    return result;
  }
  result = stat.count;
  return result;
}
```

## メソッドの戻り値の連鎖

- メソッドの戻り値を、そのまま次のメソッドの呼び出し先にしない。いったん変数に受ける
- 定型の連鎖（Java の `Stream`・Builder・`Comparator`、TypeScript の配列の `map` / `filter` / `join` / `reduce`、`Promise.then`）はそのままでよい

## ローカル変数

- `result` 以外のローカル変数は、使う直前で宣言し、使うブロックの内側に限り定義する
- 代入した初期値をその後読まないときは、初期化しない

## 処理コメントと分岐

- 処理のまとまりは `/* コメント */`、個別の処理は `// コメント` で書く
- if、else if、else の直前に、何を判定するかを `/* コメント */` で書く。分岐の中では、先に判定結果（`// 〜の場合`）、続けて処理内容（`// 〜する`）を書く
- 早期リターン（ガード節）を使い、ネストを浅くする

```java
/* ルートが未設定か */
if (rootDir == null) {

    // 未設定の場合

    // エラーだけ返す
    result = ...;
    return result;

}
```

## 層・機能の構成

| 観点         | バックエンド（Java）                                                  | フロントエンド（TypeScript）                                      |
| ------------ | --------------------------------------------------------------------- | ----------------------------------------------------------------- |
| 単位         | 機能パッケージ（`diary`）+ 5 層                                       | 機能フォルダ（`features/diary-format`）                           |
| 依存の向き   | すぐ上の層だけ（依存性逆転）。infrastructure は全層から参照可        | `app` から `features`、`features` から `shared` の一方向          |
| 公開の窓口   | 呼ぶ側の層が置くインタフェース（`service/`、`logic/`、`dao/`）        | 機能の `index.ts`                                                 |
| 検査         | `ArchitectureTest`（ArchUnit）                                        | ESLint の `no-restricted-imports`                                 |
| 名前の対応   | API パス `/api/diary/<画面>`                                          | `features/diary-<画面>`（例: `/api/diary/format` と `diary-format`） |

## 言語ごとのルール

| 言語       | 主なルール                                                                                                                                                         | 参照                                            |
| ---------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ----------------------------------------------- |
| Java       | `record` と内部クラスの禁止、コンストラクタ注入、`initialize` と prototype、`KmgString.concat` と `KmgString` / `KmgListUtils` の判定、Javadoc の必須タグ、テストの命名と実装順序 | [AGENTS.md](../AGENTS.md)                       |
| TypeScript | コンポーネントは 1 フォルダ（`Xxx.tsx`、`Xxx.module.css`、`index.ts`）、計算は `lib/` の純粋関数、コンポーネントの `return` は描画だけ、API は共有クライアントの相対パス | [frontend/AGENTS.md](../frontend/AGENTS.md)     |
