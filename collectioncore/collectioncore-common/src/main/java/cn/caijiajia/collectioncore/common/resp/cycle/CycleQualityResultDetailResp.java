package cn.caijiajia.collectioncore.common.resp.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 循环质检明细实体
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CycleQualityResultDetailResp {


    private Integer code;
    private String message;
    private List<DataCycleQualityResultResp> data;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DataCycleQualityResultResp {
        private String conversationSourceId;
        private String evidence;
        private String hitwords;
        private String ruleId;
        private String ruleName;
        private String segmentId;
        private String segmentBeginTime;
        private String ruleType;
    }
}
