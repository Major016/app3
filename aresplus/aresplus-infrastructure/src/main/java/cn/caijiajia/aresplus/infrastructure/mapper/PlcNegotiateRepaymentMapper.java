package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.domain.bo.caseinfo.ConsultRepaymentListBo;
import cn.caijiajia.aresplus.domain.vo.caseinfo.ConsultRepaymentQueryVo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcNegotiateRepayment;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface PlcNegotiateRepaymentMapper extends BaseMapper<PlcNegotiateRepayment> {
    PlcNegotiateRepayment selectByNotaryNegotiateNo(@Param("notaryNegotiateNo") String notaryNegotiateNo);

    PlcNegotiateRepayment selectByNegotiateNo(@Param("negotiateNo") String negotiateNo);

    List<PlcNegotiateRepayment> selectByNegotiateNos(@Param("negotiateNos") List<String> negotiateNos);

    List<String> selectOrderNoByOrderNoAndStatus(@Param("orderNoList") List<String> orderNoList, @Param("statusList") List<String> statusList);

    /**
     * 根据客户号和状态查询
     *
     * @param caseNumber 案件号
     * @param status     状态
     * @return PlcNegotiateRepayment
     */
    PlcNegotiateRepayment selectByCaseNumberAndStatus(@Param("caseNumber") String caseNumber,
                                                      @Param("status") List<String> status);

    /**
     * 查询调解协商还款列表
     *
     * @param queryVo queryVo
     * @return List<ConsultRepaymentListBo>
     */
    List<ConsultRepaymentListBo> selectMedConsultRepayment(ConsultRepaymentQueryVo queryVo);
}