package cn.caijiajia.collectionmeasure.application.converter.fees;

import cn.caijiajia.collectionmeasure.dto.req.CheckInfoAddOrUpdateReq;
import cn.caijiajia.collectionmeasure.dto.req.CheckInfoImportReq;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeCheckInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeCheckInfoMiddle;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * 收费信息转换
 * @author admin
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CheckInfoConverter {

    /**
     * 添加收费信息
     * @param addReq CheckInfoAddOrUpdateReq
     * @return FeeCheckInfo
     */
    FeeCheckInfo addToFeeCheckInfo(CheckInfoAddOrUpdateReq addReq);


    /**
     * 收费信息中间表转收费信息
     * @param checkInfoMiddle FeeCheckInfoMiddle
     * @return FeeCheckInfo
     */
    @Mapping(source = "operator",target = "staffName")
    @Mapping(source = "chargingCount",target = "chargingNum")
    @Mapping(target = "createdAt",ignore = true)
    @Mapping(target = "updatedAt",ignore = true)
    @Mapping(source = "commissionRate",target = "commissionRatio" )
    FeeCheckInfo toCheckInfo(FeeCheckInfoMiddle checkInfoMiddle);

    /**
     * 导入收费信息
     * @param checkInfoImportReq CheckInfoImportReq
     * @return FeeCheckInfo
     */
    @Mapping(source = "commissionRate",target = "commissionRatio" )
    FeeCheckInfo importReqToCheckInfo(CheckInfoImportReq checkInfoImportReq);
}
