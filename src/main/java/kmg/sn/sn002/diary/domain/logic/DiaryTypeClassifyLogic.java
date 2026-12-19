package kmg.sn.sn002.diary.domain.logic;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import kmg.sn.sn002.diary.application.types.DaySheetNamingTypes;
import kmg.sn.sn002.diary.domain.types.DiaryFileNameTypes;
import kmg.sn.sn002.diary.domain.types.DiarySheetPatternTypes;

/**
 * 日シート判定・ヘッダ正規化・タイプ指紋の生成
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
@SuppressWarnings("static-method")
@Component
public class DiaryTypeClassifyLogic {

    /**
     * 指紋の区切り
     *
     * @since 0.1.0
     */
    private static final String FINGERPRINT_SEPARATOR = "@@"; //$NON-NLS-1$

    /**
     * ヘッダの区切り
     *
     * @since 0.1.0
     */
    private static final String HEADER_SEPARATOR = "|"; //$NON-NLS-1$

    /**
     * 数値だけの文字列
     *
     * @since 0.1.0
     */
    private static final Pattern NUMERIC_ONLY = Pattern.compile("^[-+]?[0-9]+(\\.[0-9]+)?([eE][-+]?[0-9]+)?$"); //$NON-NLS-1$

    /**
     * VBA が合計時間の隣へ書く IFERROR(SUM(...), ...) を、基準タイプの SUM(D:D) へ寄せる
     *
     * @since 0.1.0
     */
    private static final Pattern IFERROR_SUM_FORMULA
        = Pattern.compile("^IFERROR\\s*\\(\\s*SUM\\s*\\([^)]*\\)\\s*,.*\\)$", Pattern.CASE_INSENSITIVE); //$NON-NLS-1$

    /**
     * 合計時間隣の数式ヘッダ（正規化後）
     *
     * @since 0.1.0
     */
    private static final String CANONICAL_SUM_HEADER = "SUM(D:D)"; //$NON-NLS-1$

    /**
     * デフォルトコンストラクタ
     *
     * @since 0.1.0
     */
    public DiaryTypeClassifyLogic() {

        // 処理なし
    }

    /**
     * 数式ヘッダをタイプ指紋用に正規化する。
     * <p>
     * VBA の {@code IFERROR(SUM(D2:Dn),0)} は Java 揃えの {@code SUM(D:D)} と同じ列とみなす。
     * </p>
     *
     * @since 0.1.0
     *
     * @param formula
     *                数式（先頭の {@code =} はあってもよい）
     *
     * @return 正規化後。空なら空文字
     */
    public String canonicalizeFormulaHeader(final String formula) {

        final String result;

        /* 空か */
        if (formula == null) {

            // null の場合

            // 空
            result = ""; //$NON-NLS-1$
            return result;

        }

        String trimmed = formula.trim();

        if (trimmed.startsWith("=")) { //$NON-NLS-1$

            // 先頭の = を除く
            trimmed = trimmed.substring(1).trim();

        }

        final boolean blank = trimmed.isEmpty();

        if (blank) {

            // 空の場合

            // 空
            result = ""; //$NON-NLS-1$
            return result;

        }

        final Matcher iferrorSum = DiaryTypeClassifyLogic.IFERROR_SUM_FORMULA.matcher(trimmed);

        if (iferrorSum.matches()) {

            // VBA の合計時間隣数式
            result = DiaryTypeClassifyLogic.CANONICAL_SUM_HEADER;

        } else {

            // そのまま
            result = trimmed;

        }

        return result;

    }

    /**
     * タイプ指紋を作る。
     *
     * @since 0.1.0
     *
     * @param headers
     *                ヘッダ列
     * @param naming
     *                日シート名パターン
     *
     * @return 指紋
     */
    public String createFingerprint(final List<String> headers, final DaySheetNamingTypes naming) {

        final String headerPart = String.join(DiaryTypeClassifyLogic.HEADER_SEPARATOR, headers);
        final String result     = headerPart + DiaryTypeClassifyLogic.FINGERPRINT_SEPARATOR + naming.get();
        return result;

    }

    /**
     * パス文字列から年を取り出す。
     *
     * @since 0.1.0
     *
     * @param pathText
     *                 パス文字列
     *
     * @return 年。取れないときは {@code null}
     */
    public Integer extractYear(final String pathText) {

        final Integer result;

        if (pathText == null) {

            // null の場合

            // 年なし
            result = null;

        } else {

            // 値がある場合

            // 正規表現で探す
            final Matcher matcher = DiarySheetPatternTypes.YEAR_IN_PATH.getCompiled().matcher(pathText);
            final boolean found   = matcher.find();

            if (!found) {

                // 無い場合

                // 年なし
                result = null;

            } else {

                // ある場合

                // 年を数値にする
                result = Integer.valueOf(matcher.group(1));

            }

        }

        return result;

    }

    /**
     * 生ヘッダからラベルだけを残す。
     *
     * @since 0.1.0
     *
     * @param rawHeaders
     *                   生ヘッダ
     *
     * @return ラベル一覧
     */
    public List<String> filterHeaderLabels(final List<String> rawHeaders) {

        final List<String> result = new ArrayList<>();

        for (final String raw : rawHeaders) {

            /* 空か */
            if (raw == null) {

                // null の場合

                // 飛ばす
                continue;

            }

            final String  trimmed = raw.trim();
            final boolean blank   = trimmed.isEmpty();

            if (blank) {

                // 空の場合

                // 飛ばす
                continue;

            }

            /* 数値だけか */
            final Matcher numericMatcher = DiaryTypeClassifyLogic.NUMERIC_ONLY.matcher(trimmed);
            final boolean numeric        = numericMatcher.matches();

            if (numeric) {

                // 数値だけの場合

                // 合計値の埋め込みとみなして飛ばす
                continue;

            }

            result.add(trimmed);

        }

        return result;

    }

    /**
     * 日シートか判定する。
     *
     * @since 0.1.0
     *
     * @param sheetName
     *                  シート名
     *
     * @return 日シートなら true
     */
    public boolean isDaySheet(final String sheetName) {

        final boolean result;
        final String  normalized = this.normalizeSheetName(sheetName);

        if (normalized.isEmpty()) {

            // 空の場合

            // 日シートではない
            result = false;

        } else {

            // 値がある場合

            // 3 パターンのいずれかに合うか
            final boolean number    = DiarySheetPatternTypes.DAY_NUMBER.getCompiled().matcher(normalized).matches();
            final boolean numberDay = DiarySheetPatternTypes.DAY_NUMBER_DAY.getCompiled().matcher(normalized).matches();
            final boolean dai       = DiarySheetPatternTypes.DAY_DAI_NUMBER_DAY.getCompiled().matcher(normalized)
                .matches();
            result = number || numberDay || dai;

        }

        return result;

    }

    /**
     * 無視するシート（月・リスト）か判定する。
     *
     * @since 0.1.0
     *
     * @param sheetName
     *                  シート名
     *
     * @return 無視するなら true
     */
    public boolean isIgnoredSheet(final String sheetName) {

        final boolean result;
        final String  normalized = this.normalizeSheetName(sheetName);
        final String  listName   = DiaryFileNameTypes.LIST_SHEET.getFileName();
        final boolean list       = normalized.equals(listName);
        final boolean month      = DiarySheetPatternTypes.MONTH.getCompiled().matcher(normalized).matches();
        result = list || month;
        return result;

    }

    /**
     * ファイル名が対象の Excel か判定する。
     *
     * @since 0.1.0
     *
     * @param fileName
     *                 ファイル名
     *
     * @return 対象なら true
     */
    public boolean isTargetExcelFileName(final String fileName) {

        final boolean result;

        if (fileName == null) {

            // null の場合

            // 対象外
            result = false;

        } else {

            // 値がある場合

            // 管理ファイルは除外
            final String  management   = DiaryFileNameTypes.MANAGEMENT.getFileName();
            final boolean isManagement = fileName.equalsIgnoreCase(management);

            if (isManagement) {

                // 管理ファイルの場合

                // 対象外
                result = false;

            } else {

                // それ以外の場合

                // 接頭辞と拡張子を見る
                final String  prefix    = DiaryFileNameTypes.DIARY_FILE_PREFIX.getFileName();
                final boolean hasPrefix = fileName.startsWith(prefix);
                final String  lower     = fileName.toLowerCase(Locale.ROOT);
                final boolean xlsx      = lower.endsWith("." + DiaryFileNameTypes.EXT_XLSX.getFileName()); //$NON-NLS-1$
                final boolean xlsm      = lower.endsWith("." + DiaryFileNameTypes.EXT_XLSM.getFileName()); //$NON-NLS-1$
                result = hasPrefix && (xlsx || xlsm);

            }

        }

        return result;

    }

    /**
     * シート名を正規化する（前後空白除去・全角数字を半角へ）。
     *
     * @since 0.1.0
     *
     * @param sheetName
     *                  シート名
     *
     * @return 正規化後
     */
    public String normalizeSheetName(final String sheetName) {

        final String result;

        if (sheetName == null) {

            // null の場合

            // 空文字
            result = ""; //$NON-NLS-1$

        } else {

            // 値がある場合

            // 空白を除き全角数字を半角にする
            final String        trimmed = sheetName.trim();
            final StringBuilder builder = new StringBuilder(trimmed.length());

            for (int i = 0; i < trimmed.length(); i++) {

                final char ch = trimmed.charAt(i);

                /* 全角数字か */
                if ((ch >= '０') && (ch <= '９')) {

                    // 全角数字の場合

                    // 半角にする
                    builder.append((char) ('0' + (ch - '０')));

                } else {

                    // それ以外の場合

                    // そのまま
                    builder.append(ch);

                }

            }

            result = builder.toString();

        }

        return result;

    }

    /**
     * 日シート名一覧からパターンを決める。
     *
     * @since 0.1.0
     *
     * @param daySheetNames
     *                      日シート名
     *
     * @return パターン。日シートが無いときは NONE
     */
    public DaySheetNamingTypes resolveNaming(final List<String> daySheetNames) {

        final DaySheetNamingTypes result;

        if ((daySheetNames == null) || daySheetNames.isEmpty()) {

            // 日シートが無い場合

            // 指定無し
            result = DaySheetNamingTypes.NONE;

        } else {

            // 日シートがある場合

            // 出現したパターンを集める
            final Set<DaySheetNamingTypes> kinds = new LinkedHashSet<>();

            for (final String name : daySheetNames) {

                final DaySheetNamingTypes kind = this.resolveOneNaming(name);
                kinds.add(kind);

            }

            /* パターン数 */
            final int kindCount = kinds.size();

            if (kindCount == 1) {

                // 単一の場合

                // そのパターン
                result = kinds.iterator().next();

            } else {

                // 複数の場合

                // 混在
                result = DaySheetNamingTypes.MIXED;

            }

        }

        return result;

    }

    /**
     * 1 シート名のパターンを決める。
     *
     * @since 0.1.0
     *
     * @param sheetName
     *                  シート名
     *
     * @return パターン。日シートでなければ NONE
     */
    private DaySheetNamingTypes resolveOneNaming(final String sheetName) {

        final DaySheetNamingTypes result;
        final String              normalized = this.normalizeSheetName(sheetName);
        final boolean             number     = DiarySheetPatternTypes.DAY_NUMBER.getCompiled().matcher(normalized)
            .matches();
        final boolean             numberDay  = DiarySheetPatternTypes.DAY_NUMBER_DAY.getCompiled().matcher(normalized)
            .matches();
        final boolean             dai        = DiarySheetPatternTypes.DAY_DAI_NUMBER_DAY.getCompiled()
            .matcher(normalized).matches();

        if (number) {

            // 数字のみの場合

            // NUMBER
            result = DaySheetNamingTypes.NUMBER;

        } else if (numberDay) {

            // 数字＋日の場合

            // NUMBER_DAY
            result = DaySheetNamingTypes.NUMBER_DAY;

        } else if (dai) {

            // 第＋数字＋日の場合

            // DAI_NUMBER_DAY
            result = DaySheetNamingTypes.DAI_NUMBER_DAY;

        } else {

            // それ以外の場合

            // 指定無し
            result = DaySheetNamingTypes.NONE;

        }

        return result;

    }

}
