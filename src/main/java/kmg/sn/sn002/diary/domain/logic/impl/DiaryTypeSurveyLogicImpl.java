package kmg.sn.sn002.diary.domain.logic.impl;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.springframework.stereotype.Component;

import kmg.sn.sn002.diary.application.logic.DiaryTypeSurveyLogic;
import kmg.sn.sn002.diary.application.model.DiaryTypeBaselineModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeErrorModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeGroupModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeSurveyModel;
import kmg.sn.sn002.diary.domain.logic.DiaryTypeClassifyLogic;
import kmg.sn.sn002.diary.domain.repository.excel.dao.DiaryExcelDao;

/**
 * フォーマットタイプ洗い出しロジックの実装
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@Component
public class DiaryTypeSurveyLogicImpl implements DiaryTypeSurveyLogic {

    /**
     * Excel DAO
     *
     * @since 0.1.0
     */
    private final DiaryExcelDao diaryExcelDao;

    /**
     * 分類ロジック
     *
     * @since 0.1.0
     */
    private final DiaryTypeClassifyLogic classifyLogic;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param diaryExcelDao
     *                      Excel DAO
     * @param classifyLogic
     *                      分類ロジック
     */
    public DiaryTypeSurveyLogicImpl(final DiaryExcelDao diaryExcelDao, final DiaryTypeClassifyLogic classifyLogic) {

        this.diaryExcelDao = diaryExcelDao;
        this.classifyLogic = classifyLogic;

    }

    /**
     * 洗い出し結果を集計に載せる。
     *
     * @since 0.1.0
     *
     * @param outcome
     *                     1 ファイルの結果
     * @param accumulators
     *                     タイプ別集計
     * @param errors
     *                     エラー一覧
     * @param latest
     *                     最新ファイル候補
     */
    private void accumulateOutcome(final DiaryTypeFileSurveyOutcome outcome,
        final Map<String, DiaryTypeAccumulator> accumulators, final List<DiaryTypeErrorModel> errors,
        final DiaryTypeLatestFileCandidate latest) {

        if (!outcome.isSuccess()) {

            // エラーの場合

            // エラー一覧に載せる
            errors.add(new DiaryTypeErrorModel(outcome.getRelativePath(), outcome.getErrorMessage()));
            return;

        }

        final String fingerprint = outcome.getFingerprint();
        DiaryTypeAccumulator accumulator = accumulators.get(fingerprint);

        if (accumulator == null) {

            // 初出の場合

            // 新しい集計を作る
            accumulator = new DiaryTypeAccumulator(outcome.getHeaders(), outcome.getNaming());
            accumulators.put(fingerprint, accumulator);

        }

        accumulator.add(outcome.getRelativePath(), outcome.getExtension(), outcome.getYear(),
            outcome.isSequenceFormulaMissing());
        latest.offer(outcome.getRelativePath(), outcome.getYear(), fingerprint);

    }

    /**
     * {@inheritDoc}
     *
     * @since 0.1.0
     */
    @Override
    public DiaryTypeSurveyModel survey(final Path rootDir, final int parallelism) {

        final DiaryTypeSurveyModel              result;
        final String                            rootDirText  = rootDir.toString();
        final List<DiaryTypeErrorModel>         errors       = new ArrayList<>();
        final Map<String, DiaryTypeAccumulator> accumulators = new LinkedHashMap<>();
        final DiaryTypeLatestFileCandidate      latest       = new DiaryTypeLatestFileCandidate();

        final List<Path> files;

        try {

            files = this.diaryExcelDao.listExcelFiles(rootDir);

        } catch (final IOException e) {

            // 走査失敗の場合

            // エラーだけ返して終了する
            errors.add(new DiaryTypeErrorModel(rootDirText, e.getMessage()));
            result = new DiaryTypeSurveyModel(rootDirText, 0, List.of(), errors, null);
            return result;

        }

        final List<DiaryTypeFileSurveyOutcome> outcomes = this.surveyFilesInParallel(rootDir, files, parallelism);

        for (final DiaryTypeFileSurveyOutcome outcome : outcomes) {

            this.accumulateOutcome(outcome, accumulators, errors, latest);

        }

        final List<DiaryTypeGroupModel> types    = this.toGroups(accumulators);
        final DiaryTypeBaselineModel    baseline = this.toBaseline(accumulators, latest, types);
        result = new DiaryTypeSurveyModel(rootDirText, files.size(), types, errors, baseline);
        return result;

    }

    /**
     * ファイルを並列に読み分類し、入力順の結果一覧を返す。
     *
     * @since 0.1.0
     *
     * @param rootDir
     *                    ルート
     * @param files
     *                    ファイル一覧
     * @param parallelism
     *                    並列度
     *
     * @return 入力順の結果
     */
    private List<DiaryTypeFileSurveyOutcome> surveyFilesInParallel(final Path rootDir, final List<Path> files,
        final int parallelism) {

        final List<DiaryTypeFileSurveyOutcome> result = new ArrayList<>();

        if (files.isEmpty()) {

            // ファイルが無い場合

            // 空を返す
            return result;

        }

        final int poolSize = Math.max(1, parallelism);

        try (ExecutorService executor = Executors.newFixedThreadPool(poolSize)) {

            final List<Future<DiaryTypeFileSurveyOutcome>> futures = new ArrayList<>();

            for (final Path file : files) {

                final DiaryTypeFileSurveyTask task
                    = new DiaryTypeFileSurveyTask(this.diaryExcelDao, this.classifyLogic, rootDir, file);
                futures.add(executor.submit(task));

            }

            for (int i = 0; i < futures.size(); i++) {

                final Future<DiaryTypeFileSurveyOutcome> future           = futures.get(i);
                final String                             relativeFallback
                    = rootDir.relativize(files.get(i)).toString().replace('\\', '/');

                try {

                    result.add(future.get());

                } catch (final InterruptedException e) {

                    // 割り込みの場合

                    // 割り込み状態を戻し、残りはキャンセルする
                    Thread.currentThread().interrupt();

                    for (int j = i; j < futures.size(); j++) {

                        futures.get(j).cancel(true);

                    }

                    result.add(new DiaryTypeFileSurveyOutcome(relativeFallback, e.getClass().getSimpleName()));
                    break;

                } catch (final ExecutionException e) {

                    // タスク失敗の場合

                    // 原因をエラーにする（Future.get の原因は常に非 null）
                    final Throwable cause   = e.getCause();
                    final String    message = cause.getMessage() == null ? cause.getClass().getSimpleName()
                        : cause.getMessage();
                    result.add(new DiaryTypeFileSurveyOutcome(relativeFallback, message));

                }

            }

        }

        return result;

    }

    /**
     * 最新ファイル候補から基準モデルを作る。
     *
     * @since 0.1.0
     *
     * @param accumulators
     *                     集計
     * @param latest
     *                     最新候補
     * @param types
     *                     タイプ一覧
     *
     * @return 基準。無いときは null
     */
    private DiaryTypeBaselineModel toBaseline(final Map<String, DiaryTypeAccumulator> accumulators,
        final DiaryTypeLatestFileCandidate latest, final List<DiaryTypeGroupModel> types) {

        final DiaryTypeBaselineModel result;

        /* 候補が無いか */
        if (!latest.hasValue()) {

            // 無い場合

            // null を返す
            result = null;
            return result;

        }

        final List<String> fingerprints = new ArrayList<>(accumulators.keySet());
        final int          typeIndex    = fingerprints.indexOf(latest.getFingerprint());
        final String       typeId       = types.get(typeIndex).getId();
        result = new DiaryTypeBaselineModel(latest.getRelativePath(), latest.getYear(), typeId);
        return result;

    }

    /**
     * 集計マップをタイプ一覧へ変換する。
     *
     * @since 0.1.0
     *
     * @param accumulators
     *                     集計
     *
     * @return タイプ一覧
     */
    private List<DiaryTypeGroupModel> toGroups(final Map<String, DiaryTypeAccumulator> accumulators) {

        final List<DiaryTypeGroupModel> result = new ArrayList<>();
        int                             index  = 1;

        for (final DiaryTypeAccumulator accumulator : accumulators.values()) {

            final String id = "T" + index; //$NON-NLS-1$
            result.add(accumulator.toGroup(id));
            index++;

        }

        return result;

    }

}
