package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcLoanInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface PlcLoanInfoMapper extends BaseMapper<PlcLoanInfo> {

    List<String> findDeductOrderByCaseNumberList(@Param("caseNumberList") List<String> caseNumberList);

    List<String> selectOverdueOrderNoByCaseNumber(@Param("caseNumber") String caseNumber);

    int countOverdueOrderNoByCaseNumberAndOrderNo(@Param("caseNumber") String caseNumber, @Param("loanNo") String loanNo);

    PlcLoanInfo selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据案件编号查询所有订单号
     * @param caseNumber caseNumber
     * @return List<String>
     */
    List<String> selectByCaseNumber(@Param("caseNumber") String caseNumber);

}