package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author wdy
 * @date 2022-07-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkPhoneChangedCallBackReq {

    /**
     * 电话流水号
     */
    private String callId;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 外部系统电话流水
     */
    private String externalCallId;

    /**
     * 租户
     */
    private String tenantId;

    /**
     * 应答时间
     */
    private Date answerTime;

    /**
     * 结束时间
     */
    private Date endTime;

    /**
     * 外部录音文件地址
     */
    private String recordFileUrl;
}
