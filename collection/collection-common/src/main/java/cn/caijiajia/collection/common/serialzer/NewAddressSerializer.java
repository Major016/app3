package cn.caijiajia.collection.common.serialzer;

import cn.caijiajia.collectionbase.util.PrivacyUtil;
import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Type;

@Slf4j
public class NewAddressSerializer implements ObjectSerializer {

    @Override
    public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType, int features) {
        String before = object.toString();
        if (StringUtils.isBlank(before)) {
            serializer.write("-");
            return;
        }

        String after;
        try {
            after = PrivacyUtil.address(before, before.length());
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
