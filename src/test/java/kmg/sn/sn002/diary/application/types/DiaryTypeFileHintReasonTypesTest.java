package kmg.sn.sn002.diary.application.types;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryTypeFileHintReasonTypes} のテスト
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
public class DiaryTypeFileHintReasonTypesTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryTypeFileHintReasonTypesTest() {

        // 処理なし
    }

    /**
     * 基本ゲッターのテスト
     *
     * @since 0.1.0
     */
    @Test
    public void testGetters_normalHeader() {

        /* 準備 */
        final DiaryTypeFileHintReasonTypes testTarget = DiaryTypeFileHintReasonTypes.HEADER;

        /* 検証の実施 */
        Assertions.assertEquals("Header", testTarget.get());
        Assertions.assertEquals("Header", testTarget.getKey());
        Assertions.assertEquals("ヘッダが基準と違う", testTarget.getDisplayName());
        Assertions.assertEquals("ヘッダが基準と違う", testTarget.getDetail());
        Assertions.assertEquals("Header", testTarget.toString());

    }

    /**
     * getDefault / getInitValue / getEnum のテスト
     *
     * @since 0.1.0
     */
    @Test
    public void testLookup_normal() {

        /* 検証の実施 */
        Assertions.assertEquals(DiaryTypeFileHintReasonTypes.NONE, DiaryTypeFileHintReasonTypes.getDefault());
        Assertions.assertEquals("None", DiaryTypeFileHintReasonTypes.getInitValue());
        Assertions.assertEquals(DiaryTypeFileHintReasonTypes.SEQUENCE,
            DiaryTypeFileHintReasonTypes.getEnum("Sequence"));
        Assertions.assertEquals(DiaryTypeFileHintReasonTypes.NONE, DiaryTypeFileHintReasonTypes.getEnum("unknown"));

    }

}
