package kmg.sn.sn002.diary.presentation.service;

import kmg.sn.sn002.diary.presentation.dto.DiaryTypesResponse;

/**
 * フォーマットタイプ洗い出しサービス
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public interface DiaryTypeService {

    /**
     * タイプ洗い出し結果を返す。
     *
     * @since 0.1.0
     *
     * @return レスポンス
     */
    DiaryTypesResponse getTypes();

}
