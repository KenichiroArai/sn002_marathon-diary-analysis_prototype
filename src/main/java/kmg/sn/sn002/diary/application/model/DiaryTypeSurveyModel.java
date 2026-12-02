package kmg.sn.sn002.diary.application.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * フォーマットタイプ洗い出しの結果
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryTypeSurveyModel {

    /**
     * ルートディレクトリ
     *
     * @since 0.1.0
     */
    private final String rootDir;

    /**
     * 対象ファイル数
     *
     * @since 0.1.0
     */
    private final int fileCount;

    /**
     * タイプ数
     *
     * @since 0.1.0
     */
    private final int typeCount;

    /**
     * エラー数
     *
     * @since 0.1.0
     */
    private final int errorCount;

    /**
     * タイプ一覧
     *
     * @since 0.1.0
     */
    private final List<DiaryTypeGroupModel> types;

    /**
     * エラー一覧
     *
     * @since 0.1.0
     */
    private final List<DiaryTypeErrorModel> errors;

    /**
     * 基準ファイル。分類成功ファイルが無いときは null。
     *
     * @since 0.1.0
     */
    private final DiaryTypeBaselineModel baseline;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param rootDir
     *                  ルートディレクトリ
     * @param fileCount
     *                  対象ファイル数
     * @param types
     *                  タイプ一覧
     * @param errors
     *                  エラー一覧
     * @param baseline
     *                  基準ファイル
     */
    public DiaryTypeSurveyModel(final String rootDir, final int fileCount, final List<DiaryTypeGroupModel> types,
        final List<DiaryTypeErrorModel> errors, final DiaryTypeBaselineModel baseline) {

        this.rootDir = rootDir;
        this.fileCount = fileCount;
        this.types = new ArrayList<>(types);
        this.errors = new ArrayList<>(errors);
        this.typeCount = this.types.size();
        this.errorCount = this.errors.size();
        this.baseline = baseline;

    }

    /**
     * 基準ファイルを返す。
     *
     * @since 0.1.0
     *
     * @return 基準ファイル
     */
    public DiaryTypeBaselineModel getBaseline() {

        final DiaryTypeBaselineModel result = this.baseline;
        return result;

    }

    /**
     * エラー数を返す。
     *
     * @since 0.1.0
     *
     * @return エラー数
     */
    public int getErrorCount() {

        final int result = this.errorCount;
        return result;

    }

    /**
     * エラー一覧を返す。
     *
     * @since 0.1.0
     *
     * @return エラー一覧
     */
    public List<DiaryTypeErrorModel> getErrors() {

        final List<DiaryTypeErrorModel> result = Collections.unmodifiableList(this.errors);
        return result;

    }

    /**
     * 対象ファイル数を返す。
     *
     * @since 0.1.0
     *
     * @return 対象ファイル数
     */
    public int getFileCount() {

        final int result = this.fileCount;
        return result;

    }

    /**
     * ルートディレクトリを返す。
     *
     * @since 0.1.0
     *
     * @return ルートディレクトリ
     */
    public String getRootDir() {

        final String result = this.rootDir;
        return result;

    }

    /**
     * タイプ数を返す。
     *
     * @since 0.1.0
     *
     * @return タイプ数
     */
    public int getTypeCount() {

        final int result = this.typeCount;
        return result;

    }

    /**
     * タイプ一覧を返す。
     *
     * @since 0.1.0
     *
     * @return タイプ一覧
     */
    public List<DiaryTypeGroupModel> getTypes() {

        final List<DiaryTypeGroupModel> result = Collections.unmodifiableList(this.types);
        return result;

    }

}
