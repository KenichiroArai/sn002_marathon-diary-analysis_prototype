"use client";

import { useCallback, useState } from "react";

import { fetchDiaryTypes } from "../api/fetchDiaryTypes";
import type { DiaryTypesResponse } from "../model/diaryTypes";

type DiaryTypesState = {
  data: DiaryTypesResponse | null;
  error: string | null;
  loading: boolean;
  runSurvey: (refresh: boolean) => Promise<void>;
};

/**
 * フォーマットタイプ洗い出し結果を読み込むフック。
 */
export function useDiaryTypes(): DiaryTypesState {
  let result: DiaryTypesState;

  const [data, setData] = useState<DiaryTypesResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState<boolean>(false);

  const runSurvey = useCallback(async (refresh: boolean) => {
    setLoading(true);
    setError(null);

    try {
      /* 洗い出し結果の取得 */
      const response = await fetchDiaryTypes(refresh);

      // 結果を保持する
      setData(response);
    } catch (caught: unknown) {
      // 失敗の場合

      // エラー文言を保持する
      const message = caught instanceof Error ? caught.message : String(caught);
      setData(null);
      setError(message);
    } finally {
      setLoading(false);
    }
  }, []);

  result = { data, error, loading, runSurvey };
  return result;
}
