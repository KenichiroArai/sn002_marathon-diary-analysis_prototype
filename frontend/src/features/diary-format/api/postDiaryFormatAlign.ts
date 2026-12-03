import { apiPost } from "@/shared/lib/apiClient";

import type {
  DiaryFormatAlignRequest,
  DiaryFormatAlignResponse,
} from "../model/diaryFormatAlign";

/**
 * フォーマット揃えを実行する。
 */
export async function postDiaryFormatAlign(
  request: DiaryFormatAlignRequest,
): Promise<DiaryFormatAlignResponse> {
  let result: DiaryFormatAlignResponse;

  /* リクエスト送信 */
  result = await apiPost<DiaryFormatAlignResponse>("/api/diary/format/align", request);

  return result;
}
