package kmg.sn.sn002.diaryformat.repository.excel.dto;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryFormatAlignOutcomeDto} のテスト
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
public class DiaryFormatAlignOutcomeDtoTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryFormatAlignOutcomeDtoTest() {

        // 処理なし
    }

    /**
     * ゲッターのテスト - 正常系
     *
     * @since 0.1.0
     */
    @Test
    public void testGetters_normal() {

        /* 準備 */
        final DiaryFormatAlignOutcomeDto testTarget = new DiaryFormatAlignOutcomeDto("success", "ok");

        /* 検証の実施 */
        Assertions.assertEquals("success", testTarget.getStatus());
        Assertions.assertEquals("ok", testTarget.getMessage());

    }

}
