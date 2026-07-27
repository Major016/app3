package cn.caijiajia.aresjob.ares.mapper;

import org.apache.ibatis.annotations.Param;

/**
 * PlcSmsRecordHistoryMapper
 */
public interface PlcSmsRecordHistoryMapper {

    /**
     * 批量插入
     * @param beginTime beginTime
     * @param endTime   endTime
     * @return int
     */
    int insertIntoReplace(@Param("stime")String beginTime, @Param("etime") String endTime);
}