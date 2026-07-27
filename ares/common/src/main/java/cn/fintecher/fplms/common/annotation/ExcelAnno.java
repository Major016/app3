package cn.fintecher.fplms.common.annotation;

import java.lang.annotation.*;

/**
 * Excel导入注解
 * @Author: PeiShouWen
 * @Description: Excel导入注解
 * @Date 15:04 2017/3/3
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface ExcelAnno {

    /**
     * 在excel文件中某列数据的名称a
     *
     * @return 名称
     */
    String cellName() default "";

    /**
     * 报表类型（报表专用）
     *
     * @return 报表类型
     */
    String reportType() default "";

    /**
     * 在excel对应的列
     *
     * @return
     */
    String excelCol() default "";

    /**
     * 实体中的字段类型
     *
     * @return
     */
    FieldDataType fieldDataType() default FieldDataType.STRING;

    /**
     * 案件导入时对应的数据类型
     *
     * @return
     */
    FieldType fieldType() default FieldType.CASE;

    /**
     * 是否必输
     *
     * @return
     */
    FieldInput fieldInput() default FieldInput.NO;

    /**
     * 实体中的字段类型枚举
     */
    enum FieldDataType {
        //字符串
        STRING,
        INTEGER,
        DOUBLE,
        DATE,
        DATETIME,
        BIGDICIMAL,
        PERCENT,
        ENUM,
        LONG
    }

    /**
     * 字段是否必输
     */
    enum FieldInput {
        //是否
        YES,
        NO
    }

    /**
     * 字段属性类型
     */
    enum FieldType {
        //属性
        CASE,
        CONTRACT,
        PERSONAL,
        PERSONAL_HOUSE,
        PERSONAL_INCOME,
        PERSONAL_CONTACT,
        PERSONAL_CONTACT_POOL,
        PRODUCT,
        PRODUCT_SERIES,
        PERSONAL_JOB,
        PERSONAL_BANK,
        CAR_INFO,
        GPS_INFO
    }

}
