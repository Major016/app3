package cn.caijiajia.aresjob.ares.dao;

import cn.caijiajia.aresjob.ares.domain.PlcAssistRuleCode;
import cn.caijiajia.aresjob.ares.mapper.PlcAssistRuleCodeMapper;
import org.apache.ibatis.annotations.Param;

/**
 * PlcAssistRuleCodeDAO
 *
 * @author shijianpeng
 */
public interface PlcAssistRuleCodeDAO extends PlcAssistRuleCodeMapper {

    /**
     * 根据规则码、租户获取
     *
     * @param ruleCode   规则码
     * @param tenantCode 租户
     * @return PlcAssistRuleCode
     */
    PlcAssistRuleCode selectByRuleCode(@Param("ruleCode") String ruleCode, @Param("tenantCode") String tenantCode);
}