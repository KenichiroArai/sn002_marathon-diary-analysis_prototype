package kmg.sn.sn002.diaryformat.repository.excel.dto;

import org.apache.poi.ss.usermodel.CellStyle;

/**
 * 日シートへ適用する正規セルスタイル一式
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryFormatCanonicalStylesDto {

    /**
     * ヘッダ（黄・太字・中央・罫線）
     *
     * @since 0.1.0
     */
    private final CellStyle header;

    /**
     * ヘッダの合計時間数式（黄・太字・中央・罫線・[h]:mm:ss）
     *
     * @since 0.1.0
     */
    private final CellStyle headerTotalTime;

    /**
     * データ（左揃え・罫線）
     *
     * @since 0.1.0
     */
    private final CellStyle dataLeft;

    /**
     * データ（中央揃え・罫線）
     *
     * @since 0.1.0
     */
    private final CellStyle dataCenter;

    /**
     * データ（中央揃え・罫線・h:mm）
     *
     * @since 0.1.0
     */
    private final CellStyle dataCenterTime;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param header
     *                        ヘッダ
     * @param headerTotalTime
     *                        ヘッダの合計時間数式
     * @param dataLeft
     *                        データ左揃え
     * @param dataCenter
     *                        データ中央揃え
     * @param dataCenterTime
     *                        データ中央揃え時刻
     */
    public DiaryFormatCanonicalStylesDto(final CellStyle header, final CellStyle headerTotalTime,
        final CellStyle dataLeft, final CellStyle dataCenter, final CellStyle dataCenterTime) {

        this.header = header;
        this.headerTotalTime = headerTotalTime;
        this.dataLeft = dataLeft;
        this.dataCenter = dataCenter;
        this.dataCenterTime = dataCenterTime;

    }

    /**
     * データ中央揃えを返す。
     *
     * @since 0.1.0
     *
     * @return スタイル
     */
    public CellStyle getDataCenter() {

        final CellStyle result = this.dataCenter;
        return result;

    }

    /**
     * データ中央揃え時刻を返す。
     *
     * @since 0.1.0
     *
     * @return スタイル
     */
    public CellStyle getDataCenterTime() {

        final CellStyle result = this.dataCenterTime;
        return result;

    }

    /**
     * データ左揃えを返す。
     *
     * @since 0.1.0
     *
     * @return スタイル
     */
    public CellStyle getDataLeft() {

        final CellStyle result = this.dataLeft;
        return result;

    }

    /**
     * ヘッダを返す。
     *
     * @since 0.1.0
     *
     * @return スタイル
     */
    public CellStyle getHeader() {

        final CellStyle result = this.header;
        return result;

    }

    /**
     * ヘッダの合計時間数式を返す。
     *
     * @since 0.1.0
     *
     * @return スタイル
     */
    public CellStyle getHeaderTotalTime() {

        final CellStyle result = this.headerTotalTime;
        return result;

    }

}
