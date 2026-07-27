package cn.caijiajia.collectioncore.common.resp.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author liuxiang2640
 * @date 2022/4/4
 * description: 循环质检系统1.0版本质检结果响应实体
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class CycleQualityResultInfoResp {
    /**
     * code
     */
    private Integer code;
    /**
     * message
     */
    private String message;
    /**
     * data
     */
    private DataDTO data;
    /**
     * success
     */
    private Boolean success;

    /**
     * DataDTO
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Accessors(chain = true)
    public static class DataDTO {
        /**
         * badEntities
         */
        private List<EntitiesDTO> badEntities;
        /**
         * entities
         */
        private List<EntitiesDTO> entities;
        /**
         * goodEntities
         */
        private List<EntitiesDTO> goodEntities;
        /**
         * complexEntities
         */
        private List<ComplexEntitiesDTO> complexEntities;
        /**
         * length
         */
        private Integer length;
        /**
         * notes
         */
        private List<NotesDTO> notes;
        /**
         * qualified
         */
        private Boolean qualified;
        /**
         * score
         */
        private Integer score;
        /**
         * sourceId
         */
        private String sourceId;
        /**
         * staffId
         */
        private String staffId;
        /**
         * staffName
         */
        private String staffName;
        /**
         * startTime
         */
        private String startTime;
        /**
         * verified
         */
        private Boolean verified;
        /**
         * verifiedStaff
         */
        private String verifiedStaff;
        /**
         * verifiedStaffId
         */
        private String verifiedStaffId;
        /**
         * verifiedTime
         */
        private String verifiedTime;

        /**
         * EntitiesDTO
         */
        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class EntitiesDTO {
            /**
             * evidence
             */
            private String evidence;
            /**
             * name
             */
            private String name;
            /**
             * score
             */
            private Integer score;
            /**
             * startTime
             */
            private String startTime;
        }

        /**
         * ComplexEntitiesDTO
         */
        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class ComplexEntitiesDTO {
            /**
             * name
             */
            private String name;
            /**
             * qualified
             */
            private Boolean qualified;
            /**
             * score
             */
            private Integer score;
            /**
             * scene
             */
            private List<SceneDTO> scene;
            /**
             * rule
             */
            private List<RuleDTO> rule;

            /**
             * SceneDTO
             */
            @Data
            @Builder
            @AllArgsConstructor
            @NoArgsConstructor
            public static class SceneDTO {
                /**
                 * type
                 */
                private String type;
                /**
                 * value
                 */
                private String value;
                /**
                 * name
                 */
                private String name;
                /**
                 * hit
                 */
                private String hit;
                /**
                 * startTime
                 */
                private String startTime;
            }

            /**
             * RuleDTO
             */
            @Data
            @Builder
            @AllArgsConstructor
            @NoArgsConstructor
            public static class RuleDTO {
                /**
                 * type
                 */
                private String type;
                /**
                 * value
                 */
                private String value;
                /**
                 * name
                 */
                private String name;
                /**
                 * hit
                 */
                private String hit;
                /**
                 * startTime
                 */
                private String startTime;
            }
        }

        /**
         * NotesDTO
         */
        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class NotesDTO {
            /**
             * staffId
             */
            private String staffId;
            /**
             * staffName
             */
            private String staffName;
            /**
             * text
             */
            private String text;
            /**
             * time
             */
            private String time;
        }
    }
}
