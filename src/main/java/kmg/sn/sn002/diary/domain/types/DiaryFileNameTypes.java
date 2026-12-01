package kmg.sn.sn002.diary.domain.types;

import java.util.HashMap;
import java.util.Map;

import kmg.core.infrastructure.cmn.KmgCmnTypes;

/**
 * 除外ファイル名などの種類
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@SuppressWarnings("nls")
public enum DiaryFileNameTypes implements KmgCmnTypes<String> {

    /* 定義：開始 */

    /**
     * 指定無し
     *
     * @since 0.1.0
     */
    NONE("指定無し", "None", "指定無し", null),

    /**
     * 管理ファイル
     *
     * @since 0.1.0
     */
    MANAGEMENT("管理ファイル", "Management", "ルートの管理ファイル", "管理.xlsx"),

    /**
     * マラソン日記ファイル名の接頭辞
     *
     * @since 0.1.0
     */
    DIARY_FILE_PREFIX("マラソン日記接頭辞", "DiaryFilePrefix", "対象ファイル名の接頭辞", "マラソン日記_"),

    /**
     * リストシート
     *
     * @since 0.1.0
     */
    LIST_SHEET("リストシート", "ListSheet", "リストシート", "リスト"),

    /**
     * xlsx 拡張子
     *
     * @since 0.1.0
     */
    EXT_XLSX("xlsx", "ExtXlsx", "xlsx 拡張子", "xlsx"),

    /**
     * xlsm 拡張子
     *
     * @since 0.1.0
     */
    EXT_XLSM("xlsm", "ExtXlsm", "xlsm 拡張子", "xlsm"),

    /* 定義：終了 */
    ;

    /**
     * 種類のマップ
     *
     * @since 0.1.0
     */
    private static final Map<String, DiaryFileNameTypes> VALUES_MAP = new HashMap<>();

    static {

        for (final DiaryFileNameTypes type : DiaryFileNameTypes.values()) {

            DiaryFileNameTypes.VALUES_MAP.put(type.get(), type);

            final String fileName = type.getFileName();

            if (fileName != null) {

                // ファイル名がある場合

                // ファイル名でも引けるようにする
                DiaryFileNameTypes.VALUES_MAP.put(fileName, type);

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
    public static DiaryFileNameTypes getDefault() {

        final DiaryFileNameTypes result = NONE;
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
    public static DiaryFileNameTypes getEnum(final String key) {

        final DiaryFileNameTypes result;
        final DiaryFileNameTypes found = DiaryFileNameTypes.VALUES_MAP.get(key);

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
     * 実ファイル名／シート名／拡張子
     *
     * @since 0.1.0
     */
    private final String fileName;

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
     * @param fileName
     *                    実ファイル名／シート名／拡張子
     */
    DiaryFileNameTypes(final String displayName, final String key, final String detail, final String fileName) {

        this.displayName = displayName;
        this.key = key;
        this.detail = detail;
        this.fileName = fileName;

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
     * 実ファイル名／シート名／拡張子を返す
     *
     * @since 0.1.0
     *
     * @return 実ファイル名／シート名／拡張子。NONE のときは {@code null}
     */
    public String getFileName() {

        final String result = this.fileName;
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
