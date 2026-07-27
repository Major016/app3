package cn.caijiajia.collection.datahub.mapper;

import cn.caijiajia.collection.datahub.domain.CollectionFOverdueOrderInfoIteranceAll;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface CollectionFOverdueOrderInfoIteranceAllMapper extends BaseMapper<CollectionFOverdueOrderInfoIteranceAll> {
    Long selectMinEtlIdByBatchNo(@Param("batchNo") String batchNo);
}