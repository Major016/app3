package cn.caijiajia.collection.bo.colcrm;

import cn.caijiajia.echo.common.util.DesensitizedUtils;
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
	public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType, int features) throws IOException {

		if (StringUtils.isBlank(object.toString()) || object.toString().length() < 10) {
			log.info("非法的银行卡号，请检查并消除：{}", object.toString());
			serializer.write("非法的银行卡号");
			return;
		}

		String after = DesensitizedUtils.bankCard(object.toString());

		if (log.isDebugEnabled()) {
			log.debug("序列化银行卡号：{} -> {}", object.toString(), after);
		}

		serializer.write(after);
	}
}
