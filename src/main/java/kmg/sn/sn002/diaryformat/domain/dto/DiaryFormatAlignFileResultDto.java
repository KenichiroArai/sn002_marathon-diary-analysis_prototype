package kmg.sn.sn002.diaryformat.domain.dto;

/**
 * フォーマット揃え 1 ファイルの DAO 結果 DTO
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryFormatAlignFileResultDto {

    /**
     * 相対パス
     *
     * @since 0.1.0
     */
    private final String path;

    /**
     * 状態
     *
     * @since 0.1.0
     */
    private final String status;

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
     *                 相対パス
     * @param status
     *                 状態
     * @param message
     *                 メッセージ
     */
    public DiaryFormatAlignFileResultDto(final String path, final String status, final String message) {

        this.path = path;
        this.status = status;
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

    /**
     * 状態を返す。
     *
     * @since 0.1.0
     *
     * @return 状態
     */
    public String getStatus() {

        final String result = this.status;
        return result;

    }

}