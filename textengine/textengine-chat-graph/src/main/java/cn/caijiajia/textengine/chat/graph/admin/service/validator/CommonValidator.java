package cn.caijiajia.textengine.chat.graph.admin.service.validator;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * 通用校验器。
 * <p>
 * 提供租户编码、操作用户等通用校验逻辑。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Component
public class CommonValidator {

    /**
     * 获取并校验租户编码。
     *
     * @return 租户编码
     * @throws CsFlowBizException 租户编码缺失时抛出
     */
    public String requireTenantCode() {
        String tenantCode = ParameterThreadLocal.getTenantCode();
        if (StringUtils.isBlank(tenantCode)) {
            throw new CsFlowBizException(CsFlowErrorCode.TENANT_CODE_MISSING);
        }
        return tenantCode;
    }

    /**
     * 获取并校验操作用户。
     *
     * @return 操作用户
     * @throws CsFlowBizException 用户信息缺失时抛出
     */
    public String requireOperator() {
        String operator = StringUtils.trimToEmpty(ParameterThreadLocal.getName());
        if (StringUtils.isBlank(operator)) {
            throw new CsFlowBizException(CsFlowErrorCode.USER_INFO_MISSING);
        }
        return operator;
    }
}
