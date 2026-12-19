package kmg.sn.sn002.diary.presentation.controller;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import kmg.sn.sn002.diary.presentation.dto.DiaryFormatAlignFileResultDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryFormatAlignResponse;
import kmg.sn.sn002.diary.presentation.dto.DiaryFormatBackupResponse;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypeBaselineDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypeFileHintDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypeItemDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypesResponse;
import kmg.sn.sn002.diary.presentation.service.DiaryFormatService;
import kmg.sn.sn002.diary.presentation.service.DiaryTypeService;

/**
 * {@link DiaryFormatController} のテスト
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@WebMvcTest(DiaryFormatController.class)
@SuppressWarnings({
    "nls",
})
public class DiaryFormatControllerTest {

    /**
     * MockMvc
     *
     * @since 0.1.0
     */
    @Autowired
    private MockMvc mockMvc;

    /**
     * タイプ洗い出しサービスのモック
     *
     * @since 0.1.0
     */
    @MockitoBean
    private DiaryTypeService diaryTypeService;

    /**
     * フォーマット揃えサービスのモック
     *
     * @since 0.1.0
     */
    @MockitoBean
    private DiaryFormatService diaryFormatService;

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryFormatControllerTest() {

        // 処理なし
    }

    /**
     * getTypes のテスト - 正常系
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   MockMvc 失敗
     */
    @Test
    public void testGetTypes_normal() throws Exception {

        /* 期待値の定義 */
        final int expectedStatus = 200;

        /* 準備 */
        final DiaryTypeFileHintDto hint     = new DiaryTypeFileHintDto("a.xlsx", "ヘッダが基準と違う", "1日", Integer.valueOf(1),
            Integer.valueOf(2), "開始");
        final DiaryTypeItemDto     item     = new DiaryTypeItemDto("T1", "NumberDay", List.of("番号"), 1, 2006, 2006,
            Map.of("xlsx", 1), List.of("a.xlsx"), 0, List.of(), List.of(hint));
        final DiaryTypeBaselineDto baseline = new DiaryTypeBaselineDto("2006年/a.xlsx", 2006, "T1");
        final DiaryTypesResponse   response = new DiaryTypesResponse("D:/diary", 1, 1, 0, List.of(item), List.of(),
            baseline);
        Mockito.when(this.diaryTypeService.getTypes(ArgumentMatchers.anyBoolean())).thenReturn(response);

        /* テスト対象の実行 */
        final MvcResult testResult = this.mockMvc.perform(MockMvcRequestBuilders.get("/api/diary/types")).andReturn();

        /* 検証の準備 */
        final int    actualStatus  = testResult.getResponse().getStatus();
        final String actualContent = testResult.getResponse().getContentAsString();

        /* 検証の実施 */
        Assertions.assertEquals(expectedStatus, actualStatus, "ステータスが一致しません");
        Assertions.assertTrue(actualContent.contains("\"typeCount\":1"), "typeCount がありません");
        Assertions.assertTrue(actualContent.contains("\"id\":\"T1\""), "タイプ ID がありません");
        Assertions.assertTrue(actualContent.contains("\"typeId\":\"T1\""), "基準タイプ ID がありません");
        Assertions.assertTrue(actualContent.contains("\"path\":\"2006年/a.xlsx\""), "基準パスがありません");
        Assertions.assertTrue(actualContent.contains("\"sequenceFormulaMissingCount\":0"), "連番数式欠落件数がありません");
        Assertions.assertTrue(actualContent.contains("\"fileHints\""), "確認位置がありません");
        Assertions.assertTrue(actualContent.contains("\"sheetName\":\"1日\""), "確認シートがありません");

    }

    /**
     * apply のテスト - 正常系
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   MockMvc 失敗
     */
    @Test
    public void testApply_normal() throws Exception {

        /* 期待値の定義 */
        final int expectedStatus = 200;

        /* 準備 */
        final DiaryFormatAlignFileResultDto fileResult = new DiaryFormatAlignFileResultDto("a.xlsx", "success", "ok");
        final DiaryFormatAlignResponse      response   = new DiaryFormatAlignResponse(false, List.of(fileResult), 0, 1,
            0, 0);
        Mockito.when(this.diaryFormatService.apply(ArgumentMatchers.any())).thenReturn(response);

        final String body = """
            {"paths":["a.xlsx"]}
            """;

        /* テスト対象の実行 */
        final MvcResult testResult = this.mockMvc.perform(MockMvcRequestBuilders.post("/api/diary/format/apply")
            .contentType(MediaType.APPLICATION_JSON).content(body)).andReturn();

        /* 検証の準備 */
        final int    actualStatus  = testResult.getResponse().getStatus();
        final String actualContent = testResult.getResponse().getContentAsString();

        /* 検証の実施 */
        Assertions.assertEquals(expectedStatus, actualStatus, "ステータスが一致しません");
        Assertions.assertTrue(actualContent.contains("\"successCount\":1"), "successCount がありません");
        Mockito.verify(this.diaryFormatService, Mockito.never()).plan(ArgumentMatchers.any());

    }

    /**
     * backup のテスト - 正常系
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   MockMvc 失敗
     */
    @Test
    public void testBackup_normal() throws Exception {

        /* 期待値の定義 */
        final int expectedStatus = 200;

        /* 準備 */
        final DiaryFormatBackupResponse response = new DiaryFormatBackupResponse("D:/diary_backup", null);
        Mockito.when(this.diaryFormatService.backup()).thenReturn(response);

        /* テスト対象の実行 */
        final MvcResult testResult
            = this.mockMvc.perform(MockMvcRequestBuilders.post("/api/diary/format/backup")).andReturn();

        /* 検証の準備 */
        final int    actualStatus  = testResult.getResponse().getStatus();
        final String actualContent = testResult.getResponse().getContentAsString();

        /* 検証の実施 */
        Assertions.assertEquals(expectedStatus, actualStatus, "ステータスが一致しません");
        Assertions.assertTrue(actualContent.contains("\"backupPath\":\"D:/diary_backup\""), "backupPath がありません");

    }

    /**
     * plan のテスト - 正常系
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   MockMvc 失敗
     */
    @Test
    public void testPlan_normal() throws Exception {

        /* 期待値の定義 */
        final int expectedStatus = 200;

        /* 準備 */
        final DiaryFormatAlignFileResultDto fileResult = new DiaryFormatAlignFileResultDto("a.xlsx", "planned", "ok");
        final DiaryFormatAlignResponse      response   = new DiaryFormatAlignResponse(true, List.of(fileResult), 1, 0,
            0, 0);
        Mockito.when(this.diaryFormatService.plan(ArgumentMatchers.any())).thenReturn(response);

        final String body = """
            {"paths":["a.xlsx"]}
            """;

        /* テスト対象の実行 */
        final MvcResult testResult = this.mockMvc.perform(MockMvcRequestBuilders.post("/api/diary/format/plan")
            .contentType(MediaType.APPLICATION_JSON).content(body)).andReturn();

        /* 検証の準備 */
        final int    actualStatus  = testResult.getResponse().getStatus();
        final String actualContent = testResult.getResponse().getContentAsString();

        /* 検証の実施 */
        Assertions.assertEquals(expectedStatus, actualStatus, "ステータスが一致しません");
        Assertions.assertTrue(actualContent.contains("\"plannedCount\":1"), "plannedCount がありません");
        Assertions.assertTrue(actualContent.contains("\"path\":\"a.xlsx\""), "path がありません");
        Mockito.verify(this.diaryFormatService, Mockito.never()).apply(ArgumentMatchers.any());

    }

}
