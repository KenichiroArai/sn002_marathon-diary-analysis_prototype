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
import kmg.sn.sn002.diary.domain.repository.dao.DiaryExcelDao;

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
     * 最新ファイルの候補
     *
     * @author KenichiroArai
     *
     * @since 0.1.0
     *
     * @version 0.1.0
     */
    private static final class LatestFileCandidate {

        /**
         * 相対パス
         *
         * @since 0.1.0
         */
        private String relativePath;

        /**
         * 年
         *
         * @since 0.1.0
         */
        private Integer year;

        /**
         * 指紋
         *
         * @since 0.1.0
         */
        private String fingerprint;

        /**
         * コンストラクタ
         *
         * @since 0.1.0
         */
        private LatestFileCandidate() {

            this.relativePath = null;
            this.year = null;
            this.fingerprint = null;

        }

        /**
         * 候補があるか。
         *
         * @since 0.1.0
         *
         * @return あるとき true
         */
        private boolean hasValue() {

            final boolean result = this.relativePath != null;
            return result;

        }

        /**
         * より新しいファイルなら候補を更新する。
         *
         * @since 0.1.0
         *
         * @param relativePath
         *                     相対パス
         * @param year
         *                     年
         * @param fingerprint
         *                     指紋
         */
        private void offer(final String relativePath, final Integer year, final String fingerprint) {

            /* 初回か */
            if (!this.hasValue()) {

                // 初回の場合

                // そのまま採用する
                this.relativePath = relativePath;
                this.year = year;
                this.fingerprint = fingerprint;
                return;

            }

            final int currentYear = this.year == null ? Integer.MIN_VALUE : this.year;
            final int offeredYear = year == null ? Integer.MIN_VALUE : year;

            /* 年が新しいか */
            if (offeredYear > currentYear) {

                // 年が新しい場合

                // 置き換える
                this.relativePath = relativePath;
                this.year = year;
                this.fingerprint = fingerprint;
                return;

            }

            /* 年が古いか */
            if (offeredYear < currentYear) {

                // 年が古い場合

                // 何もしない
                return;

            }

            /* 同年でパスが後か */
            if (relativePath.compareTo(this.relativePath) > 0) {

                // パスが後の場合

                // 置き換える
                this.relativePath = relativePath;
                this.year = year;
                this.fingerprint = fingerprint;

            }

        }

    }

    /**
     * タイプ指紋ごとの集計器
     *
     * @author KenichiroArai
     *
     * @since 0.1.0
     *
     * @version 0.1.0
     */
    private static final class TypeAccumulator {

        /**
         * ヘッダ
         *
         * @since 0.1.0
         */
        private final List<String> headers;

        /**
         * 命名パターン
         *
         * @since 0.1.0
         */
        private final DaySheetNamingTypes naming;

        /**
         * ファイル数
         *
         * @since 0.1.0
         */
        private int fileCount;

        /**
         * 年の最小
         *
         * @since 0.1.0
         */
        private Integer yearFrom;

        /**
         * 年の最大
         *
         * @since 0.1.0
         */
        private Integer yearTo;

        /**
         * 拡張子別件数
         *
         * @since 0.1.0
         */
        private final Map<String, Integer> extensions;

        /**
         * 所属ファイル（相対パス）
         *
         * @since 0.1.0
         */
        private final List<String> sampleFiles;

        /**
         * コンストラクタ
         *
         * @since 0.1.0
         *
         * @param headers
         *                ヘッダ
         * @param naming
         *                命名パターン
         */
        private TypeAccumulator(final List<String> headers, final DaySheetNamingTypes naming) {

            this.headers = new ArrayList<>(headers);
            this.naming = naming;
            this.fileCount = 0;
            this.yearFrom = null;
            this.yearTo = null;
            this.extensions = new LinkedHashMap<>();
            this.sampleFiles = new ArrayList<>();

        }

        /**
         * 1 ファイルを加える。
         *
         * @since 0.1.0
         *
         * @param relativePath
         *                     相対パス
         * @param extension
         *                     拡張子
         * @param year
         *                     年
         */
        private void add(final String relativePath, final String extension, final Integer year) {

            this.fileCount++;

            final Integer current = this.extensions.get(extension);

            if (current == null) {

                // 初出の場合

                // 1 件
                this.extensions.put(extension, 1);

            } else {

                // 既存の場合

                // 加算する
                this.extensions.put(extension, current.intValue() + 1);

            }

            // 所属ファイル一覧に加える
            this.sampleFiles.add(relativePath);

            if (year != null) {

                // 年がある場合

                // 最小・最大を更新する
                if ((this.yearFrom == null) || (year.intValue() < this.yearFrom.intValue())) {

                    // 最小更新の場合

                    // 置き換える
                    this.yearFrom = year;

                }

                if ((this.yearTo == null) || (year.intValue() > this.yearTo.intValue())) {

                    // 最大更新の場合

                    // 置き換える
                    this.yearTo = year;

                }

            }

        }

        /**
         * グループモデルへ変換する。
         *
         * @since 0.1.0
         *
         * @param id
         *           タイプ ID
         *
         * @return グループ
         */
        private DiaryTypeGroupModel toGroup(final String id) {

            final DiaryTypeGroupModel result = new DiaryTypeGroupModel(id, this.naming, this.headers, this.fileCount,
                this.yearFrom, this.yearTo, this.extensions, this.sampleFiles);
            return result;

        }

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
    private void accumulateFile(final Path rootDir, final Path file, final Map<String, TypeAccumulator> accumulators,
        final List<DiaryTypeErrorModel> errors, final LatestFileCandidate latest) {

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

            TypeAccumulator accumulator = accumulators.get(fingerprint);

            if (accumulator == null) {

                // 初出の場合

                // 新しい集計を作る
                accumulator = new TypeAccumulator(headers, naming);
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

        final DiaryTypeSurveyModel         result;
        final String                       rootDirText  = rootDir.toString();
        final List<DiaryTypeErrorModel>    errors       = new ArrayList<>();
        final Map<String, TypeAccumulator> accumulators = new LinkedHashMap<>();
        final LatestFileCandidate          latest       = new LatestFileCandidate();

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
    private DiaryTypeBaselineModel toBaseline(final Map<String, TypeAccumulator> accumulators,
        final LatestFileCandidate latest, final List<DiaryTypeGroupModel> types) {

        final DiaryTypeBaselineModel result;

        /* 候補が無いか */
        if (!latest.hasValue()) {

            // 無い場合

            // null を返す
            result = null;
            return result;

        }

        final List<String> fingerprints = new ArrayList<>(accumulators.keySet());
        final int          typeIndex    = fingerprints.indexOf(latest.fingerprint);
        final String       typeId       = types.get(typeIndex).getId();
        result = new DiaryTypeBaselineModel(latest.relativePath, latest.year, typeId);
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
    private List<DiaryTypeGroupModel> toGroups(final Map<String, TypeAccumulator> accumulators) {

        final List<DiaryTypeGroupModel> result = new ArrayList<>();
        int                             index  = 1;

        for (final TypeAccumulator accumulator : accumulators.values()) {

            final String id = "T" + index; //$NON-NLS-1$
            result.add(accumulator.toGroup(id));
            index++;

        }

        return result;

    }

}
