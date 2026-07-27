package cn.caijiajia.textengine.common.domain;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * openAi对话接口标准扩展字段
 *
 * @author yaosongbing
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExtendDataInfo {

    /**
     * 会话id
     */
    private String sessionId;

    /**
     * 消息id
     */
    private String messageId;


    /**
     * 用户自定义参数
     */
    private JSONObject userData;


}
