package kmg.sn.sn002.diary.presentation.dto;

/**
 * フォーマット揃え前バックアップのレスポンス
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryFormatBackupResponse {

    /**
     * バックアップ先。失敗時は null
     *
     * @since 0.1.0
     */
    private final String backupPath;

    /**
     * 失敗時のメッセージ。成功時は null
     *
     * @since 0.1.0
     */
    private final String message;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param backupPath
     *                   バックアップ先
     * @param message
     *                   失敗時のメッセージ
     */
    public DiaryFormatBackupResponse(final String backupPath, final String message) {

        this.backupPath = backupPath;
        this.message = message;

    }

    /**
     * バックアップ先を返す。
     *
     * @since 0.1.0
     *
     * @return バックアップ先
     */
    public String getBackupPath() {

        final String result = this.backupPath;
        return result;

    }

    /**
     * 失敗時のメッセージを返す。
     *
     * @since 0.1.0
     *
     * @return 失敗時のメッセージ
     */
    public String getMessage() {

        final String result = this.message;
        return result;

    }

}
