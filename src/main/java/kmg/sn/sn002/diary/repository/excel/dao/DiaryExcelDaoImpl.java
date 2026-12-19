package kmg.sn.sn002.diary.repository.excel.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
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

import kmg.core.infrastructure.type.KmgString;
import kmg.sn.sn002.diary.domain.dto.DiaryExcelDaySheetDto;
import kmg.sn.sn002.diary.domain.dto.DiaryExcelFileDto;
import kmg.sn.sn002.diary.domain.logic.DiaryTypeClassifyLogic;
import kmg.sn.sn002.diary.domain.repository.excel.dao.DiaryExcelDao;
import kmg.sn.sn002.diary.domain.types.DiaryFileNameTypes;

/**
 * マラソン日記 Excel の一覧・構造読取 DAO の実装
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@Repository
public class DiaryExcelDaoImpl implements DiaryExcelDao {

    /**
     * 正当な Excel でも styles.xml などが高圧縮になり、既定の Zip bomb 判定（0.01）に掛かることがある。 個人のマラソン日記を読む用途のため、下限比率を緩める。
     *
     * @since 0.1.0
     */
    private static final double MIN_INFLATE_RATIO = 0.001d;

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
     * ヘッダ: 内容
     *
     * @since 0.1.0
     */
    private static final String LABEL_CONTENT = "内容"; //$NON-NLS-1$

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
     * 旧ヘッダ: 初め
     *
     * @since 0.1.0
     */
    private static final String LABEL_START_OLD_HAJIME = "初め"; //$NON-NLS-1$

    /**
     * 旧ヘッダ: 始め
     *
     * @since 0.1.0
     */
    private static final String LABEL_START_OLD_HAJIME_ALT = "始め"; //$NON-NLS-1$

    /**
     * 旧ヘッダ: 終わり
     *
     * @since 0.1.0
     */
    private static final String LABEL_END_OLD = "終わり"; //$NON-NLS-1$

    static {

        ZipSecureFile.setMinInflateRatio(DiaryExcelDaoImpl.MIN_INFLATE_RATIO);

    }

    /**
     * ヘッダ行から正規化ラベルと列番号の対応を作る。
     *
     * @since 0.1.0
     *
     * @param headerRow
     *                  ヘッダ行
     *
     * @return 正規化ラベル → 列番号
     */
    private static Map<String, Integer> buildHeaderColumnMap(final Row headerRow) {

        final Map<String, Integer> result = new LinkedHashMap<>();

        if (headerRow == null) {

            // 行が無い場合

            // 空
            return result;

        }

        final DataFormatter dataFormatter = new DataFormatter();
        final short         lastCell      = headerRow.getLastCellNum();

        for (int colIndex = 0; colIndex < lastCell; colIndex++) {

            final Cell cell = headerRow.getCell(colIndex);

            if (cell == null) {

                // セルが無い場合

                // 飛ばす
                continue;

            }

            /* 数式ヘッダか */
            if (cell.getCellType() == CellType.FORMULA) {

                // 数式の場合

                // 連番列と取り違えない
                continue;

            }

            final String  label = dataFormatter.formatCellValue(cell).trim();
            final boolean blank = KmgString.isBlank(label);

            if (blank) {

                // 空の場合

                // 飛ばす
                continue;

            }

            final String normalized = DiaryExcelDaoImpl.normalizeHeaderLabel(label);

            /* 未登録か */
            if (!result.containsKey(normalized)) {

                // 未登録の場合

                // 先頭勝ちで登録する
                result.put(normalized, colIndex);

            }

        }

        return result;

    }

    /**
     * 日シートで、最初に連番が数式でない日記データ行を探す。
     * <p>
     * ヘッダに {@code 連番} と {@code カテゴリ} があるときだけ見る。数式ヘッダ列は対象外とする。
     * </p>
     *
     * @since 0.1.0
     *
     * @param sheet
     *              日シート
     *
     * @return Excel の行番号・列番号（1 始まり）。欠落が無いときは null
     */
    private static Integer[] findSequenceMissingCell(final Sheet sheet) {

        final Integer[]            result;
        final Map<String, Integer> columns     = DiaryExcelDaoImpl.buildHeaderColumnMap(sheet.getRow(0));
        final Integer              sequenceCol = columns.get(DiaryExcelDaoImpl.LABEL_SEQUENCE);
        final Integer              categoryCol = columns.get(DiaryExcelDaoImpl.LABEL_CATEGORY);

        /* 連番とカテゴリが揃っているか */
        if ((sequenceCol == null) || (categoryCol == null)) {

            // 揃っていない場合

            // 判定しない
            result = null;
            return result;

        }

        final int lastRow = sheet.getLastRowNum();

        for (int rowIndex = 1; rowIndex <= lastRow; rowIndex++) {

            final Row     row     = sheet.getRow(rowIndex);
            final boolean dataRow = DiaryExcelDaoImpl.isDiaryDataRow(row, columns);

            /* 日記データ行か */
            if (!dataRow) {

                // データ行ではない場合

                // 飛ばす
                continue;

            }

            final boolean formula = DiaryExcelDaoImpl.isSequenceFormulaCell(row, sequenceCol);

            /* 連番が数式か */
            if (!formula) {

                // 数式ではない場合

                // 欠落位置を返す
                result = new Integer[] {
                    rowIndex + 1, sequenceCol.intValue() + 1
                };
                return result;

            }

        }

        result = null;
        return result;

    }

    /**
     * 空白相当か。揃え側の空白判定に合わせる。
     *
     * @since 0.1.0
     *
     * @param cell
     *             セル
     *
     * @return 空白相当なら true
     */
    private static boolean isBlankLike(final Cell cell) {

        final boolean result;

        if (cell == null) {

            // 無い場合

            // 空白
            result = true;
            return result;

        }

        final CellType type = cell.getCellType();

        if (type == null) {

            // 型が無い場合

            // 空白
            result = true;
            return result;

        }

        result = switch (type) {

            case BLANK   -> true;
            case STRING  -> KmgString.isBlank(cell.getStringCellValue());
            case FORMULA -> KmgString.isBlank(cell.getCellFormula());
            // $CASES-OMITTED$
            default -> false;

        };
        return result;

    }

    /**
     * 日記データ行か判定する。
     *
     * @since 0.1.0
     *
     * @param row
     *                行。無いときは false
     * @param columns
     *                ヘッダ列マップ
     *
     * @return 番号・開始・終了・内容のいずれかが非空なら true
     */
    private static boolean isDiaryDataRow(final Row row, final Map<String, Integer> columns) {

        final boolean result;

        if (row == null) {

            // 行が無い場合

            // データではない
            result = false;
            return result;

        }

        result = DiaryExcelDaoImpl.isLabelCellNonBlank(row, columns, DiaryExcelDaoImpl.LABEL_NUMBER)
            || DiaryExcelDaoImpl.isLabelCellNonBlank(row, columns, DiaryExcelDaoImpl.LABEL_START)
            || DiaryExcelDaoImpl.isLabelCellNonBlank(row, columns, DiaryExcelDaoImpl.LABEL_END)
            || DiaryExcelDaoImpl.isLabelCellNonBlank(row, columns, DiaryExcelDaoImpl.LABEL_CONTENT);
        return result;

    }

    /**
     * 指定ラベル列のセルが空白相当でないか。
     *
     * @since 0.1.0
     *
     * @param row
     *                   行
     * @param columns
     *                   ヘッダ列マップ
     * @param normalized
     *                   正規化ラベル
     *
     * @return 非空なら true
     */
    private static boolean isLabelCellNonBlank(final Row row, final Map<String, Integer> columns,
        final String normalized) {

        final boolean result;
        final Integer col = columns.get(normalized);

        if (col == null) {

            // 列が無い場合

            // 空
            result = false;

        } else {

            // 列がある場合

            // セルを見る
            result = !DiaryExcelDaoImpl.isBlankLike(row.getCell(col));

        }

        return result;

    }

    /**
     * 連番セルが数式か。
     *
     * @since 0.1.0
     *
     * @param row
     *                    行
     * @param sequenceCol
     *                    連番列
     *
     * @return 数式なら true
     */
    private static boolean isSequenceFormulaCell(final Row row, final int sequenceCol) {

        final boolean result;
        final Cell    cell = row.getCell(sequenceCol);

        if (cell == null) {

            // セルが無い場合

            // 数式ではない
            result = false;

        } else {

            // セルがある場合

            // 型を見る
            result = cell.getCellType() == CellType.FORMULA;

        }

        return result;

    }

    /**
     * 旧ヘッダ名を基準ラベルへ寄せる。
     *
     * @since 0.1.0
     *
     * @param label
     *              元ラベル
     *
     * @return 正規化後
     */
    private static String normalizeHeaderLabel(final String label) {

        final String result;

        /* 開始の旧名か */
        if (KmgString.equals(label, DiaryExcelDaoImpl.LABEL_START_OLD_HAJIME)
            || KmgString.equals(label, DiaryExcelDaoImpl.LABEL_START_OLD_HAJIME_ALT)) {

            // 旧名の場合

            // 開始へ寄せる
            result = DiaryExcelDaoImpl.LABEL_START;

        } else /* 終了の旧名か */
        if (KmgString.equals(label, DiaryExcelDaoImpl.LABEL_END_OLD)) {

            // 旧名の場合

            // 終了へ寄せる
            result = DiaryExcelDaoImpl.LABEL_END;

        } else {

            // それ以外の場合

            // そのまま
            result = label;

        }

        return result;

    }

    /**
     * 拡張子を小文字で返す。
     *
     * @since 0.1.0
     *
     * @param fileName
     *                 ファイル名
     *
     * @return 拡張子
     */
    private static String resolveExtension(final String fileName) {

        final String  result;
        final String  lower  = fileName.toLowerCase(Locale.ROOT);
        final String  xlsx   = DiaryFileNameTypes.EXT_XLSX.getFileName();
        final String  xlsm   = DiaryFileNameTypes.EXT_XLSM.getFileName();
        final boolean isXlsm = lower.endsWith("." + xlsm);               //$NON-NLS-1$

        if (isXlsm) {

            // xlsm の場合

            // xlsm
            result = xlsm;

        } else {

            // それ以外の場合

            // xlsx
            result = xlsx;

        }

        return result;

    }

    /**
     * 分類ロジック（日シート判定）
     *
     * @since 0.1.0
     */
    private final DiaryTypeClassifyLogic classifyLogic;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param classifyLogic
     *                      分類ロジック
     */
    public DiaryExcelDaoImpl(final DiaryTypeClassifyLogic classifyLogic) {

        this.classifyLogic = classifyLogic;

    }

    /**
     * {@inheritDoc}
     *
     * @since 0.1.0
     */
    @Override
    public List<Path> listExcelFiles(final Path rootDir) throws IOException {

        final List<Path> result = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(rootDir)) {

            walk.filter(Files::isRegularFile).forEach(path -> {

                final String  fileName = path.getFileName().toString();
                final boolean target   = this.classifyLogic.isTargetExcelFileName(fileName);

                if (target) {

                    // 対象の場合

                    // 一覧に加える
                    result.add(path);

                }

            });

        }

        result.sort(Path::compareTo);
        return result;

    }

    /**
     * {@inheritDoc}
     *
     * @since 0.1.0
     */
    @Override
    public DiaryExcelFileDto readExcelFile(final Path rootDir, final Path file) throws IOException {

        final DiaryExcelFileDto result;
        final String            relativePath = rootDir.relativize(file).toString().replace('\\', '/');
        final String            extension    = DiaryExcelDaoImpl.resolveExtension(file.getFileName().toString());

        try (InputStream inputStream = Files.newInputStream(file);
            Workbook workbook = WorkbookFactory.create(inputStream)) {

            final List<String> sheetNames = new ArrayList<>();
            final int          sheetCount = workbook.getNumberOfSheets();

            for (int i = 0; i < sheetCount; i++) {

                sheetNames.add(workbook.getSheetName(i));

            }

            final List<DiaryExcelDaySheetDto> daySheets                       = new ArrayList<>();
            List<String>                      rawHeaders                      = List.of();
            boolean                           sequenceFormulaMissing          = false;
            String                            sequenceFormulaMissingSheetName = null;
            Integer                           sequenceFormulaMissingRow       = null;
            Integer                           sequenceFormulaMissingColumn    = null;

            for (int i = 0; i < sheetCount; i++) {

                final String  name = workbook.getSheetName(i);
                final boolean day  = this.classifyLogic.isDaySheet(name);

                if (day) {

                    // 日シートの場合

                    // ヘッダと連番を読む
                    final Sheet         daySheet      = workbook.getSheetAt(i);
                    final List<String>  sheetHeaders  = new ArrayList<>();
                    final List<Integer> headerColumns = new ArrayList<>();
                    this.readFirstRowLabels(daySheet, sheetHeaders, headerColumns);
                    daySheets.add(new DiaryExcelDaySheetDto(name, sheetHeaders, headerColumns));

                    if (daySheets.size() == 1) {

                        // 先頭日シートの場合

                        // 分類用ヘッダとして残す
                        rawHeaders = sheetHeaders;

                    }

                    /* まだ連番欠落を見つけていないか */
                    if (!sequenceFormulaMissing) {

                        // 未検出の場合

                        // この日シートを見る
                        final Integer[] missingCell = DiaryExcelDaoImpl.findSequenceMissingCell(daySheet);

                        if (missingCell != null) {

                            // 欠落がある場合

                            // 最初の位置を残す
                            sequenceFormulaMissing = true;
                            sequenceFormulaMissingSheetName = name;
                            sequenceFormulaMissingRow = missingCell[0];
                            sequenceFormulaMissingColumn = missingCell[1];

                        }

                    }

                }

            }

            result = new DiaryExcelFileDto(file, relativePath, extension, sheetNames, rawHeaders,
                sequenceFormulaMissing, daySheets, sequenceFormulaMissingSheetName, sequenceFormulaMissingRow,
                sequenceFormulaMissingColumn);

        }

        return result;

    }

    /**
     * 1 行目のセル文字列を読む。
     *
     * @since 0.1.0
     *
     * @param sheet
     *                シート
     * @param labels
     *                読み取ったヘッダ
     * @param columns
     *                ヘッダと同じ並びの Excel 列番号（1 始まり）
     */
    private void readFirstRowLabels(final Sheet sheet, final List<String> labels, final List<Integer> columns) {

        final DataFormatter dataFormatter = new DataFormatter();
        final Row           row           = sheet.getRow(0);

        if (row == null) {

            // 行が無い場合

            // 空のまま
            return;

        }

        final short lastCell = row.getLastCellNum();

        for (int i = 0; i < lastCell; i++) {

            final Cell cell = row.getCell(i);

            if (cell == null) {

                // セルが無い場合

                // 飛ばす
                continue;

            }

            final CellType type = cell.getCellType();

            if (type == CellType.BLANK) {

                // 空白の場合

                // 飛ばす
                continue;

            }

            final String text;

            /* 数式セルか */
            if (type == CellType.FORMULA) {

                // 数式の場合

                // 文字列キャッシュ（合計数など）を優先し、無ければ数式を正規化する
                text = this.readFormulaHeaderText(cell);

            } else {

                // それ以外の場合

                // 表示文字列を使う
                text = dataFormatter.formatCellValue(cell).trim();

            }

            final boolean blank = text.isEmpty();

            if (blank) {

                // 空の場合

                // 飛ばす
                continue;

            }

            labels.add(text);
            columns.add(i + 1);

        }

    }

    /**
     * 数式ヘッダセルのラベルを返す。
     * <p>
     * 計算結果が文字列ならそれをラベルとみなす（合計数セルに数式が残っているケース）。 それ以外は数式文字列を正規化する。
     * </p>
     *
     * @since 0.1.0
     *
     * @param cell
     *             数式セル
     *
     * @return ラベル
     */
    private String readFormulaHeaderText(final Cell cell) {

        final String result;

        /* 文字列キャッシュがあるか */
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
        return result;

    }

}
