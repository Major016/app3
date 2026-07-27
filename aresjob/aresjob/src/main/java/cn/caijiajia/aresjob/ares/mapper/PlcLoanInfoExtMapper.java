package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcLoanInfo;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlcLoanInfoExtMapper {

    void insertBatch(List<PlcLoanInfo> plcLoanInfoList);

    void updateBatch(List<PlcLoanInfo> plcLoanInfoList);

    /**
     * 查询当前客户下有多少订单
     *
     * @param caseNumber
     * @return
     */
    @Select({"select IFNULL(count(1),0) from plc_loan_info where case_number = #{caseNumber}"})
    Integer loanCount(@Param("caseNumber") String caseNumber);

}