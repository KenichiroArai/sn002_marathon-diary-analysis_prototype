package kmg.sn.sn002.diaryformat.repository.excel.dto;

import org.apache.poi.ss.usermodel.CellType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryFormatCellSnapshotDto} のテスト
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
public class DiaryFormatCellSnapshotDtoTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryFormatCellSnapshotDtoTest() {

        // 処理なし
    }

    /**
     * ゲッターと isBlankLike のテスト - 正常系
     *
     * @since 0.1.0
     */
    @Test
    public void testGettersAndIsBlankLike_normal() {

        /* 準備 */
        final DiaryFormatCellSnapshotDto testTarget
            = new DiaryFormatCellSnapshotDto(CellType.BOOLEAN, true, 1.5d, "text", "A1", (byte) 0x07);

        /* 検証の実施 */
        Assertions.assertEquals(CellType.BOOLEAN, testTarget.getType());
        Assertions.assertTrue(testTarget.getBooleanValue());
        Assertions.assertEquals(1.5d, testTarget.getNumericValue());
        Assertions.assertEquals("text", testTarget.getStringValue());
        Assertions.assertEquals("A1", testTarget.getFormula());
        Assertions.assertEquals((byte) 0x07, testTarget.getErrorValue());
        Assertions.assertFalse(testTarget.isBlankLike());

    }

}
