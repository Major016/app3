package cn.fintecher.fplms.service.model.request;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class CallNoAnswerRequest {

    /**
     * 亿迅流水id
     */
    private String connId;

    private String caseNumber;

    private Long contId;

    /**
     * caseId里包含caseNumber、contId
     */
    private JSONObject caseId;

    /**
     * 呼入类型
     */
    private Integer callType;

    /**
     * 呼入号码
     */
    private String ani;

    /**
     * 被呼号码
     */
    private String dnis;

    /**
     * 呼入时间
     */
    private Long callDialTime;

    private String uid;

    /**
     * 业务场景码
     */
    private String businessCode;
    /**
     * 坐席Id
     */
    private String agentId;

    /**
     * 应处理人
     */
    private Long responsibleId;


}
