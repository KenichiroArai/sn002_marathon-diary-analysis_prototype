package kmg.sn.sn002.diaryformat.presentation.dto;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryFormatAlignRequest} のテスト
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
public class DiaryFormatAlignRequestTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryFormatAlignRequestTest() {

        // 処理なし
    }

    /**
     * コンストラクタのテスト - 正常系:防御的コピー
     *
     * @since 0.1.0
     */
    @Test
    public void testConstructor_normalDefensiveCopy() {

        /* 準備 */
        final List<String>            paths      = new java.util.ArrayList<>(List.of("a.xlsx"));
        final List<String>            typeIds    = new java.util.ArrayList<>(List.of("T0"));
        final DiaryFormatAlignRequest testTarget = new DiaryFormatAlignRequest(false, false, paths, typeIds);

        paths.add("b.xlsx");
        typeIds.add("T1");

        /* 検証の実施 */
        Assertions.assertEquals(List.of("a.xlsx"), testTarget.getPaths());
        Assertions.assertEquals(List.of("T0"), testTarget.getTypeIds());

    }

    /**
     * コンストラクタのテスト - 準正常系:null リスト
     *
     * @since 0.1.0
     */
    @Test
    public void testConstructor_semiNullLists() {

        /* 準備 */
        final DiaryFormatAlignRequest testTarget = new DiaryFormatAlignRequest(true, true, null, null);

        /* 検証の実施 */
        Assertions.assertTrue(testTarget.isDryRun());
        Assertions.assertTrue(testTarget.isBackup());
        Assertions.assertTrue(testTarget.getPaths().isEmpty());
        Assertions.assertTrue(testTarget.getTypeIds().isEmpty());

    }

}
