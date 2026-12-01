package kmg.sn.sn002.infrastructure.types.msg;

import java.util.HashMap;
import java.util.Map;

import kmg.fund.infrastructure.cmn.msg.KmgFundCmnExcMsgTypes;
import kmg.fund.infrastructure.cmn.msg.KmgFundCmnGenMsgTypes;

/**
 * sn002 の一般メッセージの種類
 * <p>
 * Genは、Generalの略。<br>
 * Msgは、Messageの略。
 * </p>
 * <p>
 * メッセージコードの採番規則:<br>
 * 形式: {@code SN002_GEN} + 5桁。種別はプレフィックスのみで表す。<br>
 * 1桁目（層）: {@code 0} 共通 / {@code 1} domain / {@code 2} infrastructure / {@code 3} application / {@code 4} presentation /
 * {@code 5} repository<br>
 * 2桁目（層内）:<br>
 * domain: {@code 0} 共通 / {@code 1} dto / {@code 2} logic / {@code 3} types<br>
 * infrastructure: {@code 0} 共通 / {@code 1} context / {@code 2} types.msg<br>
 * application: {@code 0} 共通 / {@code 1} service / {@code 2} logic / {@code 3} model / {@code 4} types<br>
 * presentation: {@code 0} 共通 / {@code 1} controller / {@code 2} model / {@code 3} service / {@code 4} types / {@code 5}
 * dto<br>
 * repository: {@code 0} 共通 / {@code 1} api / {@code 2} dao / {@code 3} dto / {@code 4} types<br>
 * 3〜5桁目: 区分内の連番 {@code 000}〜{@code 999}<br>
 * 番号の帰属は呼び出し側の実装パッケージ。空きにした旧番号は再利用しない。
 * </p>
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@SuppressWarnings("nls")
public enum Sn002GenMsgTypes implements KmgFundCmnGenMsgTypes, KmgFundCmnExcMsgTypes {

    /* 定義：開始 */

    /**
     * 指定無し
     *
     * @since 0.1.0
     */
    NONE("指定無し", "None", "指定無し", "指定無し"),

    /* 定義：終了 */
    ;

    /**
     * 種類のマップ
     * <p>
     * 列挙定数の名前から定数を引くクラス内の索引。外には渡さない。
     * </p>
     *
     * @since 0.1.0
     */
    private static final Map<String, Sn002GenMsgTypes> VALUES_MAP = new HashMap<>();

    static {

        /* 種類のマップにプット */
        for (final Sn002GenMsgTypes type : Sn002GenMsgTypes.values()) {

            Sn002GenMsgTypes.VALUES_MAP.put(type.get(), type);

        }

    }

    /**
     * デフォルトの種類を返す
     *
     * @since 0.1.0
     *
     * @return デフォルト値
     */
    public static Sn002GenMsgTypes getDefault() {

        final Sn002GenMsgTypes result = NONE;
        return result;

    }

    /**
     * キーに該当する種類を返す
     * <p>
     * 但し、キーが存在しない場合は、指定無し（NONE）を返す。
     * </p>
     *
     * @since 0.1.0
     *
     * @param key
     *            キー
     *
     * @return 種類。指定無し（NONE）：キーが存在しない場合。
     */
    public static Sn002GenMsgTypes getEnum(final String key) {

        Sn002GenMsgTypes result = Sn002GenMsgTypes.VALUES_MAP.get(key);

        /* キーが存在しないか */
        if (result == null) {

            // キーが存在しない場合

            // 指定無しにする
            result = NONE;

        }
        return result;

    }

    /**
     * 初期値の種類を返す
     *
     * @since 0.1.0
     *
     * @return 初期値
     */
    public static Sn002GenMsgTypes getInitValue() {

        final Sn002GenMsgTypes result = NONE;
        return result;

    }

    /**
     * 詳細情報
     *
     * @since 0.1.0
     */
    private final String detail;

    /**
     * 表示名
     *
     * @since 0.1.0
     */
    private final String displayName;

    /**
     * メッセージのキー
     *
     * @since 0.1.0
     */
    private final String key;

    /**
     * メッセージの値
     *
     * @since 0.1.0
     */
    private final String value;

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
     *                    詳細情報
     * @param value
     *                    メッセージの値
     */
    Sn002GenMsgTypes(final String displayName, final String key, final String detail, final String value) {

        this.displayName = displayName;
        this.key = key;
        this.detail = detail;
        this.value = value;

    }

    /**
     * メッセージのキーを返す。
     *
     * @since 0.1.0
     *
     * @return メッセージのキー
     *
     * @see #getKey()
     */
    @Override
    public String get() {

        final String result = this.getKey();
        return result;

    }

    /**
     * メッセージのキーを返す。
     *
     * @since 0.1.0
     *
     * @return メッセージのキー
     *
     * @see #getKey()
     */
    @Override
    public String getCode() {

        final String result = this.getKey();
        return result;

    }

    /**
     * 詳細情報を返す。
     *
     * @since 0.1.0
     *
     * @return 詳細情報
     */
    @Override
    public String getDetail() {

        final String result = this.detail;
        return result;

    }

    /**
     * 表示名を返す。
     * <p>
     * 識別するための表示名を返す。
     * </p>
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
     * メッセージのキーを返す。
     *
     * @since 0.1.0
     *
     * @return メッセージのキー
     */
    @Override
    public String getKey() {

        final String result = this.key;
        return result;

    }

    /**
     * メッセージの値を返す。
     *
     * @since 0.1.0
     *
     * @return メッセージの値
     */
    @Override
    public String getValue() {

        final String result = this.value;
        return result;

    }

    /**
     * メッセージのキーを返す。
     *
     * @since 0.1.0
     *
     * @return メッセージのキー
     *
     * @see #getKey()
     */
    @Override
    public String toString() {

        final String result = this.getKey();
        return result;

    }

}
