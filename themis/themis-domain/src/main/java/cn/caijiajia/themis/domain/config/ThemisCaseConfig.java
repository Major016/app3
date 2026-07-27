package cn.caijiajia.themis.domain.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The type Law case config.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThemisCaseConfig {
    /**
     * 导出条数限制
     */
    private int exportLimit = 1000;

    private int batchInsertSize = 500;

}
