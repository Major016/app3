package cn.fintecher.fplms.service.model.serializer;

import cn.fintecher.fplms.service.utils.PriceFormatUtils;
import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;

import java.io.IOException;
import java.lang.reflect.Type;
import java.math.BigDecimal;

/**
 * 金额格式化
 *
 * @author shijianpeng
 */
public class PriceSerializer implements ObjectSerializer {
    @Override
    public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType, int features) throws IOException {
        if (object == null) {
            serializer.write(null);
            return;
        }
        if (object instanceof BigDecimal) {
            String after = PriceFormatUtils.getStringFormatValue((BigDecimal) object);
            serializer.write(after);
            return;
        }
        if (object instanceof Integer) {
            String after = PriceFormatUtils.getStringFormatValue(object, true);
            serializer.write(after);
            return;
        }
        serializer.write(object);
    }
}
