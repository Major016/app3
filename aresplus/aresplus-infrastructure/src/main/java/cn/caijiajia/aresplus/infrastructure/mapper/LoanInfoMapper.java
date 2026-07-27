package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.LoanInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface LoanInfoMapper extends BaseMapper<LoanInfo> {

    LoanInfo findbyLoanNo(@Param("orderNo") String orderNo);

    /**
     * 根据订单编号查询案件编号
     *
     * @param loanNo         订单号
     * @param caseNumber     客户号
     * @return List<String>
     */
    List<String> selectCaseNumberByLoanNo(@Param("loanNo") String loanNo,
                                          @Param("caseNumber") String caseNumber);
}