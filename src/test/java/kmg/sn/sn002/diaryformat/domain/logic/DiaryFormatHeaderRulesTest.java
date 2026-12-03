package kmg.sn.sn002.diaryformat.domain.logic;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryFormatHeaderRules} のテスト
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
public class DiaryFormatHeaderRulesTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryFormatHeaderRulesTest() {

        // 処理なし
    }

    /**
     * isFormulaHeader のテスト - 正常系:数式と非数式
     *
     * @since 0.1.0
     */
    @Test
    public void testIsFormulaHeader_normalAndPlain() {

        /* 準備 */
        final DiaryFormatHeaderRules testTarget = new DiaryFormatHeaderRules();

        /* 検証の実施 */
        Assertions.assertTrue(testTarget.isFormulaHeader("SUM(D:D)"));
        Assertions.assertTrue(testTarget.isFormulaHeader("count(a:a)"));
        Assertions.assertTrue(testTarget.isFormulaHeader("COUNTA(B:B)"));
        Assertions.assertFalse(testTarget.isFormulaHeader("番号"));
        Assertions.assertFalse(testTarget.isFormulaHeader(null));

    }

    /**
     * isIgnoredMappingLabel のテスト - 正常系:削除ラベルと時刻様
     *
     * @since 0.1.0
     */
    @Test
    public void testIsIgnoredMappingLabel_normalDeleteAndTime() {

        /* 準備 */
        final DiaryFormatHeaderRules testTarget = new DiaryFormatHeaderRules();

        /* 検証の実施 */
        Assertions.assertTrue(testTarget.isIgnoredMappingLabel("ポイント"));
        Assertions.assertTrue(testTarget.isIgnoredMappingLabel("sum(i:i)"));
        Assertions.assertTrue(testTarget.isIgnoredMappingLabel("SUM(J:J)"));
        Assertions.assertTrue(testTarget.isIgnoredMappingLabel("13:07:00"));
        Assertions.assertTrue(testTarget.isIgnoredMappingLabel("0:00:00"));
        Assertions.assertFalse(testTarget.isIgnoredMappingLabel("番号"));

    }

    /**
     * isIgnoredMappingLabel のテスト - 準正常系:空
     *
     * @since 0.1.0
     */
    @Test
    public void testIsIgnoredMappingLabel_semiBlank() {

        /* 準備 */
        final DiaryFormatHeaderRules testTarget = new DiaryFormatHeaderRules();

        /* 検証の実施 */
        Assertions.assertTrue(testTarget.isIgnoredMappingLabel(null));
        Assertions.assertTrue(testTarget.isIgnoredMappingLabel("  "));

    }

    /**
     * normalizeLabel のテスト - 正常系:リネームとそのまま
     *
     * @since 0.1.0
     */
    @Test
    public void testNormalizeLabel_normalRename() {

        /* 準備 */
        final DiaryFormatHeaderRules testTarget = new DiaryFormatHeaderRules();

        /* 検証の実施 */
        Assertions.assertEquals("開始", testTarget.normalizeLabel("初め"));
        Assertions.assertEquals("開始", testTarget.normalizeLabel("始め"));
        Assertions.assertEquals("終了", testTarget.normalizeLabel("終わり"));
        Assertions.assertEquals("合計時間", testTarget.normalizeLabel("合計"));
        Assertions.assertEquals("合計数", testTarget.normalizeLabel("合計項目数"));
        Assertions.assertEquals("チケット状態", testTarget.normalizeLabel("チケット"));
        Assertions.assertEquals("番号", testTarget.normalizeLabel("番号"));
        Assertions.assertEquals("", testTarget.normalizeLabel(null));

    }

    /**
     * toNumberSheetName のテスト - 正常系:各パターン
     *
     * @since 0.1.0
     */
    @Test
    public void testToNumberSheetName_normalPatterns() {

        /* 準備 */
        final DiaryFormatHeaderRules testTarget = new DiaryFormatHeaderRules();

        /* 検証の実施 */
        Assertions.assertEquals("1", testTarget.toNumberSheetName("1日"));
        Assertions.assertEquals("12", testTarget.toNumberSheetName("第12日"));
        Assertions.assertNull(testTarget.toNumberSheetName("1"));
        Assertions.assertNull(testTarget.toNumberSheetName("リスト"));
        Assertions.assertNull(testTarget.toNumberSheetName(null));

    }

}
