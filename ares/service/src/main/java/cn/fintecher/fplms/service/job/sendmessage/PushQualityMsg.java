package cn.fintecher.fplms.service.job.sendmessage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PushQualityMsg {


    private String callId;

    /**
     * 录音来源（genesys、workPhone）
     */
    private String source;

    private String ossUrl;

    private MoreInformation moreInformation;

    private String bucketName;

    private String jobType;

    private String callType;

    private String tenant;

}
