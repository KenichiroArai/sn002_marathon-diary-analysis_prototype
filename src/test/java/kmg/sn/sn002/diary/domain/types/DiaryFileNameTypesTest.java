package kmg.sn.sn002.diary.domain.types;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryFileNameTypes} のテスト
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
public class DiaryFileNameTypesTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryFileNameTypesTest() {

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
        final DiaryFileNameTypes management = DiaryFileNameTypes.MANAGEMENT;

        /* 検証の実施 */
        Assertions.assertEquals("Management", management.get());
        Assertions.assertEquals("Management", management.getKey());
        Assertions.assertEquals("管理ファイル", management.getDisplayName());
        Assertions.assertEquals("ルートの管理ファイル", management.getDetail());
        Assertions.assertEquals("管理.xlsx", management.getFileName());
        Assertions.assertEquals("Management", management.toString());
        Assertions.assertNull(DiaryFileNameTypes.NONE.getFileName());
        Assertions.assertEquals(DiaryFileNameTypes.NONE, DiaryFileNameTypes.getDefault());
        Assertions.assertEquals("None", DiaryFileNameTypes.getInitValue());
        Assertions.assertEquals(DiaryFileNameTypes.LIST_SHEET, DiaryFileNameTypes.getEnum("ListSheet"));
        Assertions.assertEquals(DiaryFileNameTypes.MANAGEMENT, DiaryFileNameTypes.getEnum("管理.xlsx"));
        Assertions.assertEquals(DiaryFileNameTypes.DIARY_FILE_PREFIX, DiaryFileNameTypes.getEnum("DiaryFilePrefix"));
        Assertions.assertEquals("マラソン日記_", DiaryFileNameTypes.DIARY_FILE_PREFIX.getFileName());
        Assertions.assertEquals(DiaryFileNameTypes.NONE, DiaryFileNameTypes.getEnum("unknown"));

    }

}
