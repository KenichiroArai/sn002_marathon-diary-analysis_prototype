package kmg.sn.sn002.diary.repository.excel.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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

    static {

        ZipSecureFile.setMinInflateRatio(DiaryExcelDaoImpl.MIN_INFLATE_RATIO);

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
        final String            extension    = this.resolveExtension(file.getFileName().toString());

        try (InputStream inputStream = Files.newInputStream(file);
            Workbook workbook = WorkbookFactory.create(inputStream)) {

            final List<String> sheetNames = new ArrayList<>();
            final int          sheetCount = workbook.getNumberOfSheets();

            for (int i = 0; i < sheetCount; i++) {

                sheetNames.add(workbook.getSheetName(i));

            }

            /* 先頭の日シートを探す */
            Sheet daySheet = null;

            for (int i = 0; i < sheetCount; i++) {

                final String  name = workbook.getSheetName(i);
                final boolean day  = this.classifyLogic.isDaySheet(name);

                if (day) {

                    // 日シートの場合

                    // 先頭として使う
                    daySheet = workbook.getSheetAt(i);
                    break;

                }

            }

            final List<String> rawHeaders;

            if (daySheet == null) {

                // 日シートが無い場合

                // ヘッダは空
                rawHeaders = List.of();

            } else {

                // 日シートがある場合

                // 1 行目を読む
                rawHeaders = this.readFirstRowLabels(daySheet);

            }

            result = new DiaryExcelFileDto(file, relativePath, extension, sheetNames, rawHeaders);

        }

        return result;

    }

    /**
     * 1 行目のセル文字列を読む。
     *
     * @since 0.1.0
     *
     * @param sheet
     *              シート
     *
     * @return セル文字列一覧
     */
    private List<String> readFirstRowLabels(final Sheet sheet) {

        final List<String>  result        = new ArrayList<>();
        final DataFormatter dataFormatter = new DataFormatter();
        final Row           row           = sheet.getRow(0);

        if (row == null) {

            // 行が無い場合

            // 空
            return result;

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

            result.add(text);

        }

        return result;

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

            final String cached = cell.getStringCellValue().trim();
            final boolean blank = cached.isEmpty();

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
    private String resolveExtension(final String fileName) {

        final String  result;
        final String  lower  = fileName.toLowerCase(Locale.ROOT);
        final String  xlsx   = DiaryFileNameTypes.EXT_XLSX.getFileName();
        final String  xlsm   = DiaryFileNameTypes.EXT_XLSM.getFileName();
        final boolean isXlsm = lower.endsWith("." + xlsm);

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

}
