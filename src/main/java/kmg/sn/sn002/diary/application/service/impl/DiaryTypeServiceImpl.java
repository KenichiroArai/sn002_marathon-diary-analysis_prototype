package kmg.sn.sn002.diary.application.service.impl;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import kmg.sn.sn002.diary.application.logic.DiaryTypeSurveyLogic;
import kmg.sn.sn002.diary.application.model.DiaryTypeBaselineModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeErrorModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeFileHintModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeGroupModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeSurveyModel;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypeBaselineDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypeErrorDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypeFileHintDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypeItemDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypesResponse;
import kmg.sn.sn002.diary.presentation.model.DiaryPropertiesModel;
import kmg.sn.sn002.diary.presentation.service.DiaryTypeService;

/**
 * フォーマットタイプ洗い出しサービスの実装
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@Service
public class DiaryTypeServiceImpl implements DiaryTypeService {

    /**
     * ロガー
     *
     * @since 0.1.0
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(DiaryTypeServiceImpl.class);

    /**
     * 基準モデルを DTO へ変換する。
     *
     * @since 0.1.0
     *
     * @param baseline
     *                 基準モデル
     *
     * @return 基準 DTO。無いときは null
     */
    private static DiaryTypeBaselineDto toBaselineDto(final DiaryTypeBaselineModel baseline) {

        final DiaryTypeBaselineDto result;

        /* 無いか */
        if (baseline == null) {

            // 無い場合

            // null を返す
            result = null;
            return result;

        }

        result = new DiaryTypeBaselineDto(baseline.getPath(), baseline.getYear(), baseline.getTypeId());
        return result;

    }

    /**
     * 業務モデルをレスポンスへ変換する。
     *
     * @since 0.1.0
     *
     * @param survey
     *               業務モデル
     *
     * @return レスポンス
     */
    private static DiaryTypesResponse toResponse(final DiaryTypeSurveyModel survey) {

        final List<DiaryTypeItemDto> types = new ArrayList<>();

        for (final DiaryTypeGroupModel group : survey.getTypes()) {

            final List<DiaryTypeFileHintDto> hints = new ArrayList<>();

            for (final DiaryTypeFileHintModel hint : group.getFileHints()) {

                hints.add(new DiaryTypeFileHintDto(hint.getPath(), hint.getReason(), hint.getSheetName(), hint.getRow(),
                    hint.getColumn(), hint.getColumnLabel()));

            }

            types.add(new DiaryTypeItemDto(group.getId(), group.getDaySheetNaming().get(), group.getHeaders(),
                group.getFileCount(), group.getYearFrom(), group.getYearTo(), group.getExtensions(),
                group.getSampleFiles(), group.getSequenceFormulaMissingCount(), group.getSequenceFormulaMissingFiles(),
                hints));

        }

        final List<DiaryTypeErrorDto> errors = new ArrayList<>();

        for (final DiaryTypeErrorModel error : survey.getErrors()) {

            errors.add(new DiaryTypeErrorDto(error.getPath(), error.getMessage(), error.getSheetNames()));

        }

        final DiaryTypeBaselineDto baseline = DiaryTypeServiceImpl.toBaselineDto(survey.getBaseline());
        final DiaryTypesResponse   result   = new DiaryTypesResponse(survey.getRootDir(), survey.getFileCount(),
            survey.getTypeCount(), survey.getErrorCount(), types, errors, baseline);
        return result;

    }

    /**
     * 設定
     *
     * @since 0.1.0
     */
    private final DiaryPropertiesModel properties;

    /**
     * 洗い出しロジック
     *
     * @since 0.1.0
     */
    private final DiaryTypeSurveyLogic surveyLogic;

    /**
     * 起動中のキャッシュ。ルートは起動時固定のため、再起動まで保持する。
     *
     * @since 0.1.0
     */
    private volatile DiaryTypesResponse cachedResponse;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param properties
     *                    設定
     * @param surveyLogic
     *                    洗い出しロジック
     */
    public DiaryTypeServiceImpl(final DiaryPropertiesModel properties, final DiaryTypeSurveyLogic surveyLogic) {

        this.properties = properties;
        this.surveyLogic = surveyLogic;

    }

    /**
     * {@inheritDoc}
     *
     * @since 0.1.0
     */
    @Override
    public void clearCache() {

        this.cachedResponse = null;

    }

    /**
     * {@inheritDoc}
     *
     * @since 0.1.0
     */
    @Override
    public DiaryTypesResponse getTypes() {

        final DiaryTypesResponse result = this.getTypes(false);
        return result;

    }

    /**
     * {@inheritDoc}
     *
     * @since 0.1.0
     */
    @Override
    public DiaryTypesResponse getTypes(final boolean refresh) {

        final DiaryTypesResponse result;
        final Path               rootDir = this.properties.getRootDir();

        if (rootDir == null) {

            // 未設定の場合

            // エラーだけ返す
            final DiaryTypeErrorDto error = new DiaryTypeErrorDto("", "MARATHON_DIARY_ROOT_DIR が未設定です"); //$NON-NLS-1$ //$NON-NLS-2$
            result = new DiaryTypesResponse("", 0, 0, 1, List.of(), List.of(error), null); //$NON-NLS-1$
            return result;

        }

        /* 再取得か */
        if (refresh) {

            // 再取得の場合

            // キャッシュを捨てる
            this.clearCache();

        }

        final DiaryTypesResponse cached = this.cachedResponse;

        if (cached != null) {

            // キャッシュがある場合

            // キャッシュフラグ付きで返す
            DiaryTypeServiceImpl.LOGGER.info("日記タイプ洗い出し: キャッシュを返却 rootDir={}", rootDir); //$NON-NLS-1$
            result = cached.withFromCache(true);
            return result;

        }

        final int parallelism = this.properties.getParallelism();
        DiaryTypeServiceImpl.LOGGER.info("日記タイプ洗い出し: 開始 rootDir={} parallelism={}", rootDir, //$NON-NLS-1$
            Integer.valueOf(parallelism));
        final long startMillis = System.currentTimeMillis();

        final DiaryTypeSurveyModel survey = this.surveyLogic.survey(rootDir, parallelism);
        result = DiaryTypeServiceImpl.toResponse(survey).withFromCache(false);

        this.cachedResponse = result;

        final long elapsedMillis = System.currentTimeMillis() - startMillis;
        DiaryTypeServiceImpl.LOGGER.info("日記タイプ洗い出し: 完了 files={} types={} errors={} elapsedMs={}", //$NON-NLS-1$
            Integer.valueOf(result.getFileCount()), Integer.valueOf(result.getTypeCount()),
            Integer.valueOf(result.getErrorCount()), Long.valueOf(elapsedMillis));
        return result;

    }

}
