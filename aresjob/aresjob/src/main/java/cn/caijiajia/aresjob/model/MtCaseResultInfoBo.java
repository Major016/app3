package cn.caijiajia.aresjob.model;

import lombok.Data;

import java.util.Date;

@Data
public class MtCaseResultInfoBo {


    private Long id;


    private String uid;


    private String caseId;


    private String customerNo;


    private String batchNo;


    private String strategyCode;


    private String ruleCode;


    private String smsTemplate;


    private String lawTemplate;


    private Date createdAt;


    private Date updatedAt;


    private String newFlag;


    private String tenantCode;


}
