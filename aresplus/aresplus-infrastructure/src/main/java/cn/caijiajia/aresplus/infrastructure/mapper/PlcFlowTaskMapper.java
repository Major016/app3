package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcFlowTask;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * PlcFlowTaskMapper
 *
 * @author shijianpeng
 */
public interface PlcFlowTaskMapper extends BaseMapper<PlcFlowTask> {

    /**
     * 根据taskCode查询
     *
     * @param taskCode taskCode
     * @return String
     */
    String selectSendMsgFlagByTaskCode(@Param("taskCode") String taskCode);

}