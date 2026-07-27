package cn.caijiajia.collection.common.serialzer;

import cn.caijiajia.collection.common.utils.DesensitizedUtils;
import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.lang.reflect.Type;

@Slf4j
public class NameSerializer implements ObjectSerializer{
    @Override
    public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType, int features) {

        if (object == null || StringUtils.isBlank(object.toString())) {
            serializer.write("");
            return;
        }

        String after;
        try {
            after = DesensitizedUtils.desensitizedName(object.toString());
        } catch (Exception e) {
            log.warn("姓名脱敏发生异常：{}", object.toString(), e);
            after = "****";
        }

        serializer.write(after);
    }
}
