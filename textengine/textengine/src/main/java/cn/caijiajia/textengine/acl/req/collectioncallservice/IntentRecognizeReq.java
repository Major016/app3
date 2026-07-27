package cn.caijiajia.textengine.acl.req.collectioncallservice;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 意图识别接口请求参数
 *
 * @author yaosongbing
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IntentRecognizeReq {

    /**
     * 当前通话历史上文
     */
    @JSONField(name = "history_message")
    private String historyMessage;
    /**
     * 用户当前输入
     */
    @JSONField(name = "user_input")
    private String userInput;

    /**
     * 业务类型（S1/S2/首借/复借）
     */
    private String queue;


    @JSONField(name = "user_data")
    private JSONObject userData;
}
