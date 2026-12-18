package kmg.sn.sn002.diary.presentation.controller;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import kmg.sn.sn002.diary.presentation.dto.DiaryTypeBaselineDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypeFileHintDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypeItemDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypesResponse;
import kmg.sn.sn002.diary.presentation.service.DiaryTypeService;

/**
 * {@link DiaryTypeController} のテスト
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@WebMvcTest(DiaryTypeController.class)
@SuppressWarnings({
    "nls",
})
public class DiaryTypeControllerTest {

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
    private DiaryTypeService diaryTypeService;

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryTypeControllerTest() {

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

}
