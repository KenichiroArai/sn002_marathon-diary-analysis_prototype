import { apiGet } from "@/shared/lib/apiClient";

import type { HelloResponse } from "../model/hello";

/**
 * Hello のメッセージを API から取得する。
 */
export async function fetchHello(): Promise<HelloResponse> {
  let result: HelloResponse;

  /* API の呼び出し */
  result = await apiGet<HelloResponse>("/api/sample/hello");

  return result;
}
