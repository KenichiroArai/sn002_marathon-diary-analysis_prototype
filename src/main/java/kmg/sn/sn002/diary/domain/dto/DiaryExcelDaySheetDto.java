package kmg.sn.sn002.diary.domain.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import kmg.sn.sn002.diary.application.model.DiaryExcelDaySheetModel;

/**
 * 日シート 1 枚のヘッダ（repository との受け渡し）
 *
 * @author KenichiroArai
 *
 * @since 0.1.0
 *
 * @version 0.1.0
 */
public class DiaryExcelDaySheetDto {

    /**
     * シート名
     *
     * @since 0.1.0
     */
    private final String sheetName;

    /**
     * 1 行目のヘッダ（生）
     *
     * @since 0.1.0
     */
    private final List<String> rawHeaders;

    /**
     * ヘッダと同じ並びの Excel 列番号（1 始まり）
     *
     * @since 0.1.0
     */
    private final List<Integer> headerColumns;

    /**
     * コンストラクタ
     *
     * @since 0.1.0
     *
     * @param sheetName
     *                       シート名
     * @param rawHeaders
     *                       1 行目のヘッダ（生）
     * @param headerColumns
     *                       ヘッダと同じ並びの Excel 列番号（1 始まり）
     */
    public DiaryExcelDaySheetDto(final String sheetName, final List<String> rawHeaders,
        final List<Integer> headerColumns) {

        this.sheetName = sheetName;
        this.rawHeaders = new ArrayList<>(rawHeaders);
        this.headerColumns = new ArrayList<>(headerColumns);

    }

    /**
     * ヘッダと同じ並びの Excel 列番号を返す。
     *
     * @since 0.1.0
     *
     * @return 列番号
     */
    public List<Integer> getHeaderColumns() {

        final List<Integer> result = Collections.unmodifiableList(this.headerColumns);
        return result;

    }

    /**
     * 1 行目のヘッダ（生）を返す。
     *
     * @since 0.1.0
     *
     * @return ヘッダ
     */
    public List<String> getRawHeaders() {

        final List<String> result = Collections.unmodifiableList(this.rawHeaders);
        return result;

    }

    /**
     * シート名を返す。
     *
     * @since 0.1.0
     *
     * @return シート名
     */
    public String getSheetName() {

        final String result = this.sheetName;
        return result;

    }

    /**
     * 業務モデルへ変換する。
     *
     * @since 0.1.0
     *
     * @return 業務モデル
     */
    public DiaryExcelDaySheetModel toModel() {

        final DiaryExcelDaySheetModel result
            = new DiaryExcelDaySheetModel(this.sheetName, this.rawHeaders, this.headerColumns);
        return result;

    }

}
