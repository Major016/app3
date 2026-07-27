package cn.caijiajia.themis.dto.serializer;

import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;

import java.lang.reflect.Type;
import java.math.BigDecimal;


/**
 * 金额格式化：元转分
 *
 * @author qiumingli
 */
public class PriceToFenSerializer implements ObjectDeserializer {

    @Override
    public <T> T deserialze(DefaultJSONParser defaultJSONParser, Type type, Object o) {
        // 获取解析器解析后的值
        Object value = defaultJSONParser.parse();
        if (value == null) {
            return null;
        }
        // 判断类型
        if (value instanceof BigDecimal) {
            BigDecimal before = (BigDecimal) value;
            BigDecimal after = before.multiply(BigDecimal.valueOf(100));
            return (T) after;
        }
        // 判断类型
        if (value instanceof Integer) {
            Integer before = (Integer) value;
            BigDecimal after = BigDecimal.valueOf(before).multiply(BigDecimal.valueOf(100));
            return (T) after;
        }
        return null;
    }

    @Override
    public int getFastMatchToken() {
        return 0;
    }
}
