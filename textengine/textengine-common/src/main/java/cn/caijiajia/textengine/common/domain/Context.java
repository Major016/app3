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
 * 上下文对象
 * 用于在流程执行过程中传递和共享数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Context  {


    /**
     * 会话ID
     */
    private String sessionId;

    /**
     * 消息ID
     */
    private String messageId;

    /**
     * 接入方编码
     */
    private String accessorCode;

    /**
     * 机器人UUID
     */
    private String robotUuid;

    /**
     * 是否流式
     */
    private Boolean stream;

    /**
     * 用户历史聊天内容
     */
    private List<ChatMessage> userHisChatMessageList;

    /**
     * 会话历史聊天内容
     */
    private List<ChatMessage> hisChatMessageList;


    /**
     * 用户当前的输入内容
     */
    private String userCurrChatMessage;


    /**
     * 上下文扩展信息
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
