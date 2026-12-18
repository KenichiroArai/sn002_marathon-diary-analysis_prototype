package kmg.sn.sn002.diary.application.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ファイル読取・分類のエラー
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryTypeErrorModel {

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
     * 読めたシート名。読めないときは空
     *
     * @since 0.1.0
     */
    private final List<String> sheetNames;

    /**
     * コンストラクタ。シート名は空とする。
     *
     * @since 0.1.0
     *
     * @param path
     *                相対パス
     * @param message
     *                メッセージ
     */
    public DiaryTypeErrorModel(final String path, final String message) {

        this(path, message, List.of());

    }

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param path
     *                   相対パス
     * @param message
     *                   メッセージ
     * @param sheetNames
     *                   読めたシート名
     */
    public DiaryTypeErrorModel(final String path, final String message, final List<String> sheetNames) {

        this.path = path;
        this.message = message;
        this.sheetNames = new ArrayList<>(sheetNames);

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
     * シート名を返す。
     *
     * @since 0.1.0
     *
     * @return シート名
     */
    public List<String> getSheetNames() {

        final List<String> result = Collections.unmodifiableList(this.sheetNames);
        return result;

    }

}
