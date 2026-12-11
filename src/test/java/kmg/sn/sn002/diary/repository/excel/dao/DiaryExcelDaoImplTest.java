package kmg.sn.sn002.diary.repository.excel.dao;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import kmg.sn.sn002.diary.domain.dto.DiaryExcelFileDto;
import kmg.sn.sn002.diary.domain.logic.DiaryTypeClassifyLogic;

/**
 * {@link DiaryExcelDaoImpl} のテスト
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@SuppressWarnings({
    "nls", "static-method"
})
public class DiaryExcelDaoImplTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryExcelDaoImplTest() {

        // 処理なし
    }

    /**
     * list / read のテスト - 正常系
     *
     * @since 0.1.0
     *
     * @param tempDir
     *                一時ディレクトリ
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testListAndRead_normal(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path yearDir = tempDir.resolve("2006年");
        Files.createDirectories(yearDir);
        final Path excel = yearDir.resolve("マラソン日記_2006年07月.xlsx");
        this.writeSampleWorkbook(excel, "7月", "1日", "番号", "初め", "終わり", "内容");
        this.writeSampleWorkbook(yearDir.resolve("other.xlsx"), "7月", "1");
        Files.writeString(tempDir.resolve("管理.xlsx"), "skip");
        Files.writeString(yearDir.resolve("note.txt"), "skip");

        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final List<Path>        files = testTarget.listExcelFiles(tempDir);
        final DiaryExcelFileDto dto   = testTarget.readExcelFile(tempDir, excel);

        /* 検証の実施 */
        Assertions.assertEquals(1, files.size(), "対象ファイル数");
        Assertions.assertEquals("xlsx", dto.getExtension());
        Assertions.assertEquals("2006年/マラソン日記_2006年07月.xlsx", dto.getRelativePath());
        Assertions.assertEquals(List.of("7月", "1日"), dto.getSheetNames());
        Assertions.assertEquals(List.of("番号", "初め", "終わり", "内容", "1.5"), dto.getRawHeaders());
        Assertions.assertEquals(excel, dto.getAbsolutePath());
        Assertions.assertEquals(List.of("番号", "初め", "終わり", "内容", "1.5"), dto.toModel().getRawHeaders());

    }

    /**
     * read のテスト - 正常系:数式セルは数式文字列をヘッダにする
     *
     * @since 0.1.0
     *
     * @param tempDir
     *                一時ディレクトリ
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testRead_normalFormulaHeader(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path yearDir = tempDir.resolve("2026年");
        Files.createDirectories(yearDir);
        final Path excel = yearDir.resolve("マラソン日記_2026年12月.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final var sheet = workbook.createSheet("1");
            final var row   = sheet.createRow(0);
            row.createCell(0).setCellValue("合計時間");
            row.createCell(1).setCellFormula("SUM(D:D)");
            row.createCell(2).setCellValue("合計数");
            row.createCell(3).setCellFormula("COUNT(A:A)");

            try (OutputStream out = Files.newOutputStream(excel)) {

                workbook.write(out);

            }

        }

        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryExcelFileDto dto = testTarget.readExcelFile(tempDir, excel);

        /* 検証の実施 */
        Assertions.assertEquals(List.of("合計時間", "SUM(D:D)", "合計数", "COUNT(A:A)"), dto.getRawHeaders());

    }

    /**
     * read のテスト - 正常系:IFERROR(SUM) は SUM(D:D) に正規化する
     *
     * @since 0.1.0
     *
     * @param tempDir
     *                一時ディレクトリ
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testRead_normalIferrorSumFormulaHeader(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path yearDir = tempDir.resolve("2006年");
        Files.createDirectories(yearDir);
        final Path excel = yearDir.resolve("マラソン日記_2006年07月.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final var sheet = workbook.createSheet("1");
            final var row   = sheet.createRow(0);
            row.createCell(0).setCellValue("合計時間");
            row.createCell(1).setCellFormula("IFERROR(SUM(D2:D2),0)");
            row.createCell(2).setCellValue("合計数");
            row.createCell(3).setCellFormula("COUNT(A:A)");

            try (OutputStream out = Files.newOutputStream(excel)) {

                workbook.write(out);

            }

        }

        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryExcelFileDto dto = testTarget.readExcelFile(tempDir, excel);

        /* 検証の実施 */
        Assertions.assertEquals(List.of("合計時間", "SUM(D:D)", "合計数", "COUNT(A:A)"), dto.getRawHeaders());

    }

    /**
     * read のテスト - 正常系:数式の文字列キャッシュをラベルとして読む
     *
     * @since 0.1.0
     *
     * @param tempDir
     *                一時ディレクトリ
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testRead_normalFormulaStringCacheLabel(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path yearDir = tempDir.resolve("2006年");
        Files.createDirectories(yearDir);
        final Path excel = yearDir.resolve("マラソン日記_2006年08月.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final var          sheet = workbook.createSheet("1");
            final var          row   = sheet.createRow(0);
            final XSSFCell     cell  = (XSSFCell) row.createCell(0);
            cell.setCellFormula("SUM(D:D)");
            cell.getCTCell().setT(org.openxmlformats.schemas.spreadsheetml.x2006.main.STCellType.STR);
            cell.getCTCell().setV("合計数");

            try (OutputStream out = Files.newOutputStream(excel)) {

                workbook.write(out);

            }

        }

        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryExcelFileDto dto = testTarget.readExcelFile(tempDir, excel);

        /* 検証の実施 */
        Assertions.assertEquals(List.of("合計数"), dto.getRawHeaders());

    }

    /**
     * read のテスト - 正常系:文字列キャッシュが空なら数式へフォールバック
     *
     * @since 0.1.0
     *
     * @param tempDir
     *                一時ディレクトリ
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testRead_normalFormulaEmptyStringCacheFallsBack(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path yearDir = tempDir.resolve("2006年");
        Files.createDirectories(yearDir);
        final Path excel = yearDir.resolve("マラソン日記_2006年09月.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final var      sheet = workbook.createSheet("1");
            final var      row   = sheet.createRow(0);
            final XSSFCell cell  = (XSSFCell) row.createCell(0);
            cell.setCellFormula("IFERROR(SUM(D2:D2),0)");
            cell.getCTCell().setT(org.openxmlformats.schemas.spreadsheetml.x2006.main.STCellType.STR);
            cell.getCTCell().setV("");

            try (OutputStream out = Files.newOutputStream(excel)) {

                workbook.write(out);

            }

        }

        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryExcelFileDto dto = testTarget.readExcelFile(tempDir, excel);

        /* 検証の実施 */
        Assertions.assertEquals(List.of("SUM(D:D)"), dto.getRawHeaders());

    }

    /**
     * read のテスト - 正常系:日シートが無い場合
     *
     * @since 0.1.0
     *
     * @param tempDir
     *                一時ディレクトリ
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testRead_normalNoDaySheet(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path excel = tempDir.resolve("only-month.xlsx");
        this.writeSampleWorkbook(excel, "7月", null);

        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryExcelFileDto dto = testTarget.readExcelFile(tempDir, excel);

        /* 検証の実施 */
        Assertions.assertTrue(dto.getRawHeaders().isEmpty(), "ヘッダは空");
        Assertions.assertEquals(List.of("7月"), dto.getSheetNames());

    }

    /**
     * read のテスト - 正常系:xlsm 拡張子と空行
     *
     * @since 0.1.0
     *
     * @param tempDir
     *                一時ディレクトリ
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testRead_normalXlsmAndBlankRow(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path excel = tempDir.resolve("a.xlsm");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            workbook.createSheet("1");

            // 1 行目を作らない
            try (OutputStream out = Files.newOutputStream(excel)) {

                workbook.write(out);

            }

        }

        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryExcelFileDto dto = testTarget.readExcelFile(tempDir, excel);

        /* 検証の実施 */
        Assertions.assertEquals("xlsm", dto.getExtension());
        Assertions.assertTrue(dto.getRawHeaders().isEmpty(), "空行ならヘッダ無し");

    }

    /**
     * サンプルブックを書く。
     *
     * @since 0.1.0
     *
     * @param path
     *                  出力先
     * @param monthName
     *                  月シート名
     * @param dayName
     *                  日シート名。null なら作らない
     * @param headers
     *                  日シートヘッダ
     *
     * @throws Exception
     *                   失敗
     */
    private void writeSampleWorkbook(final Path path, final String monthName, final String dayName,
        final String... headers) throws Exception {

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            workbook.createSheet(monthName);

            if (dayName != null) {

                // 日シートありの場合

                // ヘッダ行を書く
                final var sheet = workbook.createSheet(dayName);
                final var row   = sheet.createRow(0);

                for (int i = 0; i < headers.length; i++) {

                    row.createCell(i).setCellValue(headers[i]);

                }

                // 空白型・空文字・飛び番（null セル）・数値セルを混ぜる
                row.createCell(headers.length, CellType.BLANK);
                row.createCell(headers.length + 1).setCellValue("");
                row.createCell(headers.length + 3).setCellValue(1.5);

            }

            try (OutputStream out = Files.newOutputStream(path)) {

                workbook.write(out);

            }

        }

    }

}
