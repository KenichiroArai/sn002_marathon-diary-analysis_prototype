package kmg.sn.sn002.diary.presentation.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * フォーマット揃え（予定確認・適用）のリクエスト
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryFormatAlignRequest {

    /**
     * 相対パス一覧
     *
     * @since 0.1.0
     */
    private final List<String> paths;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param paths
     *              相対パス
     */
    @JsonCreator
    public DiaryFormatAlignRequest(@JsonProperty("paths") final List<String> paths) {

        if (paths == null) {

            // null の場合

            // 空リストにする
            this.paths = List.of();

        } else {

            // 値がある場合

            // コピーを持つ
            this.paths = new ArrayList<>(paths);

        }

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

}
