package kmg.sn.sn002.diaryformat.presentation.service;

import kmg.sn.sn002.diaryformat.presentation.dto.DiaryFormatAlignRequest;
import kmg.sn.sn002.diaryformat.presentation.dto.DiaryFormatAlignResponse;

/**
 * フォーマット揃えサービス
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public interface DiaryFormatService {

    /**
     * 日記 Excel を基準タイプのヘッダへ揃える。
     *
     * @since 0.1.0
     *
     * @param request
     *                リクエスト
     *
     * @return レスポンス
     */
    DiaryFormatAlignResponse align(DiaryFormatAlignRequest request);

}
