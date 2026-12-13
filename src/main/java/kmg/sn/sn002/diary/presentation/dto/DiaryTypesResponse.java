package kmg.sn.sn002.diary.presentation.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * フォーマットタイプ洗い出しのレスポンス
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryTypesResponse {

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
    private final List<DiaryTypeItemDto> types;

    /**
     * エラー一覧
     *
     * @since 0.1.0
     */
    private final List<DiaryTypeErrorDto> errors;

    /**
     * 基準ファイル。分類成功ファイルが無いときは null。
     *
     * @since 0.1.0
     */
    private final DiaryTypeBaselineDto baseline;

    /**
     * サーバ側キャッシュから返したか。
     *
     * @since 0.1.0
     */
    private final boolean fromCache;

    /**
     * コンストラクタ（再走査結果。fromCache は false）
     *
     * @since 0.1.0
     *
     * @param rootDir
     *                   ルートディレクトリ
     * @param fileCount
     *                   対象ファイル数
     * @param typeCount
     *                   タイプ数
     * @param errorCount
     *                   エラー数
     * @param types
     *                   タイプ一覧
     * @param errors
     *                   エラー一覧
     * @param baseline
     *                   基準ファイル
     */
    public DiaryTypesResponse(final String rootDir, final int fileCount, final int typeCount, final int errorCount,
        final List<DiaryTypeItemDto> types, final List<DiaryTypeErrorDto> errors, final DiaryTypeBaselineDto baseline) {

        this(rootDir, fileCount, typeCount, errorCount, types, errors, baseline, false);

    }

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param rootDir
     *                   ルートディレクトリ
     * @param fileCount
     *                   対象ファイル数
     * @param typeCount
     *                   タイプ数
     * @param errorCount
     *                   エラー数
     * @param types
     *                   タイプ一覧
     * @param errors
     *                   エラー一覧
     * @param baseline
     *                   基準ファイル
     * @param fromCache
     *                   キャッシュから返したか
     */
    public DiaryTypesResponse(final String rootDir, final int fileCount, final int typeCount, final int errorCount,
        final List<DiaryTypeItemDto> types, final List<DiaryTypeErrorDto> errors, final DiaryTypeBaselineDto baseline,
        final boolean fromCache) {

        this.rootDir = rootDir;
        this.fileCount = fileCount;
        this.typeCount = typeCount;
        this.errorCount = errorCount;
        this.types = new ArrayList<>(types);
        this.errors = new ArrayList<>(errors);
        this.baseline = baseline;
        this.fromCache = fromCache;

    }

    /**
     * 基準ファイルを返す。
     *
     * @since 0.1.0
     *
     * @return 基準ファイル
     */
    public DiaryTypeBaselineDto getBaseline() {

        final DiaryTypeBaselineDto result = this.baseline;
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
    public List<DiaryTypeErrorDto> getErrors() {

        final List<DiaryTypeErrorDto> result = Collections.unmodifiableList(this.errors);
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
    public List<DiaryTypeItemDto> getTypes() {

        final List<DiaryTypeItemDto> result = Collections.unmodifiableList(this.types);
        return result;

    }

    /**
     * サーバ側キャッシュから返したかを返す。
     *
     * @since 0.1.0
     *
     * @return キャッシュから返した場合は true
     */
    public boolean isFromCache() {

        final boolean result = this.fromCache;
        return result;

    }

    /**
     * fromCache だけ差し替えたコピーを返す。
     *
     * @since 0.1.0
     *
     * @param nextFromCache
     *                      キャッシュから返したか
     *
     * @return コピー
     */
    public DiaryTypesResponse withFromCache(final boolean nextFromCache) {

        final DiaryTypesResponse result = new DiaryTypesResponse(this.rootDir, this.fileCount, this.typeCount,
            this.errorCount, this.types, this.errors, this.baseline, nextFromCache);
        return result;

    }

}
