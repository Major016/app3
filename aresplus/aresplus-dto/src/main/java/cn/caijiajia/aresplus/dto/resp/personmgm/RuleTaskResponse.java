package cn.caijiajia.aresplus.dto.resp.personmgm;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.util.Date;

@Data
public class RuleTaskResponse {

    private Long id;


    private Long ruleConfigId;


    private String ruleName;


    private String ruleConfigType;

    private String ruleDescription;


    private String bpmOrderNo;


    private String bpmResult;


    private Date bpmApprovalTime;


    private String bpmCode;


    private String bpmSecondCategory;


    private String bpmThirdCategory;


    private Date effectiveTime;


    private String applyReason;


    private Date executeTime;


    private String status;


    private String errorMessage;


    private Long replaceUserId;


    private String createdBy;


    private String updatedBy;


    private Date createdAt;


    private Date updatedAt;
}
