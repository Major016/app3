package cn.caijiajia.aresplus.dto.resp.personmgm;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class TaskInfoWithDetailsResponse {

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

    private String replaceUserName;

    private Integer changeCount;

    private List<String> changePeople;

    private String changePeopleString;

    private String createdBy;

    private String updatedBy;

    private Date createdAt;

    private Date updatedAt;

    private List<TaskDetailResponse> executionResultDetail;

    private String attachUrl;

}
