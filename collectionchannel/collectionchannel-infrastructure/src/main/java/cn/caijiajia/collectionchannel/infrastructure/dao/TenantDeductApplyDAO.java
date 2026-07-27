package cn.caijiajia.collectionchannel.infrastructure.dao;

import cn.caijiajia.collectionchannel.domain.deduct.DeductRecordList;
import cn.caijiajia.collectionchannel.domain.deduct.DeductRecordListQuery;
import cn.caijiajia.collectionchannel.infrastructure.mapper.TenantDeductApplyMapper;
import cn.caijiajia.collectionchannel.infrastructure.po.TenantDeductApply;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 多租户扣款申请记录
 *
 * @author shijianpeng
 */
public interface TenantDeductApplyDAO extends TenantDeductApplyMapper {

    /**
     * 根据deductNo查询
     *
     * @param deductNo deductNo
     * @return TenantDeductApply
     */
    TenantDeductApply selectByDeductNo(@Param("deductNo") String deductNo);

    /**
     * 根据deduct查询
     *
     * @param deductRecordListQuery deductRecordListQuery
     * @return List<DeductList>
     */
    List<DeductRecordList> selectDeductList(DeductRecordListQuery deductRecordListQuery);

    /**
     * 根据deductNo更新
     *
     * @param record record
     * @return int
     */
    int updateByDeductNo(TenantDeductApply record);
}
