package cn.caijiajia.collectionchannel.application.converter;

import cn.caijiajia.collectionchannel.domain.deduct.DeductRecordList;
import cn.caijiajia.collectionchannel.domain.deduct.DeductRecordListQuery;
import cn.caijiajia.collectionchannel.dto.req.deduct.DeductRecordListReq;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductRecordDetailVO;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductRecordListVO;
import cn.caijiajia.collectionchannel.infrastructure.po.TenantDeductApplyRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * DeductRecordConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface DeductRecordConverter {

    /**
     * 转化
     *
     * @param deductRecordListReq deductRecordListReq
     * @return DeductRecordListQuery
     */
    @Mapping(source = "tenantCode", target = "tenantCode")
    DeductRecordListQuery as(DeductRecordListReq deductRecordListReq);

    /**
     * 转化
     *
     * @param deductRecordLists deductRecordLists
     * @return List<DeductRecordListVO>
     */
    List<DeductRecordListVO> of(List<DeductRecordList> deductRecordLists);

    /**
     * 转化
     *
     * @param deductRecordList deductRecordList
     * @return DeductRecordListVO
     */
    DeductRecordListVO of(DeductRecordList deductRecordList);

    /**
     * 转化
     *
     * @param tenantDeductApplyRecord tenantDeductApplyRecord
     * @return DeductRecordDetailVO
     */
    @Mapping(source = "bankName", target = "bank")
    DeductRecordDetailVO of(TenantDeductApplyRecord tenantDeductApplyRecord);
}
