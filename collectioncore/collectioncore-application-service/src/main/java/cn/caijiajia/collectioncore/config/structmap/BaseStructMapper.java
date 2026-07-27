package cn.caijiajia.collectioncore.config.structmap;

import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public abstract class BaseStructMapper {
    String mapStringList(List<String> stringList) {
        if (stringList == null) {
            return null;
        }
        return Joiner.on(",").join(stringList);
    }

    String mapJSONObject(JSONObject jsonObject) {
        if (jsonObject == null) {
            return null;
        }
        return jsonObject.toJSONString();
    }

    JSONObject mapObjectFromString(String string) {
        if (string == null) {
            return null;
        }
        return JSONObject.parseObject(string);
    }

    List<String> mapListFromString(String string) {
        if (string == null) {
            return null;
        }
        return Lists.newArrayList(Splitter.on(",").split(string));
    }

}
