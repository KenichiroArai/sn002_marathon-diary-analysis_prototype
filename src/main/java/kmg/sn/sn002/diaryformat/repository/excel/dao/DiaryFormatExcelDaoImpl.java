package kmg.sn.sn002.diaryformat.repository.excel.dao;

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
import org.apache.poi.ss.util.CellReference;
import org.springframework.stereotype.Repository;

import kmg.core.infrastructure.type.KmgString;
import kmg.core.infrastructure.utils.KmgListUtils;
import kmg.sn.sn002.diary.domain.logic.DiaryTypeClassifyLogic;
import kmg.sn.sn002.diaryformat.domain.dto.DiaryFormatAlignFileResultDto;
import kmg.sn.sn002.diaryformat.domain.logic.DiaryFormatHeaderRules;
import kmg.sn.sn002.diaryformat.domain.repository.excel.dao.DiaryFormatExcelDao;
import kmg.sn.sn002.diaryformat.repository.excel.dto.DiaryFormatAlignOutcomeDto;
import kmg.sn.sn002.diaryformat.repository.excel.dto.DiaryFormatCellSnapshotDto;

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

    static {

        ZipSecureFile.setMinInflateRatio(DiaryFormatExcelDaoImpl.MIN_INFLATE_RATIO);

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
     *                      分類ロジック
     * @param headerRules
     *                      ヘッダルール
     */
    public DiaryFormatExcelDaoImpl(final DiaryTypeClassifyLogic classifyLogic,
        final DiaryFormatHeaderRules headerRules) {

        this.classifyLogic = classifyLogic;
        this.headerRules = headerRules;
        this.dataFormatter = new DataFormatter();

    }

    /**
     * 1 ファイルの日シートを目標ヘッダへ揃える。
     *
     * @since 0.1.0
     *
     * @param absolutePath
     *                      ファイルの絶対パス
     * @param relativePath
     *                      ルートからの相対パス
     * @param targetHeaders
     *                      目標ヘッダ列
     * @param dryRun
     *                      適用せず計画だけか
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

            final DiaryFormatAlignOutcomeDto    outcome = this.processWorkbook(absolutePath, targetHeaders, dryRun);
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
     *                      ワークブック
     * @param targetHeaders
     *                      目標ヘッダ
     * @param changeNotes
     *                      変更メモ
     *
     * @return 変更があったか
     */
    private boolean alignSheets(final Workbook workbook, final List<String> targetHeaders,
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
     * スナップショットをセルへ書き戻す。
     *
     * @since 0.1.0
     *
     * @param snapshot
     *                 スナップショット
     * @param target
     *                 書き込み先
     */
    private void applyCellSnapshot(final DiaryFormatCellSnapshotDto snapshot, final Cell target) {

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

        switch (type) {

            case BLANK -> {

                target.setBlank();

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

            default -> {

                target.setBlank();

            }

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
    private DiaryFormatAlignOutcomeDto buildOutcome(final boolean anyChange, final List<String> changeNotes,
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
     * ワークブックを静かに閉じる。
     *
     * @since 0.1.0
     *
     * @param workbook
     *                 ワークブック
     */
    private void closeWorkbookQuietly(final Workbook workbook) {

        if (workbook == null) {

            // 無い場合

            // 何もしない
            return;

        }

        try {

            workbook.close();

        } catch (final Exception ignored) {

            // クローズ失敗は握りつぶす
        }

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

        // スナップショット経由で書き戻す
        this.applyCellSnapshot(this.snapshotCell(source), target);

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
        if (!this.hasDiaryDataInSnapshot(sourceByNormalized, rowSnapshot)) {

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
        if ((durationCol >= 0) && (startCol >= 0) && (endCol >= 0)
            && this.shouldGenerateRowFormula(sourceByNormalized, rowSnapshot, DiaryFormatExcelDaoImpl.LABEL_DURATION)) {

            // 時間数式を入れる
            final String startLetter = CellReference.convertNumToColString(startCol);
            final String endLetter   = CellReference.convertNumToColString(endCol);
            final String formula     = KmgString.concat("IF(", endLetter, String.valueOf(excelRow), "<>\"\",",                            //$NON-NLS-1$ //$NON-NLS-2$
                endLetter, String.valueOf(excelRow), "-", startLetter, String.valueOf(excelRow), ",0)");                                  //$NON-NLS-1$ //$NON-NLS-2$
            this.setCellFormula(this.getOrCreateCell(row, durationCol), formula);

        }

        /* 連番列 */
        if ((sequenceCol >= 0) && (categoryCol >= 0)
            && this.shouldGenerateRowFormula(sourceByNormalized, rowSnapshot, DiaryFormatExcelDaoImpl.LABEL_SEQUENCE)) {

            // 連番数式を入れる
            final String categoryLetter = CellReference.convertNumToColString(categoryCol);
            final String formula        = KmgString.concat("COUNTIF(", categoryLetter, "$2:", categoryLetter,                            //$NON-NLS-1$ //$NON-NLS-2$
                String.valueOf(excelRow), ",", categoryLetter, String.valueOf(excelRow), ")");                                           //$NON-NLS-1$ //$NON-NLS-2$
            this.setCellFormula(this.getOrCreateCell(row, sequenceCol), formula);

        }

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
    private boolean hasDiaryDataInSnapshot(final Map<String, Integer> sourceByNormalized,
        final Map<Integer, DiaryFormatCellSnapshotDto> rowSnapshot) {

        final boolean result
            = this.isSnapshotLabelNonBlank(sourceByNormalized, rowSnapshot, DiaryFormatExcelDaoImpl.LABEL_NUMBER)
                || this.isSnapshotLabelNonBlank(sourceByNormalized, rowSnapshot, DiaryFormatExcelDaoImpl.LABEL_START)
                || this.isSnapshotLabelNonBlank(sourceByNormalized, rowSnapshot, DiaryFormatExcelDaoImpl.LABEL_END)
                || this.isSnapshotLabelNonBlank(sourceByNormalized, rowSnapshot, DiaryFormatExcelDaoImpl.LABEL_CONTENT);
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
    private boolean isSnapshotLabelNonBlank(final Map<String, Integer> sourceByNormalized,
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
     * ワークブックを開いて揃える。
     *
     * @since 0.1.0
     *
     * @param absolutePath
     *                      絶対パス
     * @param targetHeaders
     *                      目標ヘッダ
     * @param dryRun
     *                      dry-run か
     *
     * @return 処理結果
     *
     * @throws Exception
     *                   処理失敗
     */
    private DiaryFormatAlignOutcomeDto processWorkbook(final Path absolutePath, final List<String> targetHeaders,
        final boolean dryRun) throws Exception {

        final DiaryFormatAlignOutcomeDto result;
        final List<String>               changeNotes = new ArrayList<>();
        Workbook                         workbook    = null;

        try {

            // xlsx / xlsm など（読み込み後はメモリ上のブックのみ扱う）
            try (InputStream inputStream = Files.newInputStream(absolutePath)) {

                workbook = WorkbookFactory.create(inputStream);

            }

            final boolean anyChange = this.alignSheets(workbook, targetHeaders, changeNotes);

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

                workbook.write(outputStream);

            }

            result = this.buildOutcome(true, changeNotes, false);

        } finally {

            this.closeWorkbookQuietly(workbook);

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
            final Map<Integer, DiaryFormatCellSnapshotDto> rowSnapshot = this.snapshotRow(row);

            /* 目標列を埋める */
            for (int colIndex = 0; colIndex < targetWidth; colIndex++) {

                final String targetHeader = targetHeaders.get(colIndex);
                final Cell   cell         = this.getOrCreateCell(row, colIndex);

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
                        this.applyCellSnapshot(rowSnapshot.get(sourceCol), cell);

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
     * 数式をセルに設定する。
     *
     * @since 0.1.0
     *
     * @param cell
     *                    セル
     * @param formulaText
     *                    数式（= 無し可）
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
    private boolean shouldGenerateRowFormula(final Map<String, Integer> sourceByNormalized,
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
    private DiaryFormatCellSnapshotDto snapshotCell(final Cell cell) {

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
            default      -> null;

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
    private Map<Integer, DiaryFormatCellSnapshotDto> snapshotRow(final Row row) {

        final Map<Integer, DiaryFormatCellSnapshotDto> result = new HashMap<>();
        final short                                    last   = row.getLastCellNum();

        if (last < 0) {

            // セルが無い場合
            return result;

        }

        for (int colIndex = 0; colIndex < last; colIndex++) {

            final DiaryFormatCellSnapshotDto snapshot = this.snapshotCell(row.getCell(colIndex));

            if (snapshot != null) {

                // 値がある場合
                result.put(colIndex, snapshot);

            }

        }

        return result;

    }

}
