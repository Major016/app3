package cn.fintecher.fplms.service.utils;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;

public class ExcelUtils {

    public static String getCellStringVal(Cell cell) {
        CellType cellType = cell.getCellType();
        switch (cellType) {
            case NUMERIC:
                return cell.getStringCellValue();
            case STRING:
                return cell.getStringCellValue();
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            case ERROR:
                return String.valueOf(cell.getErrorCellValue());
            default:
                return StringUtils.EMPTY;
        }
    }

    /**
     * 提取Excel单元格值并转换为字符串，特别针对工作手机账号数据优化处理。
     *
     * 该方法针对从Excel中提取工作手机账号信息进行优化，其中数值类型（如电话号码）需要先转换为长整数
     * 再转为字符串，这样可以防止科学记数法或小数精度丢失的问题。
     *
     * @param cell Excel单元格对象
     * @return 单元格值的字符串表示，如果单元格为空或类型不支持则返回空字符串：
     *         - 数值型：转换为长整数后再转为字符串（例如："13800138000"）
     *         - 文本型：直接返回
     *         - 布尔型：转换为 "true" 或 "false"
     *         - 公式型：返回公式表达式本身
     *         - 空白型：返回空字符串 ""
     *         - 错误型：返回错误代码
     *         - 其他类型：返回空字符串
     */
    public static String getMobileAccountExcelCellStringVal(Cell cell) {
        if (cell == null) {
            return StringUtils.EMPTY;
        }

        CellType cellType = cell.getCellType();
        switch (cellType) {
            case NUMERIC:
                return String.valueOf((long)cell.getNumericCellValue());
            case STRING:
                return cell.getStringCellValue();
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case ERROR:
                return String.valueOf(cell.getErrorCellValue());
            default:
                return StringUtils.EMPTY;
        }
    }
}
