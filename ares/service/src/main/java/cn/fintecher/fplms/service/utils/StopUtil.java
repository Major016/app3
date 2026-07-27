package cn.fintecher.fplms.service.utils;

import cn.caijiajia.collectionbase.enums.Tenant;
import org.apache.commons.lang3.StringUtils;

/**
 * StopUtil
 *
 * @author shijianpeng
 */
public class StopUtil {

    /**
     * 获取停催 or 停调提示语
     *
     * @param tenantCode 租户
     * @return String
     */
    public static String getStopOrMediateMsg(String tenantCode) {
        // 提示语
        return Tenant.isMediationTenant(tenantCode) ? "停调" : "停催";
    }

    /**
     * 获取停催 or 停调提示语
     *
     * @param tenantCode 租户
     * @param sourceStr  原字符串
     * @return String
     */
    public static String replaceStopOrMediateMsg(String tenantCode, String sourceStr) {
        // 空判断
        if (StringUtils.isBlank(sourceStr)) {
            return sourceStr;
        }
        // 提示语
        if (Tenant.isMediationTenant(tenantCode)) {
            return sourceStr.replaceAll("停催", "停调");
        }
        return sourceStr;
    }

}
