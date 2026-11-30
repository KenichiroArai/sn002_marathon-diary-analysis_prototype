/**
 * API の GET リクエストを送信し、JSON のレスポンスを返す。
 *
 * パスは同一オリジンの /api/** を指定する（開発時は Next.js が Spring Boot に転送する）。
 */
export async function apiGet<T>(path: string): Promise<T> {
  let result: T;

  /* リクエストの送信 */
  const response = await fetch(path, { headers: { Accept: "application/json" } });

  /* 応答が成功か */
  if (!response.ok) {
    // 失敗の場合

    // エラーを投げる
    throw new Error(`API の呼び出しに失敗しました: ${response.status} ${path}`);
  }

  /* JSON の読み取り */
  result = (await response.json()) as T;

  return result;
}
