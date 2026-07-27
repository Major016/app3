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
 * 流程执行结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowResult  {


    /**
     * 流程调用ID
     */
    private String invokeId;

    /**
     * 流程ID
     */
    private String flowId;

    /**
     * 执行是否成功
     */
    private Boolean success;

    /**
     * 返回内容
     */
    private String content;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 错误码
     */
    private String errorCode;

    /**
     * 执行耗时（毫秒）
     */
    private Long latencyMs;


    /**
     * 扩展信息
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
     *
     * @param key   key
     * @param clazz clazz
     * @param <T>   T
     * @return T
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
     *
     * @param key   key
     * @param clazz clazz
     * @param <T>   T
     * @return List<T>
     */
    public <T> List<T> getExtendDataList(String key, Class<T> clazz) {
        Object o = this.extendData.get(key);
        if (Objects.nonNull(o) && StringUtils.isNotBlank(o.toString())) {
            return JSONObject.parseArray(JSONObject.toJSONString(o), clazz);
        }

        return new ArrayList<>();
    }


}
