package cn.caijiajia.textengine.common.domain;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 聊天内容
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {


    /**
     * 角色
     */
    private String role;


    /**
     * 内容
     */
    private String content;


    /**
     * 扩展信息，情绪、意图、后续的问题id等待可以方这里面
     */
    @Builder.Default
    private Map<String, Object> extendData = new ConcurrentHashMap<>();


    /**
     * 添加扩展信息
     *
     * @param key  key
     * @param temp temp
     */
    public void addExtendData(String key, Object temp) {
        this.extendData.put(key, temp);
    }

    /**
     * 获取扩展
     * @param key key
     * @param clazz clazz
     * @return T
     * @param <T> T
     */
    public <T> T getExtendData(String key, Class<T> clazz) {
        Object o = this.extendData.get(key);
        if (Objects.nonNull(o) && StringUtils.isNotBlank(o.toString())) {
            return JSONObject.parseObject(JSONObject.toJSONString(o), clazz);
        }

        return null;
    }

    /**
     * 获取扩展信息
     * @param key key
     * @param clazz clazz
     * @return  List<T>
     * @param <T> T
     */
    public <T> List<T> getExtendDataList(String key, Class<T> clazz) {
        Object o = this.extendData.get(key);
        if (Objects.nonNull(o) && StringUtils.isNotBlank(o.toString())) {
            return JSONObject.parseArray(JSONObject.toJSONString(o), clazz);
        }

        return new ArrayList<>();
    }
}
