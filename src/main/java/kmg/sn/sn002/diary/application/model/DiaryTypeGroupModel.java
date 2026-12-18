package kmg.sn.sn002.diary.application.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import kmg.sn.sn002.diary.application.types.DaySheetNamingTypes;

/**
 * フォーマットタイプ 1 件分の集計
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryTypeGroupModel {

    /**
     * タイプ ID
     *
     * @since 0.1.0
     */
    private final String id;

    /**
     * 日シート名パターン
     *
     * @since 0.1.0
     */
    private final DaySheetNamingTypes daySheetNaming;

    /**
     * ヘッダ列
     *
     * @since 0.1.0
     */
    private final List<String> headers;

    /**
     * ファイル数
     *
     * @since 0.1.0
     */
    private final int fileCount;

    /**
     * 年の最小
     *
     * @since 0.1.0
     */
    private final Integer yearFrom;

    /**
     * 年の最大
     *
     * @since 0.1.0
     */
    private final Integer yearTo;

    /**
     * 拡張子別件数
     *
     * @since 0.1.0
     */
    private final Map<String, Integer> extensions;

    /**
     * サンプルファイル（相対パス）
     *
     * @since 0.1.0
     */
    private final List<String> sampleFiles;

    /**
     * 連番数式が欠けているファイル数
     *
     * @since 0.1.0
     */
    private final int sequenceFormulaMissingCount;

    /**
     * 連番数式が欠けているファイル（相対パス）
     *
     * @since 0.1.0
     */
    private final List<String> sequenceFormulaMissingFiles;

    /**
     * 問題ファイルの確認位置
     *
     * @since 0.1.0
     */
    private final List<DiaryTypeFileHintModel> fileHints;

    /**
     * コンストラクタ。連番数式の欠落は無しとする。
     *
     * @since 0.1.0
     *
     * @param id
     *                       タイプ ID
     * @param daySheetNaming
     *                       日シート名パターン
     * @param headers
     *                       ヘッダ列
     * @param fileCount
     *                       ファイル数
     * @param yearFrom
     *                       年の最小
     * @param yearTo
     *                       年の最大
     * @param extensions
     *                       拡張子別件数
     * @param sampleFiles
     *                       サンプルファイル
     */
    public DiaryTypeGroupModel(final String id, final DaySheetNamingTypes daySheetNaming, final List<String> headers,
        final int fileCount, final Integer yearFrom, final Integer yearTo, final Map<String, Integer> extensions,
        final List<String> sampleFiles) {

        this(id, daySheetNaming, headers, fileCount, yearFrom, yearTo, extensions, sampleFiles, 0, List.of(),
            List.of());

    }

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param id
     *                                          タイプ ID
     * @param daySheetNaming
     *                                          日シート名パターン
     * @param headers
     *                                          ヘッダ列
     * @param fileCount
     *                                          ファイル数
     * @param yearFrom
     *                                          年の最小
     * @param yearTo
     *                                          年の最大
     * @param extensions
     *                                          拡張子別件数
     * @param sampleFiles
     *                                          サンプルファイル
     * @param sequenceFormulaMissingCount
     *                                          連番数式が欠けているファイル数
     * @param sequenceFormulaMissingFiles
     *                                          連番数式が欠けているファイル
     */
    public DiaryTypeGroupModel(final String id, final DaySheetNamingTypes daySheetNaming, final List<String> headers,
        final int fileCount, final Integer yearFrom, final Integer yearTo, final Map<String, Integer> extensions,
        final List<String> sampleFiles, final int sequenceFormulaMissingCount,
        final List<String> sequenceFormulaMissingFiles) {

        this(id, daySheetNaming, headers, fileCount, yearFrom, yearTo, extensions, sampleFiles,
            sequenceFormulaMissingCount, sequenceFormulaMissingFiles, List.of());

    }

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param id
     *                                          タイプ ID
     * @param daySheetNaming
     *                                          日シート名パターン
     * @param headers
     *                                          ヘッダ列
     * @param fileCount
     *                                          ファイル数
     * @param yearFrom
     *                                          年の最小
     * @param yearTo
     *                                          年の最大
     * @param extensions
     *                                          拡張子別件数
     * @param sampleFiles
     *                                          サンプルファイル
     * @param sequenceFormulaMissingCount
     *                                          連番数式が欠けているファイル数
     * @param sequenceFormulaMissingFiles
     *                                          連番数式が欠けているファイル
     * @param fileHints
     *                                          問題ファイルの確認位置
     */
    public DiaryTypeGroupModel(final String id, final DaySheetNamingTypes daySheetNaming, final List<String> headers,
        final int fileCount, final Integer yearFrom, final Integer yearTo, final Map<String, Integer> extensions,
        final List<String> sampleFiles, final int sequenceFormulaMissingCount,
        final List<String> sequenceFormulaMissingFiles, final List<DiaryTypeFileHintModel> fileHints) {

        this.id = id;
        this.daySheetNaming = daySheetNaming;
        this.headers = new ArrayList<>(headers);
        this.fileCount = fileCount;
        this.yearFrom = yearFrom;
        this.yearTo = yearTo;
        this.extensions = new LinkedHashMap<>(extensions);
        this.sampleFiles = new ArrayList<>(sampleFiles);
        this.sequenceFormulaMissingCount = sequenceFormulaMissingCount;
        this.sequenceFormulaMissingFiles = new ArrayList<>(sequenceFormulaMissingFiles);
        this.fileHints = new ArrayList<>(fileHints);

    }

    /**
     * 日シート名パターンを返す。
     *
     * @since 0.1.0
     *
     * @return 日シート名パターン
     */
    public DaySheetNamingTypes getDaySheetNaming() {

        final DaySheetNamingTypes result = this.daySheetNaming;
        return result;

    }

    /**
     * 拡張子別件数を返す。
     *
     * @since 0.1.0
     *
     * @return 拡張子別件数
     */
    public Map<String, Integer> getExtensions() {

        final Map<String, Integer> result = Collections.unmodifiableMap(this.extensions);
        return result;

    }

    /**
     * 問題ファイルの確認位置を返す。
     *
     * @since 0.1.0
     *
     * @return 確認位置
     */
    public List<DiaryTypeFileHintModel> getFileHints() {

        final List<DiaryTypeFileHintModel> result = Collections.unmodifiableList(this.fileHints);
        return result;

    }

    /**
     * ファイル数を返す。
     *
     * @since 0.1.0
     *
     * @return ファイル数
     */
    public int getFileCount() {

        final int result = this.fileCount;
        return result;

    }

    /**
     * ヘッダ列を返す。
     *
     * @since 0.1.0
     *
     * @return ヘッダ列
     */
    public List<String> getHeaders() {

        final List<String> result = Collections.unmodifiableList(this.headers);
        return result;

    }

    /**
     * タイプ ID を返す。
     *
     * @since 0.1.0
     *
     * @return タイプ ID
     */
    public String getId() {

        final String result = this.id;
        return result;

    }

    /**
     * サンプルファイルを返す。
     *
     * @since 0.1.0
     *
     * @return サンプルファイル
     */
    public List<String> getSampleFiles() {

        final List<String> result = Collections.unmodifiableList(this.sampleFiles);
        return result;

    }

    /**
     * 連番数式が欠けているファイル数を返す。
     *
     * @since 0.1.0
     *
     * @return 欠落ファイル数
     */
    public int getSequenceFormulaMissingCount() {

        final int result = this.sequenceFormulaMissingCount;
        return result;

    }

    /**
     * 連番数式が欠けているファイルを返す。
     *
     * @since 0.1.0
     *
     * @return 欠落ファイル
     */
    public List<String> getSequenceFormulaMissingFiles() {

        final List<String> result = Collections.unmodifiableList(this.sequenceFormulaMissingFiles);
        return result;

    }

    /**
     * 年の最小を返す。
     *
     * @since 0.1.0
     *
     * @return 年の最小
     */
    public Integer getYearFrom() {

        final Integer result = this.yearFrom;
        return result;

    }

    /**
     * 年の最大を返す。
     *
     * @since 0.1.0
     *
     * @return 年の最大
     */
    public Integer getYearTo() {

        final Integer result = this.yearTo;
        return result;

    }

}
