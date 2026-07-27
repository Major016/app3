package cn.fintecher.fplms.service.model.response;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: StopCollectionFeignResponse
 *
 * @author: feiyang.duan
 * @date: 2022/12/9 11:01 AM
 * @description: 停催记录
 */
@Data
public class StopCollectionFeignResponse {
    private Long stopCollectionId;
    private String uid;
    private String customerName;
    private String caseNumber;
    private String contName;
    private String contactRelation;
    private String contValue;
    private String stopType;
    private String stopStatus;
    private String stopStartDate;
    private String stopEndDate;
    private int dueDays;
    private String reason;
    private String remark;
    private String applyRealName;
    private String removeApplyStatus;
    private String removeTime;
    private String removeRealName;
    private Date createdAt;
    private List<StopCollectionRecordFeignResponse> stopRecordList;
}
