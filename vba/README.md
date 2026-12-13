# VBA（ローカル Excel 用）

マラソン日記 Excel を、手元の Excel 上で整えるマクロである。
Spring Boot / Next.js のビルド対象外で、jar や画面からは配信・実行しない。

## Java との役割分担

| 手段 | 向き | 入口 |
| --- | --- | --- |
| Java `diaryformat` | 一括・再現性のある揃え（REST） | `/diary/format/` |
| 本フォルダの VBA | Excel 上でのフォルダ単位の手元処理 | VBE へインポートして実行 |

ヘッダ正規化・時間／連番数式・合計数式などは双方で近い動きを目指すが、実装は並存である。
大規模な揃えやバックアップ付き適用は Java 側を優先する。

## 構成

```text
vba/
  convert/
    ConvertXlsToXlsm.bas       # .xls / .xlsx → .xlsm
  focus/
    FocusA1FolderExcels.bas    # 各シートを A1 フォーカス（フォーマット統一前の準備）
  organize/
    OrganizeFolderExcels.bas   # 日・月シートの整理と数式補完
```

推奨の手元実行順: `convert` → `focus` → `organize`（または Java `diaryformat`）。

### convert — `ConvertXlsToXlsm`

- 公開手続き: `ConvertXlsToXlsm`
- 指定フォルダ配下の `.xls` / `.xlsx` を `.xlsm` へ変換する

### focus — `FocusA1FolderExcels`

- 公開手続き: `FocusA1FolderExcels`
- 指定フォルダ配下の Excel を再帰処理し、各ワークシートの表示・選択を A1 に揃える
- ウィンドウ枠の固定がある場合はいったん解除して A1 へスクロール／選択し、元の固定位置へ戻す
- `管理.xlsx` およびマクロ実行中の自身のブックはスキップする
- フォーマット統一（`organize` や Java `diaryformat`）の前準備として使う

### organize — `OrganizeFolderExcels`

- 公開手続き: `OrganizeFolderExcels`
- 指定フォルダ配下の Excel を再帰処理する
- 日シートのヘッダ正規化、時間・連番数式の補完、合計時間／合計数の隣接数式、書式・AutoFilter、月シートの再構築など

## Excel への取り込み方

1. Excel で任意のブック（または個人用マクロブック）を開く
2. `Alt + F11` で Visual Basic Editor を開く
3. 対象 VBAProject を選び、「ファイル」→「ファイルのインポート」で `.bas` を取り込む  
   （または標準モジュールを新規作成し、ファイル内容を貼り付ける）
4. マクロ一覧から公開手続きを実行する

`.bas` はテキストの標準モジュールである。マクロ有効ブック（`.xlsm`）へ保存する場合は、Excel 側でマクロを有効にする必要がある。

## 注意

- 原本を直接書き換える処理がある。実行前にバックアップを取る
- 列はヘッダ名で解決する（旧形式の合計 `SUM` 列を連番列と取り違えない）
- デフォルトのフォルダパスは環境に合わせて実行時に変更する
