package kmg.sn.sn002.diary.presentation.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kmg.sn.sn002.diary.presentation.dto.DiaryFormatAlignRequest;
import kmg.sn.sn002.diary.presentation.dto.DiaryFormatAlignResponse;
import kmg.sn.sn002.diary.presentation.dto.DiaryFormatBackupResponse;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypesResponse;
import kmg.sn.sn002.diary.presentation.service.DiaryFormatService;
import kmg.sn.sn002.diary.presentation.service.DiaryTypeService;

/**
 * フォーマット揃え画面のコントローラ
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@RestController
@RequestMapping("/api/diary")
public class DiaryFormatController {

    /**
     * タイプ洗い出しサービス
     *
     * @since 0.1.0
     */
    private final DiaryTypeService diaryTypeService;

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
     * @param diaryTypeService
     *                           タイプ洗い出しサービス
     * @param diaryFormatService
     *                           フォーマット揃えサービス
     */
    public DiaryFormatController(final DiaryTypeService diaryTypeService,
        final DiaryFormatService diaryFormatService) {

        this.diaryTypeService = diaryTypeService;
        this.diaryFormatService = diaryFormatService;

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
    public DiaryTypesResponse getTypes(@RequestParam(name = "refresh", defaultValue = "false") final boolean refresh) {

        final DiaryTypesResponse result = this.diaryTypeService.getTypes(refresh);
        return result;

    }

    /**
     * フォーマット揃えの予定を返す。原本は書き換えない。
     *
     * @since 0.1.0
     *
     * @param request
     *                リクエスト
     *
     * @return レスポンス
     */
    @PostMapping("/format/plan")
    public DiaryFormatAlignResponse plan(@RequestBody final DiaryFormatAlignRequest request) {

        final DiaryFormatAlignResponse result = this.diaryFormatService.plan(request);
        return result;

    }

    /**
     * ルート一式をバックアップする。
     *
     * @since 0.1.0
     *
     * @return レスポンス
     */
    @PostMapping("/format/backup")
    public DiaryFormatBackupResponse backup() {

        final DiaryFormatBackupResponse result = this.diaryFormatService.backup();
        return result;

    }

    /**
     * フォーマット揃えを原本へ適用する。
     *
     * @since 0.1.0
     *
     * @param request
     *                リクエスト
     *
     * @return レスポンス
     */
    @PostMapping("/format/apply")
    public DiaryFormatAlignResponse apply(@RequestBody final DiaryFormatAlignRequest request) {

        final DiaryFormatAlignResponse result = this.diaryFormatService.apply(request);
        return result;

    }

}
