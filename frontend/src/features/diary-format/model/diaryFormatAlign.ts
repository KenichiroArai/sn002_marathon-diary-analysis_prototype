/** 揃え 1 ファイルの結果状態 */
export type DiaryFormatAlignStatus = "planned" | "success" | "skipped" | "failed";

/** 揃え 1 ファイルの結果 */
export type DiaryFormatAlignFileResult = {
  path: string;
  status: DiaryFormatAlignStatus;
  message: string;
};

/** POST /api/diary/format/plan・apply のリクエスト */
export type DiaryFormatAlignRequest = {
  paths: string[];
};

/** POST /api/diary/format/plan・apply のレスポンス */
export type DiaryFormatAlignResponse = {
  dryRun: boolean;
  results: DiaryFormatAlignFileResult[];
  plannedCount: number;
  successCount: number;
  skippedCount: number;
  failedCount: number;
};

/** POST /api/diary/format/backup のレスポンス */
export type DiaryFormatBackupResponse = {
  backupPath: string | null;
  message: string | null;
};
