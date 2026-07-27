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
 * 身份证号脱敏工具
 *
 * @author gk
 *
 */
@Slf4j
public class NewIdCardSerializer implements ObjectSerializer {

    @Override
    public void write(JSONSerializer serializer, Object value, Object fieldName, Type fieldType, int features) {
        if (StringUtils.isBlank(value.toString())) {
            serializer.write("-");
            return;
        }

        if (value.toString().length() < 18) {
            log.warn("非法的身份证号，请检查并消除：{}", value);
            serializer.write("非法身份证号");
            return;
        }

        String after;
        try {
            after = PrivacyUtil.encryptSensitiveInfo(value.toString(), DesensitizationType.ID_CARD.getCode());
        } catch (Exception e) {
            log.warn("身份证号脱敏发生异常：{}", value.toString(), e);
            after = "****";
        }

        if (log.isDebugEnabled()) {
            log.debug("序列化身份证号：{} -> {}", value, after);
        }

        serializer.write(after);
    }

}
