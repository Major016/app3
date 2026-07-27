package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcNegotiateRepaymentPlan;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface PlcNegotiateRepaymentPlanMapper extends BaseMapper<PlcNegotiateRepaymentPlan> {

    /**
     * selectByNegotiateNo
     *
     * @param negotiateNo negotiateNo
     * @return List<PlcNegotiateRepaymentPlan>
     */
    List<PlcNegotiateRepaymentPlan> selectByNegotiateNo(@Param("negotiateNo") String negotiateNo);

    /**
     * 批量更新协商还款明细
     *
     * @param plcNegotiateRepaymentPlanList 协商还款明细列表
     */
    void batchUpdateSelective(@Param("list") List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList);
}