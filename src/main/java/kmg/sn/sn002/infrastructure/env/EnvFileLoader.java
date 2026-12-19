package kmg.sn.sn002.infrastructure.env;

import java.nio.file.Files;
import java.nio.file.Path;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.cdimascio.dotenv.DotenvEntry;

/**
 * プロジェクト直下の {@code .env} を system property へ読み込む
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public final class EnvFileLoader {

    /**
     * 親ディレクトリを辿る上限
     *
     * @since 0.1.0
     */
    private static final int MAX_PARENT_WALK = 6;

    /**
     * {@code .env} があるディレクトリを探す。
     *
     * @since 0.1.0
     *
     * @param start
     *              探索開始ディレクトリ
     *
     * @return {@code .env} があるディレクトリ。無いときは {@code null}
     */
    static Path findEnvDirectory(final Path start) {

        final Path result;
        Path       current = start;

        for (int i = 0; i < EnvFileLoader.MAX_PARENT_WALK; i++) {

            final Path    envPath = current.resolve(".env");     //$NON-NLS-1$
            final boolean exists  = Files.isRegularFile(envPath);

            if (exists) {

                // 見つかった場合

                // このディレクトリを使う
                result = current;
                return result;

            }

            final Path parent = current.getParent();

            if (parent == null) {

                // 親が無い場合

                // 打ち切る
                break;

            }

            current = parent;

        }

        result = null;
        return result;

    }

    /**
     * カレントおよび親ディレクトリから {@code .env} を探し、未設定のキーだけ system property に載せる。
     *
     * @since 0.1.0
     */
    public static void load() {

        final Path start = Path.of("").toAbsolutePath().normalize(); //$NON-NLS-1$
        EnvFileLoader.loadFromStart(start);

    }

    /**
     * 指定ディレクトリの {@code .env} を読み、未設定のキーだけ system property に載せる。
     * <p>
     * ファイルが無い場合は何もしない。
     * </p>
     *
     * @since 0.1.0
     *
     * @param directory
     *                  {@code .env} があるディレクトリ
     */
    public static void load(final Path directory) {

        /* .env があるか */
        final Path    envPath = directory.resolve(".env");   //$NON-NLS-1$
        final boolean exists  = Files.isRegularFile(envPath);

        if (!exists) {

            // 無い場合

            // 読み込みをしない
            return;

        }

        /* .env の読み込み */
        final String dirText = directory.toAbsolutePath().toString();
        final Dotenv dotenv  = Dotenv.configure().directory(dirText).ignoreIfMalformed().ignoreIfMissing().load();

        for (final DotenvEntry entry : dotenv.entries()) {

            /* キー */
            final String key = entry.getKey();

            /* 既に system property か環境変数があるか */
            final boolean hasProperty = System.getProperty(key) != null;
            final boolean hasEnv      = System.getenv(key) != null;

            if (hasProperty || hasEnv) {

                // 既にある場合

                // 上書きしない
                continue;

            }

            /* system property へ載せる */
            System.setProperty(key, entry.getValue());

        }

    }

    /**
     * 指定の開始点から {@code .env} を探し、見つかれば読み込む。
     *
     * @since 0.1.0
     *
     * @param start
     *              探索開始ディレクトリ
     */
    static void loadFromStart(final Path start) {

        final Path envDir = EnvFileLoader.findEnvDirectory(start);

        if (envDir == null) {

            // 見つからない場合

            // 読み込みをしない
            return;

        }

        EnvFileLoader.load(envDir);

    }

    /**
     * インスタンス化しない
     *
     * @since 0.1.0
     */
    private EnvFileLoader() {

        // 処理なし
    }

}
