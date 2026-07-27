package cn.fintecher.fplms.service.model.response;

import lombok.Data;

import java.util.Date;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: StopCollectionRecordFeignResponse
 *
 * @author: feiyang.duan
 * @date: 2022/12/9 11:31 AM
 * @description: 停催流水
 */
@Data
public class StopCollectionRecordFeignResponse {
    private String stopAction;
    private String stopBizDate;
    private String stopEndDate;
    private String applyNo;
    private String applyStatus;
    private String applyTime;
    private String applyRealName;
    private String fromSystem;
    private String reason;
    private String remark;
    private String approveRealName;
    private Date createdAt;
}
