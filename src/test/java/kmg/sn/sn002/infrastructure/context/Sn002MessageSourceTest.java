package kmg.sn.sn002.infrastructure.context;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link Sn002MessageSource} のテスト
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
public class Sn002MessageSourceTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public Sn002MessageSourceTest() {

        // 処理なし
    }

    /**
     * コンストラクタのテスト - 正常系:インスタンスを生成できる場合
     *
     * @since 0.1.0
     */
    @Test
    public void testConstructor_normalInstance() {

        /* 期待値の定義 */

        /* 準備 */

        /* テスト対象の実行 */
        final Sn002MessageSource testResult = new Sn002MessageSource();

        /* 検証の準備 */
        final Sn002MessageSource actual = testResult;

        /* 検証の実施 */
        Assertions.assertNotNull(actual, "インスタンスが生成されること");
        Assertions.assertInstanceOf(Sn002MessageSource.class, actual, "型が一致しません");

    }

}
