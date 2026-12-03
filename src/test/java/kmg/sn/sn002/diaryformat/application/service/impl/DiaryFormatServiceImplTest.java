package kmg.sn.sn002.diaryformat.application.service.impl;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import kmg.sn.sn002.diary.presentation.dto.DiaryTypeBaselineDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypeItemDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypesResponse;
import kmg.sn.sn002.diary.presentation.model.DiaryPropertiesModel;
import kmg.sn.sn002.diary.presentation.service.DiaryTypeService;
import kmg.sn.sn002.diaryformat.application.logic.DiaryFormatAlignLogic;
import kmg.sn.sn002.diaryformat.application.model.DiaryFormatAlignFileResultModel;
import kmg.sn.sn002.diaryformat.application.model.DiaryFormatAlignResultModel;
import kmg.sn.sn002.diaryformat.presentation.dto.DiaryFormatAlignRequest;

/**
 * {@link DiaryFormatServiceImpl} のテスト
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
public class DiaryFormatServiceImplTest {

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryFormatServiceImplTest() {

        // 処理なし
    }

    /**
     * align のテスト - 正常系:dry-run と基準ヘッダ解決
     *
     * @since 0.1.0
     */
    @Test
    public void testAlign_normalDryRun() {

        /* 準備 */
        final Path                   root       = Path.of("D:/diary");
        final DiaryPropertiesModel   properties = new DiaryPropertiesModel(root.toString());
        final DiaryTypeService       typeService = mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic  alignLogic  = mock(DiaryFormatAlignLogic.class);
        final DiaryTypeItemDto       baselineItem = new DiaryTypeItemDto("T0", "Number", List.of("番号", "開始"), 1,
            2010, 2010, java.util.Map.of("xlsx", 1), List.of("base.xlsx"));
        final DiaryTypesResponse     types       = new DiaryTypesResponse(root.toString(), 1, 1, 0, List.of(baselineItem),
            List.of(), new DiaryTypeBaselineDto("base.xlsx", 2010, "T0"));
when(typeService.getTypes()).thenReturn(types);

        final DiaryFormatAlignResultModel alignResult = new DiaryFormatAlignResultModel(true, null,
            List.of(new DiaryFormatAlignFileResultModel("a.xlsx", "planned", "ok")), 1, 0, 0, 0);
when(alignLogic.align(eq(root), eq(List.of("a.xlsx")), eq(List.of("番号", "開始")),
eq(true))).thenReturn(alignResult);

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);
        final DiaryFormatAlignRequest request   = new DiaryFormatAlignRequest(true, false, List.of("a.xlsx"), List.of());

        /* テスト対象の実行 */
        final var testResult = testTarget.align(request);

        /* 検証の実施 */
        Assertions.assertTrue(testResult.isDryRun());
        Assertions.assertEquals(1, testResult.getPlannedCount());
        Assertions.assertEquals("a.xlsx", testResult.getResults().get(0).getPath());
verify(typeService, never()).clearCache();

    }

    /**
     * align のテスト - 正常系:適用後にキャッシュ破棄
     *
     * @since 0.1.0
     */
    @Test
    public void testAlign_normalApplyClearsCache() {

        /* 準備 */
        final Path                  root        = Path.of("D:/diary");
        final DiaryPropertiesModel  properties  = new DiaryPropertiesModel(root.toString());
        final DiaryTypeService      typeService = mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic  = mock(DiaryFormatAlignLogic.class);
        final DiaryTypeItemDto      baselineItem = new DiaryTypeItemDto("T0", "Number", List.of("番号"), 1, 2010, 2010,
            java.util.Map.of("xlsx", 1), List.of("base.xlsx"));
        final DiaryTypesResponse    types        = new DiaryTypesResponse(root.toString(), 1, 1, 0, List.of(baselineItem),
            List.of(), new DiaryTypeBaselineDto("base.xlsx", 2010, "T0"));
when(typeService.getTypes()).thenReturn(types);

        final DiaryFormatAlignResultModel alignResult = new DiaryFormatAlignResultModel(false, null,
            List.of(new DiaryFormatAlignFileResultModel("a.xlsx", "success", "ok")), 0, 1, 0, 0);
when(alignLogic.align(any(), any(), any(), eq(false)))
            .thenReturn(alignResult);

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);
        final DiaryFormatAlignRequest request   = new DiaryFormatAlignRequest(false, false, List.of("a.xlsx"), List.of());

        /* テスト対象の実行 */
        testTarget.align(request);

        /* 検証の実施 */
verify(typeService, times(1)).clearCache();

    }

    /**
     * align のテスト - 準正常系:ルート未設定
     *
     * @since 0.1.0
     */
    @Test
    public void testAlign_semiRootUnset() {

        /* 準備 */
        final DiaryPropertiesModel  properties  = new DiaryPropertiesModel("");
        final DiaryTypeService      typeService = mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic  = mock(DiaryFormatAlignLogic.class);
        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);

        /* テスト対象の実行 */
        final var testResult = testTarget.align(new DiaryFormatAlignRequest(true, false, List.of("a.xlsx"), List.of()));

        /* 検証の実施 */
        Assertions.assertEquals(1, testResult.getFailedCount());
verifyNoInteractions(alignLogic);

    }

    /**
     * align のテスト - 正常系:バックアップ後に揃え
     *
     * @since 0.1.0
     *
     * @throws IOException
     *                     失敗
     */
    @Test
    public void testAlign_normalBackupThenAlign() throws IOException {

        /* 準備 */
        final Path                  root        = Path.of("D:/diary");
        final DiaryPropertiesModel  properties  = new DiaryPropertiesModel(root.toString());
        final DiaryTypeService      typeService = mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic  = mock(DiaryFormatAlignLogic.class);
        final DiaryTypeItemDto      baselineItem = new DiaryTypeItemDto("T0", "Number", List.of("番号"), 1, 2010, 2010,
            java.util.Map.of("xlsx", 1), List.of("base.xlsx"));
        final DiaryTypesResponse    types        = new DiaryTypesResponse(root.toString(), 1, 1, 0, List.of(baselineItem),
            List.of(), new DiaryTypeBaselineDto("base.xlsx", 2010, "T0"));
when(typeService.getTypes()).thenReturn(types);

        final Path backupDest = Path.of("D:/diary_backup");
when(alignLogic.backupRoot(root)).thenReturn(backupDest);
        final DiaryFormatAlignResultModel alignResult = new DiaryFormatAlignResultModel(true, null,
            List.of(new DiaryFormatAlignFileResultModel("a.xlsx", "planned", "ok")), 1, 0, 0, 0);
when(alignLogic.align(eq(root), eq(List.of("a.xlsx")), eq(List.of("番号")),
eq(true))).thenReturn(alignResult);

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);
        final DiaryFormatAlignRequest request   = new DiaryFormatAlignRequest(true, true, List.of("a.xlsx"), List.of());

        /* テスト対象の実行 */
        final var testResult = testTarget.align(request);

        /* 検証の実施 */
        Assertions.assertEquals(backupDest.toString(), testResult.getBackupPath());
verify(alignLogic, times(1)).backupRoot(root);

    }

    /**
     * align のテスト - 準正常系:バックアップ失敗
     *
     * @since 0.1.0
     *
     * @throws IOException
     *                     失敗
     */
    @Test
    public void testAlign_semiBackupFails() throws IOException {

        /* 準備 */
        final Path                  root        = Path.of("D:/diary");
        final DiaryPropertiesModel  properties  = new DiaryPropertiesModel(root.toString());
        final DiaryTypeService      typeService = mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic  = mock(DiaryFormatAlignLogic.class);
when(alignLogic.backupRoot(root)).thenThrow(new IOException("backup ng"));

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);
        final DiaryFormatAlignRequest request   = new DiaryFormatAlignRequest(true, true, List.of("a.xlsx"), List.of());

        /* テスト対象の実行 */
        final var testResult = testTarget.align(request);

        /* 検証の実施 */
        Assertions.assertEquals(1, testResult.getFailedCount());
        Assertions.assertNull(testResult.getBackupPath());
verify(alignLogic, never()).align(any(), any(), any(), anyBoolean());

    }

    /**
     * align のテスト - 正常系:タイプ ID からパス展開
     *
     * @since 0.1.0
     */
    @Test
    public void testAlign_normalTypeIdsExpandPaths() {

        /* 準備 */
        final Path                  root        = Path.of("D:/diary");
        final DiaryPropertiesModel  properties  = new DiaryPropertiesModel(root.toString());
        final DiaryTypeService      typeService = mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic  = mock(DiaryFormatAlignLogic.class);
        final DiaryTypeItemDto      item        = new DiaryTypeItemDto("T1", "Other", List.of("開始"), 1, 2020, 2020,
            java.util.Map.of("xlsx", 1), List.of("s1.xlsx", "s2.xlsx"));
        final DiaryTypeItemDto      baselineItem = new DiaryTypeItemDto("T0", "Base", List.of("番号"), 1, 2010, 2010,
            java.util.Map.of("xlsx", 1), List.of("base.xlsx"));
        final DiaryTypesResponse    types        = new DiaryTypesResponse(root.toString(), 2, 2, 0, List.of(baselineItem, item),
            List.of(), new DiaryTypeBaselineDto("base.xlsx", 2010, "T0"));
when(typeService.getTypes()).thenReturn(types);

        final DiaryFormatAlignResultModel alignResult = new DiaryFormatAlignResultModel(true, null, List.of(), 0, 0, 0, 0);
when(alignLogic.align(eq(root), eq(List.of("s1.xlsx", "s2.xlsx")), eq(List.of("番号")),
eq(true))).thenReturn(alignResult);

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);
        final DiaryFormatAlignRequest request   = new DiaryFormatAlignRequest(true, false, List.of(), List.of("T1"));

        /* テスト対象の実行 */
        testTarget.align(request);

        /* 検証の実施 */
verify(alignLogic).align(eq(root), eq(List.of("s1.xlsx", "s2.xlsx")), any(),
eq(true));

    }

    /**
     * align のテスト - 準正常系:基準タイプなし
     *
     * @since 0.1.0
     */
    @Test
    public void testAlign_semiNoBaseline() {

        /* 準備 */
        final Path                  root        = Path.of("D:/diary");
        final DiaryPropertiesModel  properties  = new DiaryPropertiesModel(root.toString());
        final DiaryTypeService      typeService = mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic  = mock(DiaryFormatAlignLogic.class);
        final DiaryTypesResponse    types        = new DiaryTypesResponse(root.toString(), 0, 0, 0, List.of(), List.of(),
            null);
when(typeService.getTypes()).thenReturn(types);

        final DiaryFormatAlignResultModel alignResult = new DiaryFormatAlignResultModel(true, null, List.of(), 0, 0, 0, 0);
        final List<String> emptyHeaders = Collections.emptyList();
when(alignLogic.align(eq(root), eq(List.of("a.xlsx")), eq(emptyHeaders),
eq(true))).thenReturn(alignResult);

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);

        /* テスト対象の実行 */
        testTarget.align(new DiaryFormatAlignRequest(true, false, List.of("a.xlsx"), List.of()));

        /* 検証の実施 */
verify(alignLogic).align(eq(root), eq(List.of("a.xlsx")), eq(emptyHeaders),
eq(true));

    }

    /**
     * align のテスト - 準正常系:基準 ID が一覧に無い
     *
     * @since 0.1.0
     */
    @Test
    public void testAlign_semiBaselineTypeMissing() {

        /* 準備 */
        final Path                  root        = Path.of("D:/diary");
        final DiaryPropertiesModel  properties  = new DiaryPropertiesModel(root.toString());
        final DiaryTypeService      typeService = mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic  = mock(DiaryFormatAlignLogic.class);
        final DiaryTypesResponse    types        = new DiaryTypesResponse(root.toString(), 0, 0, 0, List.of(), List.of(),
            new DiaryTypeBaselineDto("base.xlsx", 2010, "MISSING"));
when(typeService.getTypes()).thenReturn(types);

        final DiaryFormatAlignResultModel alignResult = new DiaryFormatAlignResultModel(true, null, List.of(), 0, 0, 0, 0);
        final List<String> emptyHeaders = Collections.emptyList();
when(alignLogic.align(any(), any(), eq(emptyHeaders), anyBoolean()))
            .thenReturn(alignResult);

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);

        /* テスト対象の実行 */
        testTarget.align(new DiaryFormatAlignRequest(true, false, List.of("a.xlsx"), List.of()));

        /* 検証の実施 */
verify(alignLogic).align(any(), any(), eq(emptyHeaders), eq(true));

    }

    /**
     * align のテスト - 正常系:基準タイプが2番目
     *
     * @since 0.1.0
     */
    @Test
    public void testAlign_normalBaselineOnSecondType() {

        /* 準備 */
        final Path                  root         = Path.of("D:/diary");
        final DiaryPropertiesModel  properties   = new DiaryPropertiesModel(root.toString());
        final DiaryTypeService      typeService  = mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic   = mock(DiaryFormatAlignLogic.class);
        final DiaryTypeItemDto      other        = new DiaryTypeItemDto("T0", "Other", List.of("番号"), 1, 2010, 2010,
            java.util.Map.of("xlsx", 1), List.of("other.xlsx"));
        final DiaryTypeItemDto      baselineItem = new DiaryTypeItemDto("T1", "Base", List.of("開始"), 2, 2020, 2020,
            java.util.Map.of("xlsx", 1), List.of("base.xlsx"));
        final DiaryTypesResponse    types        = new DiaryTypesResponse(root.toString(), 2, 2, 0, List.of(other, baselineItem),
            List.of(), new DiaryTypeBaselineDto("base.xlsx", 2020, "T1"));
        when(typeService.getTypes()).thenReturn(types);

        final DiaryFormatAlignResultModel alignResult = new DiaryFormatAlignResultModel(true, null, List.of(), 0, 0, 0, 0);
        when(alignLogic.align(eq(root), eq(List.of("a.xlsx")), eq(List.of("開始")), eq(true))).thenReturn(alignResult);

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);
        testTarget.align(new DiaryFormatAlignRequest(true, false, List.of("a.xlsx"), List.of()));

        verify(alignLogic).align(eq(root), eq(List.of("a.xlsx")), eq(List.of("開始")), eq(true));

    }

    /**
     * align のテスト - 準正常系:未知タイプ ID
     *
     * @since 0.1.0
     */
    @Test
    public void testAlign_semiUnknownTypeId() {

        /* 準備 */
        final Path                  root        = Path.of("D:/diary");
        final DiaryPropertiesModel  properties  = new DiaryPropertiesModel(root.toString());
        final DiaryTypeService      typeService = mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic  = mock(DiaryFormatAlignLogic.class);
        final DiaryTypeItemDto      item        = new DiaryTypeItemDto("T0", "Base", List.of("番号"), 1, 2010, 2010,
            java.util.Map.of("xlsx", 1), List.of("base.xlsx"));
        final DiaryTypesResponse    types        = new DiaryTypesResponse(root.toString(), 1, 1, 0, List.of(item), List.of(),
            new DiaryTypeBaselineDto("base.xlsx", 2010, "T0"));
when(typeService.getTypes()).thenReturn(types);

        final DiaryFormatAlignResultModel alignResult = new DiaryFormatAlignResultModel(true, null, List.of(), 0, 0, 0, 0);
        final List<String> emptyPaths = Collections.emptyList();
when(alignLogic.align(eq(root), eq(emptyPaths), any(), eq(true)))
            .thenReturn(alignResult);

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);

        /* テスト対象の実行 */
        testTarget.align(new DiaryFormatAlignRequest(true, false, List.of(), List.of("UNKNOWN")));

        /* 検証の実施 */
verify(alignLogic).align(eq(root), eq(emptyPaths), any(), eq(true));

    }

    /**
     * align のテスト - 準正常系:null ルート
     *
     * @since 0.1.0
     */
    @Test
    public void testAlign_semiNullRoot() {

        /* 準備 */
        final DiaryPropertiesModel  properties  = new DiaryPropertiesModel(null);
        final DiaryTypeService      typeService = mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic  = mock(DiaryFormatAlignLogic.class);
        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);

        /* テスト対象の実行 */
        final var testResult = testTarget.align(new DiaryFormatAlignRequest(true, false, List.of(), List.of()));

        /* 検証の実施 */
        Assertions.assertEquals(1, testResult.getFailedCount());
verifyNoInteractions(alignLogic);

    }

}