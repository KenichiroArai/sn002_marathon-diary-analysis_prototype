package kmg.sn.sn002.diary.domain.logic.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import kmg.sn.sn002.diary.application.model.DiaryTypeFileSnapshotModel;
import kmg.sn.sn002.diary.application.model.DiaryTypeGroupModel;
import kmg.sn.sn002.diary.application.types.DaySheetNamingTypes;

/**
 * タイプ指紋ごとの集計器
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryTypeAccumulator {

    /**
     * ヘッダ
     *
     * @since 0.1.0
     */
    private final List<String> headers;

    /**
     * 命名パターン
     *
     * @since 0.1.0
     */
    private final DaySheetNamingTypes naming;

    /**
     * ファイル数
     *
     * @since 0.1.0
     */
    private int fileCount;

    /**
     * 年の最小
     *
     * @since 0.1.0
     */
    private Integer yearFrom;

    /**
     * 年の最大
     *
     * @since 0.1.0
     */
    private Integer yearTo;

    /**
     * 拡張子別件数
     *
     * @since 0.1.0
     */
    private final Map<String, Integer> extensions;

    /**
     * 所属ファイル（相対パス）
     *
     * @since 0.1.0
     */
    private final List<String> sampleFiles;

    /**
     * 連番数式が欠けているファイル数
     *
     * @since 0.1.0
     */
    private int sequenceFormulaMissingCount;

    /**
     * 連番数式が欠けているファイル（相対パス）
     *
     * @since 0.1.0
     */
    private final List<String> sequenceFormulaMissingFiles;

    /**
     * 確認位置組み立て用の控え
     *
     * @since 0.1.0
     */
    private final List<DiaryTypeFileSnapshotModel> snapshots;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param headers
     *                ヘッダ
     * @param naming
     *                命名パターン
     */
    public DiaryTypeAccumulator(final List<String> headers, final DaySheetNamingTypes naming) {

        this.headers = new ArrayList<>(headers);
        this.naming = naming;
        this.fileCount = 0;
        this.yearFrom = null;
        this.yearTo = null;
        this.extensions = new LinkedHashMap<>();
        this.sampleFiles = new ArrayList<>();
        this.sequenceFormulaMissingCount = 0;
        this.sequenceFormulaMissingFiles = new ArrayList<>();
        this.snapshots = new ArrayList<>();

    }

    /**
     * 1 ファイルを加える。
     *
     * @since 0.1.0
     *
     * @param relativePath
     *                                  相対パス
     * @param extension
     *                                  拡張子
     * @param year
     *                                  年
     * @param sequenceFormulaMissing
     *                                  連番数式が欠けているか
     * @param snapshot
     *                                  確認位置組み立て用の控え
     */
    public void add(final String relativePath, final String extension, final Integer year,
        final boolean sequenceFormulaMissing, final DiaryTypeFileSnapshotModel snapshot) {

        this.fileCount++;

        final Integer current = this.extensions.get(extension);

        if (current == null) {

            // 初出の場合

            // 1 件
            this.extensions.put(extension, 1);

        } else {

            // 既存の場合

            // 加算する
            this.extensions.put(extension, current.intValue() + 1);

        }

        // 所属ファイル一覧に加える
        this.sampleFiles.add(relativePath);
        this.snapshots.add(snapshot);

        /* 連番数式が欠けているか */
        if (sequenceFormulaMissing) {

            // 欠けている場合

            // 欠落ファイルとして数える
            this.sequenceFormulaMissingCount++;
            this.sequenceFormulaMissingFiles.add(relativePath);

        }

        if (year != null) {

            // 年がある場合

            // 最小・最大を更新する
            if ((this.yearFrom == null) || (year.intValue() < this.yearFrom.intValue())) {

                // 最小更新の場合

                // 置き換える
                this.yearFrom = year;

            }

            if ((this.yearTo == null) || (year.intValue() > this.yearTo.intValue())) {

                // 最大更新の場合

                // 置き換える
                this.yearTo = year;

            }

        }

    }

    /**
     * 確認位置組み立て用の控えを返す。
     *
     * @since 0.1.0
     *
     * @return 控え
     */
    public List<DiaryTypeFileSnapshotModel> getSnapshots() {

        final List<DiaryTypeFileSnapshotModel> result = this.snapshots;
        return result;

    }

    /**
     * グループモデルへ変換する。
     *
     * @since 0.1.0
     *
     * @param id
     *           タイプ ID
     *
     * @return グループ
     */
    public DiaryTypeGroupModel toGroup(final String id) {

        final DiaryTypeGroupModel result = new DiaryTypeGroupModel(id, this.naming, this.headers, this.fileCount,
            this.yearFrom, this.yearTo, this.extensions, this.sampleFiles, this.sequenceFormulaMissingCount,
            this.sequenceFormulaMissingFiles);
        return result;

    }

}
