package cn.caijiajia.aresplus.application.converter;

import cn.caijiajia.aresplus.infrastructure.pojo.PersonalContact;
import cn.caijiajia.collectionbase.resp.MultiCallPersonalResp;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * PersonalContactConverter
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PersonalContactConverter {

    /**
     * toMultiCallPersonalResp
     * @param personalContactList personalContactList
     * @return List<MultiCallPersonalResp>
     */
   List<MultiCallPersonalResp> toMultiCallPersonalResp(List<PersonalContact> personalContactList);
}
