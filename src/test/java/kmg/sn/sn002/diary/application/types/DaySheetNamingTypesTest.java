package kmg.sn.sn002.diary.application.types;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DaySheetNamingTypes} のテスト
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
public class DaySheetNamingTypesTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DaySheetNamingTypesTest() {

        // 処理なし
    }

    /**
     * 基本ゲッターのテスト
     *
     * @since 0.1.0
     */
    @Test
    public void testGetters_normalNumber() {

        /* 準備 */
        final DaySheetNamingTypes testTarget = DaySheetNamingTypes.NUMBER;

        /* 検証の実施 */
        Assertions.assertEquals("Number", testTarget.get());
        Assertions.assertEquals("Number", testTarget.getKey());
        Assertions.assertEquals("数字のみ", testTarget.getDisplayName());
        Assertions.assertEquals("シート名が数字のみ（例: 1）", testTarget.getDetail());
        Assertions.assertEquals("Number", testTarget.toString());

    }

    /**
     * getDefault / getInitValue / getEnum のテスト
     *
     * @since 0.1.0
     */
    @Test
    public void testLookup_normal() {

        /* 検証の実施 */
        Assertions.assertEquals(DaySheetNamingTypes.NONE, DaySheetNamingTypes.getDefault());
        Assertions.assertEquals("None", DaySheetNamingTypes.getInitValue());
        Assertions.assertEquals(DaySheetNamingTypes.MIXED, DaySheetNamingTypes.getEnum("Mixed"));
        Assertions.assertEquals(DaySheetNamingTypes.NONE, DaySheetNamingTypes.getEnum("unknown"));

    }

}
