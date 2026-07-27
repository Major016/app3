package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wdy
 * @date 2022-10-13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecordMainInfoBo {

    private String callId;

    /**
     * 录音来源（genesys、workPhone...）
     */
    private String source;

    private String ossUrl;

    private String bucketName;

    private String jobType;

    private String callType;

    private String tenant;

    private String applicationName;

    private MoreInformationBo moreInformation;
}
