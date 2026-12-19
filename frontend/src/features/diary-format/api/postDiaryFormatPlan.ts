import { apiPost } from "@/shared/lib/apiClient";

import type {
  DiaryFormatAlignRequest,
  DiaryFormatAlignResponse,
} from "../model/diaryFormatAlign";

/**
 * フォーマット揃えの予定を確認する（原本は書き換えない）。
 */
export async function postDiaryFormatPlan(
  request: DiaryFormatAlignRequest,
): Promise<DiaryFormatAlignResponse> {
  let result: DiaryFormatAlignResponse;

  /* リクエスト送信 */
  result = await apiPost<DiaryFormatAlignResponse>("/api/diary/format/plan", request);

  return result;
}
