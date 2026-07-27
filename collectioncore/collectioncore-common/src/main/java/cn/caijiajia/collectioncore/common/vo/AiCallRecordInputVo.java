package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiCallRecordInputVo {

    private Integer answerStatus;

    private String communicationResult;

    private String outboundObject;

    private String userRelation;

    private Integer transferType;
}
