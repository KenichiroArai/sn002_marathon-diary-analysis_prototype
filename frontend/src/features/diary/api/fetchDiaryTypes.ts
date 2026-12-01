import { apiGet } from "@/shared/lib/apiClient";

import type { DiaryTypesResponse } from "../model/diaryTypes";

/**
 * フォーマットタイプ洗い出し結果を API から取得する。
 */
export async function fetchDiaryTypes(): Promise<DiaryTypesResponse> {
  let result: DiaryTypesResponse;

  /* API の呼び出し */
  result = await apiGet<DiaryTypesResponse>("/api/diary/types");

  return result;
}
