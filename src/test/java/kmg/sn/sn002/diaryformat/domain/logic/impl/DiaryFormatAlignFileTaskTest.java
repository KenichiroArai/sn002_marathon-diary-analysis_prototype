package kmg.sn.sn002.diaryformat.domain.logic.impl;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import kmg.sn.sn002.diaryformat.application.model.DiaryFormatAlignFileResultModel;
import kmg.sn.sn002.diaryformat.domain.dto.DiaryFormatAlignFileResultDto;
import kmg.sn.sn002.diaryformat.domain.repository.excel.dao.DiaryFormatExcelDao;

/**
 * {@link DiaryFormatAlignFileTask} のテスト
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
public class DiaryFormatAlignFileTaskTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryFormatAlignFileTaskTest() {

        // 処理なし
    }

    /**
     * call のテスト - 正常系
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testCall_normal() throws Exception {

        /* 準備 */
        final Path                root         = Path.of("D:/diary");
        final Path                absolutePath = root.resolve("a.xlsx");
        final DiaryFormatExcelDao dao          = Mockito.mock(DiaryFormatExcelDao.class);
        Mockito.when(dao.alignFile(absolutePath, "a.xlsx", List.of("番号"), List.of(10), true))
            .thenReturn(new DiaryFormatAlignFileResultDto("a.xlsx", "planned", "ok"));

        final DiaryFormatAlignFileTask testTarget
            = new DiaryFormatAlignFileTask(dao, absolutePath, "a.xlsx", List.of("番号"), List.of(10), true);

        /* テスト対象の実行 */
        final DiaryFormatAlignFileResultModel testResult = testTarget.call();

        /* 検証の実施 */
        Assertions.assertEquals("a.xlsx", testResult.getPath());
        Assertions.assertEquals("planned", testResult.getStatus());
        Assertions.assertEquals("ok", testResult.getMessage());

    }

}
