package cn.caijiajia.themis.application.excel;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.domain.enums.ResponseCode;

import java.lang.reflect.Field;
import java.util.Objects;

/**
 * The type Excel field valid tool.
 *
 * @author liuxiang2640
 * @date 2023 /11/8 description: excel字段校验工具
 */
public class ExcelFieldValidTool {

    /**
     * Valid.
     *
     * @param object the object
     */
    public static void valid(Object object) {
        Field[] fields = object.getClass().getDeclaredFields();
        for (Field field : fields) {
            field.setAccessible(true);
            Object fieldValue;
            try {
                fieldValue = field.get(object);
            } catch (IllegalAccessException e) {
                throw new CjjClientException(ResponseCode.EXCEL_DATA_ILLEGAL.getCode(),  field.getAnnotation(ExcelFieldValid.class).message());
            }
            boolean isExcelValid = field.isAnnotationPresent(ExcelFieldValid.class);
            if (isExcelValid && Objects.isNull(fieldValue)) {
                throw new CjjClientException(ResponseCode.EXCEL_DATA_ILLEGAL.getCode(),  field.getAnnotation(ExcelFieldValid.class).message());
            }

        }
    }
}
