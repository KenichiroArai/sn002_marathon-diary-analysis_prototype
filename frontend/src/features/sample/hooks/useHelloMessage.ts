"use client";

import { useEffect, useState } from "react";

import { fetchHello } from "../api/fetchHello";

/**
 * Hello のメッセージを読み込むフック。
 */
export function useHelloMessage(): string {
  const [result, setResult] = useState<string>("読み込み中...");

  useEffect(() => {
    /* メッセージの取得 */
    fetchHello()
      .then((response) => {
        /* 成功時の表示文言 */
        const message = response.message;
        setResult(message);
      })
      .catch((error: unknown) => {
        /* 失敗時の表示文言 */
        const message = error instanceof Error ? error.message : String(error);
        setResult(message);
      });
  }, []);

  return result;
}
