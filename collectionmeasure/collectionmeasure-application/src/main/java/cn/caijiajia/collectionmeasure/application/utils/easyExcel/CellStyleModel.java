package cn.caijiajia.collectionmeasure.application.utils.easyExcel;

import lombok.Data;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFColor;

/**
 * @author qiumingli
 */
@Data
public class CellStyleModel {
    /**
     * sheet名称
     */
    private String sheetName;
    /**
     * 列索引
     */
    private int colIndex;
    /**
     * 行索引
     */
    private int rowIndex;

    /**
     * 字体颜色
     */
    private Object fontColor;
    /**
     * 背景颜色
     */
    private Object backgroundColor;

    private Short backgroundColorByIndex;
    /**
     * 得到RBG自定义颜色
     *
     * @param redNum   红色数值
     * @param greenNum 绿色数值
     * @param blueNum  蓝色数值
     * @return XSSFColor
     */
    public static XSSFColor getRGBColor(int redNum, int greenNum, int blueNum) {
        return new XSSFColor(new byte[]{(byte) redNum, (byte) greenNum, (byte) blueNum}, new DefaultIndexedColorMap());
    }
    /**
     * 生成背景颜色样式信息
     *
     * @param sheetName       sheet页名称
     * @param rowIndex        行号
     * @param columnIndex     列号
     * @param backgroundColor 背景颜色
     * @return CellStyleModel
     */
    public static CellStyleModel createBackgroundColorCellStyleModel(String sheetName, int rowIndex, int columnIndex, Object backgroundColor) {
        return createCellStyleModel(sheetName, rowIndex, columnIndex, backgroundColor);
    }
    /**
     * 生成背景颜色样式信息（支持自定义RGB颜色）
     *
     * @param sheetName   sheet页名称
     * @param rowIndex    行号
     * @param columnIndex 列号
     * @param redNum      红色数值
     * @param greenNum    绿色数值
     * @param blueNum     蓝色数值
     * @return CellStyleModel
     */
    public static CellStyleModel createBackgroundColorCellStyleModel(String sheetName, int rowIndex, int columnIndex
            , int redNum, int greenNum, int blueNum) {
        XSSFColor backgroundColor = getRGBColor(redNum, greenNum, blueNum);
        return createBackgroundColorCellStyleModel(sheetName, rowIndex, columnIndex, backgroundColor);
    }

    /**
     * 生成样式信息
     *
     * @param sheetName           sheet页名称
     * @param rowIndex            行号
     * @param columnIndex         列号
     * @param backgroundColor     背景颜色
     * @return CellStyleModel
     */
    public static CellStyleModel createCellStyleModel(String sheetName, int rowIndex, int columnIndex, Object backgroundColor
            ) {
        CellStyleModel cellStyleModel = new CellStyleModel();
        //sheet页名称
        cellStyleModel.setSheetName(sheetName);
        //行号
        cellStyleModel.setRowIndex(rowIndex);
        //列号
        cellStyleModel.setColIndex(columnIndex);
        //背景颜色
        backgroundColor = backgroundColor != null && (!(backgroundColor instanceof XSSFColor))
                ? null : backgroundColor;
        cellStyleModel.setBackgroundColor(backgroundColor);
        return cellStyleModel;
    }

    /**
     * 生成样式信息
     * @param sheetName         页名
     * @param rowIndex          行索引
     * @param columnIndex       列索引
     * @param backgroundColor   背景颜色
     * @return CellStyleModel
     */
    public static CellStyleModel createCellStyleModel(String sheetName, int rowIndex, int columnIndex, Short backgroundColor
    ) {
        CellStyleModel cellStyleModel = new CellStyleModel();
        //sheet页名称
        cellStyleModel.setSheetName(sheetName);
        //行号
        cellStyleModel.setRowIndex(rowIndex);
        //列号
        cellStyleModel.setColIndex(columnIndex);
        //背景颜色
        cellStyleModel.setBackgroundColorByIndex(backgroundColor);
        return cellStyleModel;
    }
}
