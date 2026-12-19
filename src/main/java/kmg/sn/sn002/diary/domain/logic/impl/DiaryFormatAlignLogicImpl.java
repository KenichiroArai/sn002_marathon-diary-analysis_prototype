package kmg.sn.sn002.diary.domain.logic.impl;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.springframework.stereotype.Component;

import kmg.core.infrastructure.type.KmgString;
import kmg.sn.sn002.diary.application.logic.DiaryFormatAlignLogic;
import kmg.sn.sn002.diary.application.model.DiaryFormatAlignFileResultModel;
import kmg.sn.sn002.diary.application.model.DiaryFormatAlignResultModel;
import kmg.sn.sn002.diary.domain.repository.excel.dao.DiaryFormatExcelDao;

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
    private static int countStatus(final List<DiaryFormatAlignFileResultModel> fileResults, final String status) {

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
     * @param parallelism
     *                           並列度
     *
     * @return 業務結果
     */
    @Override
    public DiaryFormatAlignResultModel align(final Path rootDir, final List<String> relativePaths,
        final List<String> targetHeaders, final List<Integer> targetColumnWidths, final boolean dryRun,
        final int parallelism) {

        final DiaryFormatAlignResultModel           result;
        final List<DiaryFormatAlignFileResultModel> fileResults = this.alignFilesInParallel(rootDir, relativePaths,
            targetHeaders, targetColumnWidths, dryRun, parallelism);

        final int plannedCount = DiaryFormatAlignLogicImpl.countStatus(fileResults,
            DiaryFormatAlignLogicImpl.STATUS_PLANNED);
        final int successCount = DiaryFormatAlignLogicImpl.countStatus(fileResults,
            DiaryFormatAlignLogicImpl.STATUS_SUCCESS);
        final int skippedCount = DiaryFormatAlignLogicImpl.countStatus(fileResults,
            DiaryFormatAlignLogicImpl.STATUS_SKIPPED);
        final int failedCount  = DiaryFormatAlignLogicImpl.countStatus(fileResults,
            DiaryFormatAlignLogicImpl.STATUS_FAILED);

        result = new DiaryFormatAlignResultModel(dryRun, null, fileResults, plannedCount, successCount, skippedCount,
            failedCount);
        return result;

    }

    /**
     * ファイルを並列に揃え、入力順の結果一覧を返す。
     *
     * @since 0.1.0
     *
     * @param rootDir
     *                           ルート
     * @param relativePaths
     *                           相対パス
     * @param targetHeaders
     *                           目標ヘッダ
     * @param targetColumnWidths
     *                           目標列幅
     * @param dryRun
     *                           dry-run か
     * @param parallelism
     *                           並列度
     *
     * @return 入力順の結果
     */
    private List<DiaryFormatAlignFileResultModel> alignFilesInParallel(final Path rootDir,
        final List<String> relativePaths, final List<String> targetHeaders, final List<Integer> targetColumnWidths,
        final boolean dryRun, final int parallelism) {

        final List<DiaryFormatAlignFileResultModel> result = new ArrayList<>();

        if (relativePaths.isEmpty()) {

            // パスが無い場合

            // 空を返す
            return result;

        }

        final int poolSize = Math.max(1, parallelism);

        try (ExecutorService executor = Executors.newFixedThreadPool(poolSize)) {

            final List<Future<DiaryFormatAlignFileResultModel>> futures = new ArrayList<>();

            for (final String relativePath : relativePaths) {

                final Path                     absolutePath = rootDir.resolve(relativePath);
                final DiaryFormatAlignFileTask task         = new DiaryFormatAlignFileTask(this.excelDao, absolutePath,
                    relativePath, targetHeaders, targetColumnWidths, dryRun);
                futures.add(executor.submit(task));

            }

            for (int i = 0; i < futures.size(); i++) {

                final Future<DiaryFormatAlignFileResultModel> future       = futures.get(i);
                final String                                  relativePath = relativePaths.get(i);

                try {

                    result.add(future.get());

                } catch (final InterruptedException e) {

                    // 割り込みの場合

                    // 割り込み状態を戻し、残りはキャンセルする
                    Thread.currentThread().interrupt();

                    for (int j = i; j < futures.size(); j++) {

                        futures.get(j).cancel(true);

                    }

                    result.add(new DiaryFormatAlignFileResultModel(relativePath,
                        DiaryFormatAlignLogicImpl.STATUS_FAILED, e.getClass().getSimpleName()));
                    break;

                } catch (final ExecutionException e) {

                    // タスク失敗の場合

                    // 失敗結果にする（Future.get の原因は常に非 null）
                    final Throwable cause   = e.getCause();
                    final String    message = cause.getMessage() == null ? cause.getClass().getSimpleName()
                        : cause.getMessage();
                    result.add(new DiaryFormatAlignFileResultModel(relativePath,
                        DiaryFormatAlignLogicImpl.STATUS_FAILED, message));

                }

            }

        }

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
