package kmg.sn.sn002.diaryformat.presentation.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * フォーマット揃えのリクエスト
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryFormatAlignRequest {

    /**
     * 適用せず計画だけ返すか
     *
     * @since 0.1.0
     */
    private final boolean dryRun;

    /**
     * ルート一式をバックアップするか
     *
     * @since 0.1.0
     */
    private final boolean backup;

    /**
     * 相対パス一覧
     *
     * @since 0.1.0
     */
    private final List<String> paths;

    /**
     * タイプ ID 一覧（sampleFiles を展開する）
     *
     * @since 0.1.0
     */
    private final List<String> typeIds;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param dryRun
     *                 dry-run か
     * @param backup
     *                 バックアップするか
     * @param paths
     *                 相対パス
     * @param typeIds
     *                 タイプ ID
     */
    @JsonCreator
    public DiaryFormatAlignRequest(@JsonProperty("dryRun") final boolean dryRun,
        @JsonProperty("backup") final boolean backup, @JsonProperty("paths") final List<String> paths,
        @JsonProperty("typeIds") final List<String> typeIds) {

        this.dryRun = dryRun;
        this.backup = backup;

        if (paths == null) {

            // null の場合

            // 空リストにする
            this.paths = List.of();

        } else {

            // 値がある場合

            // コピーを持つ
            this.paths = new ArrayList<>(paths);

        }

        if (typeIds == null) {

            // null の場合

            // 空リストにする
            this.typeIds = List.of();

        } else {

            // 値がある場合

            // コピーを持つ
            this.typeIds = new ArrayList<>(typeIds);

        }

    }

    /**
     * バックアップするかを返す。
     *
     * @since 0.1.0
     *
     * @return バックアップするか
     */
    public boolean isBackup() {

        final boolean result = this.backup;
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
     * 相対パス一覧を返す。
     *
     * @since 0.1.0
     *
     * @return 相対パス一覧
     */
    public List<String> getPaths() {

        final List<String> result = Collections.unmodifiableList(this.paths);
        return result;

    }

    /**
     * タイプ ID 一覧を返す。
     *
     * @since 0.1.0
     *
     * @return タイプ ID 一覧
     */
    public List<String> getTypeIds() {

        final List<String> result = Collections.unmodifiableList(this.typeIds);
        return result;

    }

}