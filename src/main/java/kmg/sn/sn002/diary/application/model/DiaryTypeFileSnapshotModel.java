package kmg.sn.sn002.diary.application.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import kmg.sn.sn002.diary.application.types.DaySheetNamingTypes;

/**
 * 洗い出し後に確認位置を組み立てるための 1 ファイル分の控え
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryTypeFileSnapshotModel {

    /**
     * 相対パス
     *
     * @since 0.1.0
     */
    private final String relativePath;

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
     * 日シート名パターン
     *
     * @since 0.1.0
     */
    private final DaySheetNamingTypes naming;

    /**
     * 連番数式が欠けているか
     *
     * @since 0.1.0
     */
    private final boolean sequenceFormulaMissing;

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
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param relativePath
     *                                          相対パス
     * @param sheetNames
     *                                          全シート名
     * @param daySheets
     *                                          日シート
     * @param naming
     *                                          日シート名パターン
     * @param sequenceFormulaMissing
     *                                          連番数式が欠けているか
     * @param sequenceFormulaMissingSheetName
     *                                          最初の連番欠落シート名
     * @param sequenceFormulaMissingRow
     *                                          最初の連番欠落行
     * @param sequenceFormulaMissingColumn
     *                                          最初の連番欠落列
     */
    public DiaryTypeFileSnapshotModel(final String relativePath, final List<String> sheetNames,
        final List<DiaryExcelDaySheetModel> daySheets, final DaySheetNamingTypes naming,
        final boolean sequenceFormulaMissing, final String sequenceFormulaMissingSheetName,
        final Integer sequenceFormulaMissingRow, final Integer sequenceFormulaMissingColumn) {

        this.relativePath = relativePath;
        this.sheetNames = new ArrayList<>(sheetNames);
        this.daySheets = new ArrayList<>(daySheets);
        this.naming = naming;
        this.sequenceFormulaMissing = sequenceFormulaMissing;
        this.sequenceFormulaMissingSheetName = sequenceFormulaMissingSheetName;
        this.sequenceFormulaMissingRow = sequenceFormulaMissingRow;
        this.sequenceFormulaMissingColumn = sequenceFormulaMissingColumn;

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
     * 日シート名パターンを返す。
     *
     * @since 0.1.0
     *
     * @return パターン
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
