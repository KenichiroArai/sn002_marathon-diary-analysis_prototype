import { apiPost } from "@/shared/lib/apiClient";

import type { DiaryFormatBackupResponse } from "../model/diaryFormatAlign";

/**
 * フォーマット揃え前にルート一式をバックアップする。
 */
export async function postDiaryFormatBackup(): Promise<DiaryFormatBackupResponse> {
  let result: DiaryFormatBackupResponse;

  /* リクエスト送信 */
  result = await apiPost<DiaryFormatBackupResponse>("/api/diary/format/backup", {});

  return result;
}
