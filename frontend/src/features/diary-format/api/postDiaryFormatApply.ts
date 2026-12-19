import { apiPost } from "@/shared/lib/apiClient";

import type {
  DiaryFormatAlignRequest,
  DiaryFormatAlignResponse,
} from "../model/diaryFormatAlign";

/**
 * フォーマット揃えを原本へ適用する。
 */
export async function postDiaryFormatApply(
  request: DiaryFormatAlignRequest,
): Promise<DiaryFormatAlignResponse> {
  let result: DiaryFormatAlignResponse;

  /* リクエスト送信 */
  result = await apiPost<DiaryFormatAlignResponse>("/api/diary/format/apply", request);

  return result;
}
