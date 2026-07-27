package cn.caijiajia.collectionchannel.infrastructure.dao;

import cn.caijiajia.collectionchannel.infrastructure.mapper.TenantDeductApplyRecordMapper;
import cn.caijiajia.collectionchannel.infrastructure.po.TenantDeductApplyRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 多租户扣款申请明细记录
 *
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

    /**
     * 根据deductNo查询
     *
     * @param deductNos deductNos
     * @return List<TenantDeductApplyRecord>
     */
    List<TenantDeductApplyRecord> selectByDeductNos(@Param("deductNos") List<String> deductNos);
}
