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
        Assertions.assertNull(new DiaryPropertiesModel(null, 0).getRootDir());
        Assertions.assertEquals("", new DiaryPropertiesModel(null, 0).getRootDirText());
        Assertions.assertNull(new DiaryPropertiesModel("  ", 0).getRootDir());

    }

    /**
     * コンストラクタのテスト - 正常系:並列度 0 以下は CPU 数
     *
     * @since 0.1.0
     */
    @Test
    public void testConstructor_normalParallelismFallback() {

        /* 準備 */
        final DiaryPropertiesModel zero     = new DiaryPropertiesModel("D:/diary", 0);
        final DiaryPropertiesModel negative = new DiaryPropertiesModel("D:/diary", -3);
        final int                  expected = Math.max(1, Runtime.getRuntime().availableProcessors());

        /* 検証の実施 */
        Assertions.assertEquals(0, zero.getParallelismSetting());
        Assertions.assertEquals(expected, zero.getParallelism());
        Assertions.assertEquals(-3, negative.getParallelismSetting());
        Assertions.assertEquals(expected, negative.getParallelism());

    }

    /**
     * コンストラクタのテスト - 正常系:並列度の正値
     *
     * @since 0.1.0
     */
    @Test
    public void testConstructor_normalParallelismPositive() {

        /* 準備 */
        final DiaryPropertiesModel testTarget = new DiaryPropertiesModel("D:/diary", 4);

        /* 検証の実施 */
        Assertions.assertEquals(4, testTarget.getParallelism());
        Assertions.assertEquals(4, testTarget.getParallelismSetting());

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
        final DiaryPropertiesModel testTarget = new DiaryPropertiesModel(expectedText, 0);

        /* 検証の実施 */
        Assertions.assertEquals(expectedText, testTarget.getRootDirText());
        Assertions.assertEquals(Path.of(expectedText), testTarget.getRootDir());

    }

}
