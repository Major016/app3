package cn.caijiajia.aresplus.dto.serializer;

import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;

import java.io.IOException;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 金额格式化：分转元
 *
 * @author shijianpeng
 */
public class PriceToYuanSerializer implements ObjectSerializer {
    @Override
    public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType, int features) throws IOException {
        // 判断是否为空
        if (object == null) {
            serializer.write(null);
            return;
        }
        // 判断是否为BigDecimal
        if (object instanceof BigDecimal) {
            BigDecimal before = (BigDecimal) object;
            // 除以100
            BigDecimal after = before.divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            serializer.write(after);
            return;
        }
        serializer.write(object);
    }
}
