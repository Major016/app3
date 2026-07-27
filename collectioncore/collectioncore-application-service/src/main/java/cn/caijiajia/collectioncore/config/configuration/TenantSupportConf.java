package cn.caijiajia.collectioncore.config.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 租户配置支持
 *
 * @author sukailiang
 * @date 2025/06/12 3:50 下午
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantSupportConf {
    /**
     * 需要By租户分表的表明列表
     */
    private List<String> splitTableNames;

    /**
     * 表后缀映射
     */
    private Map<String, String> tenantTableSuffixRelation;

}
