/**
 * パス一覧をチャンクに分割する。
 */
export function chunkPaths(paths: string[], chunkSize: number): string[][] {
  let result: string[][];

  /* チャンクサイズが不正か */
  if (chunkSize <= 0) {
    // 不正の場合

    // 空
    result = [];
    return result;
  }

  const chunks: string[][] = [];

  for (let index = 0; index < paths.length; index += chunkSize) {
    chunks.push(paths.slice(index, index + chunkSize));
  }

  result = chunks;
  return result;
}
