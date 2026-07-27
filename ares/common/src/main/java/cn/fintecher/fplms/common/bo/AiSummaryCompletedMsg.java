package cn.fintecher.fplms.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ai小结完成消息
 *
 * @ClassName AiSummaryCompletedMsg
 * @Author liuyafei
 * @Date 2025 /9/18 16:19
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiSummaryCompletedMsg {

    private Long operatorId;

    private String callId;

    private String communicateResult;

    private String summary;

    private String phoneCode;

}
