package cn.fintecher.fplms.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * PredictCallPushCaseResultMsg
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictCallPushCaseResultMsg {

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 总案件
     */
    private long totalCase;

    /**
     * 推送成功的名单数
     */
    private long totalPushSuccess;

    /**
     * 推送失败的名单数
     */
    private long totalPushFail;

    /**
     * 状态
     */
    private String status;
}
