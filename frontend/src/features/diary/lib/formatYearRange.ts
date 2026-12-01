/**
 * 年の範囲を表示用文字列にする。
 */
export function formatYearRange(yearFrom: number | null, yearTo: number | null): string {
  let result: string;

  /* 両方あるか */
  if (yearFrom !== null && yearTo !== null) {
    // 両方ある場合

    // 範囲表示
    result = `${String(yearFrom)}-${String(yearTo)}`;
  } else if (yearFrom !== null) {
    // 開始のみの場合

    // 開始年だけ
    result = String(yearFrom);
  } else if (yearTo !== null) {
    // 終了のみの場合

    // 終了年だけ
    result = String(yearTo);
  } else {
    // どちらも無い場合

    // ハイフン
    result = "-";
  }

  return result;
}
