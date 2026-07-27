package cn.caijiajia.aresjob.ares.dao;

import cn.caijiajia.aresjob.ares.mapper.PlcFaceRecognizeRecordMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * PlcFaceRecognizeRecordDAO
 *
 * @author shijianpeng
 */
public interface PlcFaceRecognizeRecordDAO extends PlcFaceRecognizeRecordMapper {

    /**
     * 根据状态、开始日期分片查询
     *
     * @param status        状态
     * @param startDate     开始日期
     * @param shardingTotal 分片总数
     * @param shardingItem  分片数
     * @return List<String>
     */
    List<String> selectRequestSerialByStatusAndStartDateSharding(@Param("status") String status,
                                                                 @Param("startDate") Date startDate,
                                                                 @Param("shardingTotal") Integer shardingTotal,
                                                                 @Param("shardingItem") Integer shardingItem);
}