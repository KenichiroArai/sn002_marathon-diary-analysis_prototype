package kmg.sn.sn002.diaryformat.repository.excel.dto;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link DiaryFormatCanonicalStylesDto} のテスト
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
public class DiaryFormatCanonicalStylesDtoTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryFormatCanonicalStylesDtoTest() {

        // 処理なし
    }

    /**
     * ゲッターのテスト - 正常系
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testGetters_normal() throws Exception {

        /* 準備 */
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            final CellStyle                     header          = workbook.createCellStyle();
            final CellStyle                     headerTotalTime = workbook.createCellStyle();
            final CellStyle                     dataLeft        = workbook.createCellStyle();
            final CellStyle                     dataCenter      = workbook.createCellStyle();
            final CellStyle                     dataCenterTime  = workbook.createCellStyle();
            final DiaryFormatCanonicalStylesDto testTarget      = new DiaryFormatCanonicalStylesDto(header,
                headerTotalTime, dataLeft, dataCenter, dataCenterTime);

            /* 検証の実施 */
            Assertions.assertSame(header, testTarget.getHeader());
            Assertions.assertSame(headerTotalTime, testTarget.getHeaderTotalTime());
            Assertions.assertSame(dataLeft, testTarget.getDataLeft());
            Assertions.assertSame(dataCenter, testTarget.getDataCenter());
            Assertions.assertSame(dataCenterTime, testTarget.getDataCenterTime());

        }

    }

}
