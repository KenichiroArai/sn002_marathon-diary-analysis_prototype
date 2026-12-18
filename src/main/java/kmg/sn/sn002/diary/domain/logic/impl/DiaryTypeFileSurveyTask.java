package kmg.sn.sn002.diary.domain.logic.impl;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

import kmg.sn.sn002.diary.application.model.DiaryExcelFileModel;
import kmg.sn.sn002.diary.application.types.DaySheetNamingTypes;
import kmg.sn.sn002.diary.domain.dto.DiaryExcelFileDto;
import kmg.sn.sn002.diary.domain.logic.DiaryTypeClassifyLogic;
import kmg.sn.sn002.diary.domain.repository.excel.dao.DiaryExcelDao;

/**
 * 1 ファイルの読取と分類を行う洗い出しタスク
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryTypeFileSurveyTask implements Callable<DiaryTypeFileSurveyOutcome> {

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
     * ルートディレクトリ
     *
     * @since 0.1.0
     */
    private final Path rootDir;

    /**
     * 対象ファイル
     *
     * @since 0.1.0
     */
    private final Path file;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param diaryExcelDao
     *                      Excel DAO
     * @param classifyLogic
     *                      分類ロジック
     * @param rootDir
     *                      ルートディレクトリ
     * @param file
     *                      対象ファイル
     */
    public DiaryTypeFileSurveyTask(final DiaryExcelDao diaryExcelDao, final DiaryTypeClassifyLogic classifyLogic,
        final Path rootDir, final Path file) {

        this.diaryExcelDao = diaryExcelDao;
        this.classifyLogic = classifyLogic;
        this.rootDir = rootDir;
        this.file = file;

    }

    /**
     * 1 ファイルを読み分類する。
     *
     * @since 0.1.0
     *
     * @return 洗い出し結果
     */
    @Override
    public DiaryTypeFileSurveyOutcome call() {

        final DiaryTypeFileSurveyOutcome result;
        final String                     relativeFallback
            = this.rootDir.relativize(this.file).toString().replace('\\', '/');
        DiaryTypeFileSurveyOutcome       outcome;

        try {

            final DiaryExcelFileDto   dto           = this.diaryExcelDao.readExcelFile(this.rootDir, this.file);
            final DiaryExcelFileModel model         = dto.toModel();
            final List<String>        daySheetNames = this.collectDaySheetNames(model.getSheetNames());
            final DaySheetNamingTypes naming        = this.classifyLogic.resolveNaming(daySheetNames);

            if (naming == DaySheetNamingTypes.NONE) {

                // 日シートが無い場合

                // エラーとして返す
                outcome = new DiaryTypeFileSurveyOutcome(model.getRelativePath(), "日シートがありません",
                    model.getSheetNames()); //$NON-NLS-1$

            } else {

                // 日シートがある場合

                // 成功結果を作る
                final List<String> headers     = this.classifyLogic.filterHeaderLabels(model.getRawHeaders());
                final String       fingerprint = this.classifyLogic.createFingerprint(headers, naming);
                final Integer      year        = this.classifyLogic.extractYear(model.getRelativePath());
                outcome = new DiaryTypeFileSurveyOutcome(model.getRelativePath(), model.getExtension(), headers, naming,
                    fingerprint, year, model.isSequenceFormulaMissing(), model.getSheetNames(), model.getDaySheets(),
                    model.getSequenceFormulaMissingSheetName(), model.getSequenceFormulaMissingRow(),
                    model.getSequenceFormulaMissingColumn());

            }

        } catch (final Exception e) {

            // 読取失敗の場合（POI の RuntimeException も含む）

            // エラーとして返す
            final String message = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            outcome = new DiaryTypeFileSurveyOutcome(relativeFallback, message);

        }

        result = outcome;
        return result;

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

}
