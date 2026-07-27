package cn.caijiajia.textengine.chat.graph.config.configbean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 多轮对话流程引擎缓存配置类。
 *
 * @author AI
 * @date 2026-05-09
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatGraphCacheConfig {

    /** 编译后流程定义缓存配置 */
    private CacheBizConfDate flowDefinitionCacheConf = CacheBizConfDate.builder()
            .expireMinutes(30)
            .maximumSize(500)
            .build();

    /** 生效版本列表缓存配置 */
    private CacheBizConfDate flowVersionListCacheConf = CacheBizConfDate.builder()
            .expireMinutes(5)
            .maximumSize(200)
            .build();

    /**
     * 本地缓存业务配置。
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class CacheBizConfDate {

        /** 过期时间:分钟 */
        private Integer expireMinutes;

        /** 最大缓存数量 */
        private Integer maximumSize;
    }
}
