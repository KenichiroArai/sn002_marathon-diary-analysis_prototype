package kmg.sn.sn002.diaryformat.domain.repository.excel.dao;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import kmg.sn.sn002.diaryformat.domain.dto.DiaryFormatAlignFileResultDto;

/**
 * フォーマット揃え用 Excel DAO
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public interface DiaryFormatExcelDao {

    /**
     * 1 ファイルの日シートを目標ヘッダへ揃える。
     *
     * @since 0.1.0
     *
     * @param absolutePath
     *                           ファイルの絶対パス
     * @param relativePath
     *                           ルートからの相対パス
     * @param targetHeaders
     *                           目標ヘッダ列
     * @param targetColumnWidths
     *                           目標列幅（空なら列幅は変更しない）
     * @param dryRun
     *                           適用せず計画だけか
     *
     * @return 1 ファイルの結果
     */
    DiaryFormatAlignFileResultDto alignFile(Path absolutePath, String relativePath, List<String> targetHeaders,
        List<Integer> targetColumnWidths, boolean dryRun);

    /**
     * ルートディレクトリを兄弟フォルダへコピーする。
     *
     * @since 0.1.0
     *
     * @param rootDir
     *                ルートディレクトリ
     *
     * @return バックアップ先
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
