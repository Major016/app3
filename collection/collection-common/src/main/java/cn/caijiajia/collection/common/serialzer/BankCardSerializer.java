package cn.caijiajia.collection.common.serialzer;

import cn.caijiajia.collection.common.utils.DesensitizedUtils;
import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.lang.reflect.Type;

/**
 * 银行卡号脱敏工具
 * 
 * @author gk
 *
 */
@Slf4j
public class BankCardSerializer implements ObjectSerializer {

	@Override
	public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType,
                      int features) {

		if (StringUtils.isBlank(object.toString())) {
			serializer.write("-");
			return;
		}

		if (object.toString().length() < 10) {
			log.warn("非法的银行卡号，请检查并消除：{}", object.toString());
			serializer.write("非法的银行卡号");
			return;
		}

		String after;
		try {
			after = DesensitizedUtils.desensitizeBankCard(object.toString());
		} catch (Exception e) {
			log.warn("银行卡号脱敏发生异常：{}", object.toString(), e);
			after = "****";
		}

		if (log.isDebugEnabled()) {
			log.debug("序列化银行卡号：{} -> {}", object.toString(), after);
		}

		serializer.write(after);
	}
}
