package cn.caijiajia.collection.common.serialzer;

import cn.caijiajia.collection.common.utils.DesensitizedUtils;
import cn.caijiajia.collectionbase.enums.DesensitizationType;
import cn.caijiajia.collectionbase.util.PrivacyUtil;
import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Type;

/**
 * 手机号码脱敏工具
 * 
 * @author gk
 *
 */
@Slf4j
public class NewMobileLastSerializer implements ObjectSerializer {

	@Override
	public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType,
                      int features) {

		if (StringUtils.isBlank(object.toString())) {
			serializer.write("-");
			return;
		}

		if (object.toString().length() < 11) {
			log.warn("非法的手机号码，请检查并消除：{}", object.toString());
			serializer.write("非法的手机号码");
			return;
		}

		String after;
		try {
			after = PrivacyUtil.encryptSensitiveInfo(object.toString(), DesensitizationType.PHONE.getCode());
		} catch (Exception e) {
			log.warn("手机号码脱敏发生异常：{}", object.toString(), e);
			after = "****";
		}

		if (log.isDebugEnabled()) {
			log.debug("序列化手机号码：{} -> {}", object.toString(), after);
		}

		serializer.write(after);
	}
}
