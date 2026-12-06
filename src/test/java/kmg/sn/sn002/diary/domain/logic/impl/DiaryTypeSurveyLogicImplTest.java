package kmg.sn.sn002.diary.domain.logic.impl;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import kmg.sn.sn002.diary.application.model.DiaryTypeBaselineModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeSurveyModel;
import kmg.sn.sn002.diary.domain.dto.DiaryExcelFileDto;
import kmg.sn.sn002.diary.domain.logic.DiaryTypeClassifyLogic;
import kmg.sn.sn002.diary.domain.repository.excel.dao.DiaryExcelDao;

/**
 * {@link DiaryTypeSurveyLogicImpl} のテスト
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
public class DiaryTypeSurveyLogicImplTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryTypeSurveyLogicImplTest() {

        // 処理なし
    }

    /**
     * survey のテスト - 異常系:一覧走査失敗
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testSurvey_errorListFailed() throws Exception {

        /* 準備 */
        final Path          root = Path.of("D:/diary");
        final DiaryExcelDao dao  = Mockito.mock(DiaryExcelDao.class);
        Mockito.when(dao.listExcelFiles(root)).thenThrow(new IOException("walk failed"));

        final DiaryTypeSurveyLogicImpl testTarget = new DiaryTypeSurveyLogicImpl(dao, new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryTypeSurveyModel testResult = testTarget.survey(root);

        /* 検証の実施 */
        Assertions.assertEquals(0, testResult.getFileCount());
        Assertions.assertEquals(1, testResult.getErrorCount());
        Assertions.assertNull(testResult.getBaseline());

    }

    /**
     * survey のテスト - 異常系:POI などの RuntimeException
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testSurvey_errorRuntimeException() throws Exception {

        /* 準備 */
        final Path          root = Path.of("D:/diary");
        final Path          bad  = root.resolve("z.xlsx");
        final DiaryExcelDao dao  = Mockito.mock(DiaryExcelDao.class);
        Mockito.when(dao.listExcelFiles(root)).thenReturn(List.of(bad));
        Mockito.when(dao.readExcelFile(root, bad)).thenThrow(new IllegalStateException("poi boom"));

        final DiaryTypeSurveyLogicImpl testTarget = new DiaryTypeSurveyLogicImpl(dao, new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryTypeSurveyModel testResult = testTarget.survey(root);

        /* 検証の実施 */
        Assertions.assertEquals(1, testResult.getFileCount());
        Assertions.assertEquals(1, testResult.getErrorCount());
        Assertions.assertEquals("poi boom", testResult.getErrors().get(0).getMessage());
        Assertions.assertNull(testResult.getBaseline());

    }

    /**
     * survey のテスト - 異常系:メッセージ無しの例外
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testSurvey_errorRuntimeExceptionNullMessage() throws Exception {

        /* 準備 */
        final Path          root = Path.of("D:/diary");
        final Path          bad  = root.resolve("z.xlsx");
        final DiaryExcelDao dao  = Mockito.mock(DiaryExcelDao.class);
        Mockito.when(dao.listExcelFiles(root)).thenReturn(List.of(bad));
        Mockito.when(dao.readExcelFile(root, bad)).thenThrow(new RuntimeException());

        final DiaryTypeSurveyLogicImpl testTarget = new DiaryTypeSurveyLogicImpl(dao, new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryTypeSurveyModel testResult = testTarget.survey(root);

        /* 検証の実施 */
        Assertions.assertEquals(1, testResult.getErrorCount());
        Assertions.assertEquals("RuntimeException", testResult.getErrors().get(0).getMessage());

    }

    /**
     * survey のテスト - 正常系:タイプ集計
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testSurvey_normalAggregate() throws Exception {

        /* 準備 */
        final Path          root  = Path.of("D:/diary");
        final Path          file1 = root.resolve("2006年/a.xlsx");
        final Path          file2 = root.resolve("2007年/b.xlsm");
        final DiaryExcelDao dao   = Mockito.mock(DiaryExcelDao.class);
        Mockito.when(dao.listExcelFiles(root)).thenReturn(List.of(file1, file2));
        Mockito.when(dao.readExcelFile(root, file1)).thenReturn(new DiaryExcelFileDto(file1, "2006年/a.xlsx", "xlsx",
            List.of("7月", "1日"), List.of("番号", "初め", "終わり", "内容", "0.5")));
        Mockito.when(dao.readExcelFile(root, file2)).thenReturn(new DiaryExcelFileDto(file2, "2007年/b.xlsm", "xlsm",
            List.of("7月", "1日"), List.of("番号", "初め", "終わり", "内容")));

        final DiaryTypeSurveyLogicImpl testTarget = new DiaryTypeSurveyLogicImpl(dao, new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryTypeSurveyModel testResult = testTarget.survey(root);

        /* 検証の実施 */
        Assertions.assertEquals(2, testResult.getFileCount());
        Assertions.assertEquals(1, testResult.getTypeCount());
        Assertions.assertEquals(0, testResult.getErrorCount());
        Assertions.assertEquals("T1", testResult.getTypes().get(0).getId());
        Assertions.assertEquals(2, testResult.getTypes().get(0).getFileCount());
        Assertions.assertEquals(Integer.valueOf(2006), testResult.getTypes().get(0).getYearFrom());
        Assertions.assertEquals(Integer.valueOf(2007), testResult.getTypes().get(0).getYearTo());
        Assertions.assertEquals(2, testResult.getTypes().get(0).getSampleFiles().size());

        final DiaryTypeBaselineModel baseline = testResult.getBaseline();
        Assertions.assertNotNull(baseline);
        Assertions.assertEquals("2007年/b.xlsm", baseline.getPath());
        Assertions.assertEquals(Integer.valueOf(2007), baseline.getYear());
        Assertions.assertEquals("T1", baseline.getTypeId());

    }

    /**
     * survey のテスト - 正常系:所属ファイル全件収集と年の更新
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testSurvey_normalAllFilesAndYears() throws Exception {

        /* 準備 */
        final Path          root  = Path.of("D:/diary");
        final DiaryExcelDao dao   = Mockito.mock(DiaryExcelDao.class);
        final List<Path>    files = List.of(root.resolve("2009年/1.xlsx"), root.resolve("2008年/2.xlsx"),
            root.resolve("2008年/3.xlsx"), root.resolve("2008年/4.xlsx"), root.resolve("2008年/5.xlsx"),
            root.resolve("2008年/6.xlsx"), root.resolve("no-year.xlsx"));
        Mockito.when(dao.listExcelFiles(root)).thenReturn(files);

        for (final Path file : files) {

            final String relative = root.relativize(file).toString().replace('\\', '/');
            Mockito.when(dao.readExcelFile(root, file))
                .thenReturn(new DiaryExcelFileDto(file, relative, "xlsx", List.of("1"), List.of("番号", "開始")));

        }

        final DiaryTypeSurveyLogicImpl testTarget = new DiaryTypeSurveyLogicImpl(dao, new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryTypeSurveyModel testResult = testTarget.survey(root);

        /* 検証の実施 */
        Assertions.assertEquals(1, testResult.getTypeCount());
        Assertions.assertEquals(7, testResult.getTypes().get(0).getSampleFiles().size());
        Assertions.assertEquals(Integer.valueOf(2008), testResult.getTypes().get(0).getYearFrom());
        Assertions.assertEquals(Integer.valueOf(2009), testResult.getTypes().get(0).getYearTo());
        Assertions.assertEquals(7, testResult.getTypes().get(0).getFileCount());

        final DiaryTypeBaselineModel baseline = testResult.getBaseline();
        Assertions.assertNotNull(baseline);
        Assertions.assertEquals("2009年/1.xlsx", baseline.getPath());
        Assertions.assertEquals(Integer.valueOf(2009), baseline.getYear());

    }

    /**
     * survey のテスト - 正常系:年無しより年付きを優先する
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testSurvey_normalBaselinePrefersYearOverNone() throws Exception {

        /* 準備 */
        final Path          root     = Path.of("D:/diary");
        final Path          noYear   = root.resolve("z.xlsx");
        final Path          withYear = root.resolve("2005年/a.xlsx");
        final DiaryExcelDao dao      = Mockito.mock(DiaryExcelDao.class);
        Mockito.when(dao.listExcelFiles(root)).thenReturn(List.of(noYear, withYear));
        Mockito.when(dao.readExcelFile(root, noYear))
            .thenReturn(new DiaryExcelFileDto(noYear, "z.xlsx", "xlsx", List.of("1"), List.of("番号")));
        Mockito.when(dao.readExcelFile(root, withYear))
            .thenReturn(new DiaryExcelFileDto(withYear, "2005年/a.xlsx", "xlsx", List.of("1"), List.of("番号", "開始")));

        final DiaryTypeSurveyLogicImpl testTarget = new DiaryTypeSurveyLogicImpl(dao, new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryTypeSurveyModel testResult = testTarget.survey(root);

        /* 検証の実施 */
        final DiaryTypeBaselineModel baseline = testResult.getBaseline();
        Assertions.assertNotNull(baseline);
        Assertions.assertEquals("2005年/a.xlsx", baseline.getPath());
        Assertions.assertEquals(Integer.valueOf(2005), baseline.getYear());

    }

    /**
     * survey のテスト - 正常系:同年で先のパスは基準を更新しない
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testSurvey_normalBaselineSameYearEarlierPathKept() throws Exception {

        /* 準備 */
        final Path          root  = Path.of("D:/diary");
        final Path          fileB = root.resolve("2010年/b.xlsx");
        final Path          fileA = root.resolve("2010年/a.xlsx");
        final DiaryExcelDao dao   = Mockito.mock(DiaryExcelDao.class);
        Mockito.when(dao.listExcelFiles(root)).thenReturn(List.of(fileB, fileA));
        Mockito.when(dao.readExcelFile(root, fileB))
            .thenReturn(new DiaryExcelFileDto(fileB, "2010年/b.xlsx", "xlsx", List.of("1"), List.of("番号", "開始")));
        Mockito.when(dao.readExcelFile(root, fileA))
            .thenReturn(new DiaryExcelFileDto(fileA, "2010年/a.xlsx", "xlsx", List.of("1"), List.of("番号", "開始", "メモ")));

        final DiaryTypeSurveyLogicImpl testTarget = new DiaryTypeSurveyLogicImpl(dao, new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryTypeSurveyModel testResult = testTarget.survey(root);

        /* 検証の実施 */
        final DiaryTypeBaselineModel baseline = testResult.getBaseline();
        Assertions.assertNotNull(baseline);
        Assertions.assertEquals("2010年/b.xlsx", baseline.getPath());
        Assertions.assertEquals("T1", baseline.getTypeId());

    }

    /**
     * survey のテスト - 正常系:同年はパス辞書順で後のものを基準にする
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testSurvey_normalBaselineSameYearLaterPath() throws Exception {

        /* 準備 */
        final Path          root  = Path.of("D:/diary");
        final Path          fileA = root.resolve("2010年/a.xlsx");
        final Path          fileB = root.resolve("2010年/b.xlsx");
        final DiaryExcelDao dao   = Mockito.mock(DiaryExcelDao.class);
        Mockito.when(dao.listExcelFiles(root)).thenReturn(List.of(fileA, fileB));
        Mockito.when(dao.readExcelFile(root, fileA))
            .thenReturn(new DiaryExcelFileDto(fileA, "2010年/a.xlsx", "xlsx", List.of("1"), List.of("番号", "開始")));
        Mockito.when(dao.readExcelFile(root, fileB))
            .thenReturn(new DiaryExcelFileDto(fileB, "2010年/b.xlsx", "xlsx", List.of("1"), List.of("番号", "開始", "メモ")));

        final DiaryTypeSurveyLogicImpl testTarget = new DiaryTypeSurveyLogicImpl(dao, new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryTypeSurveyModel testResult = testTarget.survey(root);

        /* 検証の実施 */
        Assertions.assertEquals(2, testResult.getTypeCount());
        final DiaryTypeBaselineModel baseline = testResult.getBaseline();
        Assertions.assertNotNull(baseline);
        Assertions.assertEquals("2010年/b.xlsx", baseline.getPath());
        Assertions.assertEquals(Integer.valueOf(2010), baseline.getYear());
        Assertions.assertEquals("T2", baseline.getTypeId());

    }

    /**
     * survey のテスト - 正常系:日シート無しと読取失敗
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testSurvey_normalErrors() throws Exception {

        /* 準備 */
        final Path          root  = Path.of("D:/diary");
        final Path          noDay = root.resolve("x.xlsx");
        final Path          bad   = root.resolve("y.xlsx");
        final DiaryExcelDao dao   = Mockito.mock(DiaryExcelDao.class);
        Mockito.when(dao.listExcelFiles(root)).thenReturn(List.of(noDay, bad));
        Mockito.when(dao.readExcelFile(root, noDay))
            .thenReturn(new DiaryExcelFileDto(noDay, "x.xlsx", "xlsx", List.of("7月", "リスト"), List.of()));
        Mockito.when(dao.readExcelFile(root, bad)).thenThrow(new IOException("broken"));

        final DiaryTypeSurveyLogicImpl testTarget = new DiaryTypeSurveyLogicImpl(dao, new DiaryTypeClassifyLogic());

        /* テスト対象の実行 */
        final DiaryTypeSurveyModel testResult = testTarget.survey(root);

        /* 検証の実施 */
        Assertions.assertEquals(2, testResult.getFileCount());
        Assertions.assertEquals(0, testResult.getTypeCount());
        Assertions.assertEquals(2, testResult.getErrorCount());
        Assertions.assertNull(testResult.getBaseline());

    }

}
