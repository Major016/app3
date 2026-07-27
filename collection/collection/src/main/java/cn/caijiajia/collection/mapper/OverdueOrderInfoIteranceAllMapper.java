package cn.caijiajia.collection.mapper;

import cn.caijiajia.collection.domain.OverdueOrderInfoIteranceAll;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OverdueOrderInfoIteranceAllMapper extends BaseMapper<OverdueOrderInfoIteranceAll> {
    Long selectMaxEtlIdByBatchNo(@Param("batchNo") String batchNo);

    int batchDelete(@Param("batchNo") String batchNo, @Param("interval") int interval);

    int batchInsert(@Param("list") List<OverdueOrderInfoIteranceAll> list);
}
