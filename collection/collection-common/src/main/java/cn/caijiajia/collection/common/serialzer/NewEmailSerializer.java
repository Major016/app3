package cn.caijiajia.collection.common.serialzer;

import cn.caijiajia.collection.common.utils.DesensitizedUtils;
import cn.caijiajia.collectionbase.enums.DesensitizationType;
import cn.caijiajia.collectionbase.util.PrivacyUtil;
import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.lang.reflect.Type;

@Slf4j
public class NewEmailSerializer implements ObjectSerializer {

    @Override
    public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType, int features) throws IOException {

        if (StringUtils.isBlank(object.toString())) {
            serializer.write("-");
            return;
        }

        String after = PrivacyUtil.encryptSensitiveInfo(object.toString(), DesensitizationType.EMAIL.getCode());

        if (log.isDebugEnabled()) {
            log.debug("序列化邮箱：{} -> {}", object.toString(), after);
        }

        serializer.write(after);
    }
}
