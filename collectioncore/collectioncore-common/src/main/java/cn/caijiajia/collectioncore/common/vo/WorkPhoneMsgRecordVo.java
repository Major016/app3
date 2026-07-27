package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkPhoneMsgRecordVo{

    private String externalMsgId;

    private String imei;

    private String deviceId;

    private String deviceOwnerId;

    private String phone;

    private String devicePhone;

    private String msgContent;

    private Date sendOrReceiveDate;

    private String isSend;

    private String taskId;
}
