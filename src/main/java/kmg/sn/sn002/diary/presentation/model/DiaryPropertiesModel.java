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

    /* 変換後 */

    /**
     * ルートディレクトリのパス。未設定のときは {@code null}
     *
     * @since 0.1.0
     */
    private final Path rootDirPath;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param rootDir
     *                ルートディレクトリ（空のときは未設定）
     */
    public DiaryPropertiesModel(final String rootDir) {

        /* オリジナル */
        final String normalized;

        if (rootDir == null) {

            // null の場合

            // 空文字にする
            normalized = "";

        } else {

            // 値がある場合

            // そのまま使う
            normalized = rootDir;

        }
        this.rootDir = normalized;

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
