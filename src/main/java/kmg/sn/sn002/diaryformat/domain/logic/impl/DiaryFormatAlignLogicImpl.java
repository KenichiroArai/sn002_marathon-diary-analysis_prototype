package kmg.sn.sn002.diaryformat.domain.logic.impl;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import kmg.core.infrastructure.type.KmgString;
import kmg.sn.sn002.diaryformat.application.logic.DiaryFormatAlignLogic;
import kmg.sn.sn002.diaryformat.application.model.DiaryFormatAlignFileResultModel;
import kmg.sn.sn002.diaryformat.application.model.DiaryFormatAlignResultModel;
import kmg.sn.sn002.diaryformat.domain.dto.DiaryFormatAlignFileResultDto;
import kmg.sn.sn002.diaryformat.domain.repository.excel.dao.DiaryFormatExcelDao;

/**
 * フォーマット揃えロジックの実装
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@Component
public class DiaryFormatAlignLogicImpl implements DiaryFormatAlignLogic {

    /**
     * 状態: 失敗
     *
     * @since 0.1.0
     */
    private static final String STATUS_FAILED = "failed"; //$NON-NLS-1$

    /**
     * 状態: 計画
     *
     * @since 0.1.0
     */
    private static final String STATUS_PLANNED = "planned"; //$NON-NLS-1$

    /**
     * 状態: スキップ
     *
     * @since 0.1.0
     */
    private static final String STATUS_SKIPPED = "skipped"; //$NON-NLS-1$

    /**
     * 状態: 成功
     *
     * @since 0.1.0
     */
    private static final String STATUS_SUCCESS = "success"; //$NON-NLS-1$

    /**
     * Excel DAO
     *
     * @since 0.1.0
     */
    private final DiaryFormatExcelDao excelDao;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param excelDao
     *                 Excel DAO
     */
    public DiaryFormatAlignLogicImpl(final DiaryFormatExcelDao excelDao) {

        this.excelDao = excelDao;

    }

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
     *                           目標列幅
     * @param dryRun
     *                           適用せず計画だけか
     *
     * @return 業務結果
     */
    @Override
    public DiaryFormatAlignResultModel align(final Path rootDir, final List<String> relativePaths,
        final List<String> targetHeaders, final List<Integer> targetColumnWidths, final boolean dryRun) {

        final DiaryFormatAlignResultModel           result;
        final List<DiaryFormatAlignFileResultModel> fileResults = new ArrayList<>();

        /* 対象パスを処理する */
        for (final String relativePath : relativePaths) {

            final Path                            absolutePath = rootDir.resolve(relativePath);
            final DiaryFormatAlignFileResultDto   dto          = this.excelDao.alignFile(absolutePath, relativePath,
                targetHeaders, targetColumnWidths, dryRun);
            final DiaryFormatAlignFileResultModel fileResult   = new DiaryFormatAlignFileResultModel(dto.getPath(),
                dto.getStatus(), dto.getMessage());
            fileResults.add(fileResult);

        }

        final int plannedCount = this.countStatus(fileResults, DiaryFormatAlignLogicImpl.STATUS_PLANNED);
        final int successCount = this.countStatus(fileResults, DiaryFormatAlignLogicImpl.STATUS_SUCCESS);
        final int skippedCount = this.countStatus(fileResults, DiaryFormatAlignLogicImpl.STATUS_SKIPPED);
        final int failedCount  = this.countStatus(fileResults, DiaryFormatAlignLogicImpl.STATUS_FAILED);

        result = new DiaryFormatAlignResultModel(dryRun, null, fileResults, plannedCount, successCount, skippedCount,
            failedCount);
        return result;

    }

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
    @Override
    public Path backupRoot(final Path rootDir) throws IOException {

        final Path result = this.excelDao.backupRoot(rootDir);
        return result;

    }

    /**
     * 指定状態の件数を数える。
     *
     * @since 0.1.0
     *
     * @param fileResults
     *                    結果一覧
     * @param status
     *                    状態
     *
     * @return 件数
     */
    private int countStatus(final List<DiaryFormatAlignFileResultModel> fileResults, final String status) {

        int result = 0;

        for (final DiaryFormatAlignFileResultModel fileResult : fileResults) {

            /* 状態が一致するか */
            if (KmgString.equals(fileResult.getStatus(), status)) {

                // 一致する場合

                // 件数を増やす
                result++;

            }

        }

        return result;

    }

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
    @Override
    public List<Integer> readDaySheetColumnWidths(final Path absolutePath, final int columnCount) {

        final List<Integer> result = this.excelDao.readDaySheetColumnWidths(absolutePath, columnCount);
        return result;

    }

}
