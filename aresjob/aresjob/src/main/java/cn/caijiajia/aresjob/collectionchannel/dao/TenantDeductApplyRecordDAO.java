package cn.caijiajia.aresjob.collectionchannel.dao;

import cn.caijiajia.aresjob.collectionchannel.domain.TenantDeductApplyRecord;
import cn.caijiajia.aresjob.collectionchannel.mapper.TenantDeductApplyRecordMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author shijianpeng
 */
public interface TenantDeductApplyRecordDAO extends TenantDeductApplyRecordMapper {

    /**
     * 根据deductNo查询
     *
     * @param deductNo deductNo
     * @return List<TenantDeductApplyRecord>
     */
    List<TenantDeductApplyRecord> selectByDeductNo(@Param("deductNo") String deductNo);

}
