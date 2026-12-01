package kmg.sn.sn002.diary.presentation.dto;

/**
 * タイプ洗い出しのエラー 1 件
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryTypeErrorDto {

    /**
     * 相対パス
     *
     * @since 0.1.0
     */
    private final String path;

    /**
     * メッセージ
     *
     * @since 0.1.0
     */
    private final String message;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param path
     *                相対パス
     * @param message
     *                メッセージ
     */
    public DiaryTypeErrorDto(final String path, final String message) {

        this.path = path;
        this.message = message;

    }

    /**
     * メッセージを返す。
     *
     * @since 0.1.0
     *
     * @return メッセージ
     */
    public String getMessage() {

        final String result = this.message;
        return result;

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

}
