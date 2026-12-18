package kmg.sn.sn002.diary.application.types;

import java.util.HashMap;
import java.util.Map;

import kmg.core.infrastructure.cmn.KmgCmnTypes;

/**
 * 確認位置の理由の種類
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@SuppressWarnings("nls")
public enum DiaryTypeFileHintReasonTypes implements KmgCmnTypes<String> {

    /* 定義：開始 */

    /**
     * 指定無し
     *
     * @since 0.1.0
     */
    NONE("指定無し", "None", "指定無し"),

    /**
     * 日シート名の食い違い
     *
     * @since 0.1.0
     */
    NAMING("日シート名が違う", "Naming", "日シート名が基準と違う"),

    /**
     * ヘッダの食い違い
     *
     * @since 0.1.0
     */
    HEADER("ヘッダが基準と違う", "Header", "ヘッダが基準と違う"),

    /**
     * 連番数式の欠落
     *
     * @since 0.1.0
     */
    SEQUENCE("連番の数式が無い", "Sequence", "連番の数式が無い"),

    /* 定義：終了 */

    ;

    /**
     * キーと値のマップ
     *
     * @since 0.1.0
     */
    private static final Map<String, DiaryTypeFileHintReasonTypes> VALUES_MAP = new HashMap<>();

    static {

        for (final DiaryTypeFileHintReasonTypes type : DiaryTypeFileHintReasonTypes.values()) {

            DiaryTypeFileHintReasonTypes.VALUES_MAP.put(type.get(), type);

        }

    }

    /**
     * デフォルト値を返す
     *
     * @since 0.1.0
     *
     * @return デフォルト値
     */
    public static DiaryTypeFileHintReasonTypes getDefault() {

        final DiaryTypeFileHintReasonTypes result = NONE;
        return result;

    }

    /**
     * 指定したキーに該当する種類を返す。不明なキーは NONE
     *
     * @since 0.1.0
     *
     * @param key
     *            キー
     *
     * @return 種類。無いときは NONE
     */
    public static DiaryTypeFileHintReasonTypes getEnum(final String key) {

        final DiaryTypeFileHintReasonTypes result;

        /* キーがあるか */
        final DiaryTypeFileHintReasonTypes found = DiaryTypeFileHintReasonTypes.VALUES_MAP.get(key);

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
    DiaryTypeFileHintReasonTypes(final String displayName, final String key, final String detail) {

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
