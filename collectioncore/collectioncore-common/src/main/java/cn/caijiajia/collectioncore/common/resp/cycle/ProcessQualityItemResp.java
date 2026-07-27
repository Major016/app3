package cn.caijiajia.collectioncore.common.resp.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 流程质检项明细实体
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcessQualityItemResp {
    private Integer code;
    private String message;
    private List<ProcessQualityItemResp.ProcessQualityItemData> data;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProcessQualityItemData {
        private String name;
        private Boolean qualified;
        private List<HitProcessQualityItemDetail> scene;
        private List<HitProcessQualityItemDetail> rule;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class HitProcessQualityItemDetail {
        private String rule_id;
        private String name;
        private String type;
        private String hitwords;
        private Boolean hit;
        private String segment_id;
        private String segment_begin_time;
        private String evidence;
    }
}
