package kmg.sn.sn002.diary.application.types;

import java.util.HashMap;
import java.util.Map;

import kmg.core.infrastructure.cmn.KmgCmnTypes;

/**
 * 日シート名のパターンの種類
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@SuppressWarnings("nls")
public enum DaySheetNamingTypes implements KmgCmnTypes<String> {

    /* 定義：開始 */

    /**
     * 指定無し
     *
     * @since 0.1.0
     */
    NONE("指定無し", "None", "指定無し"),

    /**
     * 数字のみ（例: 1）
     *
     * @since 0.1.0
     */
    NUMBER("数字のみ", "Number", "シート名が数字のみ（例: 1）"),

    /**
     * 数字＋日（例: 1日）
     *
     * @since 0.1.0
     */
    NUMBER_DAY("数字日", "NumberDay", "シート名が数字＋日（例: 1日）"),

    /**
     * 第＋数字＋日（例: 第1日）
     *
     * @since 0.1.0
     */
    DAI_NUMBER_DAY("第数字日", "DaiNumberDay", "シート名が第＋数字＋日（例: 第1日）"),

    /**
     * 混在
     *
     * @since 0.1.0
     */
    MIXED("混在", "Mixed", "日シート名のパターンが混在している"),

    /* 定義：終了 */
    ;

    /**
     * 種類のマップ
     *
     * @since 0.1.0
     */
    private static final Map<String, DaySheetNamingTypes> VALUES_MAP = new HashMap<>();

    static {

        /* 種類のマップにプット */
        for (final DaySheetNamingTypes type : DaySheetNamingTypes.values()) {

            DaySheetNamingTypes.VALUES_MAP.put(type.get(), type);

        }

    }

    /**
     * デフォルトの種類を返す
     *
     * @since 0.1.0
     *
     * @return デフォルト値
     */
    public static DaySheetNamingTypes getDefault() {

        final DaySheetNamingTypes result = NONE;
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
    public static DaySheetNamingTypes getEnum(final String key) {

        final DaySheetNamingTypes result;

        /* キーがあるか */
        final DaySheetNamingTypes found = DaySheetNamingTypes.VALUES_MAP.get(key);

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
     */
    DaySheetNamingTypes(final String displayName, final String key, final String detail) {

        this.displayName = displayName;
        this.key = key;
        this.detail = detail;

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
