package kmg.sn.sn002.diary.presentation.dto;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import kmg.sn.sn002.diary.application.model.DiaryExcelDaySheetModel;
import kmg.sn.sn002.diary.application.model.DiaryExcelFileModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeBaselineModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeErrorModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeFileHintModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeFileSnapshotModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeGroupModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeSurveyModel;
import kmg.sn.sn002.diary.application.types.DaySheetNamingTypes;

/**
 * レスポンス／モデルのゲッターのテスト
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
public class DiaryTypesResponseTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryTypesResponseTest() {

        // 処理なし
    }

    /**
     * DTO / モデルのゲッターを一通り呼ぶ
     *
     * @since 0.1.0
     */
    @Test
    public void testGetters_normal() {

        /* 準備 */
        final DiaryTypeItemDto       item          = new DiaryTypeItemDto("T1", "Number", List.of("番号"), 1, 2010, 2011,
            Map.of("xlsx", 1), List.of("a.xlsx"));
        final DiaryTypeErrorDto      error         = new DiaryTypeErrorDto("e.xlsx", "msg");
        final DiaryTypeBaselineDto   baselineDto   = new DiaryTypeBaselineDto("2011年/a.xlsx", 2011, "T1");
        final DiaryTypesResponse     response      = new DiaryTypesResponse("D:/r", 1, 1, 1, List.of(item),
            List.of(error), baselineDto);
        final Path                   abs           = Path.of("D:/r/a.xlsx");
        final DiaryExcelFileModel    fileModel     = new DiaryExcelFileModel(abs, "a.xlsx", "xlsx", List.of("1"),
            List.of("番号"));
        final DiaryTypeGroupModel    group         = new DiaryTypeGroupModel("T1", DaySheetNamingTypes.NUMBER,
            List.of("番号"), 1, 2010, 2011, Map.of("xlsx", 1), List.of("a.xlsx"));
        final DiaryTypeBaselineModel baselineModel = new DiaryTypeBaselineModel("2011年/a.xlsx", 2011, "T1");
        final DiaryTypeSurveyModel   survey        = new DiaryTypeSurveyModel("D:/r", 1, List.of(group),
            List.of(new DiaryTypeErrorModel("e.xlsx", "msg")), baselineModel);

        /* 検証の実施 */
        Assertions.assertEquals("msg", error.getMessage());
        Assertions.assertEquals("e.xlsx", error.getPath());
        Assertions.assertTrue(error.getSheetNames().isEmpty());
        Assertions.assertTrue(item.getFileHints().isEmpty());
        final DiaryTypeFileHintDto hint = new DiaryTypeFileHintDto("a.xlsx", "ヘッダが基準と違う", "1", Integer.valueOf(1),
            Integer.valueOf(2), "開始");
        Assertions.assertEquals("a.xlsx", hint.getPath());
        Assertions.assertEquals("ヘッダが基準と違う", hint.getReason());
        Assertions.assertEquals("1", hint.getSheetName());
        Assertions.assertEquals(Integer.valueOf(1), hint.getRow());
        Assertions.assertEquals(Integer.valueOf(2), hint.getColumn());
        Assertions.assertEquals("開始", hint.getColumnLabel());
        final DiaryTypeErrorDto namedError = new DiaryTypeErrorDto("e.xlsx", "msg", List.of("7月"));
        Assertions.assertEquals(List.of("7月"), namedError.getSheetNames());
        Assertions.assertEquals("T1", item.getId());
        Assertions.assertEquals("Number", item.getDaySheetNaming());
        Assertions.assertEquals(List.of("番号"), item.getHeaders());
        Assertions.assertEquals(1, item.getFileCount());
        Assertions.assertEquals(Integer.valueOf(2010), item.getYearFrom());
        Assertions.assertEquals(Integer.valueOf(2011), item.getYearTo());
        Assertions.assertEquals(Map.of("xlsx", 1), item.getExtensions());
        Assertions.assertEquals(List.of("a.xlsx"), item.getSampleFiles());
        Assertions.assertEquals("D:/r", response.getRootDir());
        Assertions.assertEquals(1, response.getFileCount());
        Assertions.assertEquals(1, response.getTypeCount());
        Assertions.assertEquals(1, response.getErrorCount());
        Assertions.assertEquals(1, response.getTypes().size());
        Assertions.assertEquals(1, response.getErrors().size());
        Assertions.assertEquals("2011年/a.xlsx", response.getBaseline().getPath());
        Assertions.assertEquals(Integer.valueOf(2011), response.getBaseline().getYear());
        Assertions.assertEquals("T1", response.getBaseline().getTypeId());
        Assertions.assertFalse(response.isFromCache());
        Assertions.assertTrue(response.withFromCache(true).isFromCache());
        Assertions.assertEquals(abs, fileModel.getAbsolutePath());
        Assertions.assertEquals("a.xlsx", fileModel.getRelativePath());
        Assertions.assertEquals("xlsx", fileModel.getExtension());
        Assertions.assertEquals(List.of("1"), fileModel.getSheetNames());
        Assertions.assertEquals(List.of("番号"), fileModel.getRawHeaders());
        Assertions.assertFalse(fileModel.isSequenceFormulaMissing());
        Assertions.assertEquals(0, item.getSequenceFormulaMissingCount());
        Assertions.assertEquals(List.of(), item.getSequenceFormulaMissingFiles());
        Assertions.assertEquals(0, group.getSequenceFormulaMissingCount());
        Assertions.assertEquals(List.of(), group.getSequenceFormulaMissingFiles());
        Assertions.assertTrue(group.getFileHints().isEmpty());
        Assertions.assertTrue(fileModel.getDaySheets().isEmpty());
        Assertions.assertNull(fileModel.getSequenceFormulaMissingSheetName());
        Assertions.assertNull(fileModel.getSequenceFormulaMissingRow());
        Assertions.assertNull(fileModel.getSequenceFormulaMissingColumn());
        final DiaryTypeFileHintModel hintModel = new DiaryTypeFileHintModel("a.xlsx", "連番の数式が無い", "1",
            Integer.valueOf(2), Integer.valueOf(6), "連番");
        Assertions.assertEquals("a.xlsx", hintModel.getPath());
        Assertions.assertEquals("連番の数式が無い", hintModel.getReason());
        Assertions.assertEquals("1", hintModel.getSheetName());
        Assertions.assertEquals(Integer.valueOf(2), hintModel.getRow());
        Assertions.assertEquals(Integer.valueOf(6), hintModel.getColumn());
        Assertions.assertEquals("連番", hintModel.getColumnLabel());
        final DiaryTypeGroupModel hinted = new DiaryTypeGroupModel("T1", DaySheetNamingTypes.NUMBER, List.of("番号"), 1,
            2010, 2011, Map.of("xlsx", 1), List.of("a.xlsx"), 1, List.of("a.xlsx"), List.of(hintModel));
        Assertions.assertEquals(1, hinted.getFileHints().size());
        final DiaryExcelDaySheetModel daySheet = new DiaryExcelDaySheetModel("1", List.of("番号"),
            List.of(Integer.valueOf(1)));
        Assertions.assertEquals("1", daySheet.getSheetName());
        Assertions.assertEquals(List.of("番号"), daySheet.getRawHeaders());
        Assertions.assertEquals(List.of(Integer.valueOf(1)), daySheet.getHeaderColumns());
        final DiaryTypeFileSnapshotModel snapshot = new DiaryTypeFileSnapshotModel("a.xlsx", List.of("1"),
            List.of(daySheet), DaySheetNamingTypes.NUMBER, true, "1", Integer.valueOf(2), Integer.valueOf(6));
        Assertions.assertEquals("a.xlsx", snapshot.getRelativePath());
        Assertions.assertEquals(List.of("1"), snapshot.getSheetNames());
        Assertions.assertEquals(1, snapshot.getDaySheets().size());
        Assertions.assertEquals(DaySheetNamingTypes.NUMBER, snapshot.getNaming());
        Assertions.assertTrue(snapshot.isSequenceFormulaMissing());
        Assertions.assertEquals("1", snapshot.getSequenceFormulaMissingSheetName());
        Assertions.assertEquals(Integer.valueOf(2), snapshot.getSequenceFormulaMissingRow());
        Assertions.assertEquals(Integer.valueOf(6), snapshot.getSequenceFormulaMissingColumn());
        final DiaryTypeErrorModel namedErrorModel = new DiaryTypeErrorModel("e.xlsx", "msg", List.of("7月"));
        Assertions.assertEquals(List.of("7月"), namedErrorModel.getSheetNames());

        final DiaryTypeItemDto missingItem = new DiaryTypeItemDto("T1", "Number", List.of("番号"), 1, 2010, 2011,
            Map.of("xlsx", 1), List.of("a.xlsx"), 1, List.of("a.xlsx"));
        Assertions.assertEquals(1, missingItem.getSequenceFormulaMissingCount());
        Assertions.assertEquals(List.of("a.xlsx"), missingItem.getSequenceFormulaMissingFiles());
        Assertions.assertEquals("T1", group.getId());
        Assertions.assertEquals(DaySheetNamingTypes.NUMBER, group.getDaySheetNaming());
        Assertions.assertEquals(List.of("番号"), group.getHeaders());
        Assertions.assertEquals(1, group.getFileCount());
        Assertions.assertEquals(Integer.valueOf(2010), group.getYearFrom());
        Assertions.assertEquals(Integer.valueOf(2011), group.getYearTo());
        Assertions.assertEquals(Map.of("xlsx", 1), group.getExtensions());
        Assertions.assertEquals(List.of("a.xlsx"), group.getSampleFiles());
        Assertions.assertEquals("D:/r", survey.getRootDir());
        Assertions.assertEquals(1, survey.getFileCount());
        Assertions.assertEquals(1, survey.getTypeCount());
        Assertions.assertEquals(1, survey.getErrorCount());
        Assertions.assertEquals(1, survey.getTypes().size());
        Assertions.assertEquals(1, survey.getErrors().size());
        Assertions.assertEquals("2011年/a.xlsx", survey.getBaseline().getPath());
        Assertions.assertEquals(Integer.valueOf(2011), survey.getBaseline().getYear());
        Assertions.assertEquals("T1", survey.getBaseline().getTypeId());
        Assertions.assertEquals("2011年/a.xlsx", baselineDto.getPath());
        Assertions.assertEquals(Integer.valueOf(2011), baselineDto.getYear());
        Assertions.assertEquals("T1", baselineDto.getTypeId());
        Assertions.assertEquals("2011年/a.xlsx", baselineModel.getPath());
        Assertions.assertEquals(Integer.valueOf(2011), baselineModel.getYear());
        Assertions.assertEquals("T1", baselineModel.getTypeId());

    }

}
