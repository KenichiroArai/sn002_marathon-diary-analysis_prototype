package kmg.sn.sn002.diary.application.model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Excel ファイルの構造（業務モデル）
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryExcelFileModel {

    /**
     * 絶対パス
     *
     * @since 0.1.0
     */
    private final Path absolutePath;

    /**
     * ルートからの相対パス文字列
     *
     * @since 0.1.0
     */
    private final String relativePath;

    /**
     * 拡張子（xlsx / xlsm）
     *
     * @since 0.1.0
     */
    private final String extension;

    /**
     * 全シート名
     *
     * @since 0.1.0
     */
    private final List<String> sheetNames;

    /**
     * 先頭日シートのヘッダ（生）
     *
     * @since 0.1.0
     */
    private final List<String> rawHeaders;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param absolutePath
     *                     絶対パス
     * @param relativePath
     *                     相対パス
     * @param extension
     *                     拡張子
     * @param sheetNames
     *                     全シート名
     * @param rawHeaders
     *                     先頭日シートのヘッダ（生）
     */
    public DiaryExcelFileModel(final Path absolutePath, final String relativePath, final String extension,
        final List<String> sheetNames, final List<String> rawHeaders) {

        this.absolutePath = absolutePath;
        this.relativePath = relativePath;
        this.extension = extension;
        this.sheetNames = new ArrayList<>(sheetNames);
        this.rawHeaders = new ArrayList<>(rawHeaders);

    }

    /**
     * 絶対パスを返す。
     *
     * @since 0.1.0
     *
     * @return 絶対パス
     */
    public Path getAbsolutePath() {

        final Path result = this.absolutePath;
        return result;

    }

    /**
     * 拡張子を返す。
     *
     * @since 0.1.0
     *
     * @return 拡張子
     */
    public String getExtension() {

        final String result = this.extension;
        return result;

    }

    /**
     * 先頭日シートのヘッダ（生）を返す。
     *
     * @since 0.1.0
     *
     * @return ヘッダ
     */
    public List<String> getRawHeaders() {

        final List<String> result = Collections.unmodifiableList(this.rawHeaders);
        return result;

    }

    /**
     * 相対パスを返す。
     *
     * @since 0.1.0
     *
     * @return 相対パス
     */
    public String getRelativePath() {

        final String result = this.relativePath;
        return result;

    }

    /**
     * 全シート名を返す。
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
