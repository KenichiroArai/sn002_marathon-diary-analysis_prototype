"use client";

import { useHelloMessage } from "../../hooks/useHelloMessage";

/**
 * Hello のメッセージを表示する。
 */
export function HelloMessage() {
  /* メッセージの読み込み */
  const message = useHelloMessage();

  return <p data-testid="hello-message">{message}</p>;
}
