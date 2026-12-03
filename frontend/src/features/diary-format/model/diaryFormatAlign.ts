/** 揃え 1 ファイルの結果状態 */
export type DiaryFormatAlignStatus = "planned" | "success" | "skipped" | "failed";

/** 揃え 1 ファイルの結果 */
export type DiaryFormatAlignFileResult = {
  path: string;
  status: DiaryFormatAlignStatus;
  message: string;
};

/** POST /api/diary/format/align のリクエスト */
export type DiaryFormatAlignRequest = {
  dryRun: boolean;
  backup: boolean;
  paths: string[];
  typeIds: string[];
};

/** POST /api/diary/format/align のレスポンス */
export type DiaryFormatAlignResponse = {
  dryRun: boolean;
  backupPath: string | null;
  results: DiaryFormatAlignFileResult[];
  plannedCount: number;
  successCount: number;
  skippedCount: number;
  failedCount: number;
};
