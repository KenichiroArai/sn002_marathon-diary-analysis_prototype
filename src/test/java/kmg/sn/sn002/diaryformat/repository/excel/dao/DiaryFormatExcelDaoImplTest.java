package kmg.sn.sn002.diaryformat.repository.excel.dao;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.lang.reflect.Method;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

import kmg.sn.sn002.diary.domain.logic.DiaryTypeClassifyLogic;
import kmg.sn.sn002.diaryformat.domain.dto.DiaryFormatAlignFileResultDto;
import kmg.sn.sn002.diaryformat.domain.logic.DiaryFormatHeaderRules;
import kmg.sn.sn002.diaryformat.repository.excel.dto.DiaryFormatCanonicalStylesDto;
import kmg.sn.sn002.diaryformat.repository.excel.dto.DiaryFormatCellSnapshotDto;

/**
 * {@link DiaryFormatExcelDaoImpl} のテスト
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
public class DiaryFormatExcelDaoImplTest {

    /**
     * 一時ディレクトリ
     *
     * @since 0.1.0
     */
    @TempDir
    Path tempDir;

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryFormatExcelDaoImplTest() {

        // 処理なし
    }

    /**
     * サンプルブックを作る。
     *
     * @since 0.1.0
     *
     * @param file
     *             出力先
     *
     * @throws Exception
     *                   入出力失敗
     */
    private void createSampleWorkbook(final Path file) throws Exception {

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1日");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");
            row0.createCell(1).setCellValue("初め");
            row0.createCell(2).setCellValue("終わり");
            row0.createCell(3).setCellValue("内容");

            final XSSFRow row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue(1);
            row1.createCell(3).setCellValue("sample");

            try (FileOutputStream outputStream = new FileOutputStream(file.toFile())) {

                workbook.write(outputStream);

            }

        }

    }

    /**
     * DAO を作る。
     *
     * @since 0.1.0
     *
     * @return DAO
     */
    private DiaryFormatExcelDaoImpl newDao() {

        return this.newDao(new DiaryFormatHeaderRules());

    }

    /**
     * DAO を作る。
     *
     * @since 0.1.0
     *
     * @param headerRules
     *                    ヘッダルール
     *
     * @return DAO
     */
    private DiaryFormatExcelDaoImpl newDao(final DiaryFormatHeaderRules headerRules) {

        final DiaryFormatExcelDaoImpl result = new DiaryFormatExcelDaoImpl(new DiaryTypeClassifyLogic(), headerRules);
        return result;

    }

    /**
     * alignFile のテスト - 正常系:書式・時刻形式・AutoFilter を適用する
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalAppliesCanonicalStyles() throws Exception {

        /* 準備 */
        final List<String> headers = List.of("番号", "開始", "終了", "時間", "チケット番号", "カテゴリ", "連番", "内容", "チケット状態", "プロジェクト",
            "合計時間", "SUM(D:D)", "合計数", "COUNT(A:A)");
        final Path         file    = this.tempDir.resolve("styles.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);

            for (int i = 0; i < headers.size(); i++) {

                row0.createCell(i).setCellValue(headers.get(i));

            }

            final XSSFRow row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue(1);
            row1.createCell(1).setCellValue(0.3d);
            row1.createCell(2).setCellValue(0.4d);
            row1.createCell(5).setCellValue("日常");
            row1.createCell(7).setCellValue("内容A");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "styles.xlsx", headers, List.of(), false);

        /* 検証の実施 */
        Assertions.assertEquals("success", testResult.getStatus());
        Assertions.assertTrue(testResult.getMessage().contains("書式を適用"));

        try (XSSFWorkbook workbook = new XSSFWorkbook(file.toFile())) {

            final XSSFSheet sheet     = workbook.getSheet("1");
            final XSSFRow   headerRow = sheet.getRow(0);
            final XSSFRow   dataRow   = sheet.getRow(1);
            Assertions.assertEquals(org.apache.poi.ss.usermodel.IndexedColors.YELLOW.getIndex(),
                headerRow.getCell(0).getCellStyle().getFillForegroundColor());
            Assertions.assertEquals(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND,
                headerRow.getCell(0).getCellStyle().getFillPattern());
            Assertions.assertEquals(org.apache.poi.ss.usermodel.BorderStyle.THIN,
                dataRow.getCell(0).getCellStyle().getBorderTop());
            Assertions.assertEquals(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER,
                dataRow.getCell(0).getCellStyle().getAlignment());
            Assertions.assertEquals("h:mm", dataRow.getCell(3).getCellStyle().getDataFormatString());
            Assertions.assertNotNull(sheet.getCTWorksheet().getAutoFilter());
            Assertions.assertEquals("A1:J2", sheet.getCTWorksheet().getAutoFilter().getRef());

        }

    }

    /**
     * alignFile のテスト - 正常系:列幅を基準値へ揃える
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalAppliesColumnWidths() throws Exception {

        /* 準備 */
        final List<String>  headers = List.of("番号", "内容");
        final List<Integer> widths  = List.of(2000, 8000);
        final Path          file    = this.tempDir.resolve("widths.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");
            row0.createCell(1).setCellValue("内容");
            sheet.setColumnWidth(0, 1000);
            sheet.setColumnWidth(1, 1000);

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult = testTarget.alignFile(file, "widths.xlsx", headers, widths,
            false);
        final DiaryFormatAlignFileResultDto second     = testTarget.alignFile(file, "widths.xlsx", headers, widths,
            false);

        /* 検証の実施 */
        Assertions.assertEquals("success", testResult.getStatus());
        Assertions.assertTrue(testResult.getMessage().contains("列幅を適用"));
        Assertions.assertEquals("skipped", second.getStatus());

        try (XSSFWorkbook workbook = new XSSFWorkbook(file.toFile())) {

            final XSSFSheet sheet = workbook.getSheet("1");
            Assertions.assertEquals(2000, sheet.getColumnWidth(0));
            Assertions.assertEquals(8000, sheet.getColumnWidth(1));

        }

    }

    /**
     * alignFile のテスト - 正常系:ソースセル無しは空白
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalBlankWhenSourceCellMissing() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("blank-src.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");
            row0.createCell(1).setCellValue("開始");
            sheet.createRow(1).createCell(0).setCellValue(1);

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "blank-src.xlsx", List.of("番号", "開始", "終了"), List.of(), false);

        /* 検証の実施 */
        Assertions.assertEquals("success", testResult.getStatus());

        try (XSSFWorkbook workbook = new XSSFWorkbook(file.toFile())) {

            final var blank = workbook.getSheet("1").getRow(1).getCell(1);
            Assertions.assertTrue((blank == null) || (blank.getCellType() == CellType.BLANK));

        }

    }

    /**
     * alignFile のテスト - 正常系:旧形式の G1=SUM を連番ヘッダへ置き換える
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalOldSumHeaderBecomesSequenceLabel() throws Exception {

        /* 期待値の定義 */
        final List<String> targetHeaders = List.of("番号", "開始", "終了", "時間", "チケット番号", "カテゴリ", "連番", "内容", "チケット状態",
            "合計時間", "SUM(D:D)", "合計数", "COUNT(A:A)");

        /* 準備 */
        final Path file = this.tempDir.resolve("old-sum-at-g.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");
            row0.createCell(1).setCellValue("初め");
            row0.createCell(2).setCellValue("終わり");
            row0.createCell(3).setCellValue("時間");
            row0.createCell(4).setCellValue("内容");
            row0.createCell(5).setCellValue("合計");
            row0.createCell(6).setCellFormula("SUM(D:D)");

            final XSSFRow row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue(7284);
            row1.createCell(1).setCellValue(7.5d / 24.0d);
            row1.createCell(2).setCellValue(8.0d / 24.0d);
            row1.createCell(3).setCellValue(0.5d / 24.0d);
            row1.createCell(4).setCellValue("Web");

            try (FileOutputStream outputStream = new FileOutputStream(file.toFile())) {

                workbook.write(outputStream);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "old-sum-at-g.xlsx", targetHeaders, List.of(), false);

        /* 検証の準備 */
        try (XSSFWorkbook workbook = new XSSFWorkbook(file.toFile())) {

            final XSSFSheet sheet     = workbook.getSheet("1");
            final XSSFRow   headerRow = sheet.getRow(0);
            final XSSFRow   dataRow   = sheet.getRow(1);

            /* 検証の実施 */
            Assertions.assertEquals("success", testResult.getStatus());
            Assertions.assertEquals(CellType.STRING, headerRow.getCell(6).getCellType());
            Assertions.assertEquals("連番", headerRow.getCell(6).getStringCellValue());
            Assertions.assertEquals("SUM(D:D)", headerRow.getCell(10).getCellFormula());
            Assertions.assertEquals("COUNT(A:A)", headerRow.getCell(12).getCellFormula());
            Assertions.assertEquals(CellType.FORMULA, dataRow.getCell(6).getCellType());
            Assertions.assertEquals("COUNTIF(F$2:F2,F2)", dataRow.getCell(6).getCellFormula());
            Assertions.assertEquals("Web", dataRow.getCell(7).getStringCellValue());

        }

    }

    /**
     * alignFile のテスト - 正常系:内容列移動でも値を保持し時間・連番数式を生成する
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalContentPreservedAndRowFormulas() throws Exception {

        /* 期待値の定義 */
        final List<String> targetHeaders = List.of("番号", "開始", "終了", "時間", "チケット番号", "カテゴリ", "連番", "内容", "チケット状態",
            "プロジェクト", "合計時間", "SUM(D:D)", "合計数", "COUNT(A:A)");

        /* 準備 */
        final Path file = this.tempDir.resolve("content-move.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("25日");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");
            row0.createCell(1).setCellValue("初め");
            row0.createCell(2).setCellValue("終わり");
            row0.createCell(3).setCellValue("内容");

            final XSSFRow row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue(1);
            row1.createCell(1).setCellValue(7.0d / 24.0d);
            row1.createCell(2).setCellValue(8.0d / 24.0d);
            row1.createCell(3).setCellValue("読書");

            final XSSFRow row2 = sheet.createRow(2);
            row2.createCell(0).setCellValue(2);
            row2.createCell(1).setCellValue(8.0d / 24.0d);
            row2.createCell(2).setCellValue(9.0d / 24.0d);
            row2.createCell(3).setCellValue("プログラミング");

            try (FileOutputStream outputStream = new FileOutputStream(file.toFile())) {

                workbook.write(outputStream);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "content-move.xlsx", targetHeaders, List.of(), false);

        /* 検証の準備 */
        try (XSSFWorkbook workbook = new XSSFWorkbook(file.toFile())) {

            final XSSFSheet sheet     = workbook.getSheet("25");
            final XSSFRow   headerRow = sheet.getRow(0);
            final XSSFRow   dataRow1  = sheet.getRow(1);
            final XSSFRow   dataRow2  = sheet.getRow(2);

            /* 検証の実施 */
            Assertions.assertEquals("success", testResult.getStatus());
            Assertions.assertEquals("時間", headerRow.getCell(3).getStringCellValue());
            Assertions.assertEquals("連番", headerRow.getCell(6).getStringCellValue());
            Assertions.assertEquals("内容", headerRow.getCell(7).getStringCellValue());
            Assertions.assertEquals("読書", dataRow1.getCell(7).getStringCellValue());
            Assertions.assertEquals("プログラミング", dataRow2.getCell(7).getStringCellValue());
            Assertions.assertEquals(CellType.FORMULA, dataRow1.getCell(3).getCellType());
            Assertions.assertEquals("IF(C2<>\"\",C2-B2,0)", dataRow1.getCell(3).getCellFormula());
            Assertions.assertEquals(CellType.FORMULA, dataRow2.getCell(3).getCellType());
            Assertions.assertEquals("IF(C3<>\"\",C3-B3,0)", dataRow2.getCell(3).getCellFormula());
            Assertions.assertEquals(CellType.FORMULA, dataRow1.getCell(6).getCellType());
            Assertions.assertEquals("COUNTIF(F$2:F2,F2)", dataRow1.getCell(6).getCellFormula());
            Assertions.assertEquals(CellType.FORMULA, dataRow2.getCell(6).getCellType());
            Assertions.assertEquals("COUNTIF(F$2:F3,F3)", dataRow2.getCell(6).getCellFormula());
            Assertions.assertEquals("SUM(D:D)", headerRow.getCell(11).getCellFormula());
            Assertions.assertEquals("COUNT(A:A)", headerRow.getCell(13).getCellFormula());

        }

    }

    /**
     * alignFile のテスト - 正常系:数式・エラー・文字セルのコピー
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalCopyCellVariants() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("copy.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");
            row0.createCell(1).setCellValue("内容");

            final XSSFRow row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue(1);
            row1.createCell(1).setCellFormula("A1&\"a\"");
            row1.createCell(2).setCellValue("text");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        testTarget.alignFile(file, "copy.xlsx", List.of("番号", "内容"), List.of(), false);

        /* 検証の準備 */
        try (XSSFWorkbook workbook = new XSSFWorkbook(file.toFile())) {

            final var row1 = workbook.getSheet("1").getRow(1);

            /* 検証の実施 */
            Assertions.assertEquals("A1&\"a\"", row1.getCell(1).getCellFormula());

        }

    }

    /**
     * alignFile のテスト - 正常系:エラー型セルのコピー
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalCopyErrorCell() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("error.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet daySheet = workbook.createSheet("1");
            final XSSFRow   row0     = daySheet.createRow(0);
            row0.createCell(0).setCellValue("内容");
            row0.createCell(1).setCellValue("余分");
            daySheet.createRow(1).createCell(0).setCellErrorValue((byte) 0x07);

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "error.xlsx", List.of("内容"), List.of(), false);

        /* 検証の実施 */
        Assertions.assertEquals("success", testResult.getStatus());

    }

    /**
     * alignFile のテスト - 正常系:ヘッダ行無しでデータのみ
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalDataRowsWithoutHeaderRow() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("data-only.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            sheet.createRow(1).createCell(0).setCellValue("x");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "data-only.xlsx", List.of("番号"), List.of(), false);

        /* 検証の実施 */
        Assertions.assertEquals("success", testResult.getStatus());

    }

    /**
     * alignFile のテスト - 正常系:シート名リネーム不要（既に数字名）
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalDayNameAlreadyTargetNumber() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("day-named.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1日");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        testTarget.alignFile(file, "day-named.xlsx", List.of("番号", "開始"), List.of(), false);
        final DiaryFormatAlignFileResultDto second
            = testTarget.alignFile(file, "day-named.xlsx", List.of("番号", "開始"), List.of(), true);

        /* 検証の実施 */
        Assertions.assertEquals("skipped", second.getStatus());

        try (XSSFWorkbook workbook = new XSSFWorkbook(file.toFile())) {

            Assertions.assertNotNull(workbook.getSheet("1"));
            Assertions.assertNull(workbook.getSheet("1日"));

        }

    }

    /**
     * alignFile のテスト - 正常系:シート名が既に数字（リネーム不要）
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalDaySheetAlreadyNumbered() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("day-1.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("初め");
            row0.createCell(1).setCellValue("番号");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "day-1.xlsx", List.of("番号", "開始"), List.of(), false);

        /* 検証の実施 */
        Assertions.assertEquals("success", testResult.getStatus());

    }

    /**
     * alignFile のテスト - 正常系:dry-run と適用でシート名とヘッダを揃える
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalDryRunAndApply() throws Exception {

        /* 期待値の定義 */
        final List<String> targetHeaders = List.of("番号", "開始", "終了", "内容");

        /* 準備 */
        final Path file = this.tempDir.resolve("test.xlsx");
        this.createSampleWorkbook(file);

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto dryRunResult = testTarget.alignFile(file, "test.xlsx", targetHeaders,
            List.of(), true);
        final DiaryFormatAlignFileResultDto applyResult  = testTarget.alignFile(file, "test.xlsx", targetHeaders,
            List.of(), false);

        /* 検証の準備 */
        try (XSSFWorkbook workbook = new XSSFWorkbook(file.toFile())) {

            final XSSFSheet sheet       = workbook.getSheet("1");
            final XSSFRow   headerRow   = sheet.getRow(0);
            final String    header0     = headerRow.getCell(0).getStringCellValue();
            final String    header1     = headerRow.getCell(1).getStringCellValue();
            final String    header2     = headerRow.getCell(2).getStringCellValue();
            final String    header3     = headerRow.getCell(3).getStringCellValue();
            final String    dataContent = sheet.getRow(1).getCell(3).getStringCellValue();

            /* 検証の実施 */
            Assertions.assertEquals("planned", dryRunResult.getStatus());
            Assertions.assertEquals("success", applyResult.getStatus());
            Assertions.assertNotNull(workbook.getSheet("1"));
            Assertions.assertNull(workbook.getSheet("1日"));
            Assertions.assertEquals("番号", header0);
            Assertions.assertEquals("開始", header1);
            Assertions.assertEquals("終了", header2);
            Assertions.assertEquals("内容", header3);
            Assertions.assertEquals("sample", dataContent);

        }

    }

    /**
     * alignFile のテスト - 正常系:余分列削除とセル型コピー
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalExtraColumnsAndCellTypes() throws Exception {

        /* 準備 */
        final List<String> headers = List.of("番号", "COUNT(A:A)");
        final Path         file    = this.tempDir.resolve("types.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");
            row0.createCell(1).setCellFormula("COUNT(B:B)");
            row0.createCell(2).setCellValue("13:07:00");
            row0.createCell(3).setCellValue("extra");

            final XSSFRow row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue(true);
            row1.createCell(1).setCellValue(3.5);
            row1.createCell(2).setCellFormula("A1*2");
            row1.createCell(3).setCellErrorValue((byte) 0x07);

            // 3 行目は意図的に作らない（欠行作成パス）
            final XSSFRow row3 = sheet.createRow(3);
            row3.createCell(3).setCellValue("orphan");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "types.xlsx", headers, List.of(), false);

        /* 検証の準備 */
        try (XSSFWorkbook workbook = new XSSFWorkbook(file.toFile())) {

            final XSSFSheet sheet   = workbook.getSheet("1");
            final XSSFRow   header  = sheet.getRow(0);
            final XSSFRow   row1    = sheet.getRow(1);
            final XSSFRow   created = sheet.getRow(2);

            /* 検証の実施 */
            Assertions.assertEquals("success", testResult.getStatus());
            Assertions.assertEquals("COUNT(A:A)", header.getCell(1).getCellFormula());
            Assertions.assertTrue(row1.getCell(0).getBooleanCellValue());
            Assertions.assertTrue((row1.getCell(1) == null) || (row1.getCell(1).getCellType() == CellType.BLANK));
            Assertions.assertNotNull(created);
            Assertions.assertNull(row1.getCell(3));

        }

    }

    /**
     * alignFile のテスト - 正常系:数式ヘッダ欠損と一致
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalFormulaHeaderBranches() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("formula-branches.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellFormula("COUNT(B:B)");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto mismatch = testTarget.alignFile(file, "formula-branches.xlsx",
            List.of("COUNT(A:A)"), List.of(), false);
        final DiaryFormatAlignFileResultDto matched  = testTarget.alignFile(file, "formula-branches.xlsx",
            List.of("COUNT(A:A)"), List.of(), true);

        /* 検証の実施 */
        Assertions.assertEquals("success", mismatch.getStatus());
        Assertions.assertEquals("skipped", matched.getStatus());

    }

    /**
     * alignFile のテスト - 正常系:数式ヘッダ不一致
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalFormulaHeaderMismatch() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("formula.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellFormula("SUM(E:E)");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "formula.xlsx", List.of("SUM(D:D)"), List.of(), false);

        /* 検証の実施 */
        Assertions.assertEquals("success", testResult.getStatus());

    }

    /**
     * alignFile のテスト - 正常系:ヘッダマップと列位置
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalHeaderMapBranches() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("map.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");
            row0.createCell(1).setCellValue("   ");
            row0.createCell(2).setCellValue("初め");
            row0.createCell(3).setCellValue("番号");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "map.xlsx", List.of("番号", "開始"), List.of(), false);

        /* 検証の実施 */
        Assertions.assertEquals("success", testResult.getStatus());

    }

    /**
     * alignFile のテスト - 正常系:ヘッダに欠列セル
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalHeaderNullCellGap() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("gap-header.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");
            row0.createCell(2).setCellValue("開始");

            final XSSFRow row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue(1);
            row1.createCell(2).setCellValue("09:00");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "gap-header.xlsx", List.of("番号", "開始"), List.of(), false);

        /* 検証の実施 */
        Assertions.assertEquals("success", testResult.getStatus());
        Assertions.assertEquals("09:00",
            new XSSFWorkbook(file.toFile()).getSheet("1").getRow(1).getCell(1).getStringCellValue());

    }

    /**
     * alignFile のテスト - 正常系:既存の時間数式は保持し依存列なしでは連番を生成しない
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalKeepDurationFormulaSkipSequenceWithoutCategory() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("keep-duration.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");
            row0.createCell(1).setCellValue("開始");
            row0.createCell(2).setCellValue("終了");
            row0.createCell(3).setCellValue("時間");
            row0.createCell(4).setCellValue("内容");

            final XSSFRow row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue(1);
            row1.createCell(1).setCellValue(0.1d);
            row1.createCell(2).setCellValue(0.2d);
            row1.createCell(3).setCellFormula("IF(C2<>\"\",C2-B2,0)");
            row1.createCell(4).setCellValue("保持");

            // データ無し行（数式を入れない）
            sheet.createRow(2);

            try (FileOutputStream outputStream = new FileOutputStream(file.toFile())) {

                workbook.write(outputStream);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();
        final List<String>            headers    = List.of("番号", "開始", "終了", "時間", "連番", "内容");

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "keep-duration.xlsx", headers, List.of(), false);

        /* 検証の準備 */
        try (XSSFWorkbook workbook = new XSSFWorkbook(file.toFile())) {

            final XSSFSheet sheet    = workbook.getSheet("1");
            final XSSFRow   dataRow1 = sheet.getRow(1);
            final XSSFRow   emptyRow = sheet.getRow(2);

            /* 検証の実施 */
            Assertions.assertEquals("success", testResult.getStatus());
            Assertions.assertEquals("IF(C2<>\"\",C2-B2,0)", dataRow1.getCell(3).getCellFormula());
            Assertions.assertEquals("保持", dataRow1.getCell(5).getStringCellValue());
            Assertions.assertEquals(CellType.BLANK, dataRow1.getCell(4).getCellType());
            Assertions
                .assertTrue((emptyRow.getCell(3) == null) || (emptyRow.getCell(3).getCellType() == CellType.BLANK));

        }

    }

    /**
     * alignFile のテスト - 正常系:ヘッダ行なし
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalMissingHeaderRow() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("noheader.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            workbook.createSheet("1").createRow(0);

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "noheader.xlsx", List.of("番号"), List.of(), false);

        /* 検証の実施 */
        Assertions.assertEquals("success", testResult.getStatus());
        Assertions.assertTrue(testResult.getMessage().contains("ヘッダ"));

        try (XSSFWorkbook workbook = new XSSFWorkbook(file.toFile())) {

            final XSSFRow header = workbook.getSheet("1").getRow(0);
            Assertions.assertNotNull(header);
            Assertions.assertEquals("番号", header.getCell(0).getStringCellValue());

        }

    }

    /**
     * alignFile のテスト - 正常系:マッピング元列が無いデータ行
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalMissingSourceColumn() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("nosrc.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");
            row0.createCell(1).setCellValue("開始");

            final XSSFRow row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue(1);

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        testTarget.alignFile(file, "nosrc.xlsx", List.of("番号", "開始", "終了"), List.of(), false);

        /* 検証の準備 */
        try (XSSFWorkbook workbook = new XSSFWorkbook(file.toFile())) {

            final var blankEnd = workbook.getSheet("1").getRow(1).getCell(2);

            /* 検証の実施 */
            Assertions.assertTrue((blankEnd == null) || (blankEnd.getCellType() == CellType.BLANK));

        }

    }

    /**
     * alignFile のテスト - 正常系:月シートのみ
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalMonthSheetOnly() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("month-only.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            workbook.createSheet("7月");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "month-only.xlsx", List.of("番号"), List.of(), true);

        /* 検証の実施 */
        Assertions.assertEquals("skipped", testResult.getStatus());

    }

    /**
     * alignFile のテスト - 正常系:シート名が既に数字
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalSheetAlreadyNumericName() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("numeric.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("3");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto planned = testTarget.alignFile(file, "numeric.xlsx", List.of("番号"),
            List.of(), true);
        final DiaryFormatAlignFileResultDto applied = testTarget.alignFile(file, "numeric.xlsx", List.of("番号"),
            List.of(), false);
        final DiaryFormatAlignFileResultDto skipped = testTarget.alignFile(file, "numeric.xlsx", List.of("番号"),
            List.of(), true);

        /* 検証の実施 */
        Assertions.assertEquals("planned", planned.getStatus());
        Assertions.assertEquals("success", applied.getStatus());
        Assertions.assertEquals("skipped", skipped.getStatus());

    }

    /**
     * alignFile のテスト - 正常系:シート名リネーム判定の同一名分岐
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalSheetRenameEqualsTarget() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("rename-equals.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            sheet.createRow(0).createCell(0).setCellValue("番号");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatHeaderRules  rules      = new DiaryFormatHeaderRules() {

                                                     @Override
                                                     public String toNumberSheetName(final String sheetName) {

                                                         if ("1".equals(sheetName)) {

                                                             return "1";

                                                         }

                                                         return super.toNumberSheetName(sheetName);

                                                     }

                                                 };
        final DiaryFormatExcelDaoImpl testTarget = this.newDao(rules);

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto planned = testTarget.alignFile(file, "rename-equals.xlsx", List.of("番号"),
            List.of(), true);
        final DiaryFormatAlignFileResultDto applied = testTarget.alignFile(file, "rename-equals.xlsx", List.of("番号"),
            List.of(), false);
        final DiaryFormatAlignFileResultDto skipped = testTarget.alignFile(file, "rename-equals.xlsx", List.of("番号"),
            List.of(), true);

        /* 検証の実施 */
        Assertions.assertEquals("planned", planned.getStatus());
        Assertions.assertEquals("success", applied.getStatus());
        Assertions.assertEquals("skipped", skipped.getStatus());

    }

    /**
     * alignFile のテスト - 正常系:変更なしはスキップ
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalSkipWhenAligned() throws Exception {

        /* 準備 */
        final List<String> headers = List.of("番号", "開始", "終了", "内容");
        final Path         file    = this.tempDir.resolve("aligned.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");
            row0.createCell(1).setCellValue("開始");
            row0.createCell(2).setCellValue("終了");
            row0.createCell(3).setCellValue("内容");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto planned = testTarget.alignFile(file, "aligned.xlsx", headers, List.of(),
            true);
        final DiaryFormatAlignFileResultDto apply   = testTarget.alignFile(file, "aligned.xlsx", headers, List.of(),
            false);
        final DiaryFormatAlignFileResultDto skipped = testTarget.alignFile(file, "aligned.xlsx", headers, List.of(),
            true);

        /* 検証の実施 */
        Assertions.assertEquals("planned", planned.getStatus());
        Assertions.assertEquals("success", apply.getStatus());
        Assertions.assertEquals("skipped", skipped.getStatus());

    }

    /**
     * alignFile のテスト - 正常系:欠損セルは空白
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalSparseSourceCells() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("sparse.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");
            row0.createCell(1).setCellValue("内容");

            final XSSFRow row2 = sheet.createRow(2);
            row2.createCell(0).setCellValue(2);

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        testTarget.alignFile(file, "sparse.xlsx", List.of("番号", "内容"), List.of(), false);

        /* 検証の準備 */
        try (XSSFWorkbook workbook = new XSSFWorkbook(file.toFile())) {

            final var blankContent = workbook.getSheet("1").getRow(2).getCell(1);

            /* 検証の実施 */
            Assertions.assertTrue((blankContent == null) || (blankContent.getCellType() == CellType.BLANK));

        }

    }

    /**
     * alignFile のテスト - 正常系:xlsm 適用
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalXlsmApply() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("apply.xlsm");
        this.writeXlsmDaySheet(file, "1日", "番号", "初め");

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "apply.xlsm", List.of("番号", "開始"), List.of(), false);

        /* 検証の実施 */
        Assertions.assertEquals("success", testResult.getStatus());

    }

    /**
     * alignFile のテスト - 正常系:xlsm と数式ヘッダ
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalXlsmDryRun() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("dry.xlsm");
        this.writeXlsmDaySheet(file, "1日", "番号", "初め");

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "dry.xlsm", List.of("番号", "開始"), List.of(), true);

        /* 検証の実施 */
        Assertions.assertEquals("planned", testResult.getStatus());

    }

    /**
     * alignFile のテスト - 正常系:xlsm 変更なし
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_normalXlsmSkipNoChange() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("aligned.xlsm");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto applied = testTarget.alignFile(file, "aligned.xlsm", List.of("番号"),
            List.of(), false);
        final DiaryFormatAlignFileResultDto skipped = testTarget.alignFile(file, "aligned.xlsm", List.of("番号"),
            List.of(), false);

        /* 検証の実施 */
        Assertions.assertEquals("success", applied.getStatus());
        Assertions.assertEquals("skipped", skipped.getStatus());

    }

    /**
     * alignFile のテスト - 準正常系:破損ブック
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_semiCorruptWorkbook() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("bad.xlsx");
        Files.writeString(file, "not-a-workbook");

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "bad.xlsx", List.of("番号"), List.of(), false);

        /* 検証の実施 */
        Assertions.assertEquals("failed", testResult.getStatus());
        Assertions.assertFalse(testResult.getMessage().isBlank());

    }

    /**
     * alignFile のテスト - 準正常系:ヘッダ無し
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_semiEmptyHeaders() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("test.xlsx");
        this.createSampleWorkbook(file);

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(file, "test.xlsx", List.of(), List.of(), false);

        /* 検証の実施 */
        Assertions.assertEquals("failed", testResult.getStatus());

    }

    /**
     * alignFile のテスト - 準正常系:メッセージ無し例外
     *
     * @since 0.1.0
     */
    @Test
    public void testAlignFile_semiExceptionWithoutMessage() {

        /* 準備 */
        final Path directoryAsFile = this.tempDir.resolve("book.xlsx");
        Assertions.assertDoesNotThrow(() -> Files.createDirectory(directoryAsFile));
        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(directoryAsFile, "book.xlsx", List.of("番号"), List.of(), false);

        /* 検証の実施 */
        Assertions.assertEquals("failed", testResult.getStatus());
        Assertions.assertFalse(testResult.getMessage().isBlank());

    }

    /**
     * alignFile のテスト - 準正常系:ファイル無し
     *
     * @since 0.1.0
     */
    @Test
    public void testAlignFile_semiMissingFile() {

        /* 準備 */
        final Path                    missing    = this.tempDir.resolve("missing.xlsx");
        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultDto testResult
            = testTarget.alignFile(missing, "missing.xlsx", List.of("番号"), List.of(), true);

        /* 検証の実施 */
        Assertions.assertEquals("failed", testResult.getStatus());
        Assertions.assertEquals("ファイルがありません", testResult.getMessage());

    }

    /**
     * alignFile のテスト - 準正常系:保存時のロックで失敗
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testAlignFile_semiWriteBlockedByLock() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("write-locked.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            workbook.createSheet("1").createRow(0).createCell(0).setCellValue("旧ラベル");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "rw");
            FileChannel channel = raf.getChannel();
            FileLock lock = channel.lock()) {

            Assertions.assertNotNull(lock);
            final DiaryFormatAlignFileResultDto testResult
                = testTarget.alignFile(file, "write-locked.xlsx", List.of("番号"), List.of(), false);
            Assertions.assertEquals("failed", testResult.getStatus());

        }

    }

    /**
     * backupRoot のテスト - 正常系
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testBackupRoot_normal() throws Exception {

        /* 準備 */
        final Path root = this.tempDir.resolve("diary");
        Files.createDirectories(root.resolve("sub"));
        Files.writeString(root.resolve("sub/a.txt"), "data");
        Files.writeString(root.resolve("b.txt"), "root");

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final Path backup = testTarget.backupRoot(root);

        /* 検証の実施 */
        Assertions.assertTrue(Files.isDirectory(backup));
        Assertions.assertTrue(Files.isRegularFile(backup.resolve("b.txt")));
        Assertions.assertEquals("root", Files.readString(backup.resolve("b.txt")));
        Assertions.assertEquals("data", Files.readString(backup.resolve("sub/a.txt")));

    }

    /**
     * backupRoot のテスト - 準正常系:ロック中ファイルのコピー失敗
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testBackupRoot_semiCopyFails() throws Exception {

        /* 準備 */
        final Path root   = this.tempDir.resolve("locked");
        final Path locked = root.resolve("lock.bin");
        Files.createDirectories(root);
        Files.write(locked, new byte[] {
            1
        });

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行・検証 */
        try (RandomAccessFile raf = new RandomAccessFile(locked.toFile(), "rw");
            FileChannel channel = raf.getChannel();
            FileLock lock = channel.lock()) {

            Assertions.assertNotNull(lock);
            Assertions.assertThrows(IOException.class, () -> testTarget.backupRoot(root));

        }

    }

    /**
     * buildSourceColumnMap のテスト - 正常系:欠損セル列
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testBuildSourceColumnMap_skipsNullCells() throws Exception {

        /* 準備 */
        final DiaryFormatExcelDaoImpl testTarget = this.newDao();
        final Method                  method     = DiaryFormatExcelDaoImpl.class
            .getDeclaredMethod("buildSourceColumnMap", org.apache.poi.ss.usermodel.Row.class);
        method.setAccessible(true);

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFRow row = workbook.createSheet("1").createRow(0);
            row.createCell(0).setCellValue("番号");
            row.createCell(2).setCellValue("開始");

            @SuppressWarnings("unchecked")
            final Map<String, Integer> map = (Map<String, Integer>) method.invoke(testTarget, row);

            /* 検証の実施 */
            Assertions.assertEquals(Integer.valueOf(0), map.get("番号"));
            Assertions.assertEquals(Integer.valueOf(2), map.get("開始"));

        }

    }

    /**
     * 書式ヘルパのテスト - 正常系:未カバー分岐
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testCanonicalStyleHelpers_branches() throws Exception {

        /* 準備 */
        final DiaryFormatExcelDaoImpl testTarget = this.newDao();
        final Method                  findFilter = DiaryFormatExcelDaoImpl.class
            .getDeclaredMethod("findAutoFilterLastColumn", List.class);
        findFilter.setAccessible(true);
        final Method needsStyle
            = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("needsCanonicalStyleUpdate", Sheet.class, List.class);
        needsStyle.setAccessible(true);
        final Method isFilter = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("isAutoFilterMatching", Sheet.class,
            int.class, int.class);
        isFilter.setAccessible(true);
        final Method needsWidth
            = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("needsColumnWidthUpdate", Sheet.class, List.class);
        needsWidth.setAccessible(true);
        final Method applyStyles = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("applyCanonicalSheetStyles",
            Sheet.class, List.class, DiaryFormatCanonicalStylesDto.class);
        applyStyles.setAccessible(true);
        final Method createStyles
            = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("createCanonicalStyles", Workbook.class);
        createStyles.setAccessible(true);

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final DiaryFormatCanonicalStylesDto styles = (DiaryFormatCanonicalStylesDto) createStyles.invoke(testTarget,
                workbook);
            final XSSFSheet                     sheet  = workbook.createSheet("1");

            /* テスト対象の実行 */
            final int     filterEnd      = ((Integer) findFilter.invoke(testTarget,
                List.of("番号", "内容", "合計数", "COUNT(A:A)")));
            final int     filterEndTotal = ((Integer) findFilter.invoke(testTarget, List.of("番号", "合計時間", "SUM(D:D)")));
            final boolean needsNoHeader  = ((Boolean) needsStyle.invoke(testTarget, sheet, List.of("番号")));
            sheet.createRow(0);
            final boolean needsNullCell = ((Boolean) needsStyle.invoke(testTarget, sheet, List.of("番号")));
            final boolean nonXssf       = ((Boolean) isFilter.invoke(testTarget, Mockito.mock(Sheet.class),
                Integer.valueOf(1), Integer.valueOf(0)));
            final boolean noFilter      = ((Boolean) isFilter.invoke(testTarget, sheet, Integer.valueOf(0),
                Integer.valueOf(0)));
            applyStyles.invoke(testTarget, sheet, List.of("番号", "開始"), styles);
            final boolean styledOk       = ((Boolean) needsStyle.invoke(testTarget, sheet, List.of("番号", "開始")));
            final boolean noFilterTarget = ((Boolean) needsStyle.invoke(testTarget, sheet, List.of("SUM(A:A)")));
            sheet.setAutoFilter(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 0));
            final boolean                               wrongFilter = ((Boolean) needsStyle.invoke(testTarget, sheet,
                List.of("番号", "開始")));
            final org.apache.poi.ss.usermodel.CellStyle wrongColor  = workbook.createCellStyle();
            wrongColor.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
            wrongColor.setFillForegroundColor(org.apache.poi.ss.usermodel.IndexedColors.RED.getIndex());
            sheet.getRow(0).getCell(0).setCellStyle(wrongColor);
            final boolean wrongColorNeeded
                = ((Boolean) needsStyle.invoke(testTarget, sheet, List.of("番号", "開始")));
            sheet.createRow(3);
            applyStyles.invoke(testTarget, sheet, List.of("番号", "開始"), styles);
            final boolean widthsSame
                = ((Boolean) needsWidth.invoke(testTarget, sheet, List.of(sheet.getColumnWidth(0))));

            /* 検証の実施 */
            Assertions.assertEquals(1, filterEnd);
            Assertions.assertEquals(0, filterEndTotal);
            Assertions.assertTrue(needsNoHeader);
            Assertions.assertTrue(needsNullCell);
            Assertions.assertFalse(nonXssf);
            Assertions.assertFalse(noFilter);
            Assertions.assertFalse(styledOk);
            Assertions.assertFalse(noFilterTarget);
            Assertions.assertTrue(wrongFilter);
            Assertions.assertTrue(wrongColorNeeded);
            Assertions.assertFalse(widthsSame);

        }

    }

    /**
     * closeWorkbookQuietly のテスト - 正常系:null・成功・失敗
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testCloseWorkbookQuietly_normalBranches() throws Exception {

        /* 準備 */
        final DiaryFormatExcelDaoImpl testTarget = this.newDao();
        final Method                  method     = DiaryFormatExcelDaoImpl.class
            .getDeclaredMethod("closeWorkbookQuietly", org.apache.poi.ss.usermodel.Workbook.class);
        method.setAccessible(true);

        final org.apache.poi.ss.usermodel.Workbook okBook = new XSSFWorkbook();
        final org.apache.poi.ss.usermodel.Workbook ngBook = Mockito.mock(org.apache.poi.ss.usermodel.Workbook.class);
        Mockito.doThrow(new java.io.IOException("close ng")).when(ngBook).close();

        /* テスト対象の実行 */
        method.invoke(testTarget, new Object[] {
            null
        });
        method.invoke(testTarget, okBook);
        method.invoke(testTarget, ngBook);

        /* 検証の実施 */
        Mockito.verify(ngBook, Mockito.times(1)).close();

    }

    /**
     * copyCellValue のテスト - 正常系:空白セル
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testCopyCellValue_blankSource() throws Exception {

        /* 準備 */
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFRow                 row        = workbook.createSheet("1").createRow(0);
            final Cell                    source     = row.createCell(0);
            final Cell                    target     = row.createCell(1);
            final DiaryFormatExcelDaoImpl testTarget = this.newDao();
            final Method                  method     = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("copyCellValue",
                Cell.class, Cell.class);
            method.setAccessible(true);
            source.setBlank();

            /* テスト対象の実行 */
            method.invoke(testTarget, source, target);

            /* 検証の実施 */
            Assertions.assertEquals(CellType.BLANK, target.getCellType());

        }

    }

    /**
     * copyCellValue のテスト - 準正常系:未対応型は空
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testCopyCellValue_defaultBlank() throws Exception {

        /* 準備 */
        final Cell source = Mockito.mock(Cell.class);
        Mockito.when(source.getCellType()).thenReturn(null);

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final Cell                    target     = workbook.createSheet("1").createRow(0).createCell(0);
            final DiaryFormatExcelDaoImpl testTarget = this.newDao();
            final Method                  method     = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("copyCellValue",
                Cell.class, Cell.class);
            method.setAccessible(true);

            /* テスト対象の実行 */
            method.invoke(testTarget, source, target);

            /* 検証の実施 */
            Assertions.assertEquals(CellType.BLANK, target.getCellType());

        }

    }

    /**
     * copyCellValue のテスト - 正常系:エラー型セル
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testCopyCellValue_errorCell() throws Exception {

        /* 準備 */
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFRow                 row        = workbook.createSheet("1").createRow(0);
            final Cell                    source     = row.createCell(0);
            final Cell                    target     = row.createCell(1);
            final DiaryFormatExcelDaoImpl testTarget = this.newDao();
            final Method                  method     = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("copyCellValue",
                Cell.class, Cell.class);
            method.setAccessible(true);
            source.setCellErrorValue((byte) 0x07);

            /* テスト対象の実行 */
            method.invoke(testTarget, source, target);

            /* 検証の実施 */
            Assertions.assertEquals(CellType.ERROR, target.getCellType());

        }

    }

    /**
     * copyCellValue のテスト - 準正常系:_NONE 型は空
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testCopyCellValue_noneTypeBlank() throws Exception {

        /* 準備 */
        final Cell source = Mockito.mock(Cell.class);
        Mockito.when(source.getCellType()).thenReturn(CellType._NONE);

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final Cell                    target     = workbook.createSheet("1").createRow(0).createCell(0);
            final DiaryFormatExcelDaoImpl testTarget = this.newDao();
            final Method                  method     = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("copyCellValue",
                Cell.class, Cell.class);
            method.setAccessible(true);

            /* テスト対象の実行 */
            method.invoke(testTarget, source, target);

            /* 検証の実施 */
            Assertions.assertEquals(CellType.BLANK, target.getCellType());

        }

    }

    /**
     * readCellLabel のテスト - 正常系:数式の文字列キャッシュと IFERROR 正規化
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testReadCellLabel_formulaBranches() throws Exception {

        /* 準備 */
        final DiaryFormatExcelDaoImpl testTarget = this.newDao();
        final Method                  method     = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("readCellLabel",
            Cell.class);
        method.setAccessible(true);

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFRow row = workbook.createSheet("1").createRow(0);

            final XSSFCell stringCache = row.createCell(0);
            stringCache.setCellFormula("SUM(D:D)");
            stringCache.getCTCell().setT(org.openxmlformats.schemas.spreadsheetml.x2006.main.STCellType.STR);
            stringCache.getCTCell().setV("合計数");
            Assertions.assertEquals("合計数", method.invoke(testTarget, stringCache));

            final XSSFCell emptyCache = row.createCell(1);
            emptyCache.setCellFormula("IFERROR(SUM(D2:D2),0)");
            emptyCache.getCTCell().setT(org.openxmlformats.schemas.spreadsheetml.x2006.main.STCellType.STR);
            emptyCache.getCTCell().setV("");
            Assertions.assertEquals("SUM(D:D)", method.invoke(testTarget, emptyCache));

            final XSSFCell iferror = row.createCell(2);
            iferror.setCellFormula("IFERROR(SUM(D2:D5),0)");
            Assertions.assertEquals("SUM(D:D)", method.invoke(testTarget, iferror));

            final XSSFCell plain = row.createCell(3);
            plain.setCellValue("開始");
            Assertions.assertEquals("開始", method.invoke(testTarget, plain));

        }

    }

    /**
     * isHeaderRowSame のテスト - 正常系:数式・ラベル各分岐
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testIsHeaderRowSame_branches() throws Exception {

        /* 準備 */
        final DiaryFormatExcelDaoImpl testTarget = this.newDao();
        final Method                  method     = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("isHeaderRowSame",
            org.apache.poi.ss.usermodel.Row.class, List.class, Map.class);
        method.setAccessible(true);

        final Map<String, Integer> mapA = new LinkedHashMap<>();

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFRow missingFormulaRow = workbook.createSheet("1").createRow(0);
            final boolean missingFormula    = (boolean) method.invoke(testTarget, missingFormulaRow,
                List.of("COUNT(A:A)"), mapA);
            Assertions.assertFalse(missingFormula);

        }

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFRow matchFormulaRow = workbook.createSheet("2").createRow(0);
            matchFormulaRow.createCell(0).setCellFormula("COUNT(B:B)");
            final boolean matchFormula
                = (boolean) method.invoke(testTarget, matchFormulaRow, List.of("COUNT(B:B)"), mapA);
            Assertions.assertTrue(matchFormula);

        }

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFRow labelRow = workbook.createSheet("3").createRow(0);
            labelRow.createCell(0).setCellValue("番号");
            final Map<String, Integer> mapB = new LinkedHashMap<>();
            mapB.put("番号", 0);
            final boolean labelMatch = (boolean) method.invoke(testTarget, labelRow, List.of("番号"), mapB);
            Assertions.assertTrue(labelMatch);

        }

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFRow              missingCellRow = workbook.createSheet("4").createRow(0);
            final Map<String, Integer> mapC           = new LinkedHashMap<>();
            mapC.put("番号", 0);
            final boolean labelNullCell = (boolean) method.invoke(testTarget, missingCellRow, List.of("番号"), mapC);
            Assertions.assertFalse(labelNullCell);

        }

    }

    /**
     * processWorkbook のテスト - 正常系:保存後の return 経路
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    /**
     * processWorkbook のテスト - 準正常系:try-with-resources の分岐
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testProcessWorkbook_tryWithResourcesBranches() throws Exception {

        /* 準備 */
        final Path                    dryFile     = this.tempDir.resolve("pw-dry.xlsx");
        final Path                    applyFile   = this.tempDir.resolve("pw-apply.xlsx");
        final Path                    skipFile    = this.tempDir.resolve("pw-skip.xlsx");
        final Path                    corruptFile = this.tempDir.resolve("pw-bad.xlsx");
        final DiaryFormatExcelDaoImpl testTarget  = this.newDao();
        final Method                  method      = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("processWorkbook",
            Path.class, List.class, List.class, boolean.class);
        method.setAccessible(true);

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            workbook.createSheet("1").createRow(0).createCell(0).setCellValue("旧");

            try (FileOutputStream out = new FileOutputStream(dryFile.toFile())) {

                workbook.write(out);

            }

            try (FileOutputStream out = new FileOutputStream(applyFile.toFile())) {

                workbook.write(out);

            }

        }

        try (XSSFWorkbook aligned = new XSSFWorkbook()) {

            aligned.createSheet("1").createRow(0).createCell(0).setCellValue("番号");

            try (FileOutputStream out = new FileOutputStream(skipFile.toFile())) {

                aligned.write(out);

            }

        }

        Files.writeString(corruptFile, "not-a-workbook");

        /* テスト対象の実行 */
        method.invoke(testTarget, dryFile, List.of("番号"), List.of(), Boolean.TRUE);
        method.invoke(testTarget, applyFile, List.of("番号"), List.of(), Boolean.FALSE);
        method.invoke(testTarget, skipFile, List.of("番号"), List.of(), Boolean.FALSE);
        method.invoke(testTarget, skipFile, List.of("番号"), List.of(), Boolean.FALSE);
        final var thrown = Assertions.assertThrows(java.lang.reflect.InvocationTargetException.class,
            () -> method.invoke(testTarget, corruptFile, List.of("番号"), List.of(), Boolean.FALSE));

        /* 検証の実施 */
        Assertions.assertNotNull(thrown.getCause());

    }

    /**
     * readDaySheetColumnWidths のテスト - 正常系
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testReadDaySheetColumnWidths_normal() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("baseline-widths.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            sheet.createRow(0).createCell(0).setCellValue("番号");
            sheet.setColumnWidth(0, 3210);
            sheet.setColumnWidth(1, 6540);

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final List<Integer> testResult = testTarget.readDaySheetColumnWidths(file, 2);

        /* 検証の実施 */
        Assertions.assertEquals(List.of(3210, 6540), testResult);

    }

    /**
     * readDaySheetColumnWidths のテスト - 準正常系:壊れたファイル
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testReadDaySheetColumnWidths_semiCorruptFile() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("widths-bad.xlsx");
        Files.writeString(file, "not-excel");
        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final List<Integer> testResult = testTarget.readDaySheetColumnWidths(file, 2);

        /* 検証の実施 */
        Assertions.assertTrue(testResult.isEmpty());

    }

    /**
     * readDaySheetColumnWidths のテスト - 準正常系:不正引数
     *
     * @since 0.1.0
     */
    @Test
    public void testReadDaySheetColumnWidths_semiInvalidArgs() {

        /* 準備 */
        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final List<Integer> nullPath = testTarget.readDaySheetColumnWidths(null, 1);
        final List<Integer> zeroCols = testTarget.readDaySheetColumnWidths(this.tempDir.resolve("x.xlsx"), 0);
        final List<Integer> corrupt  = testTarget.readDaySheetColumnWidths(this.tempDir.resolve("missing.xlsx"), 1);

        /* 検証の実施 */
        Assertions.assertTrue(nullPath.isEmpty());
        Assertions.assertTrue(zeroCols.isEmpty());
        Assertions.assertTrue(corrupt.isEmpty());

    }

    /**
     * readDaySheetColumnWidths のテスト - 準正常系:日シート無し
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   入出力失敗
     */
    @Test
    public void testReadDaySheetColumnWidths_semiNoDaySheet() throws Exception {

        /* 準備 */
        final Path file = this.tempDir.resolve("no-day.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            workbook.createSheet("7月");

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

        final DiaryFormatExcelDaoImpl testTarget = this.newDao();

        /* テスト対象の実行 */
        final List<Integer> testResult = testTarget.readDaySheetColumnWidths(file, 2);

        /* 検証の実施 */
        Assertions.assertTrue(testResult.isEmpty());

    }

    /**
     * rebuildSheetColumns のテスト - 正常系:ソースセル欠損とコピー
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testRebuildSheetColumns_sourceCellBranches() throws Exception {

        /* 準備 */
        final DiaryFormatExcelDaoImpl testTarget = this.newDao();
        final Method                  method     = DiaryFormatExcelDaoImpl.class
            .getDeclaredMethod("rebuildSheetColumns", org.apache.poi.ss.usermodel.Sheet.class, List.class, List.class);
        method.setAccessible(true);

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row0  = sheet.createRow(0);
            row0.createCell(0).setCellValue("番号");
            row0.createCell(2).setCellValue("開始");
            final XSSFRow row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue(7);
            final XSSFRow row2 = sheet.createRow(2);
            row2.createCell(2).setCellValue("copied");
            final List<String> notes = new ArrayList<>();

            /* テスト対象の実行 */
            method.invoke(testTarget, sheet, List.of("番号", "開始"), notes);

            /* 検証の実施 */
            Assertions.assertEquals(CellType.BLANK, row1.getCell(1).getCellType());
            Assertions.assertEquals("copied", row2.getCell(1).getStringCellValue());
            Assertions.assertEquals(7.0d, row1.getCell(0).getNumericCellValue());

        }

    }

    /**
     * resolveFailureMessage のテスト - 準正常系:null メッセージ
     *
     * @since 0.1.0
     */
    @Test
    public void testResolveFailureMessage_semiNullMessage() {

        /* 検証の実施 */
        Assertions.assertEquals("RuntimeException",
            DiaryFormatExcelDaoImpl.resolveFailureMessage(new RuntimeException()));
        Assertions.assertEquals("ng", DiaryFormatExcelDaoImpl.resolveFailureMessage(new RuntimeException("ng")));

    }

    /**
     * スナップショット／行数式補助のテスト - 正常系:型分岐と生成判定
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testRowSnapshotAndFormulaHelpers_branches() throws Exception {

        /* 準備 */
        final DiaryFormatExcelDaoImpl testTarget   = this.newDao();
        final Method                  snapshotCell = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("snapshotCell",
            Cell.class);
        snapshotCell.setAccessible(true);
        final Method applySnapshot = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("applyCellSnapshot",
            DiaryFormatCellSnapshotDto.class, Cell.class);
        applySnapshot.setAccessible(true);
        final Method snapshotRow
            = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("snapshotRow", org.apache.poi.ss.usermodel.Row.class);
        snapshotRow.setAccessible(true);
        final Method shouldGenerate = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("shouldGenerateRowFormula",
            Map.class, Map.class, String.class);
        shouldGenerate.setAccessible(true);
        final Method hasDiaryData
            = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("hasDiaryDataInSnapshot", Map.class, Map.class);
        hasDiaryData.setAccessible(true);
        final Method isSnapshotNonBlank = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("isSnapshotLabelNonBlank",
            Map.class, Map.class, String.class);
        isSnapshotNonBlank.setAccessible(true);
        final Method fillFormulas = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("fillGeneratedRowFormulas",
            org.apache.poi.ss.usermodel.Row.class, int.class, List.class, Map.class, Map.class);
        fillFormulas.setAccessible(true);
        final Method findTarget
            = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("findTargetColumnIndex", List.class, String.class);
        findTarget.setAccessible(true);

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet("1");
            final XSSFRow   row   = sheet.createRow(0);
            row.createCell(0).setCellValue(true);
            row.createCell(1).setCellValue(1.5d);
            row.createCell(2).setCellValue("text");
            row.createCell(3).setCellFormula("A1+1");
            row.createCell(4).setCellErrorValue((byte) 0x07);
            row.createCell(5).setBlank();
            row.createCell(6).setCellValue("");

            final Object boolSnap    = snapshotCell.invoke(testTarget, row.getCell(0));
            final Object numSnap     = snapshotCell.invoke(testTarget, row.getCell(1));
            final Object strSnap     = snapshotCell.invoke(testTarget, row.getCell(2));
            final Object formulaSnap = snapshotCell.invoke(testTarget, row.getCell(3));
            final Object errorSnap   = snapshotCell.invoke(testTarget, row.getCell(4));
            final Object blankSnap   = snapshotCell.invoke(testTarget, row.getCell(5));
            final Object emptyStr    = snapshotCell.invoke(testTarget, row.getCell(6));
            final Object nullSnap    = snapshotCell.invoke(testTarget, new Object[] {
                null
            });

            final Cell noneCell = Mockito.mock(Cell.class);
            Mockito.when(noneCell.getCellType()).thenReturn(CellType._NONE);
            final Object noneSnap = snapshotCell.invoke(testTarget, noneCell);

            final Cell nullTypeCell = Mockito.mock(Cell.class);
            Mockito.when(nullTypeCell.getCellType()).thenReturn(null);
            final Object nullTypeSnap = snapshotCell.invoke(testTarget, nullTypeCell);

            final DiaryFormatCellSnapshotDto emptyFormula     = new DiaryFormatCellSnapshotDto(CellType.FORMULA, false,
                0.0d, null, "", (byte) 0);
            final DiaryFormatCellSnapshotDto nullTypeSnapshot = new DiaryFormatCellSnapshotDto(null, false, 0.0d, null,
                null, (byte) 0);

            final XSSFRow targetRow = sheet.createRow(1);
            applySnapshot.invoke(testTarget, boolSnap, targetRow.createCell(0));
            applySnapshot.invoke(testTarget, numSnap, targetRow.createCell(1));
            applySnapshot.invoke(testTarget, strSnap, targetRow.createCell(2));
            applySnapshot.invoke(testTarget, formulaSnap, targetRow.createCell(3));
            applySnapshot.invoke(testTarget, errorSnap, targetRow.createCell(4));
            applySnapshot.invoke(testTarget, blankSnap, targetRow.createCell(5));
            applySnapshot.invoke(testTarget, nullSnap, targetRow.createCell(6));
            applySnapshot.invoke(testTarget, noneSnap, targetRow.createCell(7));
            applySnapshot.invoke(testTarget, nullTypeSnapshot, targetRow.createCell(8));

            final Map<String, Integer> sourceMap = new LinkedHashMap<>();
            sourceMap.put("番号", 0);
            sourceMap.put("時間", 3);
            sourceMap.put("連番", 8);
            sourceMap.put("内容", 9);
            @SuppressWarnings("unchecked")
            final Map<Integer, Object> rowSnap = (Map<Integer, Object>) snapshotRow.invoke(testTarget, row);
            rowSnap.put(8, emptyStr);

            final boolean generateMissing   = (boolean) shouldGenerate.invoke(testTarget, sourceMap, rowSnap, "カテゴリ");
            final boolean generateBlank     = (boolean) shouldGenerate.invoke(testTarget, sourceMap, rowSnap, "連番");
            final boolean generateNullSnap  = (boolean) shouldGenerate.invoke(testTarget, sourceMap, rowSnap, "内容");
            final boolean keepExisting      = (boolean) shouldGenerate.invoke(testTarget, sourceMap, rowSnap, "時間");
            final boolean hasData           = (boolean) hasDiaryData.invoke(testTarget, sourceMap, rowSnap);
            final boolean contentOnly       = (boolean) hasDiaryData.invoke(testTarget, Map.of("内容", 2),
                Map.of(2, strSnap));
            final boolean startOnly         = (boolean) hasDiaryData.invoke(testTarget, Map.of("開始", 1),
                Map.of(1, numSnap));
            final boolean endOnly           = (boolean) hasDiaryData.invoke(testTarget, Map.of("終了", 1),
                Map.of(1, numSnap));
            final boolean noData            = (boolean) hasDiaryData.invoke(testTarget, Map.of(), Map.of());
            final boolean blankLabel        = (boolean) isSnapshotNonBlank.invoke(testTarget, Map.of("内容", 6),
                Map.of(6, emptyStr), "内容");
            final boolean nullLabelSnap     = (boolean) isSnapshotNonBlank.invoke(testTarget, Map.of("内容", 9), Map.of(),
                "内容");
            final int     formulaHeaderSkip = (int) findTarget.invoke(testTarget, List.of("SUM(D:D)", "時間"), "時間");

            final DiaryFormatCellSnapshotDto blankCtorSnap = new DiaryFormatCellSnapshotDto(CellType.BLANK, false, 0.0d,
                null, null, (byte) 0);
            final DiaryFormatCellSnapshotDto noneCtorSnap  = new DiaryFormatCellSnapshotDto(CellType._NONE, false, 0.0d,
                null, null, (byte) 0);
            final DiaryFormatCellSnapshotDto nonBlankStr   = new DiaryFormatCellSnapshotDto(CellType.STRING, false,
                0.0d, "x", null, (byte) 0);
            applySnapshot.invoke(testTarget, blankCtorSnap, targetRow.createCell(9));
            applySnapshot.invoke(testTarget, noneCtorSnap, targetRow.createCell(10));

            final Cell blankTypeCell = Mockito.mock(Cell.class);
            Mockito.when(blankTypeCell.getCellType()).thenReturn(CellType.BLANK);
            final Object blankTypeSnap = snapshotCell.invoke(testTarget, blankTypeCell);

            final XSSFRow formulaRow = sheet.createRow(2);
            formulaRow.createCell(0).setCellValue(1);
            final Map<String, Integer> formulaSource = new LinkedHashMap<>();
            formulaSource.put("番号", 0);
            @SuppressWarnings("unchecked")
            final Map<Integer, Object> formulaSnapMap
                = (Map<Integer, Object>) snapshotRow.invoke(testTarget, formulaRow);
            fillFormulas.invoke(testTarget, formulaRow, 3, List.of("番号", "開始", "終了", "時間", "連番", "内容"), formulaSource,
                formulaSnapMap);
            fillFormulas.invoke(testTarget, formulaRow, 3, List.of("番号", "時間", "連番"), formulaSource, formulaSnapMap);
            fillFormulas.invoke(testTarget, formulaRow, 3, List.of("番号", "開始", "時間"), formulaSource, formulaSnapMap);

            final XSSFRow seqRow = sheet.createRow(3);
            seqRow.createCell(0).setCellValue(1);
            @SuppressWarnings("unchecked")
            final Map<Integer, Object> seqSnapMap = (Map<Integer, Object>) snapshotRow.invoke(testTarget, seqRow);
            final Map<String, Integer> seqSource  = new LinkedHashMap<>();
            seqSource.put("番号", 0);
            seqSource.put("連番", 4);
            fillFormulas.invoke(testTarget, seqRow, 4, List.of("番号", "開始", "終了", "時間", "カテゴリ", "連番"), seqSource,
                seqSnapMap);

            final Map<String, Integer> keepSeqSource = new LinkedHashMap<>();
            keepSeqSource.put("番号", 0);
            keepSeqSource.put("連番", 5);
            final Map<Integer, Object> keepSeqSnap = new LinkedHashMap<>();
            keepSeqSnap.put(0, new DiaryFormatCellSnapshotDto(CellType.NUMERIC, false, 1.0d, null, null, (byte) 0));
            keepSeqSnap.put(5, formulaSnap);
            final XSSFRow keepSeqRow = sheet.createRow(4);
            keepSeqRow.createCell(5).setCellFormula("COUNTIF(E$2:E5,E5)");
            fillFormulas.invoke(testTarget, keepSeqRow, 5, List.of("番号", "開始", "終了", "時間", "カテゴリ", "連番"), keepSeqSource,
                keepSeqSnap);

            /* 検証の実施 */
            Assertions.assertNull(nullSnap);
            Assertions.assertNull(nullTypeSnap);
            Assertions.assertNotNull(blankTypeSnap);
            Assertions.assertTrue(((DiaryFormatCellSnapshotDto) emptyStr).isBlankLike());
            Assertions.assertTrue(emptyFormula.isBlankLike());
            Assertions.assertTrue(nullTypeSnapshot.isBlankLike());
            Assertions.assertTrue(blankCtorSnap.isBlankLike());
            Assertions.assertFalse(nonBlankStr.isBlankLike());
            Assertions.assertTrue(generateMissing);
            Assertions.assertTrue(generateBlank);
            Assertions.assertTrue(generateNullSnap);
            Assertions.assertFalse(keepExisting);
            Assertions.assertTrue(hasData);
            Assertions.assertTrue(contentOnly);
            Assertions.assertTrue(startOnly);
            Assertions.assertTrue(endOnly);
            Assertions.assertFalse(noData);
            Assertions.assertFalse(blankLabel);
            Assertions.assertFalse(nullLabelSnap);
            Assertions.assertEquals(1, formulaHeaderSkip);
            Assertions.assertEquals(CellType.BOOLEAN, targetRow.getCell(0).getCellType());
            Assertions.assertEquals(1.5d, targetRow.getCell(1).getNumericCellValue());
            Assertions.assertEquals("text", targetRow.getCell(2).getStringCellValue());
            Assertions.assertEquals("A1+1", targetRow.getCell(3).getCellFormula());
            Assertions.assertEquals(CellType.ERROR, targetRow.getCell(4).getCellType());
            Assertions.assertEquals(CellType.BLANK, targetRow.getCell(8).getCellType());
            Assertions.assertEquals(CellType.BLANK, targetRow.getCell(9).getCellType());
            Assertions.assertEquals(CellType.BLANK, targetRow.getCell(10).getCellType());
            Assertions.assertEquals(CellType.FORMULA, formulaRow.getCell(3).getCellType());
            Assertions.assertEquals("IF(C3<>\"\",C3-B3,0)", formulaRow.getCell(3).getCellFormula());
            Assertions.assertEquals("COUNTIF(E$2:E4,E4)", seqRow.getCell(5).getCellFormula());
            Assertions.assertEquals("COUNTIF(E$2:E5,E5)", keepSeqRow.getCell(5).getCellFormula());

        }

    }

    /**
     * setCellFormula のテスト - 正常系:先頭 = を除去
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testSetCellFormula_stripsLeadingEquals() throws Exception {

        /* 準備 */
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final var                     cell       = workbook.createSheet("1").createRow(0).createCell(0);
            final DiaryFormatExcelDaoImpl testTarget = this.newDao();
            final Method                  method     = DiaryFormatExcelDaoImpl.class.getDeclaredMethod("setCellFormula",
                Cell.class, String.class);
            method.setAccessible(true);

            /* テスト対象の実行 */
            method.invoke(testTarget, cell, "=SUM(A:A)");

            /* 検証の実施 */
            Assertions.assertEquals("SUM(A:A)", cell.getCellFormula());

        }

    }

    /**
     * xlsm の日シート付きブックを作る。
     *
     * @since 0.1.0
     *
     * @param file
     *                     出力先
     * @param daySheetName
     *                     日シート名
     * @param headers
     *                     ヘッダ列
     *
     * @throws Exception
     *                   入出力失敗
     */
    private void writeXlsmDaySheet(final Path file, final String daySheetName, final String... headers)
        throws Exception {

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final XSSFSheet sheet = workbook.createSheet(daySheetName);
            final XSSFRow   row0  = sheet.createRow(0);

            for (int i = 0; i < headers.length; i++) {

                row0.createCell(i).setCellValue(headers[i]);

            }

            try (FileOutputStream out = new FileOutputStream(file.toFile())) {

                workbook.write(out);

            }

        }

    }

}
