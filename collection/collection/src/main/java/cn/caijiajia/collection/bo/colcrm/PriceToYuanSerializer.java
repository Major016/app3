package cn.caijiajia.collection.bo.colcrm;

import cn.caijiajia.collection.util.PriceFormatUtils;
import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.lang.reflect.Type;

/**
 * 货币元格式化
 */
@Slf4j
public class PriceToYuanSerializer implements ObjectSerializer {

	@Override
	public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType, int features) throws IOException {

		Long value = null;

		if (object == null) {
			serializer.write(null);
			return;
		}

		try {
			if (object instanceof String) {
				if (StringUtils.isNumeric((String) object)) {
					value = Long.valueOf((String) object);
				} else {
					serializer.write("-");
					return;
				}
			} else if (object instanceof Integer) {
				value = ((Integer) object).longValue();
			} else if (object instanceof Long) {
				value = (Long) object;
			} else {
				serializer.write("N/A");
				return;
			}
		} catch (Exception e) {
			log.warn("金额转换为分 - 异常 - {}", e.getMessage(), e);
			serializer.write("#ERROR#");
			return;
		}

		String after = PriceFormatUtils.getStringFormatValue(value, true);
		serializer.write(after);
	}
}
