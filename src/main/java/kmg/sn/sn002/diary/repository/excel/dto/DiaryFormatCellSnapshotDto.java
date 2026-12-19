package kmg.sn.sn002.diary.repository.excel.dto;

import org.apache.poi.ss.usermodel.CellType;

import kmg.core.infrastructure.type.KmgString;

/**
 * 行再構成前のセル値スナップショット
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryFormatCellSnapshotDto {

    /**
     * セル型
     *
     * @since 0.1.0
     */
    private final CellType type;

    /**
     * 真偽値
     *
     * @since 0.1.0
     */
    private final boolean booleanValue;

    /**
     * 数値
     *
     * @since 0.1.0
     */
    private final double numericValue;

    /**
     * 文字列
     *
     * @since 0.1.0
     */
    private final String stringValue;

    /**
     * 数式
     *
     * @since 0.1.0
     */
    private final String formula;

    /**
     * エラー値
     *
     * @since 0.1.0
     */
    private final byte errorValue;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param type
     *                     セル型
     * @param booleanValue
     *                     真偽値
     * @param numericValue
     *                     数値
     * @param stringValue
     *                     文字列
     * @param formula
     *                     数式
     * @param errorValue
     *                     エラー値
     */
    public DiaryFormatCellSnapshotDto(final CellType type, final boolean booleanValue, final double numericValue,
        final String stringValue, final String formula, final byte errorValue) {

        this.type = type;
        this.booleanValue = booleanValue;
        this.numericValue = numericValue;
        this.stringValue = stringValue;
        this.formula = formula;
        this.errorValue = errorValue;

    }

    /**
     * 真偽値を返す。
     *
     * @since 0.1.0
     *
     * @return 真偽値
     */
    public boolean getBooleanValue() {

        final boolean result = this.booleanValue;
        return result;

    }

    /**
     * エラー値を返す。
     *
     * @since 0.1.0
     *
     * @return エラー値
     */
    public byte getErrorValue() {

        final byte result = this.errorValue;
        return result;

    }

    /**
     * 数式を返す。
     *
     * @since 0.1.0
     *
     * @return 数式
     */
    public String getFormula() {

        final String result = this.formula;
        return result;

    }

    /**
     * 数値を返す。
     *
     * @since 0.1.0
     *
     * @return 数値
     */
    public double getNumericValue() {

        final double result = this.numericValue;
        return result;

    }

    /**
     * 文字列を返す。
     *
     * @since 0.1.0
     *
     * @return 文字列
     */
    public String getStringValue() {

        final String result = this.stringValue;
        return result;

    }

    /**
     * セル型を返す。
     *
     * @since 0.1.0
     *
     * @return セル型
     */
    public CellType getType() {

        final CellType result = this.type;
        return result;

    }

    /**
     * 空白相当か。
     *
     * @since 0.1.0
     *
     * @return 空白相当なら true
     */
    public boolean isBlankLike() {

        final boolean result;

        if (this.type == null) {

            result = true;

        } else {

            result = switch (this.type) {

                case BLANK   -> true;
                case STRING  -> KmgString.isBlank(this.stringValue);
                case FORMULA -> KmgString.isBlank(this.formula);
                // $CASES-OMITTED$
                default -> false;

            };

        }

        return result;

    }

}
