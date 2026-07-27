package cn.caijiajia.collectionmeasure.application.converter.fees;

import cn.caijiajia.collectionmeasure.dto.req.FeePriceAddReq;
import cn.caijiajia.collectionmeasure.dto.vo.FeePriceVo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeePriceInfo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * The interface Fee price converter.
 *
 * @author admin
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FeePriceConverter {

    /**
     * To fee price info fee price info.
     *
     * @param req the req
     * @return the fee price info
     */
    FeePriceInfo toFeePriceInfo(FeePriceAddReq req);

    /**
     * To fee price info list list.
     *
     * @param feePriceInfos the fee price infos
     * @return the list
     */
    List<FeePriceInfo> toFeePriceInfoList(List<FeePriceVo> feePriceInfos);
}
