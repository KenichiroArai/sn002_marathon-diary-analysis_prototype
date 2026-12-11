package kmg.sn.sn002.diaryformat.domain.logic.impl;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;

import kmg.sn.sn002.diaryformat.application.model.DiaryFormatAlignFileResultModel;
import kmg.sn.sn002.diaryformat.domain.dto.DiaryFormatAlignFileResultDto;
import kmg.sn.sn002.diaryformat.domain.repository.excel.dao.DiaryFormatExcelDao;

/**
 * 1 ファイルのフォーマット揃えタスク
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryFormatAlignFileTask implements Callable<DiaryFormatAlignFileResultModel> {

    /**
     * Excel DAO
     *
     * @since 0.1.0
     */
    private final DiaryFormatExcelDao excelDao;

    /**
     * 絶対パス
     *
     * @since 0.1.0
     */
    private final Path absolutePath;

    /**
     * 相対パス
     *
     * @since 0.1.0
     */
    private final String relativePath;

    /**
     * 目標ヘッダ列
     *
     * @since 0.1.0
     */
    private final List<String> targetHeaders;

    /**
     * 目標列幅
     *
     * @since 0.1.0
     */
    private final List<Integer> targetColumnWidths;

    /**
     * 適用せず計画だけか
     *
     * @since 0.1.0
     */
    private final boolean dryRun;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param excelDao
     *                           Excel DAO
     * @param absolutePath
     *                           絶対パス
     * @param relativePath
     *                           相対パス
     * @param targetHeaders
     *                           目標ヘッダ列
     * @param targetColumnWidths
     *                           目標列幅
     * @param dryRun
     *                           適用せず計画だけか
     */
    public DiaryFormatAlignFileTask(final DiaryFormatExcelDao excelDao, final Path absolutePath,
        final String relativePath, final List<String> targetHeaders, final List<Integer> targetColumnWidths,
        final boolean dryRun) {

        this.excelDao = excelDao;
        this.absolutePath = absolutePath;
        this.relativePath = relativePath;
        this.targetHeaders = targetHeaders;
        this.targetColumnWidths = targetColumnWidths;
        this.dryRun = dryRun;

    }

    /**
     * 1 ファイルを揃える。
     *
     * @since 0.1.0
     *
     * @return 1 ファイルの結果
     */
    @Override
    public DiaryFormatAlignFileResultModel call() {

        final DiaryFormatAlignFileResultDto   dto    = this.excelDao.alignFile(this.absolutePath, this.relativePath,
            this.targetHeaders, this.targetColumnWidths, this.dryRun);
        final DiaryFormatAlignFileResultModel result = new DiaryFormatAlignFileResultModel(dto.getPath(),
            dto.getStatus(), dto.getMessage());
        return result;

    }

}
