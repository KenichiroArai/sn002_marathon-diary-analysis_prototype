package kmg.sn.sn002.diary.presentation.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kmg.sn.sn002.diary.presentation.dto.DiaryTypesResponse;
import kmg.sn.sn002.diary.presentation.service.DiaryTypeService;

/**
 * フォーマットタイプ洗い出しのコントローラ
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@RestController
@RequestMapping("/api/diary")
public class DiaryTypeController {

    /**
     * タイプ洗い出しサービス
     *
     * @since 0.1.0
     */
    private final DiaryTypeService diaryTypeService;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param diaryTypeService
     *                         タイプ洗い出しサービス
     */
    public DiaryTypeController(final DiaryTypeService diaryTypeService) {

        this.diaryTypeService = diaryTypeService;

    }

    /**
     * タイプ洗い出し結果を返す。
     *
     * @since 0.1.0
     *
     * @param refresh
     *                キャッシュを捨てて再走査するか
     *
     * @return レスポンス
     */
    @GetMapping("/types")
    public DiaryTypesResponse getTypes(
        @RequestParam(name = "refresh", defaultValue = "false") final boolean refresh) {

        final DiaryTypesResponse result = this.diaryTypeService.getTypes(refresh);
        return result;

    }

}
