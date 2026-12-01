package kmg.sn.sn002.diary.presentation.model;

import java.nio.file.Path;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryPropertiesModel} のテスト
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
public class DiaryPropertiesModelTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryPropertiesModelTest() {

        // 処理なし
    }

    /**
     * コンストラクタのテスト - 正常系:null / 空
     *
     * @since 0.1.0
     */
    @Test
    public void testConstructor_normalBlank() {

        /* 検証の実施 */
        Assertions.assertNull(new DiaryPropertiesModel(null).getRootDir());
        Assertions.assertEquals("", new DiaryPropertiesModel(null).getRootDirText());
        Assertions.assertNull(new DiaryPropertiesModel("  ").getRootDir());

    }

    /**
     * コンストラクタのテスト - 正常系:値あり
     *
     * @since 0.1.0
     */
    @Test
    public void testConstructor_normalPath() {

        /* 期待値の定義 */
        final String expectedText = "D:/diary";

        /* 準備 */

        /* テスト対象の実行 */
        final DiaryPropertiesModel testTarget = new DiaryPropertiesModel(expectedText);

        /* 検証の実施 */
        Assertions.assertEquals(expectedText, testTarget.getRootDirText());
        Assertions.assertEquals(Path.of(expectedText), testTarget.getRootDir());

    }

}
