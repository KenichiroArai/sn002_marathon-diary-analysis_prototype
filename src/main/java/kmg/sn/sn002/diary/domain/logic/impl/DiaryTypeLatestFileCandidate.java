package kmg.sn.sn002.diary.domain.logic.impl;

/**
 * 最新ファイルの候補
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryTypeLatestFileCandidate {

    /**
     * 相対パス
     *
     * @since 0.1.0
     */
    private String relativePath;

    /**
     * 年
     *
     * @since 0.1.0
     */
    private Integer year;

    /**
     * 指紋
     *
     * @since 0.1.0
     */
    private String fingerprint;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryTypeLatestFileCandidate() {

        this.relativePath = null;
        this.year = null;
        this.fingerprint = null;

    }

    /**
     * 指紋を返す。
     *
     * @since 0.1.0
     *
     * @return 指紋
     */
    public String getFingerprint() {

        final String result = this.fingerprint;
        return result;

    }

    /**
     * 相対パスを返す。
     *
     * @since 0.1.0
     *
     * @return 相対パス
     */
    public String getRelativePath() {

        final String result = this.relativePath;
        return result;

    }

    /**
     * 年を返す。
     *
     * @since 0.1.0
     *
     * @return 年
     */
    public Integer getYear() {

        final Integer result = this.year;
        return result;

    }

    /**
     * 候補があるか。
     *
     * @since 0.1.0
     *
     * @return あるとき true
     */
    public boolean hasValue() {

        final boolean result = this.relativePath != null;
        return result;

    }

    /**
     * より新しいファイルなら候補を更新する。
     *
     * @since 0.1.0
     *
     * @param candidateRelativePath
     *                              相対パス
     * @param candidateYear
     *                              年
     * @param candidateFingerprint
     *                              指紋
     */
    public void offer(final String candidateRelativePath, final Integer candidateYear,
        final String candidateFingerprint) {

        /* 初回か */
        if (!this.hasValue()) {

            // 初回の場合

            // そのまま採用する
            this.relativePath = candidateRelativePath;
            this.year = candidateYear;
            this.fingerprint = candidateFingerprint;
            return;

        }

        final int currentYear = this.year == null ? Integer.MIN_VALUE : this.year;
        final int offeredYear = candidateYear == null ? Integer.MIN_VALUE : candidateYear;

        /* 年が新しいか */
        if (offeredYear > currentYear) {

            // 年が新しい場合

            // 置き換える
            this.relativePath = candidateRelativePath;
            this.year = candidateYear;
            this.fingerprint = candidateFingerprint;
            return;

        }

        /* 年が古いか */
        if (offeredYear < currentYear) {

            // 年が古い場合

            // 何もしない
            return;

        }

        /* 同年でパスが後か */
        if (candidateRelativePath.compareTo(this.relativePath) > 0) {

            // パスが後の場合

            // 置き換える
            this.relativePath = candidateRelativePath;
            this.year = candidateYear;
            this.fingerprint = candidateFingerprint;

        }

    }

}
