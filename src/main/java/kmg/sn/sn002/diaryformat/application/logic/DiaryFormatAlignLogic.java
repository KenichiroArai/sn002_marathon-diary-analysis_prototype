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
     *                           ルートディレクトリ
     * @param relativePaths
     *                           相対パス
     * @param targetHeaders
     *                           目標ヘッダ列
     * @param targetColumnWidths
     *                           目標列幅（空なら列幅は変更しない）
     * @param dryRun
     *                           適用せず計画だけか
     * @param parallelism
     *                           並列度（1 以上）
     *
     * @return 業務結果
     */
    DiaryFormatAlignResultModel align(Path rootDir, List<String> relativePaths, List<String> targetHeaders,
        List<Integer> targetColumnWidths, boolean dryRun, int parallelism);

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

    /**
     * 基準ファイルの最初の日シートから列幅を読む。
     *
     * @since 0.1.0
     *
     * @param absolutePath
     *                     ファイルの絶対パス
     * @param columnCount
     *                     読む列数
     *
     * @return 列幅一覧。読めない場合は空
     */
    List<Integer> readDaySheetColumnWidths(Path absolutePath, int columnCount);

}
