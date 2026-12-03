package kmg.sn.sn002.diaryformat.repository.dao.excel;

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
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Repository;

import kmg.core.infrastructure.utils.KmgListUtils;
import kmg.core.infrastructure.type.KmgString;
import kmg.sn.sn002.diary.domain.logic.DiaryTypeClassifyLogic;
import kmg.sn.sn002.diaryformat.domain.dto.DiaryFormatAlignFileResultDto;
import kmg.sn.sn002.diaryformat.domain.logic.DiaryFormatHeaderRules;
import kmg.sn.sn002.diaryformat.domain.repository.dao.DiaryFormatExcelDao;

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

    static {

        ZipSecureFile.setMinInflateRatio(DiaryFormatExcelDaoImpl.MIN_INFLATE_RATIO);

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
     * 表示用フォーマッタ
     *
     * @since 0.1.0
     */
    private final DataFormatter dataFormatter;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param classifyLogic
     *                     分類ロジック
     * @param headerRules
     *                     ヘッダルール
     */
    public DiaryFormatExcelDaoImpl(final DiaryTypeClassifyLogic classifyLogic,
        final DiaryFormatHeaderRules headerRules) {

        this.classifyLogic = classifyLogic;
        this.headerRules = headerRules;
        this.dataFormatter = new DataFormatter();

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
     * 1 ファイルの日シートを目標ヘッダへ揃える。
     *
     * @since 0.1.0
     *
     * @param absolutePath
     *                        ファイルの絶対パス
     * @param relativePath
     *                        ルートからの相対パス
     * @param targetHeaders
     *                        目標ヘッダ列
     * @param dryRun
     *                        適用せず計画だけか
     *
     * @return 1 ファイルの結果
     */
    @Override
    public DiaryFormatAlignFileResultDto alignFile(final Path absolutePath, final String relativePath,
        final List<String> targetHeaders, final boolean dryRun) {

        /* ファイルが無いか */
        if (!Files.isRegularFile(absolutePath)) {

            // 無い場合

            // 失敗
            final DiaryFormatAlignFileResultDto result = new DiaryFormatAlignFileResultDto(relativePath,
                DiaryFormatExcelDaoImpl.STATUS_FAILED, "ファイルがありません"); //$NON-NLS-1$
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

            final AlignOutcome              outcome = this.processWorkbook(absolutePath, targetHeaders, dryRun);
            final DiaryFormatAlignFileResultDto result = new DiaryFormatAlignFileResultDto(relativePath,
                outcome.status(), outcome.message());
            return result;

        } catch (final Exception caught) {

            // 処理に失敗した場合

            // 失敗
            final String message = DiaryFormatExcelDaoImpl.resolveFailureMessage(caught);
            final DiaryFormatAlignFileResultDto result = new DiaryFormatAlignFileResultDto(relativePath,
                DiaryFormatExcelDaoImpl.STATUS_FAILED, message);
            return result;

        }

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
     * ワークブックを開いて揃える。
     *
     * @since 0.1.0
     *
     * @param absolutePath
     *                        絶対パス
     * @param targetHeaders
     *                        目標ヘッダ
     * @param dryRun
     *                        dry-run か
     *
     * @return 処理結果
     *
     * @throws Exception
     *                     処理失敗
     */
    private AlignOutcome processWorkbook(final Path absolutePath, final List<String> targetHeaders, final boolean dryRun)
        throws Exception {

        final AlignOutcome            result;
        final List<String>            changeNotes = new ArrayList<>();
        boolean                       anyChange   = false;

        final Workbook workbook;

        // xlsx / xlsm など（読み込み後はメモリ上のブックのみ扱う）
        try (InputStream inputStream = Files.newInputStream(absolutePath)) {

            workbook = WorkbookFactory.create(inputStream);

        }

        try (Workbook workbookToClose = workbook) {

            anyChange = this.alignSheets(workbookToClose, targetHeaders, changeNotes);

            /* dry-run か */
            if (dryRun) {

                // の場合

                // 書き込まない
                result = this.buildOutcome(anyChange, changeNotes, true);
                return result;

            }

            /* 変更が無いか */
            if (!anyChange) {

                // 無い場合

                // スキップ
                result = this.buildOutcome(false, changeNotes, false);
                return result;

            }

            // 保存する
            try (FileOutputStream outputStream = new FileOutputStream(absolutePath.toFile())) {

                workbookToClose.write(outputStream);

            }

            result = this.buildOutcome(true, changeNotes, false);

        }

        return result;

    }

    /**
     * 日シートを揃える。
     *
     * @since 0.1.0
     *
     * @param workbook
     *                       ワークブック
     * @param targetHeaders
     *                       目標ヘッダ
     * @param changeNotes
     *                       変更メモ
     *
     * @return 変更があったか
     */
    private boolean alignSheets(final Workbook workbook, final List<String> targetHeaders,
        final List<String> changeNotes) {

        boolean result = false;
        final int sheetCount = workbook.getNumberOfSheets();

        for (int sheetIndex = 0; sheetIndex < sheetCount; sheetIndex++) {

            final Sheet sheet     = workbook.getSheetAt(sheetIndex);
            final String sheetName = sheet.getSheetName();
            final String normalizedName = this.classifyLogic.normalizeSheetName(sheetName);

            /* 日シートか */
            if (!this.classifyLogic.isDaySheet(normalizedName)) {

                // 日シートでない場合

                // 飛ばす
                continue;

            }

            /* シート名を数字へリネームするか */
            final String numberName = this.headerRules.toNumberSheetName(normalizedName);

            if (numberName != null) {

                /* 既に同じ名前か */
                if (!KmgString.equals(sheetName, numberName)) {

                    // 違う場合

                    // リネームする
                    workbook.setSheetName(sheetIndex, numberName);
                    changeNotes.add(KmgString.concat("シート名: ", sheetName, " -> ", numberName)); //$NON-NLS-1$ //$NON-NLS-2$
                    result = true;

                }

            }

            final boolean sheetChanged = this.rebuildSheetColumns(sheet, targetHeaders, changeNotes);
            result = result || sheetChanged;

        }

        return result;

    }

    /**
     * シート列を目標ヘッダ幅に再構成する。
     *
     * @since 0.1.0
     *
     * @param sheet
     *                       シート
     * @param targetHeaders
     *                       目標ヘッダ
     * @param changeNotes
     *                       変更メモ
     *
     * @return 変更があったか
     */
    private boolean rebuildSheetColumns(final Sheet sheet, final List<String> targetHeaders,
        final List<String> changeNotes) {

        boolean      result  = false;
        final Row    headerRow = sheet.getRow(0);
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

            /* 目標列を埋める */
            for (int colIndex = 0; colIndex < targetWidth; colIndex++) {

                final String  targetHeader = targetHeaders.get(colIndex);
                final Cell    cell         = this.getOrCreateCell(row, colIndex);

                /* 1 行目か */
                if (rowIndex == 0) {

                    /* 数式ヘッダか */
                    if (this.headerRules.isFormulaHeader(targetHeader)) {

                        // 数式を入れる
                        this.setCellFormula(cell, targetHeader);

                    } else {

                        // ラベルを入れる
                        cell.setCellValue(targetHeader);

                    }

                } else {

                    /* 数式列か */
                    if (this.headerRules.isFormulaHeader(targetHeader)) {

                        // データ行は空にする
                        cell.setBlank();

                    } else {

                        // ラベル列はソースからコピー
                        final String normalized = this.headerRules.normalizeLabel(targetHeader);
                        final Integer sourceCol = sourceByNormalized.get(normalized);

                        if (sourceCol == null) {

                            // 見つからない場合

                            // 空白
                            cell.setBlank();

                        } else {

                            // コピーする
                            final Cell sourceCell = row.getCell(sourceCol);

                            if (sourceCell == null) {

                                // 無い場合

                                // 空白
                                cell.setBlank();

                            } else {

                                // 値をコピーする
                                this.copyCellValue(sourceCell, cell);

                            }

                        }

                    }

                }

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

            final String raw = this.readCellLabel(cell);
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
                result.put(normalized, Integer.valueOf(colIndex));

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
     *                             ヘッダ行
     * @param targetHeaders
     *                             目標
     * @param sourceByNormalized
     *                             ソースマップ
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

                final Cell cell = headerRow.getCell(colIndex);
                final String actual = (cell == null) ? "" : this.readCellLabel(cell); //$NON-NLS-1$

                /* 数式が一致するか */
                if (!KmgString.equalsIgnoreCase(actual.trim(), targetHeader.trim())) {

                    // 一致しない場合

                    // 違う
                    same = false;
                    break;

                }

            } else {

                final String normalized = this.headerRules.normalizeLabel(targetHeader);
                final Integer sourceCol = sourceByNormalized.get(normalized);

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

                final Cell  cell    = headerRow.getCell(colIndex);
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

        final String result;
        final CellType type = cell.getCellType();

        /* 数式セルか */
        if (type == CellType.FORMULA) {

            // 数式の場合

            // 数式文字列
            result = cell.getCellFormula().trim();

        } else {

            // それ以外の場合

            // 表示文字列
            result = this.dataFormatter.formatCellValue(cell).trim();

        }

        return result;

    }

    /**
     * セルを取得または作成する。
     *
     * @since 0.1.0
     *
     * @param row
     *                  行
     * @param colIndex
     *                  列
     *
     * @return セル
     */
    private Cell getOrCreateCell(final Row row, final int colIndex) {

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
     * 数式をセルに設定する。
     *
     * @since 0.1.0
     *
     * @param cell
     *                  セル
     * @param formulaText
     *                  数式（= 無し可）
     */
    private void setCellFormula(final Cell cell, final String formulaText) {

        String formula = formulaText.trim();

        /* 先頭が = か */
        if (formula.startsWith("=")) { //$NON-NLS-1$

            // = がある場合

            // 除去する
            formula = formula.substring(1);

        }

        cell.setCellFormula(formula);

    }

    /**
     * セル値をコピーする。
     *
     * @since 0.1.0
     *
     * @param source
     *               コピー元
     * @param target
     *               コピー先
     */
    private void copyCellValue(final Cell source, final Cell target) {

        final CellType type = source.getCellType();

        if (type == null) {

            // 型が無い場合

            // 空白
            target.setBlank();
            return;

        }

        switch (type) {

            case BLANK -> {

                target.setBlank();

            }

            case BOOLEAN -> {

                target.setCellValue(source.getBooleanCellValue());

            }

            case NUMERIC -> {

                target.setCellValue(source.getNumericCellValue());

            }

            case STRING -> {

                target.setCellValue(source.getStringCellValue());

            }

            case FORMULA -> {

                target.setCellFormula(source.getCellFormula());

            }

            case ERROR -> {

                target.setCellErrorValue(source.getErrorCellValue());

            }

            default -> {

                target.setBlank();

            }

        }

    }

    /**
     * 処理結果を組み立てる。
     *
     * @since 0.1.0
     *
     * @param anyChange
     *                      変更があったか
     * @param changeNotes
     *                      変更メモ
     * @param dryRun
     *                      dry-run か
     *
     * @return 処理結果
     */
    private AlignOutcome buildOutcome(final boolean anyChange, final List<String> changeNotes, final boolean dryRun) {

        final AlignOutcome result;
        final String       noteText = String.join("; ", changeNotes); //$NON-NLS-1$

        /* dry-run か */
        if (dryRun) {

            /* 変更があるか */
            if (anyChange) {

                // 計画
                result = new AlignOutcome(DiaryFormatExcelDaoImpl.STATUS_PLANNED, noteText);

            } else {

                // スキップ
                result = new AlignOutcome(DiaryFormatExcelDaoImpl.STATUS_SKIPPED, "変更なし"); //$NON-NLS-1$

            }

        } else {

            /* 変更があるか */
            if (anyChange) {

                // 成功
                result = new AlignOutcome(DiaryFormatExcelDaoImpl.STATUS_SUCCESS, noteText);

            } else {

                // スキップ
                result = new AlignOutcome(DiaryFormatExcelDaoImpl.STATUS_SKIPPED, "変更なし"); //$NON-NLS-1$

            }

        }

        return result;

    }

    /**
     * 1 ファイル処理の戻り値
     *
     * @author KenichiroArai
     *
     * @since 0.1.0
     *
     * @version 0.1.0
     */
    private static final class AlignOutcome {

        /**
         * 状態
         *
         * @since 0.1.0
         */
        private final String status;

        /**
         * メッセージ
         *
         * @since 0.1.0
         */
        private final String message;

        /**
         * コンストラクタ
         *
         * @since 0.1.0
         *
         * @param status
         *                 状態
         * @param message
         *                 メッセージ
         */
        private AlignOutcome(final String status, final String message) {

            this.status = status;
            this.message = message;

        }

        /**
         * メッセージを返す。
         *
         * @since 0.1.0
         *
         * @return メッセージ
         */
        private String message() {

            final String result = this.message;
            return result;

        }

        /**
         * 状態を返す。
         *
         * @since 0.1.0
         *
         * @return 状態
         */
        private String status() {

            final String result = this.status;
            return result;

        }

    }

}