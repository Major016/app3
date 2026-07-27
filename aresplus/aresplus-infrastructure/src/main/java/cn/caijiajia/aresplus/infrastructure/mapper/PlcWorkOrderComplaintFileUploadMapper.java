package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrderComplaintFileUpload;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * PlcWorkOrderMapper
 *
 * @author shijianpeng
 */
public interface PlcWorkOrderComplaintFileUploadMapper extends BaseMapper<PlcWorkOrderComplaintFileUpload> {
    /**
     * 根据工单Id查询
     *
     * @param workOrderId workOrderId
     * @return PlcWorkOrderComplaintFileUpload
     */
    PlcWorkOrderComplaintFileUpload selectByWorkOrderId(@Param("workOrderId") Long workOrderId);
}