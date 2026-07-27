package cn.caijiajia.collectioncore.common.resp.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liuxiang2640
 * @date 2022/4/3
 * description: 循环asr识别结果响应实体
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class CycleAsrResultResp {

    /**
     * code
     */
    private Integer code;
    /**
     * data
     */
    private List<DataDTO> data;
    /**
     * message
     */
    private String message;
    /**
     * success
     */
    private Boolean success;

    /**
     * DataDTO
     */
    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    @Builder
    public static class DataDTO {
        /**
         * code
         */
        private Integer code;
        /**
         * message
         */
        private String message;
        /**
         * segments
         */
        private List<SegmentsDTO> segments;
        /**
         * sourceId
         */
        private String sourceId;
        /**
         * success
         */
        private Boolean success;

        /**
         * SegmentsDTO
         */
        @NoArgsConstructor
        @AllArgsConstructor
        @Data
        @Builder
        public static class SegmentsDTO {
            /**
             * beginTime，单位毫秒 注意：不是时间戳，这里是相对时间，是这句话在这个录音中的位置的开始位置
             */
            private Long beginTime;
            /**
             * endTime 单位毫秒 注意：不是时间戳，这里是相对时间，是这句话在这个录音中的位置的结束位置
             */
            private Long endTime;
            /**
             * channelId
             */
            private Integer channelId;
            /**
             * conversationId 回话id
             */
            private String conversationId;
            /**
             * id
             */
            private String id;
            /**
             * loudness
             */
            private Double loudness;
            /**
             * prob
             */
            private Double prob;
            /**
             * segmentId
             */
            private String segmentId;
            /**
             * speakerType
             */
            private String speakerType;
            /**
             * text
             */
            private String text;
            /**
             * transcriptId
             */
            private String transcriptId;
        }
    }
}
