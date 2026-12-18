package kmg.sn.sn002.diary.domain.dto;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import kmg.sn.sn002.diary.application.model.DiaryExcelDaySheetModel;
import kmg.sn.sn002.diary.application.model.DiaryExcelFileModel;

/**
 * Excel ファイルの構造（repository との受け渡し）
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryExcelFileDto {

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
     * 連番数式が欠けているか
     *
     * @since 0.1.0
     */
    private final boolean sequenceFormulaMissing;

    /**
     * 日シート
     *
     * @since 0.1.0
     */
    private final List<DiaryExcelDaySheetDto> daySheets;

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
     * コンストラクタ。連番数式の欠落は無しとする。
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
     *                     先頭日シートのヘッダ（生）。日シートが無いときは空
     */
    public DiaryExcelFileDto(final Path absolutePath, final String relativePath, final String extension,
        final List<String> sheetNames, final List<String> rawHeaders) {

        this(absolutePath, relativePath, extension, sheetNames, rawHeaders, false);

    }

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param absolutePath
     *                                  絶対パス
     * @param relativePath
     *                                  相対パス
     * @param extension
     *                                  拡張子
     * @param sheetNames
     *                                  全シート名
     * @param rawHeaders
     *                                  先頭日シートのヘッダ（生）。日シートが無いときは空
     * @param sequenceFormulaMissing
     *                                  日記データ行の連番が数式でないとき true
     */
    public DiaryExcelFileDto(final Path absolutePath, final String relativePath, final String extension,
        final List<String> sheetNames, final List<String> rawHeaders, final boolean sequenceFormulaMissing) {

        this(absolutePath, relativePath, extension, sheetNames, rawHeaders, sequenceFormulaMissing, List.of(), null,
            null, null);

    }

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param absolutePath
     *                                          絶対パス
     * @param relativePath
     *                                          相対パス
     * @param extension
     *                                          拡張子
     * @param sheetNames
     *                                          全シート名
     * @param rawHeaders
     *                                          先頭日シートのヘッダ（生）。日シートが無いときは空
     * @param sequenceFormulaMissing
     *                                          日記データ行の連番が数式でないとき true
     * @param daySheets
     *                                          日シート
     * @param sequenceFormulaMissingSheetName
     *                                          最初の連番欠落シート名
     * @param sequenceFormulaMissingRow
     *                                          最初の連番欠落行
     * @param sequenceFormulaMissingColumn
     *                                          最初の連番欠落列
     */
    public DiaryExcelFileDto(final Path absolutePath, final String relativePath, final String extension,
        final List<String> sheetNames, final List<String> rawHeaders, final boolean sequenceFormulaMissing,
        final List<DiaryExcelDaySheetDto> daySheets, final String sequenceFormulaMissingSheetName,
        final Integer sequenceFormulaMissingRow, final Integer sequenceFormulaMissingColumn) {

        this.absolutePath = absolutePath;
        this.relativePath = relativePath;
        this.extension = extension;
        this.sheetNames = new ArrayList<>(sheetNames);
        this.rawHeaders = new ArrayList<>(rawHeaders);
        this.sequenceFormulaMissing = sequenceFormulaMissing;
        this.daySheets = new ArrayList<>(daySheets);
        this.sequenceFormulaMissingSheetName = sequenceFormulaMissingSheetName;
        this.sequenceFormulaMissingRow = sequenceFormulaMissingRow;
        this.sequenceFormulaMissingColumn = sequenceFormulaMissingColumn;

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
     * 日シートを返す。
     *
     * @since 0.1.0
     *
     * @return 日シート
     */
    public List<DiaryExcelDaySheetDto> getDaySheets() {

        final List<DiaryExcelDaySheetDto> result = Collections.unmodifiableList(this.daySheets);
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

    /**
     * 業務モデルへ変換する。
     *
     * @since 0.1.0
     *
     * @return 業務モデル
     */
    public DiaryExcelFileModel toModel() {

        final List<DiaryExcelDaySheetModel> daySheetModels = new ArrayList<>();

        for (final DiaryExcelDaySheetDto daySheet : this.daySheets) {

            daySheetModels.add(daySheet.toModel());

        }

        final DiaryExcelFileModel result = new DiaryExcelFileModel(this.absolutePath, this.relativePath, this.extension,
            this.sheetNames, this.rawHeaders, this.sequenceFormulaMissing, daySheetModels,
            this.sequenceFormulaMissingSheetName, this.sequenceFormulaMissingRow, this.sequenceFormulaMissingColumn);
        return result;

    }

}
