package cn.fintecher.fplms.common.utils;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName CsvImportUtil
 * @Description TODD
 * @Author fan.cheng
 * @Date 2019/8/16 14:27
 **/
public class CsvImportUtil {

    private static final Logger logger = LoggerFactory.getLogger(CsvImportUtil.class);

    /**
     * 格式化数据
     *
     * @param field
     * @param cellValue
     * @return
     */
    public static Object fomatValue(Field field, String cellValue, String fileIdType, int row, List<String> errorList, String method) {
        if (StringUtils.isEmpty(cellValue)) {
            return null;
        }
        Object obj = null;
        switch (fileIdType) {
            case "STRING":
                obj = cellValue;
                break;
            case "INTEGER":
                try {
                    obj = Integer.parseInt(cellValue);
                } catch (NumberFormatException e) {
                    logger.error(e.getMessage(), e);
                    errorList.add(createErrorStr(cellValue, "数值格式，例如1,2,3...", row, fileIdType, method));
                }
                break;
            case "LONG":
                try {
                    obj = Long.parseLong(cellValue);
                } catch (NumberFormatException e) {
                    logger.error(e.getMessage(), e);
                    errorList.add(createErrorStr(cellValue, "数值格式，例如1,2,3...", row, fileIdType, method));
                }
                break;
            case "DOUBLE":
                try {
                    BigDecimal bigDecimal = new BigDecimal(cellValue.replaceAll(",", ""));
                    obj = Math.abs(bigDecimal.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue());
                } catch (NumberFormatException e) {
                    logger.error(e.getMessage(), e);
                    errorList.add(createErrorStr(cellValue, "数值格式，例如1,2,3...", row, fileIdType, method));
                }
                break;
            case "BIGDECIMAL":
                try {
                    obj = new BigDecimal(cellValue);
                } catch (NumberFormatException e) {
                    logger.error(e.getMessage(), e);
                    errorList.add(createErrorStr(cellValue, "数值格式，例如1,2,3...", row, fileIdType, method));
                }
                break;
            case "DATE":
                try {
                    if (cellValue.matches("\\d{4}/\\d{1,2}/\\d{1,2}")) {
                        obj = ZwDateUtil.getUtilDate(cellValue, "yyyy/MM/dd");
                    } else if (cellValue.matches("\\d{4}-\\d{2}-\\d{2}")) {
                        obj = ZwDateUtil.getUtilDate(cellValue, "yyyy-MM-dd");
                    } else if (cellValue.matches("^\\d{4}\\d{2}\\d{2}")) {
                        obj = ZwDateUtil.getUtilDate(cellValue, "yyyyMMdd");
                    } else if (cellValue.matches("\\d{4}.\\d{1,2}.\\d{1,2}")) {
                        obj = ZwDateUtil.getUtilDate(cellValue, "yyyy.MM.dd");
                    } else if (cellValue.matches("\\d{1,2}/\\d{1,2}/\\d{4}")) {
                        obj = ZwDateUtil.getUtilDate(cellValue, "MM/dd/yyyy");
                    } else if (cellValue.matches("\\d{1,2}/\\d{1,2}/\\d{2}")) {
                        obj = ZwDateUtil.getUtilDate(cellValue, "M/dd/yy");
                    } else {
                        logger.error("日期格式无法匹配: 值{},列{}", cellValue, field.getName());
                        errorList.add(createErrorStr(cellValue, "日期格式，例如yyyy-MM-dd,yyyy/MM/dd,yyyyMMdd,yyyy.MM.dd,MM/dd/yyyy,M/dd/yy", row, fileIdType, method));
                    }
                } catch (Exception e) {

                }
                break;
            case "DATETIME":
                try {
                    obj = ZwDateUtil.getUtilDate(cellValue, Constants.DATE_TIME_PATTERN);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                    errorList.add(createErrorStr(cellValue, "时间格式，例如yyyy-MM-dd HH:mm:ss", row, fileIdType, method));
                }
                break;
            default:
                try {
                    obj = EnumUtil.getEnumByString(field.getType().getSimpleName(), cellValue);
                    break;
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                    errorList.add(createErrorStr(cellValue, "可能是枚举格式转换失败详情请联系管理员", row, fileIdType, method));
                }
                obj = cellValue;
                break;
        }
        return obj;
    }

    /**
     * 拼装错误信息
     *
     * @param cellValue
     * @param remark
     * @param rowIndex
     * @param colStr
     * @return
     */
    private static String createErrorStr(String cellValue, String remark, long rowIndex, String fileIdType, String method) {
        return String.format("%s第【%s】行【%s】的值【%s】应该为【%s】", method + "-----------", rowIndex, fileIdType, cellValue, remark);
    }

}
