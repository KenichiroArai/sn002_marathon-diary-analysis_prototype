package kmg.sn.sn002.diary.domain.logic;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import kmg.sn.sn002.diary.application.types.DaySheetNamingTypes;

/**
 * {@link DiaryTypeClassifyLogic} のテスト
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
public class DiaryTypeClassifyLogicTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryTypeClassifyLogicTest() {

        // 処理なし
    }

    /**
     * canonicalizeFormulaHeader のテスト - 正常系:IFERROR(SUM) を SUM(D:D) へ
     *
     * @since 0.1.0
     */
    @Test
    public void testCanonicalizeFormulaHeader_normalIferrorSum() {

        /* 準備 */
        final DiaryTypeClassifyLogic testTarget = new DiaryTypeClassifyLogic();

        /* 検証の実施 */
        Assertions.assertEquals("SUM(D:D)", testTarget.canonicalizeFormulaHeader("IFERROR(SUM(D2:D2),0)"));
        Assertions.assertEquals("SUM(D:D)", testTarget.canonicalizeFormulaHeader("=IFERROR(SUM(D2:D10),0)"));
        Assertions.assertEquals("SUM(D:D)", testTarget.canonicalizeFormulaHeader("iferror(sum(D:D),0)"));
        Assertions.assertEquals("COUNT(A:A)", testTarget.canonicalizeFormulaHeader("COUNT(A:A)"));
        Assertions.assertEquals("SUM(D:D)", testTarget.canonicalizeFormulaHeader("SUM(D:D)"));
        Assertions.assertEquals("", testTarget.canonicalizeFormulaHeader(null));
        Assertions.assertEquals("", testTarget.canonicalizeFormulaHeader("  "));
        Assertions.assertEquals("", testTarget.canonicalizeFormulaHeader("="));

    }

    /**
     * createFingerprint のテスト - 正常系
     *
     * @since 0.1.0
     */
    @Test
    public void testCreateFingerprint_normal() {

        /* 期待値の定義 */
        final String expected = "番号|初め@@NumberDay";

        /* 準備 */
        final DiaryTypeClassifyLogic testTarget = new DiaryTypeClassifyLogic();

        /* テスト対象の実行 */
        final String testResult = testTarget.createFingerprint(List.of("番号", "初め"), DaySheetNamingTypes.NUMBER_DAY);

        /* 検証の実施 */
        Assertions.assertEquals(expected, testResult, "指紋が一致しません");

    }

    /**
     * extractYear のテスト - 正常系／異常系
     *
     * @since 0.1.0
     */
    @Test
    public void testExtractYear_normalAndNull() {

        /* 準備 */
        final DiaryTypeClassifyLogic testTarget = new DiaryTypeClassifyLogic();

        /* 検証の実施 */
        Assertions.assertEquals(Integer.valueOf(2006), testTarget.extractYear("2006年/a.xlsx"));
        Assertions.assertNull(testTarget.extractYear("no-year.xlsx"));
        Assertions.assertNull(testTarget.extractYear(null));

    }

    /**
     * filterHeaderLabels のテスト - 正常系:空・数値を落とす
     *
     * @since 0.1.0
     */
    @Test
    public void testFilterHeaderLabels_normalSkipBlankAndNumeric() {

        /* 期待値の定義 */
        final List<String> expected = List.of("番号", "開始");

        /* 準備 */
        final DiaryTypeClassifyLogic testTarget = new DiaryTypeClassifyLogic();

        /* テスト対象の実行 */
        final List<String> input = new java.util.ArrayList<>();
        input.add(" 番号 ");
        input.add("");
        input.add(null);
        input.add("0.5");
        input.add("開始");
        input.add("1.2E-2");
        final List<String> testResult = testTarget.filterHeaderLabels(input);

        /* 検証の実施 */
        Assertions.assertEquals(expected, testResult, "ヘッダが一致しません");

    }

    /**
     * isDaySheet のテスト - 正常系:各種パターン
     *
     * @since 0.1.0
     */
    @Test
    public void testIsDaySheet_normalPatterns() {

        /* 準備 */
        final DiaryTypeClassifyLogic testTarget = new DiaryTypeClassifyLogic();

        /* 検証の実施 */
        Assertions.assertTrue(testTarget.isDaySheet("1"), "数字のみ");
        Assertions.assertTrue(testTarget.isDaySheet("１日"), "全角数字＋日");
        Assertions.assertTrue(testTarget.isDaySheet("第01日"), "第＋数字＋日");
        Assertions.assertFalse(testTarget.isDaySheet("7月"), "月シート");
        Assertions.assertFalse(testTarget.isDaySheet(""), "空");
        Assertions.assertFalse(testTarget.isDaySheet(null), "null");

    }

    /**
     * isIgnoredSheet のテスト - 正常系
     *
     * @since 0.1.0
     */
    @Test
    public void testIsIgnoredSheet_normal() {

        /* 準備 */
        final DiaryTypeClassifyLogic testTarget = new DiaryTypeClassifyLogic();

        /* 検証の実施 */
        Assertions.assertTrue(testTarget.isIgnoredSheet("リスト"), "リスト");
        Assertions.assertTrue(testTarget.isIgnoredSheet("11月"), "月");
        Assertions.assertFalse(testTarget.isIgnoredSheet("1"), "日シート");

    }

    /**
     * isTargetExcelFileName のテスト - 正常系
     *
     * @since 0.1.0
     */
    @Test
    public void testIsTargetExcelFileName_normal() {

        /* 準備 */
        final DiaryTypeClassifyLogic testTarget = new DiaryTypeClassifyLogic();

        /* 検証の実施 */
        Assertions.assertTrue(testTarget.isTargetExcelFileName("マラソン日記_2020年09月.xlsx"));
        Assertions.assertTrue(testTarget.isTargetExcelFileName("マラソン日記_2020年09月.XLSM"));
        Assertions.assertFalse(testTarget.isTargetExcelFileName("マラソン日記_メモ.txt"));
        Assertions.assertFalse(testTarget.isTargetExcelFileName("a.xlsx"));
        Assertions.assertFalse(testTarget.isTargetExcelFileName("管理.xlsx"));
        Assertions.assertFalse(testTarget.isTargetExcelFileName("a.txt"));
        Assertions.assertFalse(testTarget.isTargetExcelFileName(null));

    }

    /**
     * normalizeSheetName のテスト - 正常系
     *
     * @since 0.1.0
     */
    @Test
    public void testNormalizeSheetName_normal() {

        /* 準備 */
        final DiaryTypeClassifyLogic testTarget = new DiaryTypeClassifyLogic();

        /* 検証の実施 */
        Assertions.assertEquals("12日", testTarget.normalizeSheetName(" １２日 "));
        Assertions.assertEquals("1：", testTarget.normalizeSheetName("１："));
        Assertions.assertEquals("", testTarget.normalizeSheetName(null));

    }

    /**
     * resolveNaming のテスト - 正常系:単一・混在・無し
     *
     * @since 0.1.0
     */
    @Test
    public void testResolveNaming_normalCases() {

        /* 準備 */
        final DiaryTypeClassifyLogic testTarget = new DiaryTypeClassifyLogic();

        /* 検証の実施 */
        Assertions.assertEquals(DaySheetNamingTypes.NONE, testTarget.resolveNaming(List.of()));
        Assertions.assertEquals(DaySheetNamingTypes.NONE, testTarget.resolveNaming(null));
        Assertions.assertEquals(DaySheetNamingTypes.NUMBER, testTarget.resolveNaming(List.of("1", "2")));
        Assertions.assertEquals(DaySheetNamingTypes.NUMBER_DAY, testTarget.resolveNaming(List.of("1日")));
        Assertions.assertEquals(DaySheetNamingTypes.DAI_NUMBER_DAY, testTarget.resolveNaming(List.of("第1日")));
        Assertions.assertEquals(DaySheetNamingTypes.MIXED, testTarget.resolveNaming(List.of("1", "1日")));
        Assertions.assertEquals(DaySheetNamingTypes.NONE, testTarget.resolveNaming(List.of("7月")));

    }

}
