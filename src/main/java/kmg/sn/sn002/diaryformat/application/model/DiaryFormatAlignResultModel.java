package kmg.sn.sn002.diaryformat.application.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * フォーマット揃えの業務結果
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryFormatAlignResultModel {

    /**
     * dry-run か
     *
     * @since 0.1.0
     */
    private final boolean dryRun;

    /**
     * バックアップ先。無いときは null
     *
     * @since 0.1.0
     */
    private final String backupPath;

    /**
     * ファイル別結果
     *
     * @since 0.1.0
     */
    private final List<DiaryFormatAlignFileResultModel> fileResults;

    /**
     * 計画件数
     *
     * @since 0.1.0
     */
    private final int plannedCount;

    /**
     * 成功件数
     *
     * @since 0.1.0
     */
    private final int successCount;

    /**
     * スキップ件数
     *
     * @since 0.1.0
     */
    private final int skippedCount;

    /**
     * 失敗件数
     *
     * @since 0.1.0
     */
    private final int failedCount;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param dryRun
     *                      dry-run か
     * @param backupPath
     *                      バックアップ先
     * @param fileResults
     *                      ファイル別結果
     * @param plannedCount
     *                      計画件数
     * @param successCount
     *                      成功件数
     * @param skippedCount
     *                      スキップ件数
     * @param failedCount
     *                      失敗件数
     */
    public DiaryFormatAlignResultModel(final boolean dryRun, final String backupPath,
        final List<DiaryFormatAlignFileResultModel> fileResults, final int plannedCount, final int successCount,
        final int skippedCount, final int failedCount) {

        this.dryRun = dryRun;
        this.backupPath = backupPath;
        this.fileResults = new ArrayList<>(fileResults);
        this.plannedCount = plannedCount;
        this.successCount = successCount;
        this.skippedCount = skippedCount;
        this.failedCount = failedCount;

    }

    /**
     * バックアップ先を返す。
     *
     * @since 0.1.0
     *
     * @return バックアップ先
     */
    public String getBackupPath() {

        final String result = this.backupPath;
        return result;

    }

    /**
     * dry-run かを返す。
     *
     * @since 0.1.0
     *
     * @return dry-run か
     */
    public boolean isDryRun() {

        final boolean result = this.dryRun;
        return result;

    }

    /**
     * 失敗件数を返す。
     *
     * @since 0.1.0
     *
     * @return 失敗件数
     */
    public int getFailedCount() {

        final int result = this.failedCount;
        return result;

    }

    /**
     * ファイル別結果を返す。
     *
     * @since 0.1.0
     *
     * @return ファイル別結果
     */
    public List<DiaryFormatAlignFileResultModel> getFileResults() {

        final List<DiaryFormatAlignFileResultModel> result = Collections.unmodifiableList(this.fileResults);
        return result;

    }

    /**
     * 計画件数を返す。
     *
     * @since 0.1.0
     *
     * @return 計画件数
     */
    public int getPlannedCount() {

        final int result = this.plannedCount;
        return result;

    }

    /**
     * スキップ件数を返す。
     *
     * @since 0.1.0
     *
     * @return スキップ件数
     */
    public int getSkippedCount() {

        final int result = this.skippedCount;
        return result;

    }

    /**
     * 成功件数を返す。
     *
     * @since 0.1.0
     *
     * @return 成功件数
     */
    public int getSuccessCount() {

        final int result = this.successCount;
        return result;

    }

}