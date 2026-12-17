package kmg.sn.sn002.diary.domain.logic.impl;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import kmg.sn.sn002.diary.application.types.DaySheetNamingTypes;

/**
 * {@link DiaryTypeFileSurveyOutcome} のテスト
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
public class DiaryTypeFileSurveyOutcomeTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryTypeFileSurveyOutcomeTest() {

        // 処理なし
    }

    /**
     * コンストラクタのテスト - 正常系:成功
     *
     * @since 0.1.0
     */
    @Test
    public void testConstructor_normalSuccess() {

        /* テスト対象の実行 */
        final DiaryTypeFileSurveyOutcome testTarget = new DiaryTypeFileSurveyOutcome("a.xlsx", "xlsx", List.of("番号"),
            DaySheetNamingTypes.NUMBER, "fp", Integer.valueOf(2010));

        /* 検証の実施 */
        Assertions.assertTrue(testTarget.isSuccess());
        Assertions.assertEquals("a.xlsx", testTarget.getRelativePath());
        Assertions.assertEquals("xlsx", testTarget.getExtension());
        Assertions.assertEquals(List.of("番号"), testTarget.getHeaders());
        Assertions.assertEquals(DaySheetNamingTypes.NUMBER, testTarget.getNaming());
        Assertions.assertEquals("fp", testTarget.getFingerprint());
        Assertions.assertEquals(Integer.valueOf(2010), testTarget.getYear());
        Assertions.assertNull(testTarget.getErrorMessage());
        Assertions.assertFalse(testTarget.isSequenceFormulaMissing());

        final DiaryTypeFileSurveyOutcome missing = new DiaryTypeFileSurveyOutcome("a.xlsx", "xlsx", List.of("番号"),
            DaySheetNamingTypes.NUMBER, "fp", Integer.valueOf(2010), true);
        Assertions.assertTrue(missing.isSequenceFormulaMissing());

    }

    /**
     * コンストラクタのテスト - 正常系:エラー
     *
     * @since 0.1.0
     */
    @Test
    public void testConstructor_normalError() {

        /* テスト対象の実行 */
        final DiaryTypeFileSurveyOutcome testTarget = new DiaryTypeFileSurveyOutcome("a.xlsx", "broken");

        /* 検証の実施 */
        Assertions.assertFalse(testTarget.isSuccess());
        Assertions.assertEquals("a.xlsx", testTarget.getRelativePath());
        Assertions.assertEquals("broken", testTarget.getErrorMessage());
        Assertions.assertNull(testTarget.getExtension());
        Assertions.assertNull(testTarget.getHeaders());
        Assertions.assertNull(testTarget.getNaming());
        Assertions.assertNull(testTarget.getFingerprint());
        Assertions.assertNull(testTarget.getYear());
        Assertions.assertFalse(testTarget.isSequenceFormulaMissing());

    }

}
