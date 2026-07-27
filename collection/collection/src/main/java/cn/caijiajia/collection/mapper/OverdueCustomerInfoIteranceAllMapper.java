package cn.caijiajia.collection.mapper;

import cn.caijiajia.collection.domain.OverdueCustomerInfoIteranceAll;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OverdueCustomerInfoIteranceAllMapper extends BaseMapper<OverdueCustomerInfoIteranceAll> {
    Long selectMaxEtlIdByBatchNo(@Param("batchNo") String batchNo);

    int updateSendFlagAndFailCountByBatchNo(@Param("batchNo") String batchNo, @Param("interval") int interval);

    int batchUpdateSendInfoByBatchNoAndEtlIdList(@Param("batchNo") String batchNo, @Param("etlIdList") List<Long> etlIdList);

    int batchUpdateSendFailInfoByBatchNoAndEtlIdList(@Param("batchNo") String batchNo, @Param("etlIdList") List<Long> etlIdList);

    int batchDelete(@Param("batchNo") String batchNo, @Param("interval") int interval);

    int batchInsert(@Param("list") List<OverdueCustomerInfoIteranceAll> list);
}
