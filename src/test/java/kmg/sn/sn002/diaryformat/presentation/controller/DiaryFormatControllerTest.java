package kmg.sn.sn002.diaryformat.presentation.controller;

import java.util.List;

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

import kmg.sn.sn002.diaryformat.presentation.dto.DiaryFormatAlignFileResultDto;
import kmg.sn.sn002.diaryformat.presentation.dto.DiaryFormatAlignResponse;
import kmg.sn.sn002.diaryformat.presentation.service.DiaryFormatService;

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
     * サービスのモック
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
     * align のテスト - 正常系
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   MockMvc 失敗
     */
    @Test
    public void testAlign_normal() throws Exception {

        /* 期待値の定義 */
        final int expectedStatus = 200;

        /* 準備 */
        final DiaryFormatAlignFileResultDto fileResult = new DiaryFormatAlignFileResultDto("a.xlsx", "planned", "ok");
        final DiaryFormatAlignResponse      response   = new DiaryFormatAlignResponse(true, null, List.of(fileResult), 1,
            0, 0, 0);
        Mockito.when(this.diaryFormatService.align(ArgumentMatchers.any())).thenReturn(response);

        final String body = """
            {"dryRun":true,"backup":false,"paths":["a.xlsx"],"typeIds":[]}
            """;

        /* テスト対象の実行 */
        final MvcResult testResult = this.mockMvc
            .perform(MockMvcRequestBuilders.post("/api/diary/format/align").contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andReturn();

        /* 検証の準備 */
        final int    actualStatus  = testResult.getResponse().getStatus();
        final String actualContent = testResult.getResponse().getContentAsString();

        /* 検証の実施 */
        Assertions.assertEquals(expectedStatus, actualStatus, "ステータスが一致しません");
        Assertions.assertTrue(actualContent.contains("\"plannedCount\":1"), "plannedCount がありません");
        Assertions.assertTrue(actualContent.contains("\"path\":\"a.xlsx\""), "path がありません");

    }

}