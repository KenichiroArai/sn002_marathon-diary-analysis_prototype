package kmg.sn.sn002.diary.domain.repository.excel.dao;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import kmg.sn.sn002.diary.domain.dto.DiaryExcelFileDto;

/**
 * マラソン日記 Excel の一覧・構造読取 DAO
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public interface DiaryExcelDao {

    /**
     * ルート配下の対象 Excel を列挙する。
     *
     * @since 0.1.0
     *
     * @param rootDir
     *                ルートディレクトリ
     *
     * @return 絶対パス一覧
     *
     * @throws IOException
     *                     走査に失敗した場合
     */
    List<Path> listExcelFiles(Path rootDir) throws IOException;

    /**
     * Excel のシート名、各日シートのヘッダ、全日シートの連番数式欠落を読む。
     *
     * @since 0.1.0
     *
     * @param rootDir
     *                ルートディレクトリ（相対パス算出用）
     * @param file
     *                Excel ファイル
     *
     * @return 構造
     *
     * @throws IOException
     *                     読取に失敗した場合
     */
    DiaryExcelFileDto readExcelFile(Path rootDir, Path file) throws IOException;

}
