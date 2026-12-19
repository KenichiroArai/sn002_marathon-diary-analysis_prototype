package kmg.sn.sn002.diary.application.service.impl;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import kmg.sn.sn002.diary.application.logic.DiaryFormatAlignLogic;
import kmg.sn.sn002.diary.application.model.DiaryFormatAlignFileResultModel;
import kmg.sn.sn002.diary.application.model.DiaryFormatAlignResultModel;
import kmg.sn.sn002.diary.presentation.dto.DiaryFormatAlignRequest;
import kmg.sn.sn002.diary.presentation.dto.DiaryFormatBackupResponse;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypeBaselineDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypeItemDto;
import kmg.sn.sn002.diary.presentation.dto.DiaryTypesResponse;
import kmg.sn.sn002.diary.presentation.model.DiaryPropertiesModel;
import kmg.sn.sn002.diary.presentation.service.DiaryTypeService;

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
     * apply のテスト - 正常系:適用後にキャッシュ破棄
     *
     * @since 0.1.0
     *
     * @throws IOException
     *                     失敗
     */
    @Test
    public void testApply_normalClearsCache() throws IOException {

        /* 準備 */
        final Path                  root         = Path.of("D:/diary");
        final DiaryPropertiesModel  properties   = new DiaryPropertiesModel(root.toString(), 0);
        final DiaryTypeService      typeService  = Mockito.mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic   = Mockito.mock(DiaryFormatAlignLogic.class);
        final DiaryTypeItemDto      baselineItem = new DiaryTypeItemDto("T0", "Number", List.of("番号"), 1, 2010, 2010,
            java.util.Map.of("xlsx", 1), List.of("base.xlsx"));
        final DiaryTypesResponse    types        = new DiaryTypesResponse(root.toString(), 1, 1, 0,
            List.of(baselineItem), List.of(), new DiaryTypeBaselineDto("base.xlsx", 2010, "T0"));
        Mockito.when(typeService.getTypes()).thenReturn(types);
        Mockito.when(alignLogic.readDaySheetColumnWidths(ArgumentMatchers.any(), ArgumentMatchers.anyInt()))
            .thenReturn(List.of());

        final DiaryFormatAlignResultModel alignResult = new DiaryFormatAlignResultModel(false, null,
            List.of(new DiaryFormatAlignFileResultModel("a.xlsx", "success", "ok")), 0, 1, 0, 0);
        Mockito.when(alignLogic.align(ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(),
            ArgumentMatchers.any(), ArgumentMatchers.eq(false), ArgumentMatchers.anyInt())).thenReturn(alignResult);

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);

        /* テスト対象の実行 */
        final var testResult = testTarget.apply(new DiaryFormatAlignRequest(List.of("a.xlsx")));

        /* 検証の実施 */
        Assertions.assertFalse(testResult.isDryRun());
        Assertions.assertEquals(1, testResult.getSuccessCount());
        Mockito.verify(typeService, Mockito.times(1)).clearCache();
        Mockito.verify(alignLogic, Mockito.never()).backupRoot(ArgumentMatchers.any());

    }

    /**
     * apply のテスト - 準正常系:ルート未設定
     *
     * @since 0.1.0
     */
    @Test
    public void testApply_semiRootUnset() {

        /* 準備 */
        final DiaryPropertiesModel   properties  = new DiaryPropertiesModel("", 0);
        final DiaryTypeService       typeService = Mockito.mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic  alignLogic  = Mockito.mock(DiaryFormatAlignLogic.class);
        final DiaryFormatServiceImpl testTarget  = new DiaryFormatServiceImpl(properties, typeService, alignLogic);

        /* テスト対象の実行 */
        final var testResult = testTarget.apply(new DiaryFormatAlignRequest(List.of("a.xlsx")));

        /* 検証の実施 */
        Assertions.assertEquals(1, testResult.getFailedCount());
        Mockito.verifyNoInteractions(alignLogic);
        Mockito.verify(typeService, Mockito.never()).clearCache();

    }

    /**
     * backup のテスト - 正常系
     *
     * @since 0.1.0
     *
     * @throws IOException
     *                     失敗
     */
    @Test
    public void testBackup_normal() throws IOException {

        /* 準備 */
        final Path                  root        = Path.of("D:/diary");
        final DiaryPropertiesModel  properties  = new DiaryPropertiesModel(root.toString(), 0);
        final DiaryTypeService      typeService = Mockito.mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic  = Mockito.mock(DiaryFormatAlignLogic.class);
        final Path                  backupDest  = Path.of("D:/diary_backup");
        Mockito.when(alignLogic.backupRoot(root)).thenReturn(backupDest);

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);

        /* テスト対象の実行 */
        final DiaryFormatBackupResponse testResult = testTarget.backup();

        /* 検証の実施 */
        Assertions.assertEquals(backupDest.toString(), testResult.getBackupPath());
        Assertions.assertNull(testResult.getMessage());
        Mockito.verify(alignLogic, Mockito.times(1)).backupRoot(root);
        Mockito.verify(alignLogic, Mockito.never()).align(ArgumentMatchers.any(), ArgumentMatchers.any(),
            ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.anyBoolean(), ArgumentMatchers.anyInt());

    }

    /**
     * backup のテスト - 準正常系:バックアップ失敗
     *
     * @since 0.1.0
     *
     * @throws IOException
     *                     失敗
     */
    @Test
    public void testBackup_semiFails() throws IOException {

        /* 準備 */
        final Path                  root        = Path.of("D:/diary");
        final DiaryPropertiesModel  properties  = new DiaryPropertiesModel(root.toString(), 0);
        final DiaryTypeService      typeService = Mockito.mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic  = Mockito.mock(DiaryFormatAlignLogic.class);
        Mockito.when(alignLogic.backupRoot(root)).thenThrow(new IOException("backup ng"));

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);

        /* テスト対象の実行 */
        final DiaryFormatBackupResponse testResult = testTarget.backup();

        /* 検証の実施 */
        Assertions.assertNull(testResult.getBackupPath());
        Assertions.assertEquals("backup ng", testResult.getMessage());

    }

    /**
     * backup のテスト - 準正常系:ルート未設定
     *
     * @since 0.1.0
     */
    @Test
    public void testBackup_semiRootUnset() {

        /* 準備 */
        final DiaryPropertiesModel   properties  = new DiaryPropertiesModel(null, 0);
        final DiaryTypeService       typeService = Mockito.mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic  alignLogic  = Mockito.mock(DiaryFormatAlignLogic.class);
        final DiaryFormatServiceImpl testTarget  = new DiaryFormatServiceImpl(properties, typeService, alignLogic);

        /* テスト対象の実行 */
        final DiaryFormatBackupResponse testResult = testTarget.backup();

        /* 検証の実施 */
        Assertions.assertNull(testResult.getBackupPath());
        Assertions.assertNotNull(testResult.getMessage());
        Mockito.verifyNoInteractions(alignLogic);

    }

    /**
     * plan のテスト - 正常系:基準タイプが2番目
     *
     * @since 0.1.0
     */
    @Test
    public void testPlan_normalBaselineOnSecondType() {

        /* 準備 */
        final Path                  root         = Path.of("D:/diary");
        final DiaryPropertiesModel  properties   = new DiaryPropertiesModel(root.toString(), 0);
        final DiaryTypeService      typeService  = Mockito.mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic   = Mockito.mock(DiaryFormatAlignLogic.class);
        final DiaryTypeItemDto      other        = new DiaryTypeItemDto("T0", "Other", List.of("番号"), 1, 2010, 2010,
            java.util.Map.of("xlsx", 1), List.of("other.xlsx"));
        final DiaryTypeItemDto      baselineItem = new DiaryTypeItemDto("T1", "Base", List.of("開始"), 2, 2020, 2020,
            java.util.Map.of("xlsx", 1), List.of("base.xlsx"));
        final DiaryTypesResponse    types        = new DiaryTypesResponse(root.toString(), 2, 2, 0,
            List.of(other, baselineItem), List.of(), new DiaryTypeBaselineDto("base.xlsx", 2020, "T1"));
        Mockito.when(typeService.getTypes()).thenReturn(types);
        Mockito.when(alignLogic.readDaySheetColumnWidths(ArgumentMatchers.any(), ArgumentMatchers.anyInt()))
            .thenReturn(List.of());

        final DiaryFormatAlignResultModel alignResult
            = new DiaryFormatAlignResultModel(true, null, List.of(), 0, 0, 0, 0);
        Mockito.when(alignLogic.align(ArgumentMatchers.eq(root), ArgumentMatchers.eq(List.of("a.xlsx")),
            ArgumentMatchers.eq(List.of("開始")), ArgumentMatchers.any(), ArgumentMatchers.eq(true),
            ArgumentMatchers.anyInt())).thenReturn(alignResult);

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);
        testTarget.plan(new DiaryFormatAlignRequest(List.of("a.xlsx")));

        Mockito.verify(alignLogic).align(ArgumentMatchers.eq(root), ArgumentMatchers.eq(List.of("a.xlsx")),
            ArgumentMatchers.eq(List.of("開始")), ArgumentMatchers.any(), ArgumentMatchers.eq(true),
            ArgumentMatchers.anyInt());

    }

    /**
     * plan のテスト - 正常系:重複パスを1件にまとめる
     *
     * @since 0.1.0
     */
    @Test
    public void testPlan_normalDedupPaths() {

        /* 準備 */
        final Path                  root        = Path.of("D:/diary");
        final DiaryPropertiesModel  properties  = new DiaryPropertiesModel(root.toString(), 0);
        final DiaryTypeService      typeService = Mockito.mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic  = Mockito.mock(DiaryFormatAlignLogic.class);
        final DiaryTypesResponse    types       = new DiaryTypesResponse(root.toString(), 0, 0, 0, List.of(), List.of(),
            null);
        Mockito.when(typeService.getTypes()).thenReturn(types);

        final DiaryFormatAlignResultModel alignResult
            = new DiaryFormatAlignResultModel(true, null, List.of(), 0, 0, 0, 0);
        Mockito
            .when(alignLogic.align(ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(),
                ArgumentMatchers.any(), ArgumentMatchers.anyBoolean(), ArgumentMatchers.anyInt()))
            .thenReturn(alignResult);

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);

        /* テスト対象の実行 */
        testTarget.plan(new DiaryFormatAlignRequest(List.of("a.xlsx", "b.xlsx", "a.xlsx")));

        /* 検証の実施 */
        Mockito.verify(alignLogic).align(ArgumentMatchers.eq(root), ArgumentMatchers.eq(List.of("a.xlsx", "b.xlsx")),
            ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.eq(true), ArgumentMatchers.anyInt());

    }

    /**
     * plan のテスト - 正常系:dry-run と基準ヘッダ解決
     *
     * @since 0.1.0
     */
    @Test
    public void testPlan_normalDryRun() {

        /* 準備 */
        final Path                  root         = Path.of("D:/diary");
        final DiaryPropertiesModel  properties   = new DiaryPropertiesModel(root.toString(), 0);
        final DiaryTypeService      typeService  = Mockito.mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic   = Mockito.mock(DiaryFormatAlignLogic.class);
        final DiaryTypeItemDto      baselineItem = new DiaryTypeItemDto("T0", "Number", List.of("番号", "開始"), 1, 2010,
            2010, java.util.Map.of("xlsx", 1), List.of("base.xlsx"));
        final DiaryTypesResponse    types        = new DiaryTypesResponse(root.toString(), 1, 1, 0,
            List.of(baselineItem), List.of(), new DiaryTypeBaselineDto("base.xlsx", 2010, "T0"));
        Mockito.when(typeService.getTypes()).thenReturn(types);
        Mockito.when(alignLogic.readDaySheetColumnWidths(ArgumentMatchers.any(), ArgumentMatchers.anyInt()))
            .thenReturn(List.of());

        final DiaryFormatAlignResultModel alignResult = new DiaryFormatAlignResultModel(true, null,
            List.of(new DiaryFormatAlignFileResultModel("a.xlsx", "planned", "ok")), 1, 0, 0, 0);
        Mockito.when(alignLogic.align(ArgumentMatchers.eq(root), ArgumentMatchers.eq(List.of("a.xlsx")),
            ArgumentMatchers.eq(List.of("番号", "開始")), ArgumentMatchers.any(), ArgumentMatchers.eq(true),
            ArgumentMatchers.anyInt())).thenReturn(alignResult);

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);

        /* テスト対象の実行 */
        final var testResult = testTarget.plan(new DiaryFormatAlignRequest(List.of("a.xlsx")));

        /* 検証の実施 */
        Assertions.assertTrue(testResult.isDryRun());
        Assertions.assertEquals(1, testResult.getPlannedCount());
        Assertions.assertEquals("a.xlsx", testResult.getResults().get(0).getPath());
        Mockito.verify(typeService, Mockito.never()).clearCache();

    }

    /**
     * plan のテスト - 準正常系:基準 ID が一覧に無い
     *
     * @since 0.1.0
     */
    @Test
    public void testPlan_semiBaselineTypeMissing() {

        /* 準備 */
        final Path                  root        = Path.of("D:/diary");
        final DiaryPropertiesModel  properties  = new DiaryPropertiesModel(root.toString(), 0);
        final DiaryTypeService      typeService = Mockito.mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic  = Mockito.mock(DiaryFormatAlignLogic.class);
        final DiaryTypesResponse    types       = new DiaryTypesResponse(root.toString(), 0, 0, 0, List.of(), List.of(),
            new DiaryTypeBaselineDto("base.xlsx", 2010, "MISSING"));
        Mockito.when(typeService.getTypes()).thenReturn(types);
        Mockito.when(alignLogic.readDaySheetColumnWidths(ArgumentMatchers.any(), ArgumentMatchers.anyInt()))
            .thenReturn(List.of());

        final DiaryFormatAlignResultModel alignResult  = new DiaryFormatAlignResultModel(true, null, List.of(), 0, 0, 0,
            0);
        final List<String>                emptyHeaders = Collections.emptyList();
        Mockito
            .when(alignLogic.align(ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.eq(emptyHeaders),
                ArgumentMatchers.any(), ArgumentMatchers.anyBoolean(), ArgumentMatchers.anyInt()))
            .thenReturn(alignResult);

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);

        /* テスト対象の実行 */
        testTarget.plan(new DiaryFormatAlignRequest(List.of("a.xlsx")));

        /* 検証の実施 */
        Mockito.verify(alignLogic).align(ArgumentMatchers.any(), ArgumentMatchers.any(),
            ArgumentMatchers.eq(emptyHeaders), ArgumentMatchers.any(), ArgumentMatchers.eq(true),
            ArgumentMatchers.anyInt());

    }

    /**
     * plan のテスト - 準正常系:基準パスが空
     *
     * @since 0.1.0
     */
    @Test
    public void testPlan_semiBlankBaselinePath() {

        /* 準備 */
        final Path                  root          = Path.of("D:/diary");
        final DiaryPropertiesModel  properties    = new DiaryPropertiesModel(root.toString(), 0);
        final DiaryTypeService      typeService   = Mockito.mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic    = Mockito.mock(DiaryFormatAlignLogic.class);
        final DiaryTypeItemDto      baselineItem  = new DiaryTypeItemDto("T0", "Number", List.of("番号"), 1, 2010, 2010,
            java.util.Map.of("xlsx", 1), List.of("base.xlsx"));
        final DiaryTypesResponse    typesBlank    = new DiaryTypesResponse(root.toString(), 1, 1, 0,
            List.of(baselineItem), List.of(), new DiaryTypeBaselineDto("", 2010, "T0"));
        final DiaryTypesResponse    typesNullPath = new DiaryTypesResponse(root.toString(), 1, 1, 0,
            List.of(baselineItem), List.of(), new DiaryTypeBaselineDto(null, 2010, "T0"));
        Mockito.when(typeService.getTypes()).thenReturn(typesBlank, typesNullPath);

        final DiaryFormatAlignResultModel alignResult
            = new DiaryFormatAlignResultModel(true, null, List.of(), 0, 0, 0, 0);
        Mockito.when(alignLogic.align(ArgumentMatchers.eq(root), ArgumentMatchers.eq(List.of("a.xlsx")),
            ArgumentMatchers.eq(List.of("番号")), ArgumentMatchers.eq(List.of()), ArgumentMatchers.eq(true),
            ArgumentMatchers.anyInt())).thenReturn(alignResult);

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);

        /* テスト対象の実行 */
        testTarget.plan(new DiaryFormatAlignRequest(List.of("a.xlsx")));
        testTarget.plan(new DiaryFormatAlignRequest(List.of("a.xlsx")));

        /* 検証の実施 */
        Mockito.verify(alignLogic, Mockito.never()).readDaySheetColumnWidths(ArgumentMatchers.any(),
            ArgumentMatchers.anyInt());
        Mockito.verify(alignLogic, Mockito.times(2)).align(ArgumentMatchers.eq(root),
            ArgumentMatchers.eq(List.of("a.xlsx")), ArgumentMatchers.eq(List.of("番号")), ArgumentMatchers.eq(List.of()),
            ArgumentMatchers.eq(true), ArgumentMatchers.anyInt());

    }

    /**
     * plan のテスト - 準正常系:基準タイプなし
     *
     * @since 0.1.0
     */
    @Test
    public void testPlan_semiNoBaseline() {

        /* 準備 */
        final Path                  root        = Path.of("D:/diary");
        final DiaryPropertiesModel  properties  = new DiaryPropertiesModel(root.toString(), 0);
        final DiaryTypeService      typeService = Mockito.mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic  = Mockito.mock(DiaryFormatAlignLogic.class);
        final DiaryTypesResponse    types       = new DiaryTypesResponse(root.toString(), 0, 0, 0, List.of(), List.of(),
            null);
        Mockito.when(typeService.getTypes()).thenReturn(types);
        Mockito.when(alignLogic.readDaySheetColumnWidths(ArgumentMatchers.any(), ArgumentMatchers.anyInt()))
            .thenReturn(List.of());

        final DiaryFormatAlignResultModel alignResult  = new DiaryFormatAlignResultModel(true, null, List.of(), 0, 0, 0,
            0);
        final List<String>                emptyHeaders = Collections.emptyList();
        Mockito.when(alignLogic.align(ArgumentMatchers.eq(root), ArgumentMatchers.eq(List.of("a.xlsx")),
            ArgumentMatchers.eq(emptyHeaders), ArgumentMatchers.any(), ArgumentMatchers.eq(true),
            ArgumentMatchers.anyInt())).thenReturn(alignResult);

        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);

        /* テスト対象の実行 */
        testTarget.plan(new DiaryFormatAlignRequest(List.of("a.xlsx")));

        /* 検証の実施 */
        Mockito.verify(alignLogic).align(ArgumentMatchers.eq(root), ArgumentMatchers.eq(List.of("a.xlsx")),
            ArgumentMatchers.eq(emptyHeaders), ArgumentMatchers.any(), ArgumentMatchers.eq(true),
            ArgumentMatchers.anyInt());

    }

    /**
     * plan のテスト - 準正常系:null ルート
     *
     * @since 0.1.0
     */
    @Test
    public void testPlan_semiNullRoot() {

        /* 準備 */
        final DiaryPropertiesModel   properties  = new DiaryPropertiesModel(null, 0);
        final DiaryTypeService       typeService = Mockito.mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic  alignLogic  = Mockito.mock(DiaryFormatAlignLogic.class);
        final DiaryFormatServiceImpl testTarget  = new DiaryFormatServiceImpl(properties, typeService, alignLogic);

        /* テスト対象の実行 */
        final var testResult = testTarget.plan(new DiaryFormatAlignRequest(List.of()));

        /* 検証の実施 */
        Assertions.assertTrue(testResult.isDryRun());
        Assertions.assertEquals(1, testResult.getFailedCount());
        Mockito.verifyNoInteractions(alignLogic);

    }

    /**
     * resolveTargetColumnWidths のテスト - 準正常系:基準 null
     *
     * @since 0.1.0
     *
     * @throws Exception
     *                   失敗
     */
    @Test
    public void testResolveTargetColumnWidths_semiNullBaseline() throws Exception {

        /* 準備 */
        final Path                  root        = Path.of("D:/diary");
        final DiaryPropertiesModel  properties  = new DiaryPropertiesModel(root.toString(), 0);
        final DiaryTypeService      typeService = Mockito.mock(DiaryTypeService.class);
        final DiaryFormatAlignLogic alignLogic  = Mockito.mock(DiaryFormatAlignLogic.class);
        final DiaryTypesResponse    types       = new DiaryTypesResponse(root.toString(), 0, 0, 0, List.of(), List.of(),
            null);
        Mockito.when(typeService.getTypes()).thenReturn(types);
        final DiaryFormatServiceImpl testTarget = new DiaryFormatServiceImpl(properties, typeService, alignLogic);
        final Method                 method     = DiaryFormatServiceImpl.class
            .getDeclaredMethod("resolveTargetColumnWidths", Path.class, int.class);
        method.setAccessible(true);

        /* テスト対象の実行 */
        @SuppressWarnings("unchecked")
        final List<Integer> testResult = (List<Integer>) method.invoke(testTarget, root, Integer.valueOf(2));

        /* 検証の実施 */
        Assertions.assertTrue(testResult.isEmpty());

    }

}
