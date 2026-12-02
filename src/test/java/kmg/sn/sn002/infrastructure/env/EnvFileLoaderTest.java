package kmg.sn.sn002.infrastructure.env;

import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * {@link EnvFileLoader} のテスト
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
public class EnvFileLoaderTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public EnvFileLoaderTest() {

        // 処理なし
    }

    /**
     * コンストラクタのテスト - 正常系:プライベートコンストラクタを呼べる場合
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   リフレクション失敗
     */
    @Test
    public void testConstructor_normalPrivate() throws Exception {

        /* 期待値の定義 */

        /* 準備 */
        final Constructor<EnvFileLoader> constructor = EnvFileLoader.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        /* テスト対象の実行 */
        final EnvFileLoader testResult = constructor.newInstance();

        /* 検証の準備 */
        final EnvFileLoader actual = testResult;

        /* 検証の実施 */
        Assertions.assertInstanceOf(EnvFileLoader.class, actual, "インスタンスが生成されていません");

    }

    /**
     * findEnvDirectory のテスト - 正常系:無い場合
     *
     * @since 0.1.0
     *
     * @param tempDir
     *                一時ディレクトリ
     */
    @Test
    public void testFindEnvDirectory_normalMissing(@TempDir final Path tempDir) {

        /* テスト対象の実行 */
        final Path testResult = EnvFileLoader.findEnvDirectory(tempDir);

        /* 検証の実施 */
        Assertions.assertNull(testResult);

    }

    /**
     * findEnvDirectory のテスト - 正常系:親を辿って見つかる場合
     *
     * @since 0.1.0
     *
     * @param tempDir
     *                一時ディレクトリ
     *
     * @throws Exception
     *                   ファイル操作失敗
     */
    @Test
    public void testFindEnvDirectory_normalParent(@TempDir final Path tempDir) throws Exception {

        /* 期待値の定義 */
        final Path expected = tempDir;

        /* 準備 */
        Files.writeString(tempDir.resolve(".env"), "A=1\n", StandardCharsets.UTF_8);
        final Path child = tempDir.resolve("child");
        Files.createDirectories(child);

        /* テスト対象の実行 */
        final Path testResult = EnvFileLoader.findEnvDirectory(child);

        /* 検証の実施 */
        Assertions.assertEquals(expected, testResult);

    }

    /**
     * findEnvDirectory のテスト - 正常系:ルートで親が無い場合
     *
     * @since 0.1.0
     */
    @Test
    public void testFindEnvDirectory_normalRoot() {

        /* 準備 */
        final Path root = Path.of("").toAbsolutePath().getRoot();

        if (root == null) {

            // ルート無しの場合

            // 何もしない
            Assertions.assertTrue(true);
            return;

        }

        /* テスト対象の実行 */
        final Path testResult = EnvFileLoader.findEnvDirectory(root);

        /* 検証の実施 */
        Assertions.assertTrue((testResult == null) || Files.isDirectory(testResult));

    }

    /**
     * load メソッドのテスト - 正常系:既に system property がある場合は上書きしない
     *
     * @since 0.1.0
     *
     * @param tempDir
     *                一時ディレクトリ
     *
     * @throws Exception
     *                   ファイル操作失敗
     */
    @Test
    public void testLoad_normalKeepExistingProperty(@TempDir final Path tempDir) throws Exception {

        /* 期待値の定義 */
        final String expected = "already-set";

        /* 準備 */
        final String key = "SN002_TEST_KEEP_PROP";
        System.setProperty(key, expected);
        Files.writeString(tempDir.resolve(".env"), key + "=from-file\n", StandardCharsets.UTF_8);

        try {

            /* テスト対象の実行 */
            EnvFileLoader.load(tempDir);

            /* 検証の準備 */
            final String actual = System.getProperty(key);

            /* 検証の実施 */
            Assertions.assertEquals(expected, actual, "既存の system property を上書きしてはいけません");

        } finally {

            System.clearProperty(key);

        }

    }

    /**
     * load メソッドのテスト - 正常系:.env が無い場合は何もしない
     *
     * @since 0.1.0
     *
     * @param tempDir
     *                一時ディレクトリ
     */
    @Test
    public void testLoad_normalMissingFile(@TempDir final Path tempDir) {

        /* 期待値の定義 */

        /* 準備 */
        System.clearProperty("SN002_TEST_MISSING_KEY");

        /* テスト対象の実行 */
        EnvFileLoader.load(tempDir);

        /* 検証の準備 */
        final String actual = System.getProperty("SN002_TEST_MISSING_KEY");

        /* 検証の実施 */
        Assertions.assertNull(actual, "プロパティが設定されてはいけません");

    }

    /**
     * load メソッドのテスト - 正常系:引数なしで呼べる場合
     *
     * @since 0.1.0
     */
    @Test
    public void testLoad_normalNoArg() {

        /* 期待値の定義 */

        /* 準備 */

        /* テスト対象の実行 */
        EnvFileLoader.load();

        /* 検証の準備 */

        /* 検証の実施 */
        Assertions.assertTrue(true, "例外なく完了すること");

    }

    /**
     * load メソッドのテスト - 正常系:.env の未設定キーを system property に載せる場合
     *
     * @since 0.1.0
     *
     * @param tempDir
     *                一時ディレクトリ
     *
     * @throws Exception
     *                   ファイル操作失敗
     */
    @Test
    public void testLoad_normalSetProperty(@TempDir final Path tempDir) throws Exception {

        /* 期待値の定義 */
        final String expected = "from-env-file";

        /* 準備 */
        final String key = "SN002_TEST_DIARY_ROOT";
        System.clearProperty(key);
        Files.writeString(tempDir.resolve(".env"), key + "=" + expected + "\n", StandardCharsets.UTF_8);

        try {

            /* テスト対象の実行 */
            EnvFileLoader.load(tempDir);

            /* 検証の準備 */
            final String actual = System.getProperty(key);

            /* 検証の実施 */
            Assertions.assertEquals(expected, actual, "system property が一致しません");

        } finally {

            System.clearProperty(key);

        }

    }

    /**
     * loadFromStart のテスト - 正常系:.env が見つからない場合
     *
     * @since 0.1.0
     *
     * @param tempDir
     *                一時ディレクトリ
     */
    @Test
    public void testLoadFromStart_normalMissing(@TempDir final Path tempDir) {

        /* テスト対象の実行 */
        EnvFileLoader.loadFromStart(tempDir);

        /* 検証の実施 */
        Assertions.assertTrue(true, "例外なく完了すること");

    }

}
