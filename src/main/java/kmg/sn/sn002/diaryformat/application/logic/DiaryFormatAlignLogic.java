package kmg.sn.sn002.diaryformat.application.logic;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import kmg.sn.sn002.diaryformat.application.model.DiaryFormatAlignResultModel;

/**
 * フォーマット揃えロジック
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public interface DiaryFormatAlignLogic {

    /**
     * ルート配下の Excel を揃える。
     *
     * @since 0.1.0
     *
     * @param rootDir
     *                       ルートディレクトリ
     * @param relativePaths
     *                       相対パス
     * @param targetHeaders
     *                       目標ヘッダ列
     * @param dryRun
     *                       適用せず計画だけか
     *
     * @return 業務結果
     */
    DiaryFormatAlignResultModel align(Path rootDir, List<String> relativePaths, List<String> targetHeaders,
        boolean dryRun);

    /**
     * ルートディレクトリをバックアップする。
     *
     * @since 0.1.0
     *
     * @param rootDir
     *                ルートディレクトリ
     *
     * @return バックアップ先ディレクトリ
     *
     * @throws IOException
     *                     コピーに失敗したとき
     */
    Path backupRoot(Path rootDir) throws IOException;

}