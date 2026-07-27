package cn.caijiajia.collectionmeasure.application.converter;

import cn.caijiajia.collectionmeasure.dto.resp.BadgeShowResp;
import cn.caijiajia.collectionmeasure.dto.vo.BadgeShowVo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * The interface Badge converter.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BadgeConverter {


    /**
     * toBadgeShowRespList
     *
     * @param vos vos
     * @return the list
     */
    List<BadgeShowResp> toBadgeShowRespList(List<BadgeShowVo> vos);


}