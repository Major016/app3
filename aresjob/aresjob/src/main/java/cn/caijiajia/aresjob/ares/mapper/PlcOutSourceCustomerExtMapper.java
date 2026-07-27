package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcOutSourceCustomer;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface PlcOutSourceCustomerExtMapper {

    /**
     * 回收时，更新客户信息
     *
     * @param caseNumberList
     * @param customerStatus     客户状态
     * @param realityRecycleDate 实际回收时间
     * @return int
     */
    int updatedCustomerStatusByCaseNumberList(@Param("caseNumberList") List<String> caseNumberList,
                                              @Param("customerStatus") String customerStatus,
                                              @Param("realityRecycleDate") Date realityRecycleDate
    );

    /**
     * 回收时，更新客户信息
     *
     * @param caseNumber         客户号
     * @param customerStatus     客户状态
     * @param realityRecycleDate 实际回收时间
     * @return int
     */
    int updatedCustomerStatusByCaseNumber(@Param("caseNumber") String caseNumber,
                                          @Param("customerStatus") String customerStatus,
                                          @Param("realityRecycleDate") Date realityRecycleDate
    );

    int batchInsertForAutoOut(List<PlcOutSourceCustomer> list);

}