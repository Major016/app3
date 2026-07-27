package cn.caijiajia.textengine.acl.req.collectioncallservice;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 开场白生成接口请求参数
 *
 * @author yaosongbing
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GreetingGenerateReq {


    /**
     * 业务线（电销/贷后）
     */
    private String scene;
    /**
     * 业务类型（S1/S2/首借/复借）
     */
    private String queue;
    /**
     * 历史沟通结果（格式：通话1:2025-01-15 10:00:00;沟通结果;沟通小结。）
     */
    @JSONField(name = "history_communication")
    private String historyCommunication;
    /**
     * 客户信息对象
     */
    @JSONField(name = "customer_information")
    private JSONObject customerInformation;
    /**
     * 是否是API客户（true/false）
     */
    @JSONField(name = "is_api")
    private Boolean isApi;

    /**
     * 职业
     */
    @JSONField(name = "role_occupation")
    private String roleOccupation;
}
