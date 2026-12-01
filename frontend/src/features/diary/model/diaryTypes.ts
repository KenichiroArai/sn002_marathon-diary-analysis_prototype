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
};

/** GET /api/diary/types のレスポンス */
export type DiaryTypesResponse = {
  rootDir: string;
  fileCount: number;
  typeCount: number;
  errorCount: number;
  types: DiaryTypeItem[];
  errors: DiaryTypeError[];
};
