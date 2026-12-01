package kmg.sn.sn002.diary.domain.types;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiarySheetPatternTypes} のテスト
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
public class DiarySheetPatternTypesTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiarySheetPatternTypesTest() {

        // 処理なし
    }

    /**
     * ゲッターと lookup のテスト
     *
     * @since 0.1.0
     */
    @Test
    public void testGettersAndLookup_normal() {

        /* 準備 */
        final DiarySheetPatternTypes month = DiarySheetPatternTypes.MONTH;

        /* 検証の実施 */
        Assertions.assertEquals("Month", month.get());
        Assertions.assertEquals("Month", month.getKey());
        Assertions.assertEquals("月シート", month.getDisplayName());
        Assertions.assertEquals("月シート", month.getDetail());
        Assertions.assertEquals("^[0-9]{1,2}月$", month.getPattern());
        Assertions.assertNotNull(month.getCompiled());
        Assertions.assertEquals("Month", month.toString());
        Assertions.assertNull(DiarySheetPatternTypes.NONE.getPattern());
        Assertions.assertNull(DiarySheetPatternTypes.NONE.getCompiled());
        Assertions.assertEquals(DiarySheetPatternTypes.NONE, DiarySheetPatternTypes.getDefault());
        Assertions.assertEquals("None", DiarySheetPatternTypes.getInitValue());
        Assertions.assertEquals(DiarySheetPatternTypes.DAY_NUMBER, DiarySheetPatternTypes.getEnum("DayNumber"));
        Assertions.assertEquals(DiarySheetPatternTypes.MONTH, DiarySheetPatternTypes.getEnum("^[0-9]{1,2}月$"));
        Assertions.assertEquals(DiarySheetPatternTypes.NONE, DiarySheetPatternTypes.getEnum("unknown"));

    }

}
