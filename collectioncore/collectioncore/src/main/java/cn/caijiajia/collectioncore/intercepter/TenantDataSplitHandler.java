package cn.caijiajia.collectioncore.intercepter;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.constants.CollectioncoreConstants;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 租户数据隔离处理器
 *
 * @author sukailiang
 * @date 2025/06/12 2:56 下午
 */
@Component
public class TenantDataSplitHandler {

    @Autowired
    private Configs configs;

    /**
     * 是否需要替换表名
     *
     * @param sql 原始sql
     * @return 布尔类型
     */
    public boolean isReplaceTableName(String sql) {
        if (StringUtils.isNotBlank(ParameterThreadLocal.getTenantCode())
                && !CollectioncoreConstants.DEFAULT_TENANT_CODE.equals(ParameterThreadLocal.getTenantCode())) {
            if (configs.getTenantSupportConf() != null && CollectionUtils.isNotEmpty(configs.getTenantSupportConf().getSplitTableNames())) {
                for (String tableName : configs.getTenantSupportConf().getSplitTableNames()) {
                    if (sql.contains(tableName)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * 替换表名
     *
     * @param sql 原始sql
     * @return 替换表名
     */
    public String replaceTableName(String sql) {
        if (Objects.isNull(configs.getTenantSupportConf()) || MapUtils.isEmpty(configs.getTenantSupportConf().getTenantTableSuffixRelation())) {
            return sql;
        }
        String tableSuffix = configs.getTenantSupportConf().getTenantTableSuffixRelation().get(ParameterThreadLocal.getTenantCode());
        if (StringUtils.isBlank(tableSuffix)) {
            return sql;
        }
        for (String tableName : configs.getTenantSupportConf().getSplitTableNames()) {
            sql = sql.replaceAll("\\b" + tableName + "\\b", tableName + "_" + tableSuffix);
        }
        return sql;
    }

    /**
     * 获取切换表名
     *
     * @param needReplaceTableName 需要切换的表名
     * @return 替换表名
     */
    public String getSplitTableName(String needReplaceTableName) {
        if (!isReplaceTableName(needReplaceTableName)) {
            return needReplaceTableName;
        }
        return replaceTableName(needReplaceTableName);
    }
}
