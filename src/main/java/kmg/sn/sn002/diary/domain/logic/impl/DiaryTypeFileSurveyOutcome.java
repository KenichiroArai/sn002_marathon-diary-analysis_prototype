package kmg.sn.sn002.diary.domain.logic.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import kmg.sn.sn002.diary.application.model.DiaryExcelDaySheetModel;
import kmg.sn.sn002.diary.application.types.DaySheetNamingTypes;

/**
 * 1 ファイル分の洗い出し結果（成功またはエラー）
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryTypeFileSurveyOutcome {

    /**
     * 成功したか
     *
     * @since 0.1.0
     */
    private final boolean success;

    /**
     * 相対パス
     *
     * @since 0.1.0
     */
    private final String relativePath;

    /**
     * 拡張子
     *
     * @since 0.1.0
     */
    private final String extension;

    /**
     * ヘッダ
     *
     * @since 0.1.0
     */
    private final List<String> headers;

    /**
     * 命名パターン
     *
     * @since 0.1.0
     */
    private final DaySheetNamingTypes naming;

    /**
     * 指紋
     *
     * @since 0.1.0
     */
    private final String fingerprint;

    /**
     * 年
     *
     * @since 0.1.0
     */
    private final Integer year;

    /**
     * 連番数式が欠けているか
     *
     * @since 0.1.0
     */
    private final boolean sequenceFormulaMissing;

    /**
     * エラーメッセージ
     *
     * @since 0.1.0
     */
    private final String errorMessage;

    /**
     * 全シート名
     *
     * @since 0.1.0
     */
    private final List<String> sheetNames;

    /**
     * 日シート
     *
     * @since 0.1.0
     */
    private final List<DiaryExcelDaySheetModel> daySheets;

    /**
     * 最初の連番欠落シート名
     *
     * @since 0.1.0
     */
    private final String sequenceFormulaMissingSheetName;

    /**
     * 最初の連番欠落行（1 始まり）
     *
     * @since 0.1.0
     */
    private final Integer sequenceFormulaMissingRow;

    /**
     * 最初の連番欠落列（1 始まり）
     *
     * @since 0.1.0
     */
    private final Integer sequenceFormulaMissingColumn;

    /**
     * 成功結果のコンストラクタ。連番数式の欠落は無しとする。
     *
     * @since 0.1.0
     *
     * @param relativePath
     *                     相対パス
     * @param extension
     *                     拡張子
     * @param headers
     *                     ヘッダ
     * @param naming
     *                     命名パターン
     * @param fingerprint
     *                     指紋
     * @param year
     *                     年
     */
    public DiaryTypeFileSurveyOutcome(final String relativePath, final String extension, final List<String> headers,
        final DaySheetNamingTypes naming, final String fingerprint, final Integer year) {

        this(relativePath, extension, headers, naming, fingerprint, year, false);

    }

    /**
     * 成功結果のコンストラクタ
     *
     * @since 0.1.0
     *
     * @param relativePath
     *                                  相対パス
     * @param extension
     *                                  拡張子
     * @param headers
     *                                  ヘッダ
     * @param naming
     *                                  命名パターン
     * @param fingerprint
     *                                  指紋
     * @param year
     *                                  年
     * @param sequenceFormulaMissing
     *                                  連番数式が欠けているか
     */
    public DiaryTypeFileSurveyOutcome(final String relativePath, final String extension, final List<String> headers,
        final DaySheetNamingTypes naming, final String fingerprint, final Integer year,
        final boolean sequenceFormulaMissing) {

        this(relativePath, extension, headers, naming, fingerprint, year, sequenceFormulaMissing, List.of(), List.of(),
            null, null, null);

    }

    /**
     * 成功結果のコンストラクタ
     *
     * @since 0.1.0
     *
     * @param relativePath
     *                                          相対パス
     * @param extension
     *                                          拡張子
     * @param headers
     *                                          ヘッダ
     * @param naming
     *                                          命名パターン
     * @param fingerprint
     *                                          指紋
     * @param year
     *                                          年
     * @param sequenceFormulaMissing
     *                                          連番数式が欠けているか
     * @param sheetNames
     *                                          全シート名
     * @param daySheets
     *                                          日シート
     * @param sequenceFormulaMissingSheetName
     *                                          最初の連番欠落シート名
     * @param sequenceFormulaMissingRow
     *                                          最初の連番欠落行
     * @param sequenceFormulaMissingColumn
     *                                          最初の連番欠落列
     */
    public DiaryTypeFileSurveyOutcome(final String relativePath, final String extension, final List<String> headers,
        final DaySheetNamingTypes naming, final String fingerprint, final Integer year,
        final boolean sequenceFormulaMissing, final List<String> sheetNames,
        final List<DiaryExcelDaySheetModel> daySheets, final String sequenceFormulaMissingSheetName,
        final Integer sequenceFormulaMissingRow, final Integer sequenceFormulaMissingColumn) {

        this.success = true;
        this.relativePath = relativePath;
        this.extension = extension;
        this.headers = headers;
        this.naming = naming;
        this.fingerprint = fingerprint;
        this.year = year;
        this.sequenceFormulaMissing = sequenceFormulaMissing;
        this.errorMessage = null;
        this.sheetNames = new ArrayList<>(sheetNames);
        this.daySheets = new ArrayList<>(daySheets);
        this.sequenceFormulaMissingSheetName = sequenceFormulaMissingSheetName;
        this.sequenceFormulaMissingRow = sequenceFormulaMissingRow;
        this.sequenceFormulaMissingColumn = sequenceFormulaMissingColumn;

    }

    /**
     * エラー結果のコンストラクタ
     *
     * @since 0.1.0
     *
     * @param relativePath
     *                     相対パス
     * @param errorMessage
     *                     エラーメッセージ
     */
    public DiaryTypeFileSurveyOutcome(final String relativePath, final String errorMessage) {

        this(relativePath, errorMessage, List.of());

    }

    /**
     * エラー結果のコンストラクタ
     *
     * @since 0.1.0
     *
     * @param relativePath
     *                     相対パス
     * @param errorMessage
     *                     エラーメッセージ
     * @param sheetNames
     *                     読めたシート名。読めないときは空
     */
    public DiaryTypeFileSurveyOutcome(final String relativePath, final String errorMessage,
        final List<String> sheetNames) {

        this.success = false;
        this.relativePath = relativePath;
        this.extension = null;
        this.headers = null;
        this.naming = null;
        this.fingerprint = null;
        this.year = null;
        this.sequenceFormulaMissing = false;
        this.errorMessage = errorMessage;
        this.sheetNames = new ArrayList<>(sheetNames);
        this.daySheets = List.of();
        this.sequenceFormulaMissingSheetName = null;
        this.sequenceFormulaMissingRow = null;
        this.sequenceFormulaMissingColumn = null;

    }

    /**
     * 日シートを返す。
     *
     * @since 0.1.0
     *
     * @return 日シート
     */
    public List<DiaryExcelDaySheetModel> getDaySheets() {

        final List<DiaryExcelDaySheetModel> result = Collections.unmodifiableList(this.daySheets);
        return result;

    }

    /**
     * エラーメッセージを返す。
     *
     * @since 0.1.0
     *
     * @return エラーメッセージ
     */
    public String getErrorMessage() {

        final String result = this.errorMessage;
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
     * 指紋を返す。
     *
     * @since 0.1.0
     *
     * @return 指紋
     */
    public String getFingerprint() {

        final String result = this.fingerprint;
        return result;

    }

    /**
     * ヘッダを返す。
     *
     * @since 0.1.0
     *
     * @return ヘッダ
     */
    public List<String> getHeaders() {

        final List<String> result = this.headers;
        return result;

    }

    /**
     * 命名パターンを返す。
     *
     * @since 0.1.0
     *
     * @return 命名パターン
     */
    public DaySheetNamingTypes getNaming() {

        final DaySheetNamingTypes result = this.naming;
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
     * 最初の連番欠落列を返す。
     *
     * @since 0.1.0
     *
     * @return 列番号
     */
    public Integer getSequenceFormulaMissingColumn() {

        final Integer result = this.sequenceFormulaMissingColumn;
        return result;

    }

    /**
     * 最初の連番欠落行を返す。
     *
     * @since 0.1.0
     *
     * @return 行番号
     */
    public Integer getSequenceFormulaMissingRow() {

        final Integer result = this.sequenceFormulaMissingRow;
        return result;

    }

    /**
     * 最初の連番欠落シート名を返す。
     *
     * @since 0.1.0
     *
     * @return シート名
     */
    public String getSequenceFormulaMissingSheetName() {

        final String result = this.sequenceFormulaMissingSheetName;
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

    /**
     * 年を返す。
     *
     * @since 0.1.0
     *
     * @return 年
     */
    public Integer getYear() {

        final Integer result = this.year;
        return result;

    }

    /**
     * 成功したかを返す。
     *
     * @since 0.1.0
     *
     * @return 成功なら true
     */
    public boolean isSuccess() {

        final boolean result = this.success;
        return result;

    }

    /**
     * 連番数式が欠けているかを返す。
     *
     * @since 0.1.0
     *
     * @return 欠けているなら true
     */
    public boolean isSequenceFormulaMissing() {

        final boolean result = this.sequenceFormulaMissing;
        return result;

    }

}
