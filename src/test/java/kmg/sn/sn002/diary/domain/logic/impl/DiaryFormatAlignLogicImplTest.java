package kmg.sn.sn002.diary.domain.logic.impl;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import kmg.sn.sn002.diary.application.model.DiaryFormatAlignResultModel;
import kmg.sn.sn002.diary.domain.dto.DiaryFormatAlignFileResultDto;
import kmg.sn.sn002.diary.domain.repository.excel.dao.DiaryFormatExcelDao;

/**
 * {@link DiaryFormatAlignLogicImpl} のテスト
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
public class DiaryFormatAlignLogicImplTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryFormatAlignLogicImplTest() {

        // 処理なし
    }

    /**
     * align のテスト - 異常系:待ち受け中の割り込み
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testAlign_errorInterrupted() throws Exception {

        /* 準備 */
        Thread.interrupted();
        final Path                root    = Path.of("D:/diary");
        final CountDownLatch      started = new CountDownLatch(1);
        final DiaryFormatExcelDao dao     = Mockito.mock(DiaryFormatExcelDao.class);
        Mockito.when(dao.alignFile(root.resolve("a.xlsx"), "a.xlsx", List.of("番号"), List.of(), true)).thenAnswer(_ -> {

            started.countDown();
            Thread.sleep(60_000L);
            return new DiaryFormatAlignFileResultDto("a.xlsx", "planned", "ok");

        });
        Mockito.when(dao.alignFile(root.resolve("b.xlsx"), "b.xlsx", List.of("番号"), List.of(), true))
            .thenReturn(new DiaryFormatAlignFileResultDto("b.xlsx", "success", "done"));

        final DiaryFormatAlignLogicImpl testTarget  = new DiaryFormatAlignLogicImpl(dao);
        final Thread                    main        = Thread.currentThread();
        final Thread                    interrupter = new Thread(() -> {

                                                        try {

                                                            Assertions.assertTrue(started.await(5, TimeUnit.SECONDS));
                                                            main.interrupt();

                                                        } catch (final InterruptedException _) {

                                                            Thread.currentThread().interrupt();

                                                        }

                                                    });
        interrupter.start();

        /* テスト対象の実行 */
        final DiaryFormatAlignResultModel testResult
            = testTarget.align(root, List.of("a.xlsx", "b.xlsx"), List.of("番号"), List.of(), true, 1);
        interrupter.join(5000);

        /* 検証の実施 */
        Assertions.assertTrue(Thread.interrupted());
        Assertions.assertEquals(1, testResult.getFailedCount());
        Assertions.assertEquals("InterruptedException", testResult.getFileResults().get(0).getMessage());

    }

    /**
     * align のテスト - 異常系:タスクが Error を投げた場合
     *
     * @since 0.1.0
     */
    @Test
    public void testAlign_errorTaskError() {

        /* 準備 */
        final Path                root = Path.of("D:/diary");
        final DiaryFormatExcelDao dao  = Mockito.mock(DiaryFormatExcelDao.class);
        Mockito.when(dao.alignFile(root.resolve("a.xlsx"), "a.xlsx", List.of("番号"), List.of(), false)).thenAnswer(_ -> {

            throw new AssertionError("fatal");

        });

        final DiaryFormatAlignLogicImpl testTarget = new DiaryFormatAlignLogicImpl(dao);

        /* テスト対象の実行 */
        final DiaryFormatAlignResultModel testResult
            = testTarget.align(root, List.of("a.xlsx"), List.of("番号"), List.of(), false, 1);

        /* 検証の実施 */
        Assertions.assertEquals(1, testResult.getFailedCount());
        Assertions.assertEquals("fatal", testResult.getFileResults().get(0).getMessage());

    }

    /**
     * align のテスト - 異常系:メッセージ無しの Error
     *
     * @since 0.1.0
     */
    @Test
    public void testAlign_errorTaskErrorNullMessage() {

        /* 準備 */
        final Path                root = Path.of("D:/diary");
        final DiaryFormatExcelDao dao  = Mockito.mock(DiaryFormatExcelDao.class);
        Mockito.when(dao.alignFile(root.resolve("a.xlsx"), "a.xlsx", List.of("番号"), List.of(), false)).thenAnswer(_ -> {

            throw new AssertionError();

        });

        final DiaryFormatAlignLogicImpl testTarget = new DiaryFormatAlignLogicImpl(dao);

        /* テスト対象の実行 */
        final DiaryFormatAlignResultModel testResult
            = testTarget.align(root, List.of("a.xlsx"), List.of("番号"), List.of(), false, 1);

        /* 検証の実施 */
        Assertions.assertEquals(1, testResult.getFailedCount());
        Assertions.assertEquals("AssertionError", testResult.getFileResults().get(0).getMessage());

    }

    /**
     * align のテスト - 正常系:空パス
     *
     * @since 0.1.0
     */
    @Test
    public void testAlign_normalEmptyPaths() {

        /* 準備 */
        final DiaryFormatExcelDao       dao        = Mockito.mock(DiaryFormatExcelDao.class);
        final DiaryFormatAlignLogicImpl testTarget = new DiaryFormatAlignLogicImpl(dao);

        /* テスト対象の実行 */
        final DiaryFormatAlignResultModel testResult
            = testTarget.align(Path.of("D:/diary"), List.of(), List.of("番号"), List.of(), false, 1);

        /* 検証の実施 */
        Assertions.assertFalse(testResult.isDryRun());
        Assertions.assertEquals(0, testResult.getFileResults().size());
        Mockito.verifyNoInteractions(dao);

    }

    /**
     * align のテスト - 正常系:成功と失敗を集計
     *
     * @since 0.1.0
     */
    @Test
    public void testAlign_normalMixedResults() {

        /* 準備 */
        final Path                root = Path.of("D:/diary");
        final DiaryFormatExcelDao dao  = Mockito.mock(DiaryFormatExcelDao.class);
        Mockito.when(dao.alignFile(root.resolve("a.xlsx"), "a.xlsx", List.of("番号"), List.of(), true))
            .thenReturn(new DiaryFormatAlignFileResultDto("a.xlsx", "planned", "ok"));
        Mockito.when(dao.alignFile(root.resolve("b.xlsx"), "b.xlsx", List.of("番号"), List.of(), true))
            .thenReturn(new DiaryFormatAlignFileResultDto("b.xlsx", "failed", "ng"));
        Mockito.when(dao.alignFile(root.resolve("c.xlsx"), "c.xlsx", List.of("番号"), List.of(), true))
            .thenReturn(new DiaryFormatAlignFileResultDto("c.xlsx", "skipped", "skip"));
        Mockito.when(dao.alignFile(root.resolve("d.xlsx"), "d.xlsx", List.of("番号"), List.of(), true))
            .thenReturn(new DiaryFormatAlignFileResultDto("d.xlsx", "success", "done"));

        final DiaryFormatAlignLogicImpl testTarget = new DiaryFormatAlignLogicImpl(dao);

        /* テスト対象の実行 */
        final DiaryFormatAlignResultModel testResult = testTarget.align(root,
            List.of("a.xlsx", "b.xlsx", "c.xlsx", "d.xlsx"), List.of("番号"), List.of(), true, 1);

        /* 検証の実施 */
        Assertions.assertTrue(testResult.isDryRun());
        Assertions.assertNull(testResult.getBackupPath());
        Assertions.assertEquals(1, testResult.getPlannedCount());
        Assertions.assertEquals(1, testResult.getFailedCount());
        Assertions.assertEquals(1, testResult.getSkippedCount());
        Assertions.assertEquals(1, testResult.getSuccessCount());
        Assertions.assertEquals(4, testResult.getFileResults().size());
        Assertions.assertEquals("a.xlsx", testResult.getFileResults().get(0).getPath());
        Assertions.assertEquals("b.xlsx", testResult.getFileResults().get(1).getPath());
        Assertions.assertEquals("c.xlsx", testResult.getFileResults().get(2).getPath());
        Assertions.assertEquals("d.xlsx", testResult.getFileResults().get(3).getPath());

    }

    /**
     * align のテスト - 正常系:並列度 0 は 1 に丸める
     *
     * @since 0.1.0
     */
    @Test
    public void testAlign_normalParallelismZero() {

        /* 準備 */
        final Path                root = Path.of("D:/diary");
        final DiaryFormatExcelDao dao  = Mockito.mock(DiaryFormatExcelDao.class);
        Mockito.when(dao.alignFile(root.resolve("a.xlsx"), "a.xlsx", List.of("番号"), List.of(), true))
            .thenReturn(new DiaryFormatAlignFileResultDto("a.xlsx", "planned", "ok"));

        final DiaryFormatAlignLogicImpl testTarget = new DiaryFormatAlignLogicImpl(dao);

        /* テスト対象の実行 */
        final DiaryFormatAlignResultModel testResult
            = testTarget.align(root, List.of("a.xlsx"), List.of("番号"), List.of(), true, 0);

        /* 検証の実施 */
        Assertions.assertEquals(1, testResult.getPlannedCount());

    }

    /**
     * align のテスト - 正常系:並列度 2 でも入力順を保つ
     *
     * @since 0.1.0
     */
    @Test
    public void testAlign_normalParallelOrderPreserved() {

        /* 準備 */
        final Path                root = Path.of("D:/diary");
        final DiaryFormatExcelDao dao  = Mockito.mock(DiaryFormatExcelDao.class);
        Mockito.when(dao.alignFile(root.resolve("a.xlsx"), "a.xlsx", List.of("番号"), List.of(), true))
            .thenReturn(new DiaryFormatAlignFileResultDto("a.xlsx", "planned", "ok"));
        Mockito.when(dao.alignFile(root.resolve("b.xlsx"), "b.xlsx", List.of("番号"), List.of(), true))
            .thenReturn(new DiaryFormatAlignFileResultDto("b.xlsx", "success", "done"));

        final DiaryFormatAlignLogicImpl testTarget = new DiaryFormatAlignLogicImpl(dao);

        /* テスト対象の実行 */
        final DiaryFormatAlignResultModel testResult
            = testTarget.align(root, List.of("a.xlsx", "b.xlsx"), List.of("番号"), List.of(), true, 2);

        /* 検証の実施 */
        Assertions.assertEquals(2, testResult.getFileResults().size());
        Assertions.assertEquals("a.xlsx", testResult.getFileResults().get(0).getPath());
        Assertions.assertEquals("b.xlsx", testResult.getFileResults().get(1).getPath());
        Assertions.assertEquals(1, testResult.getPlannedCount());
        Assertions.assertEquals(1, testResult.getSuccessCount());

    }

    /**
     * backupRoot のテスト - 正常系
     *
     * @since 0.1.0
     *
     * @throws IOException
     *                     失敗
     */
    @Test
    public void testBackupRoot_normal() throws IOException {

        /* 準備 */
        final Path                root   = Path.of("D:/diary");
        final Path                backup = Path.of("D:/diary_backup");
        final DiaryFormatExcelDao dao    = Mockito.mock(DiaryFormatExcelDao.class);
        Mockito.when(dao.backupRoot(root)).thenReturn(backup);

        final DiaryFormatAlignLogicImpl testTarget = new DiaryFormatAlignLogicImpl(dao);

        /* テスト対象の実行 */
        final Path testResult = testTarget.backupRoot(root);

        /* 検証の実施 */
        Assertions.assertEquals(backup, testResult);

    }

    /**
     * readDaySheetColumnWidths のテスト - 正常系
     *
     * @since 0.1.0
     */
    @Test
    public void testReadDaySheetColumnWidths_normal() {

        /* 準備 */
        final Path                file = Path.of("D:/diary/base.xlsx");
        final DiaryFormatExcelDao dao  = Mockito.mock(DiaryFormatExcelDao.class);
        Mockito.when(dao.readDaySheetColumnWidths(file, 2)).thenReturn(List.of(1000, 2000));
        final DiaryFormatAlignLogicImpl testTarget = new DiaryFormatAlignLogicImpl(dao);

        /* テスト対象の実行 */
        final List<Integer> testResult = testTarget.readDaySheetColumnWidths(file, 2);

        /* 検証の実施 */
        Assertions.assertEquals(List.of(1000, 2000), testResult);
        Mockito.verify(dao, Mockito.times(1)).readDaySheetColumnWidths(file, 2);

    }

}
