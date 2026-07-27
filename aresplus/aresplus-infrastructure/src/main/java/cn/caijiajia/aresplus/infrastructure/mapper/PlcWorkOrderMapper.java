package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrder;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * PlcWorkOrderMapper
 *
 * @author shijianpeng
 */
@Mapper
@Component
public interface PlcWorkOrderMapper extends BaseMapper<PlcWorkOrder> {
    /**
     * 根据工单号查询
     *
     * @param bpmNo 工单号
     */
    PlcWorkOrder selectByBpmNo(@Param("bpmNo") String bpmNo);

    /**
     * 批量更新工单
     * @param workOrders workOrders
     */
    void batchUpdateByOrderTransfer(@Param("workOrders") List<PlcWorkOrder> workOrders);
}