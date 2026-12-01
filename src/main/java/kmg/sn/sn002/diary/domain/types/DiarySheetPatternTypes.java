package kmg.sn.sn002.diary.domain.types;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import kmg.core.infrastructure.cmn.KmgCmnTypes;

/**
 * シート名判定用の正規表現の種類
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@SuppressWarnings("nls")
public enum DiarySheetPatternTypes implements KmgCmnTypes<String> {

    /* 定義：開始 */

    /**
     * 指定無し
     *
     * @since 0.1.0
     */
    NONE("指定無し", "None", "指定無し", null),

    /**
     * 数字のみの日シート
     *
     * @since 0.1.0
     */
    DAY_NUMBER("数字のみの日シート", "DayNumber", "数字のみの日シート", "^[0-9]+$"),

    /**
     * 数字＋日の日シート
     *
     * @since 0.1.0
     */
    DAY_NUMBER_DAY("数字日の日シート", "DayNumberDay", "数字＋日の日シート", "^[0-9]+日$"),

    /**
     * 第＋数字＋日の日シート
     *
     * @since 0.1.0
     */
    DAY_DAI_NUMBER_DAY("第数字日の日シート", "DayDaiNumberDay", "第＋数字＋日の日シート", "^第[0-9]+日$"),

    /**
     * 月シート
     *
     * @since 0.1.0
     */
    MONTH("月シート", "Month", "月シート", "^[0-9]{1,2}月$"),

    /**
     * パスから年を取る
     *
     * @since 0.1.0
     */
    YEAR_IN_PATH("パスの年", "YearInPath", "パスから年を取る", "([0-9]{4})年"),

    /* 定義：終了 */
    ;

    /**
     * 種類のマップ
     *
     * @since 0.1.0
     */
    private static final Map<String, DiarySheetPatternTypes> VALUES_MAP = new HashMap<>();

    static {

        /* 種類のマップにプット */
        for (final DiarySheetPatternTypes type : DiarySheetPatternTypes.values()) {

            DiarySheetPatternTypes.VALUES_MAP.put(type.get(), type);

            final String pattern = type.getPattern();

            if (pattern != null) {

                // パターンがある場合

                // パターンでも引けるようにする
                DiarySheetPatternTypes.VALUES_MAP.put(pattern, type);

            }

        }

    }

    /**
     * デフォルトの種類を返す
     *
     * @since 0.1.0
     *
     * @return デフォルト値
     */
    public static DiarySheetPatternTypes getDefault() {

        final DiarySheetPatternTypes result = NONE;
        return result;

    }

    /**
     * キーに該当する種類を返す
     *
     * @since 0.1.0
     *
     * @param key
     *            キー
     *
     * @return 種類。無いときは NONE
     */
    public static DiarySheetPatternTypes getEnum(final String key) {

        final DiarySheetPatternTypes result;
        final DiarySheetPatternTypes found = DiarySheetPatternTypes.VALUES_MAP.get(key);

        if (found == null) {

            // 無い場合

            // 指定無しにする
            result = NONE;

        } else {

            // ある場合

            // 見つかった種類を使う
            result = found;

        }

        return result;

    }

    /**
     * 初期値を返す
     *
     * @since 0.1.0
     *
     * @return 初期値
     */
    public static String getInitValue() {

        final String result = NONE.get();
        return result;

    }

    /**
     * 表示名
     *
     * @since 0.1.0
     */
    private final String displayName;

    /**
     * キー
     *
     * @since 0.1.0
     */
    private final String key;

    /**
     * 詳細
     *
     * @since 0.1.0
     */
    private final String detail;

    /**
     * 正規表現
     *
     * @since 0.1.0
     */
    private final String pattern;

    /**
     * コンパイル済み正規表現
     *
     * @since 0.1.0
     */
    private final Pattern compiled;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param displayName
     *                    表示名
     * @param key
     *                    キー
     * @param detail
     *                    詳細
     * @param pattern
     *                    正規表現
     */
    DiarySheetPatternTypes(final String displayName, final String key, final String detail, final String pattern) {

        this.displayName = displayName;
        this.key = key;
        this.detail = detail;
        this.pattern = pattern;

        if (pattern == null) {

            // パターン無しの場合

            // コンパイルしない
            this.compiled = null;

        } else {

            // パターンありの場合

            // コンパイルする
            this.compiled = Pattern.compile(pattern);

        }

    }

    /**
     * キーを返す
     *
     * @since 0.1.0
     *
     * @return キー
     */
    @Override
    public String get() {

        final String result = this.key;
        return result;

    }

    /**
     * コンパイル済み正規表現を返す
     *
     * @since 0.1.0
     *
     * @return 正規表現。NONE のときは {@code null}
     */
    public Pattern getCompiled() {

        final Pattern result = this.compiled;
        return result;

    }

    /**
     * 詳細を返す
     *
     * @since 0.1.0
     *
     * @return 詳細
     */
    @Override
    public String getDetail() {

        final String result = this.detail;
        return result;

    }

    /**
     * 表示名を返す
     *
     * @since 0.1.0
     *
     * @return 表示名
     */
    @Override
    public String getDisplayName() {

        final String result = this.displayName;
        return result;

    }

    /**
     * キーを返す
     *
     * @since 0.1.0
     *
     * @return キー
     */
    @Override
    public String getKey() {

        final String result = this.key;
        return result;

    }

    /**
     * 正規表現文字列を返す
     *
     * @since 0.1.0
     *
     * @return 正規表現。NONE のときは {@code null}
     */
    public String getPattern() {

        final String result = this.pattern;
        return result;

    }

    /**
     * キーを返す
     *
     * @since 0.1.0
     *
     * @return キー
     */
    @Override
    public String toString() {

        final String result = this.key;
        return result;

    }

}
