package kmg.sn.sn002.diary.domain.logic.impl;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.springframework.stereotype.Component;

import kmg.sn.sn002.diary.application.logic.DiaryTypeSurveyLogic;
import kmg.sn.sn002.diary.application.model.DiaryExcelDaySheetModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeBaselineModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeErrorModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeFileHintModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeFileSnapshotModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeGroupModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeSurveyModel;
import kmg.sn.sn002.diary.application.types.DaySheetNamingTypes;
import kmg.sn.sn002.diary.application.types.DiaryTypeFileHintReasonTypes;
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
    private static void accumulateOutcome(final DiaryTypeFileSurveyOutcome outcome,
        final Map<String, DiaryTypeAccumulator> accumulators, final List<DiaryTypeErrorModel> errors,
        final DiaryTypeLatestFileCandidate latest) {

        if (!outcome.isSuccess()) {

            // エラーの場合

            // エラー一覧に載せる
            errors.add(
                new DiaryTypeErrorModel(outcome.getRelativePath(), outcome.getErrorMessage(), outcome.getSheetNames()));
            return;

        }

        final String         fingerprint = outcome.getFingerprint();
        DiaryTypeAccumulator accumulator = accumulators.get(fingerprint);

        if (accumulator == null) {

            // 初出の場合

            // 新しい集計を作る
            accumulator = new DiaryTypeAccumulator(outcome.getHeaders(), outcome.getNaming());
            accumulators.put(fingerprint, accumulator);

        }

        final DiaryTypeFileSnapshotModel snapshot
            = new DiaryTypeFileSnapshotModel(outcome.getRelativePath(), outcome.getSheetNames(), outcome.getDaySheets(),
                outcome.getNaming(), outcome.isSequenceFormulaMissing(), outcome.getSequenceFormulaMissingSheetName(),
                outcome.getSequenceFormulaMissingRow(), outcome.getSequenceFormulaMissingColumn());
        accumulator.add(outcome.getRelativePath(), outcome.getExtension(), outcome.getYear(),
            outcome.isSequenceFormulaMissing(), snapshot);
        latest.offer(outcome.getRelativePath(), outcome.getYear(), fingerprint);

    }

    /**
     * ヘッダ食い違いの確認位置を作る。
     *
     * @since 0.1.0
     *
     * @param path
     *                        相対パス
     * @param sheetName
     *                        シート名
     * @param labels
     *                        このシートのヘッダ
     * @param columns
     *                        ヘッダ列番号
     * @param baselineHeaders
     *                        基準ヘッダ
     *
     * @return 確認位置
     */
    private static DiaryTypeFileHintModel buildHeaderMismatchHint(final String path, final String sheetName,
        final List<String> labels, final List<Integer> columns, final List<String> baselineHeaders) {

        final int limit       = Math.max(labels.size(), baselineHeaders.size());
        Integer   column      = null;
        String    columnLabel = null;

        for (int i = 0; i < limit; i++) {

            final String  fileLabel = i < labels.size() ? labels.get(i) : null;
            final String  baseLabel = i < baselineHeaders.size() ? baselineHeaders.get(i) : null;
            final boolean same      = Objects.equals(fileLabel, baseLabel);

            if (!same) {

                // 違う場合

                // この列を使う
                if (i < columns.size()) {

                    // 列番号がある場合

                    // その列を使う
                    column = columns.get(i);

                }

                /* このファイル側の見出しがあるか */
                if (fileLabel != null) {

                    // ある場合

                    // ファイル側を出す
                    columnLabel = fileLabel;

                } else {

                    // 無い場合

                    // 基準側の不足見出しを出す
                    columnLabel = baseLabel;

                }

                break;

            }

        }

        final DiaryTypeFileHintModel result = new DiaryTypeFileHintModel(path,
            DiaryTypeFileHintReasonTypes.HEADER.getDisplayName(), sheetName, 1, column, columnLabel);
        return result;

    }

    /**
     * 基準と違う最初のヘッダ名を返す。
     *
     * @since 0.1.0
     *
     * @param headers
     *                        対象ヘッダ
     * @param baselineHeaders
     *                        基準ヘッダ
     *
     * @return 見出し。同じなら null
     */
    private static String firstDifferentHeaderLabel(final List<String> headers, final List<String> baselineHeaders) {

        final String result;
        final int    limit = Math.max(headers.size(), baselineHeaders.size());

        for (int i = 0; i < limit; i++) {

            final String  fileLabel = i < headers.size() ? headers.get(i) : null;
            final String  baseLabel = i < baselineHeaders.size() ? baselineHeaders.get(i) : null;
            final boolean same      = Objects.equals(fileLabel, baseLabel);

            if (!same) {

                // 違う場合

                // ファイル側が無ければ基準側を返す
                if (fileLabel != null) {

                    // ファイル側がある場合
                    result = fileLabel;

                } else {

                    // ファイル側が無い場合
                    result = baseLabel;

                }

                return result;

            }

        }

        result = null;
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
    private static DiaryTypeBaselineModel toBaseline(final Map<String, DiaryTypeAccumulator> accumulators,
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
    private static List<DiaryTypeGroupModel> toGroups(final Map<String, DiaryTypeAccumulator> accumulators) {

        final List<DiaryTypeGroupModel> result = new ArrayList<>();
        int                             index  = 1;

        for (final DiaryTypeAccumulator accumulator : accumulators.values()) {

            final String id = "T" + index; //$NON-NLS-1$
            result.add(accumulator.toGroup(id));
            index++;

        }

        return result;

    }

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
     * 基準タイプに対する確認位置をタイプへ載せる。
     *
     * @since 0.1.0
     *
     * @param types
     *                     タイプ一覧
     * @param accumulators
     *                     集計
     * @param baseline
     *                     基準。無いときは確認位置を付けない
     *
     * @return 確認位置付きタイプ一覧
     */
    private List<DiaryTypeGroupModel> attachFileHints(final List<DiaryTypeGroupModel> types,
        final Map<String, DiaryTypeAccumulator> accumulators, final DiaryTypeBaselineModel baseline) {

        final List<DiaryTypeGroupModel> result = new ArrayList<>();

        /* 基準が無いか */
        if (baseline == null) {

            // 無い場合

            // そのまま返す
            result.addAll(types);
            return result;

        }

        DiaryTypeGroupModel baselineType = null;

        for (final DiaryTypeGroupModel type : types) {

            final boolean sameId = type.getId().equals(baseline.getTypeId());

            if (sameId) {

                // 基準タイプの場合

                // 比較元にする
                baselineType = type;
                break;

            }

        }

        final List<DiaryTypeAccumulator> accumulatorList = new ArrayList<>(accumulators.values());

        for (int i = 0; i < types.size(); i++) {

            final DiaryTypeGroupModel          type        = types.get(i);
            final DiaryTypeAccumulator         accumulator = accumulatorList.get(i);
            final boolean                      isBaseline  = type.getId().equals(baseline.getTypeId());
            final List<DiaryTypeFileHintModel> hints       = this.buildFileHints(type, accumulator.getSnapshots(),
                baselineType, isBaseline);
            result.add(new DiaryTypeGroupModel(type.getId(), type.getDaySheetNaming(), type.getHeaders(),
                type.getFileCount(), type.getYearFrom(), type.getYearTo(), type.getExtensions(), type.getSampleFiles(),
                type.getSequenceFormulaMissingCount(), type.getSequenceFormulaMissingFiles(), hints));

        }

        return result;

    }

    /**
     * 基準以外のファイルの確認位置を作る。
     *
     * @since 0.1.0
     *
     * @param snapshot
     *                     ファイルの控え
     * @param baselineType
     *                     基準タイプ
     * @param type
     *                     対象タイプ
     *
     * @return 確認位置
     */
    private DiaryTypeFileHintModel buildDiffHint(final DiaryTypeFileSnapshotModel snapshot,
        final DiaryTypeGroupModel baselineType, final DiaryTypeGroupModel type) {

        final DiaryTypeFileHintModel result;
        final DiaryTypeFileHintModel namingHint = this.findNamingHint(snapshot, baselineType);

        if (namingHint != null) {

            // 名前が違う場合

            // 名前の位置を使う
            result = namingHint;
            return result;

        }

        final DiaryTypeFileHintModel headerHint = this.findHeaderHint(snapshot, baselineType);

        if (headerHint != null) {

            // ヘッダが違う場合

            // ヘッダの位置を使う
            result = headerHint;
            return result;

        }

        // ヘッダが違う場合

        // 先頭日シートへ案内する
        result = new DiaryTypeFileHintModel(snapshot.getRelativePath(),
            DiaryTypeFileHintReasonTypes.HEADER.getDisplayName(), this.firstDaySheetName(snapshot), 1,
            null, DiaryTypeSurveyLogicImpl.firstDifferentHeaderLabel(type.getHeaders(), baselineType.getHeaders()));
        return result;

    }

    /**
     * 1 タイプ分の確認位置を作る。
     *
     * @since 0.1.0
     *
     * @param type
     *                     対象タイプ
     * @param snapshots
     *                     所属ファイルの控え
     * @param baselineType
     *                     基準タイプ
     * @param isBaseline
     *                     基準タイプなら true
     *
     * @return 確認位置
     */
    private List<DiaryTypeFileHintModel> buildFileHints(final DiaryTypeGroupModel type,
        final List<DiaryTypeFileSnapshotModel> snapshots, final DiaryTypeGroupModel baselineType,
        final boolean isBaseline) {

        final List<DiaryTypeFileHintModel> result = new ArrayList<>();

        for (final DiaryTypeFileSnapshotModel snapshot : snapshots) {

            /* 基準タイプか */
            if (isBaseline) {

                // 基準タイプの場合

                /* 連番数式が欠けているか */
                if (snapshot.isSequenceFormulaMissing()) {

                    // 欠けている場合

                    // 連番位置を載せる
                    result.add(this.buildSequenceHint(snapshot));

                }

            } else {

                // 基準以外の場合

                // 名前かヘッダの最初の食い違いを載せる
                result.add(this.buildDiffHint(snapshot, baselineType, type));

            }

        }

        return result;

    }

    /**
     * 連番欠落の確認位置を作る。
     *
     * @since 0.1.0
     *
     * @param snapshot
     *                 ファイルの控え
     *
     * @return 確認位置
     */
    private DiaryTypeFileHintModel buildSequenceHint(final DiaryTypeFileSnapshotModel snapshot) {

        final String sheetName;
        final String missingSheet = snapshot.getSequenceFormulaMissingSheetName();

        /* 欠落シート名があるか */
        if (missingSheet != null) {

            // ある場合

            // そのシートを使う
            sheetName = missingSheet;

        } else {

            // 無い場合

            // 先頭日シートを使う
            sheetName = this.firstDaySheetName(snapshot);

        }

        final DiaryTypeFileHintModel result = new DiaryTypeFileHintModel(snapshot.getRelativePath(),
            DiaryTypeFileHintReasonTypes.SEQUENCE.getDisplayName(), sheetName, snapshot.getSequenceFormulaMissingRow(),
            snapshot.getSequenceFormulaMissingColumn(), "連番"); //$NON-NLS-1$
        return result;

    }

    /**
     * 生ヘッダからラベルと列番号を残す。
     *
     * @since 0.1.0
     *
     * @param rawHeaders
     *                      生ヘッダ
     * @param headerColumns
     *                      生ヘッダと同じ並びの列番号
     * @param labels
     *                      残したラベル
     * @param columns
     *                      残した列番号
     */
    private void filterHeaderLabels(final List<String> rawHeaders, final List<Integer> headerColumns,
        final List<String> labels, final List<Integer> columns) {

        for (int i = 0; i < rawHeaders.size(); i++) {

            final List<String> filtered = this.classifyLogic.filterHeaderLabels(List.of(rawHeaders.get(i)));
            final boolean      keep     = !filtered.isEmpty();

            if (keep) {

                // 残す場合

                // ラベルと列を加える
                labels.add(filtered.get(0));

                if (i < headerColumns.size()) {

                    // 列番号がある場合

                    // 同じ位置の列を使う
                    columns.add(headerColumns.get(i));

                }

            }

        }

    }

    /**
     * 基準と違う最初のヘッダ位置を探す。
     *
     * @since 0.1.0
     *
     * @param snapshot
     *                     ファイルの控え
     * @param baselineType
     *                     基準タイプ
     *
     * @return 確認位置。全シートが同じなら null
     */
    private DiaryTypeFileHintModel findHeaderHint(final DiaryTypeFileSnapshotModel snapshot,
        final DiaryTypeGroupModel baselineType) {

        final DiaryTypeFileHintModel result;
        final List<String>           baselineHeaders = baselineType.getHeaders();

        for (final DiaryExcelDaySheetModel daySheet : snapshot.getDaySheets()) {

            final List<String>  labels  = new ArrayList<>();
            final List<Integer> columns = new ArrayList<>();
            this.filterHeaderLabels(daySheet.getRawHeaders(), daySheet.getHeaderColumns(), labels, columns);
            final boolean same = labels.equals(baselineHeaders);

            /* ヘッダが基準と同じか */
            if (!same) {

                // 違う場合

                // 最初に違う列を代表にする
                result = DiaryTypeSurveyLogicImpl.buildHeaderMismatchHint(snapshot.getRelativePath(),
                    daySheet.getSheetName(), labels, columns, baselineHeaders);
                return result;

            }

        }

        result = null;
        return result;

    }

    /**
     * 基準と違う最初の日シート名を探す。
     *
     * @since 0.1.0
     *
     * @param snapshot
     *                     ファイルの控え
     * @param baselineType
     *                     基準タイプ
     *
     * @return 確認位置。名前が同じなら null
     */
    private DiaryTypeFileHintModel findNamingHint(final DiaryTypeFileSnapshotModel snapshot,
        final DiaryTypeGroupModel baselineType) {

        final DiaryTypeFileHintModel result;
        final boolean                namingSame = snapshot.getNaming() == baselineType.getDaySheetNaming();

        /* ファイル全体の名前パターンが基準と同じか */
        if (namingSame) {

            // 同じ場合

            // 名前の食い違いは無い
            result = null;
            return result;

        }

        final DaySheetNamingTypes baselineNaming = baselineType.getDaySheetNaming();

        for (final DiaryExcelDaySheetModel daySheet : snapshot.getDaySheets()) {

            final DaySheetNamingTypes sheetNaming = this.classifyLogic.resolveNaming(List.of(daySheet.getSheetName()));
            final boolean             sheetSame   = sheetNaming == baselineNaming;

            /* このシートの名前が基準と違うか */
            if (!sheetSame) {

                // 違う場合

                // このシートを代表にする
                result = new DiaryTypeFileHintModel(snapshot.getRelativePath(),
                    DiaryTypeFileHintReasonTypes.NAMING.getDisplayName(), daySheet.getSheetName(), null, null, null);
                return result;

            }

        }

        // 日シート控えが無い、または基準が Mixed の場合

        // 先頭日シートを代表にする
        result = new DiaryTypeFileHintModel(snapshot.getRelativePath(),
            DiaryTypeFileHintReasonTypes.NAMING.getDisplayName(), this.firstDaySheetName(snapshot), null, null, null);
        return result;

    }

    /**
     * 先頭の日シート名を返す。
     *
     * @since 0.1.0
     *
     * @param snapshot
     *                 ファイルの控え
     *
     * @return シート名。無いときは null
     */
    private String firstDaySheetName(final DiaryTypeFileSnapshotModel snapshot) {

        final String result;

        if (!snapshot.getDaySheets().isEmpty()) {

            // 日シート控えがある場合

            // 先頭を使う
            result = snapshot.getDaySheets().get(0).getSheetName();
            return result;

        }

        for (final String name : snapshot.getSheetNames()) {

            final boolean day = this.classifyLogic.isDaySheet(name);

            if (day) {

                // 日シートの場合

                // 先頭として返す
                result = name;
                return result;

            }

        }

        result = null;
        return result;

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

            DiaryTypeSurveyLogicImpl.accumulateOutcome(outcome, accumulators, errors, latest);

        }

        final List<DiaryTypeGroupModel> grouped  = DiaryTypeSurveyLogicImpl.toGroups(accumulators);
        final DiaryTypeBaselineModel    baseline = DiaryTypeSurveyLogicImpl.toBaseline(accumulators, latest, grouped);
        final List<DiaryTypeGroupModel> types    = this.attachFileHints(grouped, accumulators, baseline);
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
                final String                             relativeFallback = rootDir.relativize(files.get(i)).toString()
                    .replace('\\', '/');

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

}
