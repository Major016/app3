package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CallRecordListRequest {
    private String caseNumber;
    private String uid;
    private String orderNo;
    private String customerName;
    private String idNo;
    private String ani;
    private String dnis;
    private String callTimeStart;
    private String callTimeEnd;
    @NotNull
    private Long pageNumber;
    @NotNull
    private Long pageSize;
    private String agentId;

    private Long operatorId;
    /**
     * 场景编号
     */
    private String sceneCode;
}
