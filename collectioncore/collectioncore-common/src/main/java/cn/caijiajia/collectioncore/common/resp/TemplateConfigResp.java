package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liuxiang2640
 * @date 2022/4/15
 * description: 模板参数响应实体
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class TemplateConfigResp {
    /**
     * code
     */
    private String code="200";
    /**
     * msg
     */
    private String msg="ok";
    /**
     * data
     */
    private List<TemplateConfig> data;

    /**
     * DataDTO
     */
    @NoArgsConstructor
    @Data
    public static class TemplateConfig {
        /**
         * key
         */
        private String key;
        /**
         * name
         */
        private String name;
        /**
         * type
         */
        private String type;
        /**
         * required
         */
        private Boolean required;
        /**
         * subKeys
         */
        private List<SubKeysDTO> subKeys;

        /**
         * SubKeysDTO
         */
        @NoArgsConstructor
        @Data
        public static class SubKeysDTO {
            /**
             * key
             */
            private String key;
            /**
             * name
             */
            private String name;
            /**
             * type
             */
            private String type;
            /**
             * required
             */
            private Boolean required;
        }
    }
}
