import { apiGet } from "@/shared/lib/apiClient";

import type { DiaryTypesResponse } from "../model/diaryTypes";

/**
 * フォーマットタイプ洗い出し結果を取得する。
 */
export async function fetchDiaryTypes(refresh: boolean): Promise<DiaryTypesResponse> {
  let result: DiaryTypesResponse;

  /* 再取得するか */
  if (refresh) {
    // する場合

    // キャッシュを捨てて取る
    result = await apiGet<DiaryTypesResponse>("/api/diary/types?refresh=true");
  } else {
    // しない場合

    // 通常取得
    result = await apiGet<DiaryTypesResponse>("/api/diary/types");
  }

  // 古いサーバ向けに fromCache 欠落を補う
  result = {
    ...result,
    fromCache: result.fromCache === true,
  };
  return result;
}
