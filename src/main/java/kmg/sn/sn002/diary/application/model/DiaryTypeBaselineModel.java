package kmg.sn.sn002.diary.application.model;

/**
 * フォーマットタイプ洗い出しの基準ファイル
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryTypeBaselineModel {

    /**
     * 相対パス
     *
     * @since 0.1.0
     */
    private final String path;

    /**
     * 年
     *
     * @since 0.1.0
     */
    private final Integer year;

    /**
     * 基準タイプ ID
     *
     * @since 0.1.0
     */
    private final String typeId;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param path
     *               相対パス
     * @param year
     *               年
     * @param typeId
     *               基準タイプ ID
     */
    public DiaryTypeBaselineModel(final String path, final Integer year, final String typeId) {

        this.path = path;
        this.year = year;
        this.typeId = typeId;

    }

    /**
     * 相対パスを返す。
     *
     * @since 0.1.0
     *
     * @return 相対パス
     */
    public String getPath() {

        final String result = this.path;
        return result;

    }

    /**
     * 基準タイプ ID を返す。
     *
     * @since 0.1.0
     *
     * @return 基準タイプ ID
     */
    public String getTypeId() {

        final String result = this.typeId;
        return result;

    }

    /**
     * 年を返す。
     *
     * @since 0.1.0
     *
     * @return 年
     */
    public Integer getYear() {

        final Integer result = this.year;
        return result;

    }

}
