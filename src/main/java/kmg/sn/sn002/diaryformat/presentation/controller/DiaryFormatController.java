package kmg.sn.sn002.diaryformat.presentation.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kmg.sn.sn002.diaryformat.presentation.dto.DiaryFormatAlignRequest;
import kmg.sn.sn002.diaryformat.presentation.dto.DiaryFormatAlignResponse;
import kmg.sn.sn002.diaryformat.presentation.service.DiaryFormatService;

/**
 * フォーマット揃えのコントローラ
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@RestController
@RequestMapping("/api/diary/format")
public class DiaryFormatController {

    /**
     * フォーマット揃えサービス
     *
     * @since 0.1.0
     */
    private final DiaryFormatService diaryFormatService;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param diaryFormatService
     *                           フォーマット揃えサービス
     */
    public DiaryFormatController(final DiaryFormatService diaryFormatService) {

        this.diaryFormatService = diaryFormatService;

    }

    /**
     * フォーマット揃えを実行する。
     *
     * @since 0.1.0
     *
     * @param request
     *                リクエスト
     *
     * @return レスポンス
     */
    @PostMapping("/align")
    public DiaryFormatAlignResponse align(@RequestBody final DiaryFormatAlignRequest request) {

        final DiaryFormatAlignResponse result = this.diaryFormatService.align(request);
        return result;

    }

}
