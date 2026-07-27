package cn.caijiajia.collectioncore.common.resp;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Nlu问答接口响应实体
 * @author liuxiang2640
 * @date 2024/4/29
 */
@NoArgsConstructor
@Data
public class NluIdentifyResponse {

    /**
     * responseInfo
     */
    private ResponseInfoDTO responseInfo;

    /**
     * ResponseInfoDTO
     */
    @NoArgsConstructor
    @Data
    public static class ResponseInfoDTO {
        /**
         * resCode
         */
        private String resCode;
        /**
         * resMessage
         */
        private String resMessage;
        /**
         * result
         */
        private ResultDTO result;
        /**
         * token
         */
        private String token;

        /**
         * ResultDTO
         */
        @NoArgsConstructor
        @Data
        public static class ResultDTO {
            /**
             * results
             */
            private List<ResultsDTO> results;
            /**
             * sid
             */
            private String sid;

            /**
             * ResultsDTO
             */
            @NoArgsConstructor
            @Data
            public static class ResultsDTO {
                /**
                 * intention
                 */
                private IntentionDTO intention;

                /**
                 * IntentionDTO
                 */
                @NoArgsConstructor
                @Data
                public static class IntentionDTO {
                    /**
                     * lastHitCondition
                     */
                    private String lastHitCondition;
                    /**
                     * lastHitId
                     */
                    private String lastHitId;
                }
            }
        }
    }
}
