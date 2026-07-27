package cn.caijiajia.collectionchannel.infrastructure.converter;

import cn.caijiajia.collectionchannel.domain.bpo.BpoOrderInfo;
import cn.caijiajia.collectionchannel.infrastructure.po.BpoOrderInfoMt;
import cn.caijiajia.collectionchannel.infrastructure.util.DateUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * BpoOrderInfoMtConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BpoOrderInfoMtConverter {

    /**
     * 转化
     *
     * @param bpoOrderInfo bpoOrderInfo
     * @return BpoOrderInfoMt
     */
    @Mapping(target = "createTime", dateFormat = DateUtils.YMDHMS2)
    @Mapping(target = "outDate", dateFormat = DateUtils.YMD2)
    BpoOrderInfoMt of(BpoOrderInfo bpoOrderInfo);

    /**
     * 转化
     *
     * @param bpoOrderInfoList bpoOrderInfoList
     * @return List<BpoOrderInfoMt>
     */
    List<BpoOrderInfoMt> as(List<BpoOrderInfo> bpoOrderInfoList);

}
