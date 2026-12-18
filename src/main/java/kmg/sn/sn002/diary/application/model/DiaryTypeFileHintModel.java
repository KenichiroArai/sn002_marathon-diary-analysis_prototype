package kmg.sn.sn002.diary.application.model;

/**
 * 問題ファイルの確認位置
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryTypeFileHintModel {

    /**
     * 相対パス
     *
     * @since 0.1.0
     */
    private final String path;

    /**
     * 理由の表示名
     *
     * @since 0.1.0
     */
    private final String reason;

    /**
     * 代表シート名。無いときは null
     *
     * @since 0.1.0
     */
    private final String sheetName;

    /**
     * Excel 行番号（1 始まり）。無いときは null
     *
     * @since 0.1.0
     */
    private final Integer row;

    /**
     * Excel 列番号（1 始まり）。無いときは null
     *
     * @since 0.1.0
     */
    private final Integer column;

    /**
     * 列の見出し。無いときは null
     *
     * @since 0.1.0
     */
    private final String columnLabel;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param path
     *                    相対パス
     * @param reason
     *                    理由の表示名
     * @param sheetName
     *                    代表シート名
     * @param row
     *                    Excel 行番号
     * @param column
     *                    Excel 列番号
     * @param columnLabel
     *                    列の見出し
     */
    public DiaryTypeFileHintModel(final String path, final String reason, final String sheetName, final Integer row,
        final Integer column, final String columnLabel) {

        this.path = path;
        this.reason = reason;
        this.sheetName = sheetName;
        this.row = row;
        this.column = column;
        this.columnLabel = columnLabel;

    }

    /**
     * Excel 列番号を返す。
     *
     * @since 0.1.0
     *
     * @return 列番号
     */
    public Integer getColumn() {

        final Integer result = this.column;
        return result;

    }

    /**
     * 列の見出しを返す。
     *
     * @since 0.1.0
     *
     * @return 見出し
     */
    public String getColumnLabel() {

        final String result = this.columnLabel;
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
     * 理由の表示名を返す。
     *
     * @since 0.1.0
     *
     * @return 理由
     */
    public String getReason() {

        final String result = this.reason;
        return result;

    }

    /**
     * Excel 行番号を返す。
     *
     * @since 0.1.0
     *
     * @return 行番号
     */
    public Integer getRow() {

        final Integer result = this.row;
        return result;

    }

    /**
     * 代表シート名を返す。
     *
     * @since 0.1.0
     *
     * @return シート名
     */
    public String getSheetName() {

        final String result = this.sheetName;
        return result;

    }

}
