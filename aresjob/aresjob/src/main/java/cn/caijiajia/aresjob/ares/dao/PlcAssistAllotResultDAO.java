package cn.caijiajia.aresjob.ares.dao;

import cn.caijiajia.aresjob.ares.domain.PlcAssistAllotResult;
import cn.caijiajia.aresjob.ares.mapper.PlcAssistAllotResultMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * PlcAssistRuleCodeDAO
 *
 * @author shijianpeng
 */
public interface PlcAssistAllotResultDAO extends PlcAssistAllotResultMapper {

    /**
     * 根据批次号和租户查询
     *
     * @param batchNo    批次号
     * @param tenantCode 租户Code
     * @return Set<String>
     */
    Set<String> selectRuleCodeByBatchNoAndTenantCode(@Param("batchNo") String batchNo, @Param("tenantCode") String tenantCode);

    /**
     * 根据批次号、租户Code、规则码查询
     *
     * @param batchNo        批次号
     * @param assistRuleCode 规则码
     * @param tenantCode     租户Code
     * @return long
     */
    long countRuleCodeByParam(@Param("batchNo") String batchNo,
                              @Param("assistRuleCode") String assistRuleCode,
                              @Param("tenantCode") String tenantCode);

    /**
     * 批量插入
     *
     * @param list list
     */
    void batchInsertSelective(@Param("list") List<PlcAssistAllotResult> list);

    /**
     * 根据批次、租户、规则码删除数据
     *
     * @param batchNo         批次号
     * @param tenantCode      租户Code
     * @param assistRuleCodes 规则码
     * @return int
     */
    int deleteByParam(@Param("batchNo") String batchNo, @Param("tenantCode") String tenantCode, @Param("assistRuleCodes") Set<String> assistRuleCodes);

}