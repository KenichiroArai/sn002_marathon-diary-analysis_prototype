package kmg.sn.sn002.diary.presentation.model;

import java.nio.file.Path;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * マラソン日記の設定
 * <p>
 * application.yml の {@code sn002.diary.*} を受け取る。パス変換はこのコンストラクタで 1 回だけ行う。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@ConfigurationProperties(prefix = "sn002.diary")
public class DiaryPropertiesModel {

    /* オリジナル */

    /**
     * ルートディレクトリの文字列
     *
     * @since 0.1.0
     */
    private final String rootDir;

    /**
     * 並列度の設定値。0 以下は CPU 数を使う
     *
     * @since 0.1.0
     */
    private final int parallelism;

    /* 変換後 */

    /**
     * ルートディレクトリのパス。未設定のときは {@code null}
     *
     * @since 0.1.0
     */
    private final Path rootDirPath;

    /**
     * 実効並列度（1 以上）
     *
     * @since 0.1.0
     */
    private final int parallelismResolved;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param rootDir
     *                    ルートディレクトリ（空のときは未設定）
     * @param parallelism
     *                    並列度（0 以下なら CPU 数）
     */
    public DiaryPropertiesModel(final String rootDir, final int parallelism) {

        /* オリジナル */
        final String normalized;

        if (rootDir == null) {

            // null の場合

            // 空文字にする
            normalized = ""; //$NON-NLS-1$

        } else {

            // 値がある場合

            // そのまま使う
            normalized = rootDir;

        }
        this.rootDir = normalized;
        this.parallelism = parallelism;

        /* 変換後 */
        final boolean blank = this.rootDir.isBlank();

        if (blank) {

            // 未設定の場合

            // パスは持たない
            this.rootDirPath = null;

        } else {

            // 設定ありの場合

            // Path へ変換する
            this.rootDirPath = Path.of(this.rootDir);

        }

        /* 並列度を解決する */
        if (this.parallelism <= 0) {

            // 未指定または無効の場合

            // CPU 数を使う（最低 1）
            this.parallelismResolved = Math.max(1, Runtime.getRuntime().availableProcessors());

        } else {

            // 正の値が指定された場合

            // そのまま使う
            this.parallelismResolved = this.parallelism;

        }

    }

    /**
     * 実効並列度を返す。
     *
     * @since 0.1.0
     *
     * @return 1 以上の並列度
     */
    public int getParallelism() {

        final int result = this.parallelismResolved;
        return result;

    }

    /**
     * 並列度の設定値を返す。
     *
     * @since 0.1.0
     *
     * @return 設定値（0 以下は CPU 数フォールバック）
     */
    public int getParallelismSetting() {

        final int result = this.parallelism;
        return result;

    }

    /**
     * ルートディレクトリのパスを返す。
     *
     * @since 0.1.0
     *
     * @return ルートディレクトリ。未設定のときは {@code null}
     */
    public Path getRootDir() {

        final Path result = this.rootDirPath;
        return result;

    }

    /**
     * ルートディレクトリの文字列を返す。
     *
     * @since 0.1.0
     *
     * @return ルートディレクトリの文字列
     */
    public String getRootDirText() {

        final String result = this.rootDir;
        return result;

    }

}
