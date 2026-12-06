package kmg.sn.sn002.diaryformat.repository.excel.dto;

/**
 * フォーマット揃え 1 ファイル処理の戻り値
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryFormatAlignOutcomeDto {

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
     * @param status
     *                状態
     * @param message
     *                メッセージ
     */
    public DiaryFormatAlignOutcomeDto(final String status, final String message) {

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
