"use client";

import { useEffect, useState } from "react";

import { fetchDiaryTypes } from "../api/fetchDiaryTypes";
import type { DiaryTypesResponse } from "../model/diaryTypes";

type DiaryTypesState = {
  data: DiaryTypesResponse | null;
  error: string | null;
  loading: boolean;
};

/**
 * フォーマットタイプ洗い出し結果を読み込むフック。
 */
export function useDiaryTypes(): DiaryTypesState {
  let result: DiaryTypesState;

  const [data, setData] = useState<DiaryTypesResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState<boolean>(true);

  useEffect(() => {
    /* 洗い出し結果の取得 */
    fetchDiaryTypes()
      .then((response) => {
        // 成功の場合

        // 結果を保持する
        setData(response);
        setError(null);
        setLoading(false);
      })
      .catch((caught: unknown) => {
        // 失敗の場合

        // エラー文言を保持する
        const message = caught instanceof Error ? caught.message : String(caught);
        setData(null);
        setError(message);
        setLoading(false);
      });
  }, []);

  result = { data, error, loading };
  return result;
}
