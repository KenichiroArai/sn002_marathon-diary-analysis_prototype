package kmg.sn.sn002.diary.application.service.impl;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import kmg.sn.sn002.diary.application.logic.DiaryTypeSurveyLogic;
import kmg.sn.sn002.diary.application.model.DiaryTypeBaselineModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeErrorModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeFileHintModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeGroupModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeSurveyModel;
import kmg.sn.sn002.diary.application.types.DaySheetNamingTypes;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypesResponse;
import kmg.sn.sn002.diary.presentation.model.DiaryPropertiesModel;

/**
 * {@link DiaryTypeServiceImpl} のテスト
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@SuppressWarnings({
    "nls", "static-method"
})
public class DiaryTypeServiceImplTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryTypeServiceImplTest() {

        // 処理なし
    }

    /**
     * clearCache のテスト - 正常系
     *
     * @since 0.1.0
     */
    @Test
    public void testClearCache_normal() {

        /* 準備 */
        final Path                 root       = Path.of("D:/diary");
        final DiaryPropertiesModel properties = new DiaryPropertiesModel(root.toString(), 0);
        final DiaryTypeSurveyLogic logic      = Mockito.mock(DiaryTypeSurveyLogic.class);
        final DiaryTypeSurveyModel survey     = new DiaryTypeSurveyModel(root.toString(), 0, List.of(), List.of(),
            null);
        Mockito.when(logic.survey(org.mockito.ArgumentMatchers.eq(root), org.mockito.ArgumentMatchers.anyInt()))
            .thenReturn(survey);

        final DiaryTypeServiceImpl testTarget = new DiaryTypeServiceImpl(properties, logic);
        testTarget.getTypes();

        /* テスト対象の実行 */
        testTarget.clearCache();
        testTarget.getTypes();

        /* 検証の実施 */
        Mockito.verify(logic, Mockito.times(2)).survey(org.mockito.ArgumentMatchers.eq(root),
            org.mockito.ArgumentMatchers.anyInt());

    }

    /**
     * getTypes のテスト - 正常系:集計結果の変換
     *
     * @since 0.1.0
     */
    @Test
    public void testGetTypes_normalConvert() {

        /* 準備 */
        final Path                   root       = Path.of("D:/diary");
        final DiaryPropertiesModel   properties = new DiaryPropertiesModel(root.toString(), 0);
        final DiaryTypeSurveyLogic   logic      = Mockito.mock(DiaryTypeSurveyLogic.class);
        final DiaryTypeFileHintModel hint       = new DiaryTypeFileHintModel("a.xlsx", "連番の数式が無い", "1",
            2, 6, "連番");
        final DiaryTypeGroupModel    group      = new DiaryTypeGroupModel("T1", DaySheetNamingTypes.NUMBER,
            List.of("番号", "開始"), 1, 2011, 2011, Map.of("xlsx", 1), List.of("a.xlsx"), 1, List.of("a.xlsx"),
            List.of(hint));
        final DiaryTypeBaselineModel baseline   = new DiaryTypeBaselineModel("2011年/a.xlsx", 2011, "T1");
        final DiaryTypeSurveyModel   survey     = new DiaryTypeSurveyModel(root.toString(), 1, List.of(group),
            List.of(new DiaryTypeErrorModel("b.xlsx", "e", List.of("7月"))), baseline);
        Mockito.when(logic.survey(org.mockito.ArgumentMatchers.eq(root), org.mockito.ArgumentMatchers.anyInt()))
            .thenReturn(survey);

        final DiaryTypeServiceImpl testTarget = new DiaryTypeServiceImpl(properties, logic);

        /* テスト対象の実行 */
        final DiaryTypesResponse testResult = testTarget.getTypes();

        /* 検証の実施 */
        Assertions.assertEquals(root.toString(), testResult.getRootDir());
        Assertions.assertEquals(1, testResult.getFileCount());
        Assertions.assertEquals(1, testResult.getTypeCount());
        Assertions.assertEquals(1, testResult.getErrorCount());
        Assertions.assertEquals("T1", testResult.getTypes().get(0).getId());
        Assertions.assertEquals("Number", testResult.getTypes().get(0).getDaySheetNaming());
        Assertions.assertEquals(1, testResult.getTypes().get(0).getSequenceFormulaMissingCount());
        Assertions.assertEquals(List.of("a.xlsx"), testResult.getTypes().get(0).getSequenceFormulaMissingFiles());
        Assertions.assertEquals("b.xlsx", testResult.getErrors().get(0).getPath());
        Assertions.assertEquals(List.of("7月"), testResult.getErrors().get(0).getSheetNames());
        Assertions.assertEquals("連番の数式が無い", testResult.getTypes().get(0).getFileHints().get(0).getReason());
        Assertions.assertEquals(Integer.valueOf(6), testResult.getTypes().get(0).getFileHints().get(0).getColumn());
        Assertions.assertNotNull(testResult.getBaseline());
        Assertions.assertEquals("2011年/a.xlsx", testResult.getBaseline().getPath());
        Assertions.assertEquals(Integer.valueOf(2011), testResult.getBaseline().getYear());
        Assertions.assertEquals("T1", testResult.getBaseline().getTypeId());
        Assertions.assertFalse(testResult.isFromCache());

        /* 2 回目はキャッシュを返す */
        final DiaryTypesResponse cached = testTarget.getTypes();
        Assertions.assertTrue(cached.isFromCache());
        Assertions.assertEquals(testResult.getRootDir(), cached.getRootDir());
        Assertions.assertEquals(testResult.getFileCount(), cached.getFileCount());
        Assertions.assertEquals(testResult.getTypeCount(), cached.getTypeCount());
        Mockito.verify(logic, Mockito.times(1)).survey(org.mockito.ArgumentMatchers.eq(root),
            org.mockito.ArgumentMatchers.anyInt());

    }

    /**
     * getTypes のテスト - 正常系:基準が無い集計結果
     *
     * @since 0.1.0
     */
    @Test
    public void testGetTypes_normalNullBaseline() {

        /* 準備 */
        final Path                 root       = Path.of("D:/diary");
        final DiaryPropertiesModel properties = new DiaryPropertiesModel(root.toString(), 0);
        final DiaryTypeSurveyLogic logic      = Mockito.mock(DiaryTypeSurveyLogic.class);
        final DiaryTypeSurveyModel survey     = new DiaryTypeSurveyModel(root.toString(), 0, List.of(), List.of(),
            null);
        Mockito.when(logic.survey(org.mockito.ArgumentMatchers.eq(root), org.mockito.ArgumentMatchers.anyInt()))
            .thenReturn(survey);

        final DiaryTypeServiceImpl testTarget = new DiaryTypeServiceImpl(properties, logic);

        /* テスト対象の実行 */
        final DiaryTypesResponse testResult = testTarget.getTypes();

        /* 検証の実施 */
        Assertions.assertNull(testResult.getBaseline());
        Assertions.assertEquals(0, testResult.getTypeCount());

    }

    /**
     * getTypes のテスト - 正常系:refresh で再走査
     *
     * @since 0.1.0
     */
    @Test
    public void testGetTypes_normalRefresh() {

        /* 準備 */
        final Path                 root       = Path.of("D:/diary");
        final DiaryPropertiesModel properties = new DiaryPropertiesModel(root.toString(), 0);
        final DiaryTypeSurveyLogic logic      = Mockito.mock(DiaryTypeSurveyLogic.class);
        final DiaryTypeSurveyModel survey     = new DiaryTypeSurveyModel(root.toString(), 0, List.of(), List.of(),
            null);
        Mockito.when(logic.survey(org.mockito.ArgumentMatchers.eq(root), org.mockito.ArgumentMatchers.anyInt()))
            .thenReturn(survey);

        final DiaryTypeServiceImpl testTarget = new DiaryTypeServiceImpl(properties, logic);

        /* テスト対象の実行 */
        final DiaryTypesResponse first  = testTarget.getTypes(false);
        final DiaryTypesResponse second = testTarget.getTypes(true);

        /* 検証の実施 */
        Assertions.assertFalse(first.isFromCache());
        Assertions.assertFalse(second.isFromCache());
        Assertions.assertNotSame(first, second);
        Mockito.verify(logic, Mockito.times(2)).survey(org.mockito.ArgumentMatchers.eq(root),
            org.mockito.ArgumentMatchers.anyInt());

    }

    /**
     * getTypes のテスト - 正常系:未設定
     *
     * @since 0.1.0
     */
    @Test
    public void testGetTypes_normalUnsetRoot() {

        /* 準備 */
        final DiaryPropertiesModel properties = new DiaryPropertiesModel("", 0);
        final DiaryTypeSurveyLogic logic      = Mockito.mock(DiaryTypeSurveyLogic.class);
        final DiaryTypeServiceImpl testTarget = new DiaryTypeServiceImpl(properties, logic);

        /* テスト対象の実行 */
        final DiaryTypesResponse testResult = testTarget.getTypes();

        /* 検証の実施 */
        Assertions.assertEquals(1, testResult.getErrorCount());
        Assertions.assertEquals(0, testResult.getTypeCount());
        Assertions.assertNull(testResult.getBaseline());
        Mockito.verifyNoInteractions(logic);

    }

}
