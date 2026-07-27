package cn.caijiajia.collectionchannel.infrastructure.converter;

import cn.caijiajia.collectionchannel.domain.bpo.BpoCustomerInfo;
import cn.caijiajia.collectionchannel.infrastructure.po.BpoCustomerInfoMt;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * BpoCustomerInfoMtConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BpoCustomerInfoMtConverter {

    /**
     * 转化
     *
     * @param bpoCustomerInfo bpoCustomerInfo
     * @return BpoCustomerInfoMt
     */
    BpoCustomerInfoMt of(BpoCustomerInfo bpoCustomerInfo);

    /**
     * 转化
     *
     * @param bpoCustomerInfoList bpoCustomerInfoList
     * @return List<BpoCustomerInfoMt>
     */
    List<BpoCustomerInfoMt> as(List<BpoCustomerInfo> bpoCustomerInfoList);

}
