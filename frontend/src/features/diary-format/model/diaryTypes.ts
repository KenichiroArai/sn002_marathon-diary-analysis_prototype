/** タイプ洗い出しのエラー 1 件 */
export type DiaryTypeError = {
  path: string;
  message: string;
};

/** フォーマットタイプ 1 件 */
export type DiaryTypeItem = {
  id: string;
  daySheetNaming: string;
  headers: string[];
  fileCount: number;
  yearFrom: number | null;
  yearTo: number | null;
  extensions: Record<string, number>;
  sampleFiles: string[];
  /** 連番数式が欠けているファイル数 */
  sequenceFormulaMissingCount: number;
  /** 連番数式が欠けているファイル */
  sequenceFormulaMissingFiles: string[];
};

/** 基準ファイル（最新ファイル） */
export type DiaryTypeBaseline = {
  path: string;
  year: number | null;
  typeId: string;
};

/** GET /api/diary/types のレスポンス */
export type DiaryTypesResponse = {
  rootDir: string;
  fileCount: number;
  typeCount: number;
  errorCount: number;
  types: DiaryTypeItem[];
  errors: DiaryTypeError[];
  baseline: DiaryTypeBaseline | null;
  /** サーバ側キャッシュから返したか */
  fromCache: boolean;
};
