package cn.fintecher.fplms.common.utils;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 *  @author: qijigui
 * @Date: 2018-11-10 10:04
 * @Description:
 */
public class ExcelImportUtil {

    private static final Logger logger = LoggerFactory.getLogger(ExcelImportUtil.class);

    public static Object parseDataToClassModel(Class<?> tClass, Map<String, String> map) {
        Field[] declaredFields = tClass.getDeclaredFields();
        Object object = null;
        try {
            object = tClass.newInstance();
            for (Field field : declaredFields) {
                field.setAccessible(true);
                field.set(object, fomatValue(field, map.get(field.getAnnotation(ExcelAnno.class).excelCol()), null, 0, "", 0));
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return object;
    }

    /**
     * 格式化数据
     *
     * @param field
     * @param cellValue
     * @return
     */
    public static Object fomatValue(Field field, String cellValue, List<String> errorList, long rowIndex, String colStr, int sheetNum) {
        if (StringUtils.isEmpty(cellValue)) {
            return null;
        }
        Object obj = null;
        ExcelAnno.FieldDataType fieldDataType = field.getAnnotation(ExcelAnno.class).fieldDataType();
        String title = field.getAnnotation(ApiModelProperty.class).value();
        switch (fieldDataType) {
            case STRING:
                obj = cellValue;
                break;
            case INTEGER:
                try {
                    obj = Integer.parseInt(cellValue);
                } catch (NumberFormatException e) {
                    logger.error(e.getMessage(), e);
                    errorList.add(createErrorStr(cellValue, "数值格式，例如1,2,3...", rowIndex, colStr, sheetNum, title));
                }
                break;
            case LONG:
                try {
                    obj = Long.parseLong(cellValue);
                } catch (NumberFormatException e) {
                    logger.error(e.getMessage(), e);
                    errorList.add(createErrorStr(cellValue, "数值格式，例如1,2,3...", rowIndex, colStr, sheetNum, title));
                }
                break;
            case DOUBLE:
                try {
                    BigDecimal bigDecimal = new BigDecimal(cellValue.replaceAll(",", ""));
                    obj = Math.abs(bigDecimal.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue());
                } catch (NumberFormatException e) {
                    logger.error(e.getMessage(), e);
                    errorList.add(createErrorStr(cellValue, "数值格式，例如1,2,3...", rowIndex, colStr, sheetNum, title));
                }
                break;
            case BIGDICIMAL:
                try {
                    obj = new BigDecimal(cellValue);
                } catch (NumberFormatException e) {
                    logger.error(e.getMessage(), e);
                    errorList.add(createErrorStr(cellValue, "数值格式，例如1,2,3...", rowIndex, colStr, sheetNum, title));
                }
                break;
            case DATE:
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
                        errorList.add(createErrorStr(cellValue, "日期格式，例如yyyy-MM-dd,yyyy/MM/dd,yyyyMMdd,yyyy.MM.dd,MM/dd/yyyy,M/dd/yy", rowIndex, colStr, sheetNum, title));
                    }
                } catch (Exception e) {

                }
                break;
            case DATETIME:
                try {
                    obj = ZwDateUtil.getUtilDate(cellValue, Constants.DATE_TIME_PATTERN);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                    errorList.add(createErrorStr(cellValue, "时间格式，例如yyyy-MM-dd HH:mm:ss", rowIndex, colStr, sheetNum, title));
                }
                break;
            case ENUM:
                try {
                    obj = EnumUtil.getEnumByString(field.getType().getSimpleName(), cellValue);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                    errorList.add(createErrorStr(cellValue, "枚举格式，详情请联系管理员", rowIndex, colStr, sheetNum, title));
                }
                break;
            default:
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
    private static String createErrorStr(String cellValue, String remark, long rowIndex, String colStr, int sheetNum, String title) {
        return String.format("第【%s】个sheet页的第【%s】行第【%s】列【%s】的值【%s】应该为【%s】", sheetNum, rowIndex, colStr, title, cellValue, remark);
    }

    /**
     * @return void
     * @Author fan.cheng
     * 功能描述: 校验Excel模板一致性
     * 方法名:<validExcel>
     * @Date 2019/12/25 11:28
     * @Param [tClass, integerList, errorList]
     **/
    public static void validExcel(Class<?> tClass, List<Map<String, String>> integerList, List<String> errorList) {
        Map<String, String> map = integerList.get(0);
        Field[] declaredFields = tClass.getDeclaredFields();
        for (Map.Entry<String, String> colEntry: map.entrySet()) {
            filed:
            for (Field field : declaredFields) {
                field.setAccessible(true);
                String excelCol = field.getAnnotation(ExcelAnno.class).excelCol();
                String cellName = field.getAnnotation(ExcelAnno.class).cellName();
                if (Objects.equals(colEntry.getKey(), excelCol)) {
                    if (Objects.equals(colEntry.getValue(), cellName)) {
                        break filed;
                    } else {
                        errorList.add(excelCol + "列" + "应是" + cellName);
                    }
                }
            }
        }
    }
}
