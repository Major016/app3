package cn.caijiajia.collection.common.serialzer;

import cn.caijiajia.collection.common.utils.DesensitizedUtils;
import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.lang.reflect.Type;

@Slf4j
public class AddressSerializer implements ObjectSerializer {

    @Override
    public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType, int features) {
        if (StringUtils.isBlank(object.toString())) {
            serializer.write("-");
            return;
        }

        String after;
        try {
            after = DesensitizedUtils.desensitizedAddress(object.toString());
        } catch (Exception e) {
            log.warn("地址脱敏失败，address = {}", object, e);
            after = "****";
        }

        if (log.isDebugEnabled()) {
            log.debug("序列化地址：{} -> {}", object.toString(), after);
        }

        serializer.write(after);
    }
}
