package kmg.sn.sn002.diary.repository.excel.dao;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.springframework.stereotype.Repository;

import kmg.core.infrastructure.type.KmgString;
import kmg.core.infrastructure.utils.KmgListUtils;
import kmg.sn.sn002.diary.domain.dto.DiaryFormatAlignFileResultDto;
import kmg.sn.sn002.diary.domain.logic.DiaryFormatHeaderRules;
import kmg.sn.sn002.diary.domain.logic.DiaryTypeClassifyLogic;
import kmg.sn.sn002.diary.domain.repository.excel.dao.DiaryFormatExcelDao;
import kmg.sn.sn002.diary.repository.excel.dto.DiaryFormatAlignOutcomeDto;
import kmg.sn.sn002.diary.repository.excel.dto.DiaryFormatCanonicalStylesDto;
import kmg.sn.sn002.diary.repository.excel.dto.DiaryFormatCellSnapshotDto;

/**
 * フォーマット揃え用 Excel DAO の実装
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@Repository
public class DiaryFormatExcelDaoImpl implements DiaryFormatExcelDao {

    /**
     * 正当な Excel でも styles.xml などが高圧縮になり、既定の Zip bomb 判定に掛かることがある。
     *
     * @since 0.1.0
     */
    private static final double MIN_INFLATE_RATIO = 0.001d;

    /**
     * バックアップフォルダ名の日時書式
     *
     * @since 0.1.0
     */
    private static final DateTimeFormatter BACKUP_TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"); //$NON-NLS-1$

    /**
     * 状態: 失敗
     *
     * @since 0.1.0
     */
    private static final String STATUS_FAILED = "failed"; //$NON-NLS-1$

    /**
     * 状態: 計画
     *
     * @since 0.1.0
     */
    private static final String STATUS_PLANNED = "planned"; //$NON-NLS-1$

    /**
     * 状態: スキップ
     *
     * @since 0.1.0
     */
    private static final String STATUS_SKIPPED = "skipped"; //$NON-NLS-1$

    /**
     * 状態: 成功
     *
     * @since 0.1.0
     */
    private static final String STATUS_SUCCESS = "success"; //$NON-NLS-1$

    /**
     * ヘッダ: 番号
     *
     * @since 0.1.0
     */
    private static final String LABEL_NUMBER = "番号"; //$NON-NLS-1$

    /**
     * ヘッダ: 開始
     *
     * @since 0.1.0
     */
    private static final String LABEL_START = "開始"; //$NON-NLS-1$

    /**
     * ヘッダ: 終了
     *
     * @since 0.1.0
     */
    private static final String LABEL_END = "終了"; //$NON-NLS-1$

    /**
     * ヘッダ: 時間
     *
     * @since 0.1.0
     */
    private static final String LABEL_DURATION = "時間"; //$NON-NLS-1$

    /**
     * ヘッダ: カテゴリ
     *
     * @since 0.1.0
     */
    private static final String LABEL_CATEGORY = "カテゴリ"; //$NON-NLS-1$

    /**
     * ヘッダ: 連番
     *
     * @since 0.1.0
     */
    private static final String LABEL_SEQUENCE = "連番"; //$NON-NLS-1$

    /**
     * ヘッダ: 内容
     *
     * @since 0.1.0
     */
    private static final String LABEL_CONTENT = "内容"; //$NON-NLS-1$

    /**
     * ヘッダ: チケット番号
     *
     * @since 0.1.0
     */
    private static final String LABEL_TICKET_NUMBER = "チケット番号"; //$NON-NLS-1$

    /**
     * ヘッダ: チケット状態
     *
     * @since 0.1.0
     */
    private static final String LABEL_TICKET_STATUS = "チケット状態"; //$NON-NLS-1$

    /**
     * ヘッダ: プロジェクト
     *
     * @since 0.1.0
     */
    private static final String LABEL_PROJECT = "プロジェクト"; //$NON-NLS-1$

    /**
     * ヘッダ: 合計時間
     *
     * @since 0.1.0
     */
    private static final String LABEL_TOTAL_DURATION = "合計時間"; //$NON-NLS-1$

    /**
     * 表示形式: 時刻
     *
     * @since 0.1.0
     */
    private static final String FORMAT_TIME = "h:mm"; //$NON-NLS-1$

    /**
     * 表示形式: 合計時間
     *
     * @since 0.1.0
     */
    private static final String FORMAT_TOTAL_TIME = "[h]:mm:ss"; //$NON-NLS-1$

    static {

        ZipSecureFile.setMinInflateRatio(DiaryFormatExcelDaoImpl.MIN_INFLATE_RATIO);

    }

    /**
     * スナップショットをセルへ書き戻す。
     *
     * @since 0.1.0
     *
     * @param snapshot
     *                 スナップショット
     * @param target
     *                 書き込み先
     */
    private static void applyCellSnapshot(final DiaryFormatCellSnapshotDto snapshot, final Cell target) {

        if (snapshot == null) {

            // 無い場合

            // 空白
            target.setBlank();
            return;

        }

        final CellType type = snapshot.getType();

        if (type == null) {

            // 型が無い場合

            // 空白
            target.setBlank();
            return;

        }

        /* 既存数式が残ると型が切り替わらないことがあるため先に消す */
        target.setBlank();

        switch (type) {

            case BLANK -> {

                // 既に空白
            }

            case BOOLEAN -> {

                target.setCellValue(snapshot.getBooleanValue());

            }

            case NUMERIC -> {

                target.setCellValue(snapshot.getNumericValue());

            }

            case STRING -> {

                target.setCellValue(snapshot.getStringValue());

            }

            case FORMULA -> {

                target.setCellFormula(snapshot.getFormula());

            }

            case ERROR -> {

                target.setCellErrorValue(snapshot.getErrorValue());

            }

            // $CASES-OMITTED$
            default -> {

                // 空白のまま
            }

        }

    }

    /**
     * 列幅を適用する。
     *
     * @since 0.1.0
     *
     * @param sheet
     *                           シート
     * @param targetColumnWidths
     *                           目標列幅
     */
    private static void applyColumnWidths(final Sheet sheet, final List<Integer> targetColumnWidths) {

        for (int colIndex = 0; colIndex < targetColumnWidths.size(); colIndex++) {

            sheet.setColumnWidth(colIndex, targetColumnWidths.get(colIndex));

        }

    }

    /**
     * 罫線付きスタイルの共通設定を入れる。
     *
     * @since 0.1.0
     *
     * @param style
     *              スタイル
     */
    private static void applyThinBorders(final CellStyle style) {

        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

    }

    /**
     * 処理結果を組み立てる。
     *
     * @since 0.1.0
     *
     * @param anyChange
     *                    変更があったか
     * @param changeNotes
     *                    変更メモ
     * @param dryRun
     *                    dry-run か
     *
     * @return 処理結果
     */
    private static DiaryFormatAlignOutcomeDto buildOutcome(final boolean anyChange, final List<String> changeNotes,
        final boolean dryRun) {

        final DiaryFormatAlignOutcomeDto result;
        final String                     noteText = String.join("; ", changeNotes); //$NON-NLS-1$

        /* dry-run か */
        if (dryRun) {

            /* 変更があるか */
            if (anyChange) {

                // 計画
                result = new DiaryFormatAlignOutcomeDto(DiaryFormatExcelDaoImpl.STATUS_PLANNED, noteText);

            } else {

                // スキップ
                result = new DiaryFormatAlignOutcomeDto(DiaryFormatExcelDaoImpl.STATUS_SKIPPED, "変更なし"); //$NON-NLS-1$

            }

        } else /* 変更があるか */
        if (anyChange) {

            // 成功
            result = new DiaryFormatAlignOutcomeDto(DiaryFormatExcelDaoImpl.STATUS_SUCCESS, noteText);

        } else {

            // スキップ
            result = new DiaryFormatAlignOutcomeDto(DiaryFormatExcelDaoImpl.STATUS_SKIPPED, "変更なし"); //$NON-NLS-1$

        }

        return result;

    }

    /**
     * ワークブックを静かに閉じる。
     *
     * @since 0.1.0
     *
     * @param workbook
     *                 ワークブック
     */
    private static void closeWorkbookQuietly(final Workbook workbook) {

        if (workbook == null) {

            // 無い場合

            // 何もしない
            return;

        }

        try {

            workbook.close();

        } catch (final Exception _) {

            // クローズ失敗は握りつぶす
        }

    }

    /**
     * Workbook 用の正規スタイル一式を作る。
     *
     * @since 0.1.0
     *
     * @param workbook
     *                 ワークブック
     *
     * @return スタイル一式
     */
    private static DiaryFormatCanonicalStylesDto createCanonicalStyles(final Workbook workbook) {

        final DataFormat dataFormat = workbook.createDataFormat();
        final Font       headerFont = workbook.createFont();
        headerFont.setBold(true);

        final CellStyle header = workbook.createCellStyle();
        header.setFont(headerFont);
        header.setAlignment(HorizontalAlignment.CENTER);
        header.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
        header.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        DiaryFormatExcelDaoImpl.applyThinBorders(header);

        final CellStyle headerTotalTime = workbook.createCellStyle();
        headerTotalTime.cloneStyleFrom(header);
        headerTotalTime.setDataFormat(dataFormat.getFormat(DiaryFormatExcelDaoImpl.FORMAT_TOTAL_TIME));

        final CellStyle dataLeft = workbook.createCellStyle();
        dataLeft.setAlignment(HorizontalAlignment.LEFT);
        DiaryFormatExcelDaoImpl.applyThinBorders(dataLeft);

        final CellStyle dataCenter = workbook.createCellStyle();
        dataCenter.setAlignment(HorizontalAlignment.CENTER);
        DiaryFormatExcelDaoImpl.applyThinBorders(dataCenter);

        final CellStyle dataCenterTime = workbook.createCellStyle();
        dataCenterTime.cloneStyleFrom(dataCenter);
        dataCenterTime.setDataFormat(dataFormat.getFormat(DiaryFormatExcelDaoImpl.FORMAT_TIME));

        final DiaryFormatCanonicalStylesDto result
            = new DiaryFormatCanonicalStylesDto(header, headerTotalTime, dataLeft, dataCenter, dataCenterTime);
        return result;

    }

    /**
     * セルを取得または作成する。
     *
     * @since 0.1.0
     *
     * @param row
     *                 行
     * @param colIndex
     *                 列
     *
     * @return セル
     */
    private static Cell getOrCreateCell(final Row row, final int colIndex) {

        final Cell result;
        final Cell existing = row.getCell(colIndex);

        if (existing != null) {

            // 既にある場合

            // そのまま
            result = existing;

        } else {

            // 無い場合

            // 作る
            result = row.createCell(colIndex);

        }

        return result;

    }

    /**
     * スナップショット上で日記データ行か。
     *
     * @since 0.1.0
     *
     * @param sourceByNormalized
     *                           ソース列マップ
     * @param rowSnapshot
     *                           行スナップショット
     *
     * @return 番号・開始・終了・内容のいずれかが非空なら true
     */
    private static boolean hasDiaryDataInSnapshot(final Map<String, Integer> sourceByNormalized,
        final Map<Integer, DiaryFormatCellSnapshotDto> rowSnapshot) {

        final boolean result = DiaryFormatExcelDaoImpl.isSnapshotLabelNonBlank(sourceByNormalized, rowSnapshot,
            DiaryFormatExcelDaoImpl.LABEL_NUMBER)
            || DiaryFormatExcelDaoImpl.isSnapshotLabelNonBlank(sourceByNormalized, rowSnapshot,
                DiaryFormatExcelDaoImpl.LABEL_START)
            || DiaryFormatExcelDaoImpl.isSnapshotLabelNonBlank(sourceByNormalized, rowSnapshot,
                DiaryFormatExcelDaoImpl.LABEL_END)
            || DiaryFormatExcelDaoImpl.isSnapshotLabelNonBlank(sourceByNormalized, rowSnapshot,
                DiaryFormatExcelDaoImpl.LABEL_CONTENT);
        return result;

    }

    /**
     * AutoFilter 範囲が一致するか。
     *
     * @since 0.1.0
     *
     * @param sheet
     *                   シート
     * @param lastRow
     *                   最終行
     * @param lastColumn
     *                   最終列
     *
     * @return 一致するなら true
     */
    private static boolean isAutoFilterMatching(final Sheet sheet, final int lastRow, final int lastColumn) {

        final boolean result;

        /* XSSF 以外か */
        if (!(sheet instanceof final XSSFSheet xssfSheet)) {

            // 以外の場合

            // 不一致扱い
            result = false;
            return result;

        }

        /* AutoFilter が無いか */
        if (!xssfSheet.getCTWorksheet().isSetAutoFilter()) {

            // 無い場合

            // 不一致
            result = false;
            return result;

        }

        final String           actualRef   = xssfSheet.getCTWorksheet().getAutoFilter().getRef();
        final CellRangeAddress expected    = new CellRangeAddress(0, lastRow, 0, lastColumn);
        final String           expectedRef = expected.formatAsString();
        result = KmgString.equals(actualRef, expectedRef);
        return result;

    }

    /**
     * 中央揃え対象ラベルか。
     *
     * @since 0.1.0
     *
     * @param normalized
     *                   正規化ラベル
     *
     * @return 中央揃えなら true
     */
    private static boolean isCenterAlignedLabel(final String normalized) {

        final boolean result = KmgString.equals(normalized, DiaryFormatExcelDaoImpl.LABEL_NUMBER)
            || KmgString.equals(normalized, DiaryFormatExcelDaoImpl.LABEL_TICKET_NUMBER)
            || KmgString.equals(normalized, DiaryFormatExcelDaoImpl.LABEL_SEQUENCE)
            || KmgString.equals(normalized, DiaryFormatExcelDaoImpl.LABEL_TICKET_STATUS);
        return result;

    }

    /**
     * スナップショット上のラベル列が非空か。
     *
     * @since 0.1.0
     *
     * @param sourceByNormalized
     *                           ソース列マップ
     * @param rowSnapshot
     *                           行スナップショット
     * @param normalized
     *                           正規化ラベル
     *
     * @return 非空なら true
     */
    private static boolean isSnapshotLabelNonBlank(final Map<String, Integer> sourceByNormalized,
        final Map<Integer, DiaryFormatCellSnapshotDto> rowSnapshot, final String normalized) {

        final boolean result;
        final Integer sourceCol = sourceByNormalized.get(normalized);

        if (sourceCol == null) {

            // 列が無い場合

            // 空
            result = false;

        } else {

            // 列がある場合
            final DiaryFormatCellSnapshotDto snapshot = rowSnapshot.get(sourceCol);
            result = (snapshot != null) && !snapshot.isBlankLike();

        }

        return result;

    }

    /**
     * 時刻表示の対象ラベルか。
     *
     * @since 0.1.0
     *
     * @param normalized
     *                   正規化ラベル
     *
     * @return 時刻表示なら true
     */
    private static boolean isTimeAlignedLabel(final String normalized) {

        final boolean result = KmgString.equals(normalized, DiaryFormatExcelDaoImpl.LABEL_START)
            || KmgString.equals(normalized, DiaryFormatExcelDaoImpl.LABEL_END)
            || KmgString.equals(normalized, DiaryFormatExcelDaoImpl.LABEL_DURATION);
        return result;

    }

    /**
     * 列幅の更新が必要か。
     *
     * @since 0.1.0
     *
     * @param sheet
     *                           シート
     * @param targetColumnWidths
     *                           目標列幅
     *
     * @return 必要なら true
     */
    private static boolean needsColumnWidthUpdate(final Sheet sheet, final List<Integer> targetColumnWidths) {

        boolean result = false;

        for (int colIndex = 0; colIndex < targetColumnWidths.size(); colIndex++) {

            final int expected = targetColumnWidths.get(colIndex);
            final int actual   = sheet.getColumnWidth(colIndex);

            if (actual != expected) {

                // 違う場合

                // 必要
                result = true;
                break;

            }

        }

        return result;

    }

    /**
     * ワークブックを読み込む。
     * <p>
     * 読み込み後は入力ストリームを閉じ、メモリ上のブックだけを返す。
     * </p>
     *
     * @since 0.1.0
     *
     * @param absolutePath
     *                     絶対パス
     *
     * @return ワークブック
     *
     * @throws IOException
     *                     読み込み失敗
     */
    private static Workbook readWorkbook(final Path absolutePath) throws IOException {

        final Workbook result;

        // xlsx / xlsm など
        try (InputStream inputStream = Files.newInputStream(absolutePath)) {

            result = WorkbookFactory.create(inputStream);

        }

        return result;

    }

    /**
     * 例外から失敗メッセージを作る。
     *
     * @since 0.1.0
     *
     * @param caught
     *               例外
     *
     * @return メッセージ
     */
    static String resolveFailureMessage(final Exception caught) {

        final String rawMessage = caught.getMessage();
        final String result     = (rawMessage == null) ? caught.getClass().getSimpleName() : rawMessage;
        return result;

    }

    /**
     * 数式をセルに設定する。
     *
     * @since 0.1.0
     *
     * @param cell
     *                    セル
     * @param formulaText
     *                    数式（= 無し可）
     */
    private static void setCellFormula(final Cell cell, final String formulaText) {

        String formula = formulaText.trim();

        /* 先頭が = か */
        if (formula.startsWith("=")) { //$NON-NLS-1$

            // = がある場合

            // 除去する
            formula = formula.substring(1);

        }

        cell.setBlank();
        cell.setCellFormula(formula);

    }

    /**
     * ヘッダラベルをセルに設定する。
     * <p>
     * 旧形式の合計数式（{@code SUM(D:D)} など）が同じ列に残っていると、 {@link Cell#setCellValue(String)} だけでは FORMULA のまま残ることがあるため、先に空白化する。
     * </p>
     *
     * @since 0.1.0
     *
     * @param cell
     *              セル
     * @param label
     *              ラベル
     */
    private static void setCellHeaderLabel(final Cell cell, final String label) {

        cell.setBlank();
        cell.setCellValue(label);

    }

    /**
     * 行数式を生成すべきか。
     *
     * @since 0.1.0
     *
     * @param sourceByNormalized
     *                           ソース列マップ
     * @param rowSnapshot
     *                           行スナップショット
     * @param normalized
     *                           正規化ラベル
     *
     * @return 生成するなら true
     */
    private static boolean shouldGenerateRowFormula(final Map<String, Integer> sourceByNormalized,
        final Map<Integer, DiaryFormatCellSnapshotDto> rowSnapshot, final String normalized) {

        final boolean result;
        final Integer sourceCol = sourceByNormalized.get(normalized);

        if (sourceCol == null) {

            // ソースに列が無い場合

            // 生成する
            result = true;

        } else {

            // ソースにある場合は空のときだけ生成する
            final DiaryFormatCellSnapshotDto snapshot = rowSnapshot.get(sourceCol);
            result = (snapshot == null) || snapshot.isBlankLike();

        }

        return result;

    }

    /**
     * セルをスナップショットする。
     *
     * @since 0.1.0
     *
     * @param cell
     *             セル
     *
     * @return スナップショット。セルが無いときは null
     */
    private static DiaryFormatCellSnapshotDto snapshotCell(final Cell cell) {

        final DiaryFormatCellSnapshotDto result;

        if (cell == null) {

            // 無い場合
            result = null;
            return result;

        }

        final CellType type = cell.getCellType();

        if (type == null) {

            // 型が無い場合
            result = null;
            return result;

        }

        result = switch (type) {

            case BOOLEAN ->
                new DiaryFormatCellSnapshotDto(type, cell.getBooleanCellValue(), 0.0d, null, null, (byte) 0);
            case NUMERIC ->
                new DiaryFormatCellSnapshotDto(type, false, cell.getNumericCellValue(), null, null, (byte) 0);
            case STRING  ->
                new DiaryFormatCellSnapshotDto(type, false, 0.0d, cell.getStringCellValue(), null, (byte) 0);
            case FORMULA -> new DiaryFormatCellSnapshotDto(type, false, 0.0d, null, cell.getCellFormula(), (byte) 0);
            case ERROR   -> new DiaryFormatCellSnapshotDto(type, false, 0.0d, null, null, cell.getErrorCellValue());
            case BLANK   -> new DiaryFormatCellSnapshotDto(type, false, 0.0d, null, null, (byte) 0);
            // $CASES-OMITTED$
            default -> null;

        };

        return result;

    }

    /**
     * 行の全セルをスナップショットする。
     *
     * @since 0.1.0
     *
     * @param row
     *            行
     *
     * @return 列番号 → スナップショット
     */
    private static Map<Integer, DiaryFormatCellSnapshotDto> snapshotRow(final Row row) {

        final Map<Integer, DiaryFormatCellSnapshotDto> result = new HashMap<>();
        final short                                    last   = row.getLastCellNum();

        if (last < 0) {

            // セルが無い場合
            return result;

        }

        for (int colIndex = 0; colIndex < last; colIndex++) {

            final DiaryFormatCellSnapshotDto snapshot = DiaryFormatExcelDaoImpl.snapshotCell(row.getCell(colIndex));

            if (snapshot != null) {

                // 値がある場合
                result.put(colIndex, snapshot);

            }

        }

        return result;

    }

    /**
     * 分類ロジック
     *
     * @since 0.1.0
     */
    private final DiaryTypeClassifyLogic classifyLogic;

    /**
     * ヘッダルール
     *
     * @since 0.1.0
     */
    private final DiaryFormatHeaderRules headerRules;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param classifyLogic
     *                      分類ロジック
     * @param headerRules
     *                      ヘッダルール
     */
    public DiaryFormatExcelDaoImpl(final DiaryTypeClassifyLogic classifyLogic,
        final DiaryFormatHeaderRules headerRules) {

        this.classifyLogic = classifyLogic;
        this.headerRules = headerRules;

    }

    /**
     * 1 ファイルの日シートを目標ヘッダへ揃える。
     *
     * @since 0.1.0
     *
     * @param absolutePath
     *                           ファイルの絶対パス
     * @param relativePath
     *                           ルートからの相対パス
     * @param targetHeaders
     *                           目標ヘッダ列
     * @param targetColumnWidths
     *                           目標列幅（空なら列幅は変更しない）
     * @param dryRun
     *                           適用せず計画だけか
     *
     * @return 1 ファイルの結果
     */
    @Override
    public DiaryFormatAlignFileResultDto alignFile(final Path absolutePath, final String relativePath,
        final List<String> targetHeaders, final List<Integer> targetColumnWidths, final boolean dryRun) {

        /* ファイルが無いか */
        if (!Files.isRegularFile(absolutePath)) {

            // 無い場合

            // 失敗
            final DiaryFormatAlignFileResultDto result
                = new DiaryFormatAlignFileResultDto(relativePath, DiaryFormatExcelDaoImpl.STATUS_FAILED, "ファイルがありません"); //$NON-NLS-1$
            return result;

        }

        /* 目標ヘッダが空か */
        if (KmgListUtils.isEmpty(targetHeaders)) {

            // 空の場合

            // 失敗
            final DiaryFormatAlignFileResultDto result = new DiaryFormatAlignFileResultDto(relativePath,
                DiaryFormatExcelDaoImpl.STATUS_FAILED, "基準タイプのヘッダが解決できません"); //$NON-NLS-1$
            return result;

        }

        try {

            final DiaryFormatAlignOutcomeDto    outcome = this.processWorkbook(absolutePath, targetHeaders,
                targetColumnWidths, dryRun);
            final DiaryFormatAlignFileResultDto result  = new DiaryFormatAlignFileResultDto(relativePath,
                outcome.getStatus(), outcome.getMessage());
            return result;

        } catch (final Exception caught) {

            // 処理に失敗した場合

            // 失敗
            final String                        message = DiaryFormatExcelDaoImpl.resolveFailureMessage(caught);
            final DiaryFormatAlignFileResultDto result  = new DiaryFormatAlignFileResultDto(relativePath,
                DiaryFormatExcelDaoImpl.STATUS_FAILED, message);
            return result;

        }

    }

    /**
     * 日シートを揃える。
     *
     * @since 0.1.0
     *
     * @param workbook
     *                           ワークブック
     * @param targetHeaders
     *                           目標ヘッダ
     * @param targetColumnWidths
     *                           目標列幅
     * @param styles
     *                           正規スタイル
     * @param changeNotes
     *                           変更メモ
     *
     * @return 変更があったか
     */
    private boolean alignSheets(final Workbook workbook, final List<String> targetHeaders,
        final List<Integer> targetColumnWidths, final DiaryFormatCanonicalStylesDto styles,
        final List<String> changeNotes) {

        boolean   result     = false;
        final int sheetCount = workbook.getNumberOfSheets();

        for (int sheetIndex = 0; sheetIndex < sheetCount; sheetIndex++) {

            final Sheet  sheet          = workbook.getSheetAt(sheetIndex);
            final String sheetName      = sheet.getSheetName();
            final String normalizedName = this.classifyLogic.normalizeSheetName(sheetName);

            /* 日シートか */
            if (!this.classifyLogic.isDaySheet(normalizedName)) {

                // 日シートでない場合

                // 飛ばす
                continue;

            }

            /* シート名を数字へリネームするか */
            final String numberName = this.headerRules.toNumberSheetName(normalizedName);

            /* 既に同じ名前か */
            if ((numberName != null) && !KmgString.equals(sheetName, numberName)) {

                // 違う場合

                // リネームする
                workbook.setSheetName(sheetIndex, numberName);
                changeNotes.add(KmgString.concat("シート名: ", sheetName, " -> ", numberName)); //$NON-NLS-1$ //$NON-NLS-2$
                result = true;

            }

            final boolean sheetChanged = this.rebuildSheetColumns(sheet, targetHeaders, changeNotes);
            final boolean styleNeeded  = sheetChanged || this.needsCanonicalStyleUpdate(sheet, targetHeaders);

            /* 書式を適用するか */
            if (styleNeeded) {

                // する場合

                // 正規書式を入れる
                this.applyCanonicalSheetStyles(sheet, targetHeaders, styles);
                changeNotes.add("書式を適用"); //$NON-NLS-1$
                result = true;

            }

            /* 列幅を揃えるか */
            if (KmgListUtils.isNotEmpty(targetColumnWidths)
                && DiaryFormatExcelDaoImpl.needsColumnWidthUpdate(sheet, targetColumnWidths)) {

                // する場合

                // 列幅を入れる
                DiaryFormatExcelDaoImpl.applyColumnWidths(sheet, targetColumnWidths);
                changeNotes.add("列幅を適用"); //$NON-NLS-1$
                result = true;

            }

        }

        return result;

    }

    /**
     * 日シートへ正規書式を適用する。
     *
     * @since 0.1.0
     *
     * @param sheet
     *                      シート
     * @param targetHeaders
     *                      目標ヘッダ
     * @param styles
     *                      正規スタイル
     */
    private void applyCanonicalSheetStyles(final Sheet sheet, final List<String> targetHeaders,
        final DiaryFormatCanonicalStylesDto styles) {

        final int targetWidth = targetHeaders.size();
        final int lastRow     = Math.max(sheet.getLastRowNum(), 0);

        for (int rowIndex = 0; rowIndex <= lastRow; rowIndex++) {

            Row row = sheet.getRow(rowIndex);

            if (row == null) {

                // 行が無い場合

                // 作成する
                row = sheet.createRow(rowIndex);

            }

            for (int colIndex = 0; colIndex < targetWidth; colIndex++) {

                final Cell   cell         = DiaryFormatExcelDaoImpl.getOrCreateCell(row, colIndex);
                final String targetHeader = targetHeaders.get(colIndex);

                /* ヘッダ行か */
                if (rowIndex == 0) {

                    /* 合計時間の数式ヘッダか */
                    if (this.isSumFormulaHeader(targetHeader)) {

                        // 合計時間書式
                        cell.setCellStyle(styles.getHeaderTotalTime());

                    } else {

                        // 通常ヘッダ
                        cell.setCellStyle(styles.getHeader());

                    }

                } else {

                    // データ行
                    cell.setCellStyle(this.resolveDataStyle(styles, targetHeader));

                }

            }

        }

        final int filterLastCol = this.findAutoFilterLastColumn(targetHeaders);

        /* フィルタ対象があるか */
        if (filterLastCol >= 0) {

            // ある場合

            // AutoFilter を設定する
            sheet.setAutoFilter(new CellRangeAddress(0, lastRow, 0, filterLastCol));

        }

    }

    /**
     * ルートディレクトリを兄弟フォルダへコピーする。
     *
     * @since 0.1.0
     *
     * @param rootDir
     *                ルートディレクトリ
     *
     * @return バックアップ先
     *
     * @throws IOException
     *                     コピーに失敗したとき
     */
    @Override
    public Path backupRoot(final Path rootDir) throws IOException {

        final Path   result;
        final String timestamp  = DiaryFormatExcelDaoImpl.BACKUP_TIMESTAMP.format(LocalDateTime.now());
        final String folderName = KmgString.concat(rootDir.getFileName().toString(), "_backup_", timestamp); //$NON-NLS-1$
        final Path   parent     = rootDir.getParent();
        final Path   dest       = parent.resolve(folderName);

        Files.createDirectories(dest);

        try (Stream<Path> walk = Files.walk(rootDir)) {

            walk.forEach(source -> {

                final Path target = dest.resolve(rootDir.relativize(source));

                try {

                    /* ディレクトリか */
                    if (Files.isDirectory(source)) {

                        // ディレクトリの場合

                        // 作成する
                        Files.createDirectories(target);

                    } else {

                        // ファイルの場合

                        // 親を作ってコピーする
                        Files.createDirectories(target.getParent());
                        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);

                    }

                } catch (final IOException caught) {

                    // コピーに失敗した場合

                    // 非検査例外に包む
                    throw new java.io.UncheckedIOException(caught);

                }

            });

        } catch (final java.io.UncheckedIOException caught) {

            // コピーに失敗した場合

            // 再スローする
            throw caught.getCause();

        }

        result = dest;
        return result;

    }

    /**
     * ソース列マップを作る。
     *
     * @since 0.1.0
     *
     * @param headerRow
     *                  ヘッダ行
     *
     * @return 正規化ラベル → 列番号
     */
    private Map<String, Integer> buildSourceColumnMap(final Row headerRow) {

        final Map<String, Integer> result = new LinkedHashMap<>();

        if (headerRow == null) {

            // 行が無い場合

            // 空
            return result;

        }

        final short lastCell = headerRow.getLastCellNum();

        for (int colIndex = 0; colIndex < lastCell; colIndex++) {

            final Cell cell = headerRow.getCell(colIndex);

            if (cell == null) {

                // セルが無い場合

                // 飛ばす
                continue;

            }

            final String  raw   = this.readCellLabel(cell);
            final boolean blank = KmgString.isBlank(raw);

            if (blank) {

                // 空の場合

                // 飛ばす
                continue;

            }

            /* マッピング無視ラベルか */
            if (this.headerRules.isIgnoredMappingLabel(raw)) {

                // 無視する場合

                // 飛ばす
                continue;

            }

            final String normalized = this.headerRules.normalizeLabel(raw);

            /* 既に登録済みか */
            if (!result.containsKey(normalized)) {

                // 未登録の場合

                // 先頭勝ちで登録する
                result.put(normalized, colIndex);

            }

        }

        return result;

    }

    /**
     * データ行に入れる時間・連番の数式を補完する。
     *
     * @since 0.1.0
     *
     * @param row
     *                           行
     * @param excelRow
     *                           Excel 行番号（1 始まり）
     * @param targetHeaders
     *                           目標ヘッダ
     * @param sourceByNormalized
     *                           ソース列マップ
     * @param rowSnapshot
     *                           行スナップショット
     */
    private void fillGeneratedRowFormulas(final Row row, final int excelRow, final List<String> targetHeaders,
        final Map<String, Integer> sourceByNormalized, final Map<Integer, DiaryFormatCellSnapshotDto> rowSnapshot) {

        /* データ行として扱うか */
        if (!DiaryFormatExcelDaoImpl.hasDiaryDataInSnapshot(sourceByNormalized, rowSnapshot)) {

            // データが無い場合

            // 数式を入れない
            return;

        }

        final int durationCol = this.findTargetColumnIndex(targetHeaders, DiaryFormatExcelDaoImpl.LABEL_DURATION);
        final int sequenceCol = this.findTargetColumnIndex(targetHeaders, DiaryFormatExcelDaoImpl.LABEL_SEQUENCE);
        final int startCol    = this.findTargetColumnIndex(targetHeaders, DiaryFormatExcelDaoImpl.LABEL_START);
        final int endCol      = this.findTargetColumnIndex(targetHeaders, DiaryFormatExcelDaoImpl.LABEL_END);
        final int categoryCol = this.findTargetColumnIndex(targetHeaders, DiaryFormatExcelDaoImpl.LABEL_CATEGORY);

        /* 時間列 */
        if ((durationCol >= 0) && (startCol >= 0) && (endCol >= 0) && DiaryFormatExcelDaoImpl
            .shouldGenerateRowFormula(sourceByNormalized, rowSnapshot, DiaryFormatExcelDaoImpl.LABEL_DURATION)) {

            // 時間数式を入れる
            final String startLetter = CellReference.convertNumToColString(startCol);
            final String endLetter   = CellReference.convertNumToColString(endCol);
            final String formula     = KmgString.concat("IF(", endLetter, String.valueOf(excelRow), "<>\"\",",                            //$NON-NLS-1$ //$NON-NLS-2$
                endLetter, String.valueOf(excelRow), "-", startLetter, String.valueOf(excelRow), ",0)");                                  //$NON-NLS-1$ //$NON-NLS-2$
            DiaryFormatExcelDaoImpl.setCellFormula(DiaryFormatExcelDaoImpl.getOrCreateCell(row, durationCol), formula);

        }

        /* 連番列 */
        if ((sequenceCol >= 0) && (categoryCol >= 0) && DiaryFormatExcelDaoImpl
            .shouldGenerateRowFormula(sourceByNormalized, rowSnapshot, DiaryFormatExcelDaoImpl.LABEL_SEQUENCE)) {

            // 連番数式を入れる
            final String categoryLetter = CellReference.convertNumToColString(categoryCol);
            final String formula        = KmgString.concat("COUNTIF(", categoryLetter, "$2:", categoryLetter,                            //$NON-NLS-1$ //$NON-NLS-2$
                String.valueOf(excelRow), ",", categoryLetter, String.valueOf(excelRow), ")");                                           //$NON-NLS-1$ //$NON-NLS-2$
            DiaryFormatExcelDaoImpl.setCellFormula(DiaryFormatExcelDaoImpl.getOrCreateCell(row, sequenceCol), formula);

        }

    }

    /**
     * AutoFilter の最終列を返す。
     *
     * @since 0.1.0
     *
     * @param targetHeaders
     *                      目標ヘッダ
     *
     * @return 最終列。無ければ -1
     */
    private int findAutoFilterLastColumn(final List<String> targetHeaders) {

        final int projectCol = this.findTargetColumnIndex(targetHeaders, DiaryFormatExcelDaoImpl.LABEL_PROJECT);

        if (projectCol >= 0) {

            // プロジェクトがある場合
            final int result = projectCol;
            return result;

        }

        int result = -1;

        for (int colIndex = 0; colIndex < targetHeaders.size(); colIndex++) {

            final String header = targetHeaders.get(colIndex);

            /* 数式ヘッダか合計ラベルか */
            if (this.headerRules.isFormulaHeader(header)) {

                // 数式ヘッダの場合

                // ここで止める
                break;

            }

            final String normalized = this.headerRules.normalizeLabel(header);

            if (KmgString.equals(normalized, DiaryFormatExcelDaoImpl.LABEL_TOTAL_DURATION)
                || KmgString.equals(normalized, "合計数")) { //$NON-NLS-1$

                // 合計系の場合

                // ここで止める
                break;

            }

            result = colIndex;

        }

        return result;

    }

    /**
     * 目標ヘッダ内の正規化ラベル位置を返す。
     *
     * @since 0.1.0
     *
     * @param targetHeaders
     *                      目標ヘッダ
     * @param normalized
     *                      正規化ラベル
     *
     * @return 列番号。無ければ -1
     */
    private int findTargetColumnIndex(final List<String> targetHeaders, final String normalized) {

        int result = -1;

        for (int colIndex = 0; colIndex < targetHeaders.size(); colIndex++) {

            final String header = targetHeaders.get(colIndex);

            /* 数式ヘッダは位置解決の対象外 */
            if (this.headerRules.isFormulaHeader(header)) {

                // 数式ヘッダの場合

                // 飛ばす
                continue;

            }

            final String label = this.headerRules.normalizeLabel(header);

            if (KmgString.equals(label, normalized)) {

                // 一致する場合

                // 位置を返す
                result = colIndex;
                break;

            }

        }

        return result;

    }

    /**
     * ヘッダ行が目標と同等か。
     *
     * @since 0.1.0
     *
     * @param headerRow
     *                           ヘッダ行
     * @param targetHeaders
     *                           目標
     * @param sourceByNormalized
     *                           ソースマップ
     *
     * @return 同等なら true
     */
    private boolean isHeaderRowSame(final Row headerRow, final List<String> targetHeaders,
        final Map<String, Integer> sourceByNormalized) {

        final boolean result;

        if (headerRow == null) {

            // 行が無い場合

            // 違う
            result = false;
            return result;

        }

        boolean same = true;

        for (int colIndex = 0; colIndex < targetHeaders.size(); colIndex++) {

            final String targetHeader = targetHeaders.get(colIndex);

            /* 数式ヘッダか */
            if (this.headerRules.isFormulaHeader(targetHeader)) {

                final Cell   cell   = headerRow.getCell(colIndex);
                final String actual = (cell == null) ? "" : this.readCellLabel(cell); //$NON-NLS-1$

                /* 数式が一致するか */
                if (!KmgString.equalsIgnoreCase(actual.trim(), targetHeader.trim())) {

                    // 一致しない場合

                    // 違う
                    same = false;
                    break;

                }

            } else {

                final String  normalized = this.headerRules.normalizeLabel(targetHeader);
                final Integer sourceCol  = sourceByNormalized.get(normalized);

                if (sourceCol == null) {

                    // 元列が無い場合

                    // 違う
                    same = false;
                    break;

                }

                if (sourceCol.intValue() != colIndex) {

                    // 列位置が違う場合

                    // 違う
                    same = false;
                    break;

                }

                final Cell   cell   = headerRow.getCell(colIndex);
                final String actual = (cell == null) ? "" : this.readCellLabel(cell); //$NON-NLS-1$

                /* 表示ラベルが目標と一致するか */
                if (!KmgString.equals(actual.trim(), targetHeader.trim())) {

                    // 一致しない場合

                    // 違う
                    same = false;
                    break;

                }

            }

        }

        result = same;
        return result;

    }

    /**
     * SUM 系の数式ヘッダか。
     *
     * @since 0.1.0
     *
     * @param header
     *               ヘッダ
     *
     * @return SUM なら true
     */
    private boolean isSumFormulaHeader(final String header) {

        final boolean result;

        /* 数式ヘッダか */
        if (!this.headerRules.isFormulaHeader(header)) {

            // ない場合

            // SUM ではない
            result = false;
            return result;

        }

        final String upper = header.trim().toUpperCase(java.util.Locale.ROOT);
        result = upper.startsWith("SUM("); //$NON-NLS-1$
        return result;

    }

    /**
     * 正規書式の更新が必要か。
     *
     * @since 0.1.0
     *
     * @param sheet
     *                      シート
     * @param targetHeaders
     *                      目標ヘッダ
     *
     * @return 必要なら true
     */
    private boolean needsCanonicalStyleUpdate(final Sheet sheet, final List<String> targetHeaders) {

        final boolean result;
        final Row     headerRow = sheet.getRow(0);

        /* ヘッダ行が無いか */
        if (headerRow == null) {

            // 無い場合

            // 必要
            result = true;
            return result;

        }

        final Cell firstCell = headerRow.getCell(0);

        /* 先頭セルが無いか */
        if (firstCell == null) {

            // 無い場合

            // 必要
            result = true;
            return result;

        }

        final CellStyle style = firstCell.getCellStyle();

        /* 黄塗りでないか */
        if ((style.getFillPattern() != FillPatternType.SOLID_FOREGROUND)
            || (style.getFillForegroundColor() != IndexedColors.YELLOW.getIndex())) {

            // 黄塗りでない場合

            // 必要
            result = true;
            return result;

        }

        final int filterLastCol = this.findAutoFilterLastColumn(targetHeaders);

        /* フィルタ対象が無いか */
        if (filterLastCol < 0) {

            // 無い場合

            // ヘッダ色だけで足りる
            result = false;
            return result;

        }

        final int lastRow = Math.max(sheet.getLastRowNum(), 0);
        result = !DiaryFormatExcelDaoImpl.isAutoFilterMatching(sheet, lastRow, filterLastCol);
        return result;

    }

    /**
     * ワークブックを開いて揃える。
     *
     * @since 0.1.0
     *
     * @param absolutePath
     *                           絶対パス
     * @param targetHeaders
     *                           目標ヘッダ
     * @param targetColumnWidths
     *                           目標列幅
     * @param dryRun
     *                           dry-run か
     *
     * @return 処理結果
     *
     * @throws Exception
     *                   処理失敗
     */
    private DiaryFormatAlignOutcomeDto processWorkbook(final Path absolutePath, final List<String> targetHeaders,
        final List<Integer> targetColumnWidths, final boolean dryRun) throws Exception {

        final DiaryFormatAlignOutcomeDto result;
        final List<String>               changeNotes = new ArrayList<>();

        try (Workbook workbook = DiaryFormatExcelDaoImpl.readWorkbook(absolutePath)) {

            final DiaryFormatCanonicalStylesDto styles    = DiaryFormatExcelDaoImpl.createCanonicalStyles(workbook);
            final boolean                       anyChange = this.alignSheets(workbook, targetHeaders,
                targetColumnWidths, styles, changeNotes);

            /* dry-run か */
            if (dryRun) {

                // の場合

                // 書き込まない
                result = DiaryFormatExcelDaoImpl.buildOutcome(anyChange, changeNotes, true);

            } else if (!anyChange) {

                // 変更が無い場合

                // スキップ
                result = DiaryFormatExcelDaoImpl.buildOutcome(false, changeNotes, false);

            } else {

                // 変更がある場合

                // 保存する
                try (FileOutputStream outputStream = new FileOutputStream(absolutePath.toFile())) {

                    workbook.write(outputStream);

                }

                result = DiaryFormatExcelDaoImpl.buildOutcome(true, changeNotes, false);

            }

        }

        return result;

    }

    /**
     * セルラベルを読む。
     *
     * @since 0.1.0
     *
     * @param cell
     *             セル
     *
     * @return ラベル
     */
    private String readCellLabel(final Cell cell) {

        final String   result;
        final CellType type = cell.getCellType();

        /* 数式セルか */
        if (type == CellType.FORMULA) {

            // 数式の場合

            /* 文字列キャッシュ（合計数など）があるか */
            if (cell.getCachedFormulaResultType() == CellType.STRING) {

                final String  cached = cell.getStringCellValue().trim();
                final boolean blank  = cached.isEmpty();

                if (!blank) {

                    // 文字列ラベルがある場合
                    result = cached;
                    return result;

                }

            }

            // 数式を正規化する
            result = this.classifyLogic.canonicalizeFormulaHeader(cell.getCellFormula());

        } else {

            // それ以外の場合

            // 表示文字列（呼び出し単位で生成し、並列実行時も安全にする）
            final DataFormatter dataFormatter = new DataFormatter();
            result = dataFormatter.formatCellValue(cell).trim();

        }

        return result;

    }

    /**
     * 基準ファイルの最初の日シートから列幅を読む。
     *
     * @since 0.1.0
     *
     * @param absolutePath
     *                     ファイルの絶対パス
     * @param columnCount
     *                     読む列数
     *
     * @return 列幅一覧。読めない場合は空
     */
    @Override
    public List<Integer> readDaySheetColumnWidths(final Path absolutePath, final int columnCount) {

        List<Integer> result = List.of();

        /* パスが無いか */
        if (absolutePath == null) {

            // 無い場合

            // 空
            return result;

        }

        /* 列数が無いか */
        if (columnCount <= 0) {

            // 無い場合

            // 空
            return result;

        }

        /* 通常ファイルでないか */
        if (!Files.isRegularFile(absolutePath)) {

            // でない場合

            // 空
            return result;

        }

        Workbook workbook = null;

        try (InputStream inputStream = Files.newInputStream(absolutePath)) {

            workbook = WorkbookFactory.create(inputStream);
            Sheet     daySheet   = null;
            final int sheetCount = workbook.getNumberOfSheets();

            for (int sheetIndex = 0; sheetIndex < sheetCount; sheetIndex++) {

                final Sheet  sheet          = workbook.getSheetAt(sheetIndex);
                final String normalizedName = this.classifyLogic.normalizeSheetName(sheet.getSheetName());

                /* 日シートか */
                if (this.classifyLogic.isDaySheet(normalizedName)) {

                    // 日シートの場合

                    // 採用する
                    daySheet = sheet;
                    break;

                }

            }

            /* 日シートが無いか */
            if (daySheet == null) {

                // 無い場合

                // 空
                result = List.of();

            } else {

                // ある場合

                // 列幅を集める
                final List<Integer> widths = new ArrayList<>();

                for (int colIndex = 0; colIndex < columnCount; colIndex++) {

                    widths.add(daySheet.getColumnWidth(colIndex));

                }

                result = widths;

            }

        } catch (final Exception _) {

            // 読めない場合

            // 空
            result = List.of();

        } finally {

            DiaryFormatExcelDaoImpl.closeWorkbookQuietly(workbook);

        }

        return result;

    }

    /**
     * シート列を目標ヘッダ幅に再構成する。
     *
     * @since 0.1.0
     *
     * @param sheet
     *                      シート
     * @param targetHeaders
     *                      目標ヘッダ
     * @param changeNotes
     *                      変更メモ
     *
     * @return 変更があったか
     */
    private boolean rebuildSheetColumns(final Sheet sheet, final List<String> targetHeaders,
        final List<String> changeNotes) {

        boolean                    result             = false;
        final Row                  headerRow          = sheet.getRow(0);
        final Map<String, Integer> sourceByNormalized = this.buildSourceColumnMap(headerRow);

        /* 現在のヘッダ行と目標が同じか */
        final boolean headerSame = this.isHeaderRowSame(headerRow, targetHeaders, sourceByNormalized);

        if (!headerSame) {

            // 違う場合

            // ヘッダ変更あり
            changeNotes.add("ヘッダ列を再構成"); //$NON-NLS-1$
            result = true;

        }

        final int targetWidth = targetHeaders.size();
        final int lastRow     = sheet.getLastRowNum();

        for (int rowIndex = 0; rowIndex <= lastRow; rowIndex++) {

            Row row = sheet.getRow(rowIndex);

            if (row == null) {

                // 行が無い場合

                // 作成する
                row = sheet.createRow(rowIndex);

            }

            /* 書き込み前に行をスナップショットする */
            final Map<Integer, DiaryFormatCellSnapshotDto> rowSnapshot = DiaryFormatExcelDaoImpl.snapshotRow(row);

            /* 目標列を埋める */
            for (int colIndex = 0; colIndex < targetWidth; colIndex++) {

                final String targetHeader = targetHeaders.get(colIndex);
                final Cell   cell         = DiaryFormatExcelDaoImpl.getOrCreateCell(row, colIndex);

                /* 1 行目か */
                if (rowIndex == 0) {

                    /* 数式ヘッダか */
                    if (this.headerRules.isFormulaHeader(targetHeader)) {

                        // 数式を入れる
                        DiaryFormatExcelDaoImpl.setCellFormula(cell, targetHeader);

                    } else {

                        // ラベルを入れる（旧 SUM 数式が残らないよう先に空白化）
                        DiaryFormatExcelDaoImpl.setCellHeaderLabel(cell, targetHeader);

                    }

                } else /* 数式列か */
                if (this.headerRules.isFormulaHeader(targetHeader)) {

                    // データ行は空にする
                    cell.setBlank();

                } else {

                    // ラベル列はスナップショットからコピー
                    final String  normalized = this.headerRules.normalizeLabel(targetHeader);
                    final Integer sourceCol  = sourceByNormalized.get(normalized);

                    if (sourceCol == null) {

                        // 見つからない場合

                        // 空白
                        cell.setBlank();

                    } else {

                        // スナップショットから書き戻す
                        DiaryFormatExcelDaoImpl.applyCellSnapshot(rowSnapshot.get(sourceCol), cell);

                    }

                }

            }

            /* データ行の時間・連番数式を補完する */
            if (rowIndex > 0) {

                // データ行の場合
                this.fillGeneratedRowFormulas(row, rowIndex + 1, targetHeaders, sourceByNormalized, rowSnapshot);

            }

            /* 余分な列を消す */
            final short oldLast = row.getLastCellNum();

            if (oldLast > targetWidth) {

                for (int colIndex = targetWidth; colIndex < oldLast; colIndex++) {

                    final Cell extra = row.getCell(colIndex);

                    if (extra != null) {

                        // セルがある場合

                        // 消す
                        row.removeCell(extra);
                        result = true;

                    }

                }

            }

        }

        return result;

    }

    /**
     * データ行のスタイルを解決する。
     *
     * @since 0.1.0
     *
     * @param styles
     *                     正規スタイル
     * @param targetHeader
     *                     目標ヘッダ
     *
     * @return スタイル
     */
    private CellStyle resolveDataStyle(final DiaryFormatCanonicalStylesDto styles, final String targetHeader) {

        final CellStyle result;

        /* 数式ヘッダか */
        if (this.headerRules.isFormulaHeader(targetHeader)) {

            // 数式ヘッダの場合

            // 左揃え
            result = styles.getDataLeft();
            return result;

        }

        final String normalized = this.headerRules.normalizeLabel(targetHeader);

        /* 時刻列か */
        if (DiaryFormatExcelDaoImpl.isTimeAlignedLabel(normalized)) {

            // 時刻列の場合

            // 中央＋時刻
            result = styles.getDataCenterTime();

        } else if (DiaryFormatExcelDaoImpl.isCenterAlignedLabel(normalized)) {

            // 中央揃え列の場合

            // 中央
            result = styles.getDataCenter();

        } else {

            // それ以外の場合

            // 左揃え
            result = styles.getDataLeft();

        }

        return result;

    }

}
