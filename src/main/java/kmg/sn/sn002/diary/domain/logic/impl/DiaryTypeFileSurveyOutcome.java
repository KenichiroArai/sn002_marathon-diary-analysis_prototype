package kmg.sn.sn002.diary.domain.logic.impl;

import java.util.List;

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

        this.success = true;
        this.relativePath = relativePath;
        this.extension = extension;
        this.headers = headers;
        this.naming = naming;
        this.fingerprint = fingerprint;
        this.year = year;
        this.sequenceFormulaMissing = sequenceFormulaMissing;
        this.errorMessage = null;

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

        this.success = false;
        this.relativePath = relativePath;
        this.extension = null;
        this.headers = null;
        this.naming = null;
        this.fingerprint = null;
        this.year = null;
        this.sequenceFormulaMissing = false;
        this.errorMessage = errorMessage;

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
