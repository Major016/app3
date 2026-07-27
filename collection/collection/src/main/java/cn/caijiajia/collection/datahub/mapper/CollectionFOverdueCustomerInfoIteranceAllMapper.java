package cn.caijiajia.collection.datahub.mapper;

import cn.caijiajia.collection.datahub.domain.CollectionFOverdueCustomerInfoIteranceAll;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

public interface CollectionFOverdueCustomerInfoIteranceAllMapper  extends BaseMapper<CollectionFOverdueCustomerInfoIteranceAll> {
    Long selectMinEtlIdByBatchNo(@Param("batchNo") String batchNo);
}