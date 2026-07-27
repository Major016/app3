package cn.caijiajia.collectioncore.common.resp.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 质检结果循环响应实体
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CycleQualityResultResp {


    private Integer code;
    private String message;
    private DataCycleQualityResultResp data;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DataCycleQualityResultResp {
        private String sourceId;
        private String qualityRule;
        private Boolean qualified;
        private String qualifyTime;
        private Integer qualifyScore;
        private Boolean verified;
        private String lastVerifiedTime;
        private String lastVerifiedStaff;
        private String lastVerifiedStaffSourceId;
        private String qualifyLevel;
        private List<ConversationsCycleQualityResultResp> conversations;
        private List<ScoringItemsCycleQualityResultResp> scoringItems;
        private List<ScoringItemTreeNodesCycleQualityResultResp> scoringItemTreeNodes;

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class ConversationsCycleQualityResultResp {
            private String id;
            private String sourceId;
            private String startTime;
            private String staffSourceId;
            private String staffName;
            private Integer length;
        }

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class ScoringItemsCycleQualityResultResp {
            private String id;
            private String name;
            private Integer score;
            private Integer scoringMode;
            private Integer hitType;
            private String scoringItemTreeNodeId;
        }

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class ScoringItemTreeNodesCycleQualityResultResp {
            private String id;
            private String name;
            private String parentId;
        }
    }
}
