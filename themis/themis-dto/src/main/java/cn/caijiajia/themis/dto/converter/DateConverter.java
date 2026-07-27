package cn.caijiajia.themis.dto.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.converters.ReadConverterContext;
import com.alibaba.excel.converters.WriteConverterContext;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.util.DateUtils;
import com.alibaba.excel.util.StringUtils;

import java.util.Date;
import java.util.Objects;

/**
 * @author zph
 * @date 2024/4/19 14:58
 */
public class DateConverter implements Converter<Date> {

    // 所支持的java类型
    @Override
    public Class<?> supportJavaTypeKey() {
        return String.class;
    }

    // 所支持的Excel枚举类型
    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.DATE;
    }

    /**
     * 这里读的时候会调用
     * @param context	上下文对象  可以获取当前读的单元格的文字内容
     * @return			格式化后的值
     */
    @Override
    public Date convertToJavaData(ReadConverterContext<?> context) {
        return null;
    }

    /**
     * 这里是写的时候会调用 通常情况可以不用管
     * @param context	上下文对象
     * @return  WriteCellData<?>
     */
    @Override
    public WriteCellData<?> convertToExcelData(WriteConverterContext<Date> context) {
        if(Objects.isNull(context.getValue())){
            return new WriteCellData<>(CellDataTypeEnum.DATE, StringUtils.EMPTY);
        }
        if(context.getValue().getTime() == 0){
            return new WriteCellData<>(CellDataTypeEnum.DATE, StringUtils.EMPTY);
        }
        String format = DateUtils.format(context.getValue(), "yyyy-MM-dd");
        return new WriteCellData<>(format);
    }

}

