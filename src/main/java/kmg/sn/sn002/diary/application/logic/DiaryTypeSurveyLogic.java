package kmg.sn.sn002.diary.application.logic;

import java.nio.file.Path;

import kmg.sn.sn002.diary.application.model.DiaryTypeSurveyModel;

/**
 * フォーマットタイプ洗い出しロジック
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public interface DiaryTypeSurveyLogic {

    /**
     * ルート配下の Excel を分類して集計する。
     *
     * @since 0.1.0
     *
     * @param rootDir
     *                ルートディレクトリ
     *
     * @return 集計結果
     */
    DiaryTypeSurveyModel survey(Path rootDir);

}
