package cn.caijiajia.collection.pgsql.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

public interface PartitionTableRecordMapper extends BaseMapper<PartitionTableRecord> {

    public int insertPartitionTableRecord(@Param("record") PartitionTableRecord record);

}
