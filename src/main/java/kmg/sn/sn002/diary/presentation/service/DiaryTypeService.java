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
     * 洗い出しキャッシュを破棄する。
     *
     * @since 0.1.0
     */
    void clearCache();

    /**
     * タイプ洗い出し結果を返す。
     *
     * @since 0.1.0
     *
     * @return レスポンス
     */
    DiaryTypesResponse getTypes();

    /**
     * タイプ洗い出し結果を返す。
     *
     * @since 0.1.0
     *
     * @param refresh
     *                キャッシュを捨てて再走査するか
     *
     * @return レスポンス
     */
    DiaryTypesResponse getTypes(boolean refresh);

}
