package kmg.sn.sn002.diary.domain.logic.impl;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import kmg.sn.sn002.diary.application.types.DaySheetNamingTypes;
import kmg.sn.sn002.diary.domain.dto.DiaryExcelFileDto;
import kmg.sn.sn002.diary.domain.logic.DiaryTypeClassifyLogic;
import kmg.sn.sn002.diary.domain.repository.excel.dao.DiaryExcelDao;

/**
 * {@link DiaryTypeFileSurveyTask} のテスト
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
public class DiaryTypeFileSurveyTaskTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryTypeFileSurveyTaskTest() {

        // 処理なし
    }

    /**
     * call のテスト - 正常系:成功
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testCall_normalSuccess() throws Exception {

        /* 準備 */
        final Path          root = Path.of("D:/diary");
        final Path          file = root.resolve("2010年/a.xlsx");
        final DiaryExcelDao dao  = Mockito.mock(DiaryExcelDao.class);
        Mockito.when(dao.readExcelFile(root, file)).thenReturn(
            new DiaryExcelFileDto(file, "2010年/a.xlsx", "xlsx", List.of("1"), List.of("番号", "開始"), true));

        final DiaryTypeFileSurveyTask testTarget
            = new DiaryTypeFileSurveyTask(dao, new DiaryTypeClassifyLogic(), root, file);

        /* テスト対象の実行 */
        final DiaryTypeFileSurveyOutcome testResult = testTarget.call();

        /* 検証の実施 */
        Assertions.assertTrue(testResult.isSuccess());
        Assertions.assertEquals("2010年/a.xlsx", testResult.getRelativePath());
        Assertions.assertEquals(DaySheetNamingTypes.NUMBER, testResult.getNaming());
        Assertions.assertEquals(Integer.valueOf(2010), testResult.getYear());
        Assertions.assertTrue(testResult.isSequenceFormulaMissing());
        Assertions.assertEquals(List.of("1"), testResult.getSheetNames());
        Assertions.assertTrue(testResult.getDaySheets().isEmpty());

    }

    /**
     * call のテスト - 正常系:日シート無し
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testCall_normalNoDaySheet() throws Exception {

        /* 準備 */
        final Path          root = Path.of("D:/diary");
        final Path          file = root.resolve("a.xlsx");
        final DiaryExcelDao dao  = Mockito.mock(DiaryExcelDao.class);
        Mockito.when(dao.readExcelFile(root, file))
            .thenReturn(new DiaryExcelFileDto(file, "a.xlsx", "xlsx", List.of("リスト"), List.of()));

        final DiaryTypeFileSurveyTask testTarget
            = new DiaryTypeFileSurveyTask(dao, new DiaryTypeClassifyLogic(), root, file);

        /* テスト対象の実行 */
        final DiaryTypeFileSurveyOutcome testResult = testTarget.call();

        /* 検証の実施 */
        Assertions.assertFalse(testResult.isSuccess());
        Assertions.assertEquals("日シートがありません", testResult.getErrorMessage());
        Assertions.assertEquals(List.of("リスト"), testResult.getSheetNames());

    }

    /**
     * call のテスト - 異常系:メッセージ無し例外
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testCall_errorNullMessage() throws Exception {

        /* 準備 */
        final Path          root = Path.of("D:/diary");
        final Path          file = root.resolve("a.xlsx");
        final DiaryExcelDao dao  = Mockito.mock(DiaryExcelDao.class);
        Mockito.when(dao.readExcelFile(root, file)).thenThrow(new RuntimeException());

        final DiaryTypeFileSurveyTask testTarget
            = new DiaryTypeFileSurveyTask(dao, new DiaryTypeClassifyLogic(), root, file);

        /* テスト対象の実行 */
        final DiaryTypeFileSurveyOutcome testResult = testTarget.call();

        /* 検証の実施 */
        Assertions.assertFalse(testResult.isSuccess());
        Assertions.assertEquals("RuntimeException", testResult.getErrorMessage());

    }

}
