package kmg.sn.sn002.diary.domain.logic.impl;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import kmg.sn.sn002.diary.application.logic.DiaryTypeSurveyLogic;
import kmg.sn.sn002.diary.application.model.DiaryExcelFileModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeBaselineModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeErrorModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeGroupModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeSurveyModel;
import kmg.sn.sn002.diary.application.types.DaySheetNamingTypes;
import kmg.sn.sn002.diary.domain.dto.DiaryExcelFileDto;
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
     * 1 ファイルを集計に載せる。
     *
     * @since 0.1.0
     *
     * @param rootDir
     *                     ルート
     * @param file
     *                     ファイル
     * @param accumulators
     *                     タイプ別集計
     * @param errors
     *                     エラー一覧
     * @param latest
     *                     最新ファイル候補
     */
    private void accumulateFile(final Path rootDir, final Path file,
        final Map<String, DiaryTypeAccumulator> accumulators, final List<DiaryTypeErrorModel> errors,
        final DiaryTypeLatestFileCandidate latest) {

        final String relativeFallback = rootDir.relativize(file).toString().replace('\\', '/');

        try {

            final DiaryExcelFileDto   dto           = this.diaryExcelDao.readExcelFile(rootDir, file);
            final DiaryExcelFileModel model         = dto.toModel();
            final List<String>        daySheetNames = this.collectDaySheetNames(model.getSheetNames());
            final DaySheetNamingTypes naming        = this.classifyLogic.resolveNaming(daySheetNames);

            if (naming == DaySheetNamingTypes.NONE) {

                // 日シートが無い場合

                // タイプ集計から除外する
                errors.add(new DiaryTypeErrorModel(model.getRelativePath(), "日シートがありません")); //$NON-NLS-1$
                return;

            }

            final List<String> headers     = this.classifyLogic.filterHeaderLabels(model.getRawHeaders());
            final String       fingerprint = this.classifyLogic.createFingerprint(headers, naming);
            final Integer      year        = this.classifyLogic.extractYear(model.getRelativePath());

            DiaryTypeAccumulator accumulator = accumulators.get(fingerprint);

            if (accumulator == null) {

                // 初出の場合

                // 新しい集計を作る
                accumulator = new DiaryTypeAccumulator(headers, naming);
                accumulators.put(fingerprint, accumulator);

            }

            accumulator.add(model.getRelativePath(), model.getExtension(), year);
            latest.offer(model.getRelativePath(), year, fingerprint);

        } catch (final Exception e) {

            // 読取失敗の場合（POI の RuntimeException も含む）

            // エラーに載せる
            final String message = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            errors.add(new DiaryTypeErrorModel(relativeFallback, message));

        }

    }

    /**
     * 日シート名だけを集める。
     *
     * @since 0.1.0
     *
     * @param sheetNames
     *                   全シート名
     *
     * @return 日シート名
     */
    private List<String> collectDaySheetNames(final List<String> sheetNames) {

        final List<String> result = new ArrayList<>();

        for (final String name : sheetNames) {

            final boolean day = this.classifyLogic.isDaySheet(name);

            if (day) {

                // 日シートの場合

                // 加える
                result.add(name);

            }

        }

        return result;

    }

    /**
     * {@inheritDoc}
     *
     * @since 0.1.0
     */
    @Override
    public DiaryTypeSurveyModel survey(final Path rootDir) {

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

        for (final Path file : files) {

            this.accumulateFile(rootDir, file, accumulators, errors, latest);

        }

        final List<DiaryTypeGroupModel> types    = this.toGroups(accumulators);
        final DiaryTypeBaselineModel    baseline = this.toBaseline(accumulators, latest, types);
        result = new DiaryTypeSurveyModel(rootDirText, files.size(), types, errors, baseline);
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
