package kmg.sn.sn002.diary.repository.excel.dao;

import java.io.OutputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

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
        Assertions.assertFalse(dto.isSequenceFormulaMissing(), "連番列が無いので欠落判定しない");
        Assertions.assertFalse(dto.toModel().isSequenceFormulaMissing());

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
        Assertions.assertFalse(dto.isSequenceFormulaMissing());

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
        Assertions.assertFalse(dto.isSequenceFormulaMissing());

    }

    /**
     * read のテスト - 正常系:連番が COUNTIF なら欠落ではない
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
    public void testRead_normalSequenceFormulaPresent(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path excel = tempDir.resolve("seq-ok.xlsx");
        this.writeSequenceWorkbook(excel, true, "COUNTIF", null);

        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryExcelFileDto dto = testTarget.readExcelFile(tempDir, excel);

        /* 検証の実施 */
        Assertions.assertFalse(dto.isSequenceFormulaMissing());

    }

    /**
     * read のテスト - 正常系:連番が文字列なら欠落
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
    public void testRead_normalSequenceStringMissing(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path excel = tempDir.resolve("seq-text.xlsx");
        this.writeSequenceWorkbook(excel, true, "STRING", "動画");

        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryExcelFileDto dto = testTarget.readExcelFile(tempDir, excel);

        /* 検証の実施 */
        Assertions.assertTrue(dto.isSequenceFormulaMissing());
        Assertions.assertTrue(dto.toModel().isSequenceFormulaMissing());
        Assertions.assertEquals("1", dto.getSequenceFormulaMissingSheetName());
        Assertions.assertEquals(Integer.valueOf(2), dto.getSequenceFormulaMissingRow());
        Assertions.assertEquals(Integer.valueOf(6), dto.getSequenceFormulaMissingColumn());
        Assertions.assertEquals("1", dto.toModel().getSequenceFormulaMissingSheetName());
        Assertions.assertEquals(Integer.valueOf(6), dto.getDaySheets().get(0).getHeaderColumns().get(5));

    }

    /**
     * read のテスト - 正常系:後続日シートだけ連番が欠ける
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
    public void testRead_normalLaterSheetSequenceMissing(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path excel = tempDir.resolve("seq-later.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            this.writeSequenceSheet(workbook, "1", "COUNTIF", null);
            this.writeSequenceSheet(workbook, "2", "STRING", "動画");
            this.writeSequenceSheet(workbook, "3", "STRING", "動画");

            try (OutputStream out = Files.newOutputStream(excel)) {

                workbook.write(out);

            }

        }

        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryExcelFileDto dto = testTarget.readExcelFile(tempDir, excel);

        /* 検証の実施 */
        Assertions.assertTrue(dto.isSequenceFormulaMissing());
        Assertions.assertEquals("2", dto.getSequenceFormulaMissingSheetName());
        Assertions.assertEquals(Integer.valueOf(2), dto.getSequenceFormulaMissingRow());
        Assertions.assertEquals(3, dto.getDaySheets().size());
        Assertions.assertEquals(List.of("番号", "開始", "終了", "内容", "カテゴリ", "連番"),
            dto.getDaySheets().get(1).getRawHeaders());

    }

    /**
     * read のテスト - 正常系:後続日シートのヘッダも残す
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
    public void testRead_normalLaterSheetHeaders(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path excel = tempDir.resolve("later-header.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final var first  = workbook.createSheet("1");
            final var firstHeader = first.createRow(0);
            firstHeader.createCell(0).setCellValue("番号");
            firstHeader.createCell(1).setCellValue("開始");
            final var second = workbook.createSheet("2");
            final var secondHeader = second.createRow(0);
            secondHeader.createCell(0).setCellValue("番号");
            secondHeader.createCell(2).setCellValue("メモ");

            try (OutputStream out = Files.newOutputStream(excel)) {

                workbook.write(out);

            }

        }

        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryExcelFileDto dto = testTarget.readExcelFile(tempDir, excel);

        /* 検証の実施 */
        Assertions.assertEquals(List.of("番号", "開始"), dto.getRawHeaders());
        Assertions.assertEquals(2, dto.getDaySheets().size());
        Assertions.assertEquals("2", dto.getDaySheets().get(1).getSheetName());
        Assertions.assertEquals(List.of("番号", "メモ"), dto.getDaySheets().get(1).getRawHeaders());
        Assertions.assertEquals(List.of(Integer.valueOf(1), Integer.valueOf(3)),
            dto.getDaySheets().get(1).getHeaderColumns());
        Assertions.assertEquals(2, dto.toModel().getDaySheets().size());

    }

    /**
     * read のテスト - 正常系:連番が空なら欠落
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
    public void testRead_normalSequenceBlankMissing(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path excel = tempDir.resolve("seq-blank.xlsx");
        this.writeSequenceWorkbook(excel, true, "BLANK", null);

        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryExcelFileDto dto = testTarget.readExcelFile(tempDir, excel);

        /* 検証の実施 */
        Assertions.assertTrue(dto.isSequenceFormulaMissing());

    }

    /**
     * read のテスト - 正常系:連番が数値なら欠落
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
    public void testRead_normalSequenceNumericMissing(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path excel = tempDir.resolve("seq-num.xlsx");
        this.writeSequenceWorkbook(excel, true, "NUMERIC", null);

        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryExcelFileDto dto = testTarget.readExcelFile(tempDir, excel);

        /* 検証の実施 */
        Assertions.assertTrue(dto.isSequenceFormulaMissing());

    }

    /**
     * read のテスト - 正常系:カテゴリが無ければ欠落判定しない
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
    public void testRead_normalSequenceWithoutCategorySkipped(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path excel = tempDir.resolve("seq-no-cat.xlsx");
        this.writeSequenceWorkbook(excel, false, "STRING", "動画");

        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryExcelFileDto dto = testTarget.readExcelFile(tempDir, excel);

        /* 検証の実施 */
        Assertions.assertFalse(dto.isSequenceFormulaMissing());

    }

    /**
     * read のテスト - 正常系:データ行以外と旧ヘッダ名・数式ヘッダ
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
    public void testRead_normalSequenceSkipsNonDataAndFormulaHeader(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path excel = tempDir.resolve("seq-skip.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final var sheet  = workbook.createSheet("1");
            final var header = sheet.createRow(0);
            header.createCell(0).setCellFormula("SUM(D:D)");
            header.createCell(1).setCellValue("初め");
            header.createCell(2).setCellValue("終わり");
            header.createCell(3).setCellValue("内容");
            header.createCell(4).setCellValue("カテゴリ");
            header.createCell(5).setCellValue("連番");
            header.createCell(6).setCellValue("連番");
            header.createCell(7).setCellValue("");
            header.createCell(8, CellType.BLANK);

            // データではない行。連番が値でも欠落にしない
            final var skip = sheet.createRow(1);
            skip.createCell(1).setCellValue("");
            skip.createCell(4).setCellValue(true);
            skip.createCell(5).setCellValue("動画");

            // 日記データ行。開始が非空で連番は数式
            final var data = sheet.createRow(3);
            data.createCell(1).setCellValue("7:00");
            data.createCell(5).setCellFormula("COUNTIF(E$2:E4,E4)");

            try (OutputStream out = Files.newOutputStream(excel)) {

                workbook.write(out);

            }

        }

        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryExcelFileDto dto = testTarget.readExcelFile(tempDir, excel);

        /* 検証の実施 */
        Assertions.assertFalse(dto.isSequenceFormulaMissing());

    }

    /**
     * read のテスト - 正常系:始め・番号・内容と空数式ヘッダ周辺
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
    public void testRead_normalSequenceAltStartAndContent(@TempDir final Path tempDir) throws Exception {

        /* 準備 */
        final Path excel = tempDir.resolve("seq-alt.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final var sheet  = workbook.createSheet("1");
            final var header = sheet.createRow(0);
            header.createCell(0).setCellValue("始め");
            header.createCell(1).setCellValue("番号");
            header.createCell(2).setCellValue("カテゴリ");
            header.createCell(3).setCellValue("連番");

            final var byNumber = sheet.createRow(1);
            byNumber.createCell(1).setCellValue(1);
            byNumber.createCell(3).setCellFormula("COUNTIF(C$2:C2,C2)");

            final var contentHeader = sheet.createRow(2);
            contentHeader.createCell(0).setCellValue("");

            final var byContent = sheet.createRow(3);
            byContent.createCell(0); // 開始列は空セル
            // 内容列が無いので番号行だけ見る。次の行は内容ヘッダが無いため番号も空
            byContent.createCell(3).setCellValue("x");

            try (OutputStream out = Files.newOutputStream(excel)) {

                workbook.write(out);

            }

        }

        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryExcelFileDto dto = testTarget.readExcelFile(tempDir, excel);

        /* 検証の実施 */
        Assertions.assertFalse(dto.isSequenceFormulaMissing(), "番号行は数式、内容の無い行はデータ行ではない");

        final Path contentExcel = tempDir.resolve("seq-content.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final var sheet  = workbook.createSheet("1");
            final var header = sheet.createRow(0);
            header.createCell(0).setCellValue("内容");
            header.createCell(1).setCellValue("カテゴリ");
            header.createCell(2).setCellValue("連番");
            final var data = sheet.createRow(1);
            data.createCell(0).setCellValue("走った");
            data.createCell(2).setCellValue("1");

            try (OutputStream out = Files.newOutputStream(contentExcel)) {

                workbook.write(out);

            }

        }

        final DiaryExcelFileDto contentDto = testTarget.readExcelFile(tempDir, contentExcel);
        Assertions.assertTrue(contentDto.isSequenceFormulaMissing());

        final Path noSeqExcel = tempDir.resolve("seq-no-seq.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final var sheet  = workbook.createSheet("1");
            final var header = sheet.createRow(0);
            header.createCell(0).setCellValue("番号");
            header.createCell(1).setCellValue("カテゴリ");
            header.createCell(2).setCellValue("内容");
            final var data = sheet.createRow(1);
            data.createCell(0).setCellValue(1);
            data.createCell(2).setCellFormula("A2");

            try (OutputStream out = Files.newOutputStream(noSeqExcel)) {

                workbook.write(out);

            }

        }

        final DiaryExcelFileDto noSeqDto = testTarget.readExcelFile(tempDir, noSeqExcel);
        Assertions.assertFalse(noSeqDto.isSequenceFormulaMissing());

        final Path formulaDataExcel = tempDir.resolve("seq-formula-data.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final var sheet  = workbook.createSheet("1");
            final var header = sheet.createRow(0);
            header.createCell(0).setCellValue("内容");
            header.createCell(1).setCellValue("カテゴリ");
            header.createCell(2).setCellValue("連番");
            header.createCell(3).setCellValue("終了");
            final var blankContent = sheet.createRow(1);
            blankContent.createCell(0).setCellValue("  ");
            blankContent.createCell(2).setCellValue("残");
            final var formulaContent = sheet.createRow(2);
            formulaContent.createCell(0).setCellFormula("\"走った\"");
            formulaContent.createCell(2).setCellFormula("COUNTIF(B$2:B3,B3)");
            formulaContent.createCell(3).setCellFormula("B3");

            try (OutputStream out = Files.newOutputStream(formulaDataExcel)) {

                workbook.write(out);

            }

        }

        final DiaryExcelFileDto formulaDataDto = testTarget.readExcelFile(tempDir, formulaDataExcel);
        Assertions.assertFalse(formulaDataDto.isSequenceFormulaMissing());

    }

    /**
     * isBlankLike のテスト - 準正常系:型が無いセルは空白
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testIsBlankLike_semiNullType() throws Exception {

        /* 準備 */
        final Cell              cell       = Mockito.mock(Cell.class);
        Mockito.when(cell.getCellType()).thenReturn(null);
        final DiaryExcelDaoImpl testTarget = new DiaryExcelDaoImpl(new DiaryTypeClassifyLogic());
        final Method            method     = DiaryExcelDaoImpl.class.getDeclaredMethod("isBlankLike", Cell.class);
        method.setAccessible(true);

        /* テスト対象の実行 */
        final boolean testResult = (Boolean) method.invoke(testTarget, cell);

        /* 検証の実施 */
        Assertions.assertTrue(testResult);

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

    /**
     * 連番判定用のブックを書く。
     *
     * @since 0.1.0
     *
     * @param path
     *                       出力先
     * @param withCategory
     *                       カテゴリ列を書くか
     * @param sequenceKind
     *                       連番セルの種類（COUNTIF / STRING / BLANK / NUMERIC）
     * @param sequenceText
     *                       STRING のときの値
     *
     * @throws Exception
     *                   失敗
     */
    private void writeSequenceWorkbook(final Path path, final boolean withCategory, final String sequenceKind,
        final String sequenceText) throws Exception {

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            this.writeSequenceSheet(workbook, "1", sequenceKind, sequenceText, withCategory);

            try (OutputStream out = Files.newOutputStream(path)) {

                workbook.write(out);

            }

        }

    }

    /**
     * 連番判定用の日シートを書く。カテゴリ列あり。
     *
     * @since 0.1.0
     *
     * @param workbook
     *                       ブック
     * @param sheetName
     *                       シート名
     * @param sequenceKind
     *                       連番セルの種類
     * @param sequenceText
     *                       STRING のときの値
     */
    private void writeSequenceSheet(final XSSFWorkbook workbook, final String sheetName, final String sequenceKind,
        final String sequenceText) {

        this.writeSequenceSheet(workbook, sheetName, sequenceKind, sequenceText, true);

    }

    /**
     * 連番判定用の日シートを書く。
     *
     * @since 0.1.0
     *
     * @param workbook
     *                       ブック
     * @param sheetName
     *                       シート名
     * @param sequenceKind
     *                       連番セルの種類
     * @param sequenceText
     *                       STRING のときの値
     * @param withCategory
     *                       カテゴリ列を書くか
     */
    private void writeSequenceSheet(final XSSFWorkbook workbook, final String sheetName, final String sequenceKind,
        final String sequenceText, final boolean withCategory) {

        final var sheet  = workbook.createSheet(sheetName);
        final var header = sheet.createRow(0);
        header.createCell(0).setCellValue("番号");
        header.createCell(1).setCellValue("開始");
        header.createCell(2).setCellValue("終了");
        header.createCell(3).setCellValue("内容");
        int sequenceCol = 4;

        if (withCategory) {

            // カテゴリありの場合

            // 連番は次の列
            header.createCell(4).setCellValue("カテゴリ");
            sequenceCol = 5;

        }

        header.createCell(sequenceCol).setCellValue("連番");

        final var data = sheet.createRow(1);
        data.createCell(0).setCellValue(1);
        data.createCell(1).setCellValue("7:00");
        data.createCell(2).setCellValue("8:00");
        data.createCell(3).setCellValue("走った");

        if ("COUNTIF".equals(sequenceKind)) {

            // 数式の場合

            // COUNTIF を入れる
            data.createCell(sequenceCol).setCellFormula("COUNTIF(E$2:E2,E2)");

        } else if ("STRING".equals(sequenceKind)) {

            // 文字列の場合

            // 値を入れる
            data.createCell(sequenceCol).setCellValue(sequenceText);

        } else if ("NUMERIC".equals(sequenceKind)) {

            // 数値の場合

            // 0 を入れる
            data.createCell(sequenceCol).setCellValue(0);

        } else {

            // 空の場合

            // セルを作らない
        }

    }

}
