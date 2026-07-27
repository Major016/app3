package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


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

}
