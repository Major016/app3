package cn.fintecher.fplms.service.model.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 电话记录返回
 */
@Data
public class CallRecordListResponse {
    private String callId;
    private String caseNumber;
    private String customerName;
    private String uid;
    private String ani;
    private String dnis;
    private Long contactId;
    private String contactName;
    @JsonFormat(pattern="yyyy-MM-dd hh:mm:ss",timezone="GMT+8")
    private Date callTime;
    private Long callType;
    private String phoneCode;
    private String currentCollectorRealName;
    private String assistCollectorRealName;
    private Long callTimes;
    private Long connectTimes;
    private String secretPhone;
    private String businessName;
    private String realName;
}
