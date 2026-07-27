package cn.fintecher.fplms.service.model.request;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.util.Date;

/**
 * The type Hecc call no answer request.
 */
@Data
public class HeccCallNoAnswerRequest {

    /**
     * 业务场景码
     */
    private String businessCode;
    /**
     * 联系人表id
     */
    private String contId;

    /**
     * 客户号
     */
    private String caseNumber;


    /**
     * 流水id
     */
    private String connId;


    /**
     * 呼入时间
     */
    private Date callDialTime;


    /**
     * 呼入号码
     */
    private String ani;

    /**
     * 被呼号码
     */
    private String dnis;



    /**
     * 坐席Id
     */
    private String agentId;

    /**
     * 业务流水号
     */
    private String businessCallIdFs;


    /**
     * 应处理人-不需要外部传入
     */
    private Long responsibleId;


}
