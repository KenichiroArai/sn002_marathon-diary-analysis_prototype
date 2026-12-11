package kmg.sn.sn002.diaryformat.application.service.impl;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import kmg.core.infrastructure.type.KmgString;
import kmg.core.infrastructure.utils.KmgListUtils;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypeBaselineDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypeItemDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypesResponse;
import kmg.sn.sn002.diary.presentation.model.DiaryPropertiesModel;
import kmg.sn.sn002.diary.presentation.service.DiaryTypeService;
import kmg.sn.sn002.diaryformat.application.logic.DiaryFormatAlignLogic;
import kmg.sn.sn002.diaryformat.application.model.DiaryFormatAlignFileResultModel;
import kmg.sn.sn002.diaryformat.application.model.DiaryFormatAlignResultModel;
import kmg.sn.sn002.diaryformat.presentation.dto.DiaryFormatAlignFileResultDto;
import kmg.sn.sn002.diaryformat.presentation.dto.DiaryFormatAlignRequest;
import kmg.sn.sn002.diaryformat.presentation.dto.DiaryFormatAlignResponse;
import kmg.sn.sn002.diaryformat.presentation.service.DiaryFormatService;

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
     *
     * @return レスポンス
     */
    @Override
    public DiaryFormatAlignResponse align(final DiaryFormatAlignRequest request) {

        final DiaryFormatAlignResponse result;
        final Path                     rootDir = this.properties.getRootDir();

        /* ルートが未設定か */
        if (rootDir == null) {

            // 未設定の場合

            // 失敗だけ返す
            final DiaryFormatAlignFileResultDto fileResult
                = new DiaryFormatAlignFileResultDto("", "failed", "MARATHON_DIARY_ROOT_DIR が未設定です"); //$NON-NLS-2$ //$NON-NLS-3$
            result = new DiaryFormatAlignResponse(request.isDryRun(), null, List.of(fileResult), 0, 0, 0, 1);
            return result;

        }

        /* バックアップするか */
        String backupPathText = null;

        if (request.isBackup()) {

            // バックアップする場合

            try {

                final Path backupPath = this.alignLogic.backupRoot(rootDir);
                backupPathText = backupPath.toString();
                DiaryFormatServiceImpl.LOGGER.info("フォーマット揃え: バックアップ完了 dest={}", backupPathText); //$NON-NLS-1$

            } catch (final IOException caught) {

                // 失敗の場合

                // 失敗だけ返す
                final DiaryFormatAlignFileResultDto fileResult
                    = new DiaryFormatAlignFileResultDto("", "failed", caught.getMessage()); //$NON-NLS-2$
                result = new DiaryFormatAlignResponse(request.isDryRun(), null, List.of(fileResult), 0, 0, 0, 1);
                return result;

            }

        }

        /* 対象パスを解決する */
        final List<String>  relativePaths      = this.resolveRelativePaths(request);
        final List<String>  targetHeaders      = this.resolveTargetHeaders();
        final List<Integer> targetColumnWidths = this.resolveTargetColumnWidths(rootDir, targetHeaders.size());

        final int parallelism = this.properties.getParallelism();
        DiaryFormatServiceImpl.LOGGER.info("フォーマット揃え: 開始 dryRun={} files={} parallelism={}",
            Boolean.valueOf(request.isDryRun()), Integer.valueOf(relativePaths.size()), Integer.valueOf(parallelism));

        final DiaryFormatAlignResultModel aligned = this.alignLogic.align(rootDir, relativePaths, targetHeaders,
            targetColumnWidths, request.isDryRun(), parallelism);

        /* 適用後か */
        if (!request.isDryRun()) {

            // 適用の場合

            // キャッシュを破棄する
            this.diaryTypeService.clearCache();

        }

        result = this.toResponse(request.isDryRun(), backupPathText, aligned);
        DiaryFormatServiceImpl.LOGGER.info("フォーマット揃え: 完了 planned={} success={} skipped={} failed={}",
            Integer.valueOf(result.getPlannedCount()), Integer.valueOf(result.getSuccessCount()),
            Integer.valueOf(result.getSkippedCount()), Integer.valueOf(result.getFailedCount()));
        return result;

    }

    /**
     * リクエストから相対パス一覧を解決する。
     *
     * @since 0.1.0
     *
     * @param request
     *                リクエスト
     *
     * @return 相対パス一覧
     */
    private List<String> resolveRelativePaths(final DiaryFormatAlignRequest request) {

        final List<String> result;
        final Set<String>  paths = new LinkedHashSet<>();

        /* パス指定があるか */
        if (KmgListUtils.isNotEmpty(request.getPaths())) {

            // ある場合

            // そのまま使う
            paths.addAll(request.getPaths());

        }

        /* タイプ ID があるか */
        if (KmgListUtils.isNotEmpty(request.getTypeIds())) {

            // ある場合

            // sampleFiles を展開する
            final DiaryTypesResponse types = this.diaryTypeService.getTypes();

            for (final String typeId : request.getTypeIds()) {

                for (final DiaryTypeItemDto item : types.getTypes()) {

                    /* ID が一致するか */
                    if (KmgString.equals(item.getId(), typeId)) {

                        // 一致する場合

                        // sampleFiles を足す
                        paths.addAll(item.getSampleFiles());
                        break;

                    }

                }

            }

        }

        result = new ArrayList<>(paths);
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

    /**
     * 業務結果をレスポンスへ変換する。
     *
     * @since 0.1.0
     *
     * @param dryRun
     *                       dry-run か
     * @param backupPathText
     *                       バックアップ先
     * @param aligned
     *                       業務結果
     *
     * @return レスポンス
     */
    private DiaryFormatAlignResponse toResponse(final boolean dryRun, final String backupPathText,
        final DiaryFormatAlignResultModel aligned) {

        final List<DiaryFormatAlignFileResultDto> dtoResults = new ArrayList<>();

        for (final DiaryFormatAlignFileResultModel fileResult : aligned.getFileResults()) {

            dtoResults.add(new DiaryFormatAlignFileResultDto(fileResult.getPath(), fileResult.getStatus(),
                fileResult.getMessage()));

        }

        final DiaryFormatAlignResponse result = new DiaryFormatAlignResponse(dryRun, backupPathText, dtoResults,
            aligned.getPlannedCount(), aligned.getSuccessCount(), aligned.getSkippedCount(), aligned.getFailedCount());
        return result;

    }

}
