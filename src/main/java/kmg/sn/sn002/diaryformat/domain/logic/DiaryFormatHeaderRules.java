package kmg.sn.sn002.diaryformat.domain.logic;

import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import kmg.core.infrastructure.type.KmgString;

/**
 * フォーマット揃え用のヘッダ・シート名ルール
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@Component
public class DiaryFormatHeaderRules {

    /**
     * 削除だけするラベル: ポイント
     *
     * @since 0.1.0
     */
    private static final String LABEL_POINT = "ポイント"; //$NON-NLS-1$

    /**
     * 削除だけするラベル: SUM(I:I)
     *
     * @since 0.1.0
     */
    private static final String LABEL_SUM_I = "SUM(I:I)"; //$NON-NLS-1$

    /**
     * 削除だけするラベル: SUM(J:J)
     *
     * @since 0.1.0
     */
    private static final String LABEL_SUM_J = "SUM(J:J)"; //$NON-NLS-1$

    /**
     * 数式ヘッダのパターン
     *
     * @since 0.1.0
     */
    private static final Pattern FORMULA_HEADER
        = Pattern.compile("^(SUM|COUNT|COUNTA)\\([^)]*\\)$", Pattern.CASE_INSENSITIVE); //$NON-NLS-1$

    /**
     * 時刻様のラベル
     *
     * @since 0.1.0
     */
    private static final Pattern TIME_LIKE_LABEL = Pattern.compile("^\\d{1,2}:\\d{2}(:\\d{2})?$"); //$NON-NLS-1$

    /**
     * 数字＋日のシート名
     *
     * @since 0.1.0
     */
    private static final Pattern SHEET_NUMBER_DAY = Pattern.compile("^([0-9]+)日$"); //$NON-NLS-1$

    /**
     * 第＋数字＋日のシート名
     *
     * @since 0.1.0
     */
    private static final Pattern SHEET_DAI_NUMBER_DAY = Pattern.compile("^第([0-9]+)日$"); //$NON-NLS-1$

    /**
     * 数字だけのシート名
     *
     * @since 0.1.0
     */
    private static final Pattern SHEET_NUMBER_ONLY = Pattern.compile("^[0-9]+$"); //$NON-NLS-1$

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryFormatHeaderRules() {

        // 処理なし
    }

    /**
     * マッピング時に無視するヘッダか判定する。
     *
     * @since 0.1.0
     *
     * @param label
     *              ラベル
     *
     * @return 無視するなら true
     */
    public boolean isIgnoredMappingLabel(final String label) {

        final boolean result;

        /* 空か */
        if (KmgString.isBlank(label)) {

            // 空の場合

            // 無視する
            result = true;
            return result;

        }

        final String trimmed = label.trim();

        /* 固定の削除ラベルか */
        final boolean point  = KmgString.equals(trimmed, DiaryFormatHeaderRules.LABEL_POINT);
        final boolean sumI   = KmgString.equalsIgnoreCase(trimmed, DiaryFormatHeaderRules.LABEL_SUM_I);
        final boolean sumJ   = KmgString.equalsIgnoreCase(trimmed, DiaryFormatHeaderRules.LABEL_SUM_J);
        final boolean time   = DiaryFormatHeaderRules.TIME_LIKE_LABEL.matcher(trimmed).matches();

        if (point || sumI || sumJ || time) {

            // 削除ラベルの場合

            // 無視する
            result = true;

        } else {

            // それ以外の場合

            // 無視しない
            result = false;

        }

        return result;

    }

    /**
     * 数式ヘッダか判定する。
     *
     * @since 0.1.0
     *
     * @param label
     *              ラベル
     *
     * @return 数式ヘッダなら true
     */
    public boolean isFormulaHeader(final String label) {

        final boolean result;

        /* 空か */
        if (KmgString.isBlank(label)) {

            // 空の場合

            // 数式ではない
            result = false;
            return result;

        }

        final String        trimmed = label.trim();
        final String        upper   = trimmed.toUpperCase(Locale.ROOT);
        final boolean       matches = DiaryFormatHeaderRules.FORMULA_HEADER.matcher(upper).matches();
        result = matches;
        return result;

    }

    /**
     * ラベルを正規化（リネーム）する。
     *
     * @since 0.1.0
     *
     * @param label
     *              元ラベル
     *
     * @return 正規化後
     */
    public String normalizeLabel(final String label) {

        final String result;

        /* 空か */
        if (KmgString.isBlank(label)) {

            // 空の場合

            // 空文字
            result = ""; //$NON-NLS-1$
            return result;

        }

        final String trimmed = label.trim();

        /* リネーム対象か */
        if (KmgString.equals(trimmed, "初め") || KmgString.equals(trimmed, "始め")) { //$NON-NLS-1$ //$NON-NLS-2$

            // 開始へ
            result = "開始"; //$NON-NLS-1$

        } else if (KmgString.equals(trimmed, "終わり")) { //$NON-NLS-1$

            // 終了へ
            result = "終了"; //$NON-NLS-1$

        } else if (KmgString.equals(trimmed, "合計")) { //$NON-NLS-1$

            // 合計時間へ
            result = "合計時間"; //$NON-NLS-1$

        } else if (KmgString.equals(trimmed, "合計項目数")) { //$NON-NLS-1$

            // 合計数へ
            result = "合計数"; //$NON-NLS-1$

        } else if (KmgString.equals(trimmed, "チケット")) { //$NON-NLS-1$

            // チケット状態へ
            result = "チケット状態"; //$NON-NLS-1$

        } else {

            // それ以外の場合

            // そのまま
            result = trimmed;

        }

        return result;

    }

    /**
     * 日シート名を数字だけの名前へ変換できるか判定し、変換後を返す。
     *
     * @since 0.1.0
     *
     * @param sheetName
     *                  シート名
     *
     * @return 変換後の数字名。リネーム不要なら null
     */
    public String toNumberSheetName(final String sheetName) {

        final String result;

        /* 空か */
        if (KmgString.isBlank(sheetName)) {

            // 空の場合

            // リネームしない
            result = null;
            return result;

        }

        final String trimmed = sheetName.trim();

        /* 数字＋日か */
        final java.util.regex.Matcher dayMatcher = DiaryFormatHeaderRules.SHEET_NUMBER_DAY.matcher(trimmed);

        if (dayMatcher.matches()) {

            // 数字だけを返す
            result = dayMatcher.group(1);
            return result;

        }

        /* 第＋数字＋日か */
        final java.util.regex.Matcher daiMatcher = DiaryFormatHeaderRules.SHEET_DAI_NUMBER_DAY.matcher(trimmed);

        if (daiMatcher.matches()) {

            // 数字だけを返す
            result = daiMatcher.group(1);
            return result;

        }

        /* 数字だけか */
        final boolean numberOnly = DiaryFormatHeaderRules.SHEET_NUMBER_ONLY.matcher(trimmed).matches();

        if (numberOnly) {

            // そのまま（リネーム不要）
            result = null;

        } else {

            // それ以外

            // リネームしない
            result = null;

        }

        return result;

    }

}