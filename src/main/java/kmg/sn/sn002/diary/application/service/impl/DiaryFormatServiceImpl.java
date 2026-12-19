package kmg.sn.sn002.diary.application.service.impl;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import kmg.core.infrastructure.type.KmgString;
import kmg.sn.sn002.diary.application.logic.DiaryFormatAlignLogic;
import kmg.sn.sn002.diary.application.model.DiaryFormatAlignFileResultModel;
import kmg.sn.sn002.diary.application.model.DiaryFormatAlignResultModel;
import kmg.sn.sn002.diary.presentation.dto.DiaryFormatAlignFileResultDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryFormatAlignRequest;
import kmg.sn.sn002.diary.presentation.dto.DiaryFormatAlignResponse;
import kmg.sn.sn002.diary.presentation.dto.DiaryFormatBackupResponse;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypeBaselineDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypeItemDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypesResponse;
import kmg.sn.sn002.diary.presentation.model.DiaryPropertiesModel;
import kmg.sn.sn002.diary.presentation.service.DiaryFormatService;
import kmg.sn.sn002.diary.presentation.service.DiaryTypeService;

/**
 * フォーマット揃えサービスの実装
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@Service
public class DiaryFormatServiceImpl implements DiaryFormatService {

    /**
     * ロガー
     *
     * @since 0.1.0
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(DiaryFormatServiceImpl.class);

    /**
     * 業務結果をレスポンスへ変換する。
     *
     * @since 0.1.0
     *
     * @param dryRun
     *                dry-run か
     * @param aligned
     *                業務結果
     *
     * @return レスポンス
     */
    private static DiaryFormatAlignResponse toResponse(final boolean dryRun,
        final DiaryFormatAlignResultModel aligned) {

        final List<DiaryFormatAlignFileResultDto> dtoResults = new ArrayList<>();

        for (final DiaryFormatAlignFileResultModel fileResult : aligned.getFileResults()) {

            dtoResults.add(new DiaryFormatAlignFileResultDto(fileResult.getPath(), fileResult.getStatus(),
                fileResult.getMessage()));

        }

        final DiaryFormatAlignResponse result = new DiaryFormatAlignResponse(dryRun, dtoResults,
            aligned.getPlannedCount(), aligned.getSuccessCount(), aligned.getSkippedCount(), aligned.getFailedCount());
        return result;

    }

    /**
     * 日記設定
     *
     * @since 0.1.0
     */
    private final DiaryPropertiesModel properties;

    /**
     * タイプ洗い出しサービス
     *
     * @since 0.1.0
     */
    private final DiaryTypeService diaryTypeService;

    /**
     * フォーマット揃えロジック
     *
     * @since 0.1.0
     */
    private final DiaryFormatAlignLogic alignLogic;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param properties
     *                         日記設定
     * @param diaryTypeService
     *                         タイプ洗い出しサービス
     * @param alignLogic
     *                         フォーマット揃えロジック
     */
    public DiaryFormatServiceImpl(final DiaryPropertiesModel properties, final DiaryTypeService diaryTypeService,
        final DiaryFormatAlignLogic alignLogic) {

        this.properties = properties;
        this.diaryTypeService = diaryTypeService;
        this.alignLogic = alignLogic;

    }

    /**
     * 日記 Excel を基準タイプのヘッダへ揃える。
     *
     * @since 0.1.0
     *
     * @param request
     *                リクエスト
     * @param dryRun
     *                適用せず予定だけ返すか
     *
     * @return レスポンス
     */
    private DiaryFormatAlignResponse align(final DiaryFormatAlignRequest request, final boolean dryRun) {

        final DiaryFormatAlignResponse result;
        final Path                     rootDir = this.properties.getRootDir();

        /* ルートが未設定か */
        if (rootDir == null) {

            // 未設定の場合

            // 失敗だけ返す
            final DiaryFormatAlignFileResultDto fileResult
                = new DiaryFormatAlignFileResultDto("", "failed", "MARATHON_DIARY_ROOT_DIR が未設定です"); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
            result = new DiaryFormatAlignResponse(dryRun, List.of(fileResult), 0, 0, 0, 1);
            return result;

        }

        /* 対象パスを解決する */
        final List<String>  relativePaths      = new ArrayList<>(new LinkedHashSet<>(request.getPaths()));
        final List<String>  targetHeaders      = this.resolveTargetHeaders();
        final List<Integer> targetColumnWidths = this.resolveTargetColumnWidths(rootDir, targetHeaders.size());

        final int parallelism = this.properties.getParallelism();
        DiaryFormatServiceImpl.LOGGER.info("フォーマット揃え: 開始 dryRun={} files={} parallelism={}", //$NON-NLS-1$
            Boolean.valueOf(dryRun), Integer.valueOf(relativePaths.size()), Integer.valueOf(parallelism));

        final DiaryFormatAlignResultModel aligned
            = this.alignLogic.align(rootDir, relativePaths, targetHeaders, targetColumnWidths, dryRun, parallelism);

        /* 適用後か */
        if (!dryRun) {

            // 適用の場合

            // キャッシュを破棄する
            this.diaryTypeService.clearCache();

        }

        result = DiaryFormatServiceImpl.toResponse(dryRun, aligned);
        DiaryFormatServiceImpl.LOGGER.info("フォーマット揃え: 完了 planned={} success={} skipped={} failed={}", //$NON-NLS-1$
            Integer.valueOf(result.getPlannedCount()), Integer.valueOf(result.getSuccessCount()),
            Integer.valueOf(result.getSkippedCount()), Integer.valueOf(result.getFailedCount()));
        return result;

    }

    /**
     * {@inheritDoc}
     *
     * @since 0.1.0
     */
    @Override
    public DiaryFormatAlignResponse apply(final DiaryFormatAlignRequest request) {

        final DiaryFormatAlignResponse result = this.align(request, false);
        return result;

    }

    /**
     * {@inheritDoc}
     *
     * @since 0.1.0
     */
    @Override
    public DiaryFormatBackupResponse backup() {

        DiaryFormatBackupResponse result;
        final Path                rootDir = this.properties.getRootDir();

        /* ルートが未設定か */
        if (rootDir == null) {

            // 未設定の場合

            // 失敗を返す
            result = new DiaryFormatBackupResponse(null, "MARATHON_DIARY_ROOT_DIR が未設定です"); //$NON-NLS-1$
            return result;

        }

        try {

            final Path   backupPath     = this.alignLogic.backupRoot(rootDir);
            final String backupPathText = backupPath.toString();
            DiaryFormatServiceImpl.LOGGER.info("フォーマット揃え: バックアップ完了 dest={}", backupPathText); //$NON-NLS-1$
            result = new DiaryFormatBackupResponse(backupPathText, null);

        } catch (final IOException caught) {

            // 失敗の場合

            // 失敗を返す
            DiaryFormatServiceImpl.LOGGER.warn("フォーマット揃え: バックアップ失敗 rootDir={}", rootDir, caught); //$NON-NLS-1$
            result = new DiaryFormatBackupResponse(null, caught.getMessage());

        }

        return result;

    }

    /**
     * {@inheritDoc}
     *
     * @since 0.1.0
     */
    @Override
    public DiaryFormatAlignResponse plan(final DiaryFormatAlignRequest request) {

        final DiaryFormatAlignResponse result = this.align(request, true);
        return result;

    }

    /**
     * 基準ファイルの列幅を返す。
     *
     * @since 0.1.0
     *
     * @param rootDir
     *                    ルートディレクトリ
     * @param columnCount
     *                    列数
     *
     * @return 列幅一覧
     */
    private List<Integer> resolveTargetColumnWidths(final Path rootDir, final int columnCount) {

        final List<Integer> result;

        /* 列数が無いか */
        if (columnCount <= 0) {

            // 無い場合

            // 空
            result = List.of();
            return result;

        }

        final DiaryTypesResponse   types    = this.diaryTypeService.getTypes();
        final DiaryTypeBaselineDto baseline = types.getBaseline();

        /* 基準が無いか */
        if (baseline == null) {

            // 無い場合

            // 空
            result = List.of();
            return result;

        }

        /* 基準パスが空か */
        if (KmgString.isBlank(baseline.getPath())) {

            // 空の場合

            // 空
            result = List.of();
            return result;

        }

        final Path          baselinePath = rootDir.resolve(baseline.getPath());
        final List<Integer> widths       = this.alignLogic.readDaySheetColumnWidths(baselinePath, columnCount);
        result = widths;
        return result;

    }

    /**
     * 基準タイプのヘッダ列を返す。
     *
     * @since 0.1.0
     *
     * @return ヘッダ列
     */
    private List<String> resolveTargetHeaders() {

        final List<String>         result;
        final DiaryTypesResponse   types    = this.diaryTypeService.getTypes();
        final DiaryTypeBaselineDto baseline = types.getBaseline();

        /* 基準が無いか */
        if (baseline == null) {

            // 無い場合

            // 空
            result = List.of();
            return result;

        }

        final String baselineTypeId = baseline.getTypeId();

        for (final DiaryTypeItemDto item : types.getTypes()) {

            /* 基準タイプか */
            if (KmgString.equals(item.getId(), baselineTypeId)) {

                // 基準タイプの場合

                // ヘッダを返す
                result = new ArrayList<>(item.getHeaders());
                return result;

            }

        }

        result = List.of();
        return result;

    }

}
